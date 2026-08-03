# Persistência: Firestore + DataStore

Este documento registra as decisões arquiteturais da camada de dados: catálogo de eventos,
compras, autenticação, pagamento e preferências do usuário.

## Fluxo de dados

```
Cloud Firestore (events/{eventId}, tickets/{ticketId}, users/{uid})
       ↓  EventDto / TicketDto
EventRepositoryImpl / PurchaseRepositoryImpl / FirebaseAuthRepositoryImpl   (data/repository)
       ↓  Event / Purchase / User (domínio)
UseCases (GetFeaturedEventsUseCase, SearchEventsUseCase, PurchaseTicketsUseCase...)
       ↓
ViewModel (StateFlow)
       ↓
UI (Compose)
```

A UI nunca vê `EventDto`/`TicketDto` — só o modelo de domínio (`Event`, `Purchase`...),
através de `UiState`s já formatados. Cada seta é uma fronteira de mapeamento explícita
(`data/mapper/`), nunca reaproveitando um tipo de uma camada como se fosse de outra.

Não há sincronização local nem cache próprio da app: o SDK do Firestore já resolve cache
offline (`firestoreSettings` com `persistentCacheSettings` em
[`FirebaseModule.kt`](../app/src/main/java/com/eventickets/app/di/FirebaseModule.kt)), então
os repositories leem direto da coleção.

## Catálogo de eventos (`EventRepositoryImpl`)

`getFeaturedEvents`/`getEventsByCity`/`searchEvents`/`getEventDetails` consultam a coleção
`events` diretamente. Antes de qualquer chamada, o repository checa `NetworkMonitor`: sem
conexão, falha imediatamente com `AppError.Network` em vez de esperar o Firestore tentar (e
só então estourar timeout) — mais rápido para o usuário e evita um resultado ambíguo vindo
do cache offline do SDK.

O catálogo (`assets/events.json` na versão anterior do app) foi migrado para a coleção
`events` via script (`scripts/seed-firestore/seed.js`) — o app **não lê mais** esse asset.

### Por que `Event` sintetiza um `TicketType` único em `getEventDetails`

O documento de evento no Firestore modela um único `price`/`availableTickets` (sem
lotes/tipos de ingresso). A tela de detalhes e o checkout inteiro (`EventDetailsViewModel`,
`PurchaseTicketsUseCase`, `Cart`), porém, já trabalham com `List<TicketType>` (pensado para
eventos com múltiplos lotes, ex. "Pista"/"VIP"). Em vez de reescrever esse fluxo,
`EventRepositoryImpl.getEventDetails` sintetiza um `TicketType` "Ingresso" a partir do
preço/disponibilidade do evento. Se o catálogo evoluir para múltiplos lotes por evento, só
esse método (e o formato do documento) precisam mudar.

## Por que Home/Search continuam com `suspend fun` (não Flow) no `EventRepository`

A interface `EventRepository` expõe `suspend fun getFeaturedEvents(...): Resource<List<Event>>`
etc., não `Flow<List<Event>>`. `HomeViewModel`/`SearchViewModel` seguem um padrão de "carrega
uma vez, reage a evento/Retry explícito" — não precisam de observação contínua.

A tela de **Tickets**, por outro lado, precisa ser reativa (uma compra concluída ou um
cancelamento devem aparecer sem o usuário sair da tela): `PurchaseRepository.observePurchases()`
expõe `Flow<List<Purchase>>` de verdade, via `addSnapshotListener` do Firestore
(`PurchaseRepositoryImpl`), e `TicketViewModel` observa continuamente.

Erros do snapshot listener (índice composto faltando, permissão negada, sessão morta) são
propagados como exceção do `Flow` (`close(error)`), nunca escondidos atrás de uma lista
vazia — o coletor trata isso com um estado de erro visível.

## Compras (`PurchaseRepositoryImpl`)

Cada linha do carrinho (`TicketSelection`) vira **um** documento em `tickets/{ticketId}`:
"2x Pista" gera um ticket com `quantity = 2`, não dois documentos separados. `Purchase`
representa a **transação** (evento, quantidade, preço total agregado), não um ingresso
físico por unidade — diferente do antigo modelo `Ticket`, que gerava uma linha por unidade.

`confirmPurchase`/`cancelPurchase` usam `FirebaseFirestore.runTransaction` sobre o documento
do evento (`availableTickets`) para nunca vender/devolver mais ingressos do que existem,
mesmo com duas compras concorrentes. Se a transação perder a disputa de concorrência mesmo
após as tentativas automáticas do SDK, o repository devolve `AppError.TransactionConflict`
(diferente de `QuantityUnavailable`: aqui não se sabe se ainda há ingressos disponíveis, só
que a operação não foi concluída e precisa ser refeita).

`venue` não está na lista de campos "óbvia" de uma transação de compra, mas foi mantido em
`Purchase` porque a tela de ingressos (`TicketCard`) exibe o local do evento.

### Por que `PaymentInfo` existe mas não é persistido

`Purchase`/`TicketDto` guardam **apenas** o que pertence ao aplicativo: evento, quantidade,
preço, status, QR code. Nenhum campo de gateway de pagamento (NSU, TID, código de
autorização, adquirente, terminal) — esses dados:

1. mudam de formato a cada provedor (Cielo, Stripe, PagSeguro têm vocabulários diferentes);
2. vazariam um detalhe de infraestrutura de pagamento para o domínio e para o schema do
   Firestore, o que amarraria os dados a um fornecedor específico e violaria Clean
   Architecture.

`PaymentInfo` (`domain/model/PaymentInfo.kt`) existe hoje só para dar um formato comum e
estável a essa informação, caso um dia seja necessário auditar o retorno do gateway. Hoje
`PaymentGateway.charge` devolve apenas `PaymentConfirmation`, sem persistir `PaymentInfo`.

## Pagamento: Cielo LIO via deep link

`CieloPaymentGateway` (`data/payment/`) implementa a porta `PaymentGateway`
(`domain/gateway/PaymentGateway.kt`) chamando o **Simulador Cielo LIO** via
`Intent`/deep link (`lio://payment?request=<base64>&urlCallback=order://response`), não um
backend HTTP próprio. O fluxo:

1. `charge()` serializa `PaymentRequest` para o formato esperado pela Cielo
   (`CieloPaymentRequestDto`) e dispara o deep link.
2. Aguarda o callback em `order://response` através de `CieloPaymentResultBus` (canal
   suspenso, com timeout de 5 minutos).
3. Interpreta a resposta como sucesso (`CieloOrderResponseDto`) ou erro/cancelamento
   (`CieloErrorResponseDto`), mapeando para `AppError.PaymentDeclined`/`PaymentCancelled`/
   `Unauthorized` conforme o código retornado.

Trocar de gateway (Stripe, PagSeguro, Cielo Smart nativa etc.) é substituir a implementação
ligada a `PaymentGateway` no Koin (`RepositoryModule`) — nada em `PurchaseTicketsUseCase`,
`PaymentViewModel` ou telas precisa mudar (Open/Closed).

Veja o passo a passo de instalação do simulador em [`../README.md`](../README.md#-instalando-o-simulador-cielo-lio-obrigatório).

## Autenticação e perfil

Login/cadastro usam Firebase Authentication (`FirebaseAuth`); dados de perfil vivem em
`users/{uid}` no Firestore (`FirebaseAuthRepositoryImpl`). `SessionManager`
(`FirebaseSessionManager`) é a única porta que expõe o usuário autenticado atual — nenhuma
ViewModel acessa `FirebaseAuth` diretamente.

## Por que DataStore, e por que só para duas coisas

Firestore é para dados de **catálogo/transação** (eventos, compras) — coisas que fazem
sentido consultar, filtrar, ordenar e sincronizar entre dispositivos. Cidade selecionada e
ordenação da busca são **preferências locais do usuário**: um valor único por dispositivo,
sem necessidade de sincronização ou consulta remota. `UserPreferencesDataSource` (DataStore
Preferences, ver [`DatabaseModule.kt`](../app/src/main/java/com/eventickets/app/di/DatabaseModule.kt))
guarda só tipos primitivos (`String`/`Boolean`) — nunca o `SortOrder` de apresentação nem o
`City` de domínio; a tradução para esses tipos acontece na Repository
(`CityRepositoryImpl`/`PreferencesRepositoryImpl`), mantendo o DataStore inteiramente dentro
da camada `data`.

Cidades, por sua vez, não têm coleção própria — são derivadas dos eventos já cadastrados
(`events`, campos `city`/`state`, via `distinctBy` em `CityRepositoryImpl.getCities()`).

## Taxonomia de erros

`AppError` (`core/result/AppError.kt`) é a representação de domínio de qualquer falha.
Erros de infraestrutura (Firestore, HTTP, IO) nunca vazam para as camadas superiores — a
camada de dados traduz exceções técnicas (ver `data/firebase/FirebaseErrorMapper.kt`,
função `toAppError()`) para um destes casos:

| Categoria | Casos |
|---|---|
| Rede/servidor | `Network`, `Server`, `TooManyRequests` |
| Recursos | `NotFound`, `DocumentNotFound` |
| Autenticação | `Unauthorized`, `InvalidCredentials`, `EmailAlreadyInUse`, `InvalidEmail`, `WeakPassword` |
| Compra | `EmptyCart`, `QuantityUnavailable`, `TransactionConflict` |
| Pagamento | `PaymentDeclined(reason)`, `PaymentCancelled` |
| Genérico | `Unknown(cause)` |

## Como o catálogo poderia evoluir para múltiplos lotes de ingresso

Nenhum UseCase, ViewModel ou tela precisaria mudar na maior parte do fluxo. Os passos:

1. Modelar `TicketType` como subcoleção ou array dentro do documento de evento no Firestore,
   em vez de sintetizar um único tipo a partir de `price`/`availableTickets`
   (`EventRepositoryImpl.toGeneralAdmission`).
2. Ajustar `EventDto`/`EventMapper` para expor a lista real de tipos.
3. `EventDetailsViewModel`, `PurchaseTicketsUseCase`, `Cart` e as telas já trabalham com
   `List<TicketType>` — não precisam mudar.

## Documentação relacionada

- [`../README.md`](../README.md): visão geral, stack, como rodar e como instalar o
  Simulador Cielo LIO.
- [`analytics-mapping.md`](analytics-mapping.md): mapeamento evento a evento do Firebase
  Analytics.
- [`../scripts/seed-firestore/README.md`](../scripts/seed-firestore/README.md): como popular
  a coleção `events` para desenvolvimento local.
