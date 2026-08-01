# Persistência local: JSON + Room + DataStore

Este documento registra as decisões arquiteturais da camada de persistência local
implementada para o catálogo de eventos, compras e preferências do usuário.

## Fluxo de dados

```
assets/events.json
       ↓
LocalJsonDataSource        (data/local/datasource) — só sabe abrir o asset e desserializar
       ↓  EventJsonDto
EventCatalogSynchronizer   (data/local) — grava no Room, uma vez por processo
       ↓
Room (EventDao)            (data/local/database, dao, entity)
       ↓  EventEntity
EventRepositoryImpl        (data/repository) — implementa a porta de domínio
       ↓  Event (domínio)
UseCases (GetFeaturedEventsUseCase, SearchEventsUseCase...)
       ↓
ViewModel (StateFlow)
       ↓
UI (Compose)
```

A UI nunca vê `EventJsonDto` nem `EventEntity` — só o modelo de domínio `Event`, através
de `UiState`s já formatados. Cada seta é uma fronteira de mapeamento explícita
(`data/mapper/EventMapper.kt`), nunca reaproveitando um tipo de uma camada como se fosse
de outra.

## Por que a sincronização acontece assim

`EventCatalogSynchronizer` lê o JSON e grava no Room **uma única vez por processo**, na
primeira leitura de qualquer método de `EventRepositoryImpl`/`CityRepositoryImpl`
(protegido por `Mutex` — os dois repositórios compartilham a mesma instância via Koin
`single`, evitando duas sincronizações concorrentes). `insertAll` usa `OnConflictStrategy
.REPLACE`, então rodar de novo em toda inicialização é idempotente e, se o conteúdo de
`events.json` mudar entre versões do app, a próxima sincronização atualiza o Room
automaticamente — sem precisar de nenhuma lógica extra de "diff".

**Offline-first**: se o Room já tem dados de uma sincronização anterior, eles são
retornados mesmo que a sincronização mais recente tenha falhado. Um `AppError` só é
propagado quando o Room está **realmente vazio** e a sincronização falhou — nesse caso, a
causa real (arquivo não encontrado, JSON inválido, erro de banco) é mostrada, nunca uma
mensagem genérica.

## Por que Home/Search continuam com `suspend fun` (não Flow) no `EventRepository`

A interface `EventRepository` foi mantida com a mesma assinatura de antes (`suspend fun
getFeaturedEvents(...): Resource<List<Event>>` etc.) em vez de virar
`Flow<List<Event>>`. Isso foi uma escolha deliberada: `HomeViewModel`/`SearchViewModel` já
existiam com um padrão de "carrega uma vez, reage a evento/Retry explícito" — trocar isso
por observação contínua de Flow exigiria reescrever essas ViewModels, o que o requisito
pediu para evitar.

O Room continua sendo a única fonte da verdade por baixo (a implementação sempre lê do
`EventDao`, que retorna `Flow`, e a Repository colhe um snapshot com `.first()`) — só a
API pública exposta ao domínio não é reativa nestas duas telas. A tela de **Tickets**, por
outro lado, precisa mesmo ser reativa (uma compra concluída deve aparecer sem o usuário
sair da tela), então `PurchaseRepository` expõe `Flow<List<Purchase>>` de verdade, e
`TicketViewModel` observa continuamente.

## Por que `Event` sintetiza um `TicketType` único em `getEventDetails`

O JSON local modela um evento com um único `price`/`availableTickets` (sem lotes/tipos de
ingresso). A tela de detalhes e o checkout inteiro (`EventDetailsViewModel`,
`PurchaseTicketsUseCase`, `Cart`), porém, já trabalham com `List<TicketType>` (pensado
para eventos com múltiplos lotes, ex. "Pista"/"VIP"). Em vez de reescrever esse fluxo,
`EventRepositoryImpl.getEventDetails` sintetiza um `TicketType` "Ingresso" a partir do
preço/disponibilidade do evento. Isso mantém EventDetails/Payment funcionando sem nenhuma
mudança de ViewModel/UseCase/tela. Se o catálogo evoluir para múltiplos lotes por evento,
só esse método (e o formato do JSON) precisam mudar.

## Por que `Purchase` (não mais `Ticket`)

O modelo anterior (`Ticket`) representava um ingresso físico — comprar "2x Pista" gerava
duas linhas no banco. O novo `Purchase` representa a **transação**: uma linha por item do
carrinho, com `quantity`/`unitPrice`/`totalPrice` agregados. É o formato pedido para
`PurchaseEntity`, e também é mais fiel a como um recibo de compra real funciona.

`Purchase` ganhou um campo `venue` além da lista original de campos — não pedido
explicitamente, mas necessário porque a tela de ingressos já existente (`TicketCard`)
exibe o local do evento. Adicioná-lo evitou alterar a UI, que era um requisito explícito.

## Por que `PaymentInfo` existe mas não é persistido

`Purchase`/`PurchaseEntity` guardam **apenas** o que pertence ao aplicativo: evento,
quantidade, preço, status, QR code. Nenhum campo de gateway de pagamento (NSU, TID, código
de autorização, adquirente, terminal) — esses dados:

1. mudam de formato a cada provedor (Cielo, Stripe, PagSeguro têm vocabulários diferentes);
2. vazariam um detalhe de infraestrutura de pagamento para o domínio e para o schema do
   Room, o que amarraria o banco a um fornecedor específico e violaria Clean Architecture.

`PaymentInfo` (`domain/model/PaymentInfo.kt`) existe hoje só para dar um formato comum e
estável a essa informação, pronta para quando a integração com a Cielo Smart acontecer —
mas **não é persistido agora**. Quando a integração acontecer, `PaymentGateway.charge`
pode passar a devolver um `PaymentInfo` (junto da `PaymentConfirmation` já existente) sem
exigir nenhuma mudança em `Purchase`, no Room, nos use cases de compra ou nas telas.

## Por que DataStore, e por que só para duas coisas

Room é para dados de **catálogo/transação** (eventos, compras) — coisas que fazem sentido
consultar, filtrar, ordenar via SQL. Cidade selecionada e ordenação da busca são
**preferências do usuário**: um valor único, sem consulta relacional nenhuma. Usar Room
para isso seria over-engineering (uma tabela de uma linha só). `UserPreferencesDataSource`
(DataStore Preferences) guarda só tipos primitivos (`String`/`Boolean`) — nunca o
`SortOrder` de apresentação nem o `City` de domínio; a tradução para esses tipos acontece
na Repository (`CityRepositoryImpl`/`PreferencesRepositoryImpl`), mantendo o DataStore
inteiramente dentro da camada `data`.

## Taxonomia de erros locais

`AppError` ganhou três novos casos, todos mapeados por exceções específicas — nunca um
`catch (e: Exception)` genérico:

| Exceção | `AppError` | Onde é lançada |
|---|---|---|
| `LocalAssetNotFoundException` | `LocalFileNotFound` | `LocalJsonDataSourceImpl` (asset ausente) |
| `LocalJsonParseException` | `LocalDataCorrupted` | `LocalJsonDataSourceImpl` (JSON inválido) |
| `SQLiteException` | `LocalDatabaseError` | Repositórios (falha de leitura/escrita no Room) |

`AppError.Network`/`AppError.Server` continuam existindo e são usados **apenas** por
`RemotePaymentGateway` (a única chamada HTTP restante no app hoje — ver seção seguinte).

## O que fica de fora deste trabalho (e por quê)

`PaymentGateway`/`RemotePaymentGateway` **não foram alterados**. Continuam apontando para
o backend fictício (`BASE_URL` em `app/build.gradle.kts`) que originou o bug "Sem conexão
com a internet" investigado anteriormente. Isso foi deliberado: o pedido enquadrou a
integração com a Cielo Smart como trabalho futuro ("não persistir... no momento"), então
não substituí esse gateway por uma implementação local. **Consequência prática**: o botão
"Pagar com Cielo" ainda vai falhar com erro de rede até um dos dois acontecer — (a) um
`LocalPaymentGateway` mock ser criado seguindo o mesmo padrão do resto deste trabalho, ou
(b) a integração real com a Cielo Smart ser implementada. `PaymentGateway` já está
corretamente isolado atrás de uma porta (`domain/gateway/PaymentGateway.kt`), então
qualquer uma das duas é uma troca de UMA linha no `RepositoryModule`, sem tocar em
`PurchaseTicketsUseCase`, `PaymentViewModel` ou telas.

## Como trocar o JSON local por uma API REST no futuro

Nenhum UseCase, ViewModel ou tela precisa mudar. Os passos seriam:

1. Criar `data/remote/json/RemoteEventDataSource.kt` (ou similar) implementando uma
   interface análoga a `LocalJsonDataSource`, retornando o mesmo `EventJsonDto` (o formato
   já foi desenhado achatado, com `date`/`startTime`/`endTime` separados, exatamente
   pensando nisso).
2. Trocar, no Koin (`DatabaseModule`/`RepositoryModule`), a implementação injetada em
   `EventCatalogSynchronizer` de `LocalJsonDataSourceImpl` para a nova implementação
   remota — uma linha.
3. Opcionalmente, trocar a estratégia de sincronização de "uma vez por processo" para
   "a cada N minutos" ou "no pull-to-refresh" — mudança isolada dentro de
   `EventCatalogSynchronizer`, sem tocar em `EventRepository`, use cases ou telas.

`EventRepository`, `CityRepository`, todos os use cases de evento, `HomeViewModel`,
`SearchViewModel`, `EventDetailsViewModel` e as telas correspondentes não mudam uma linha
— eles dependem só da interface de domínio, nunca da fonte de dados concreta.

## Como integrar a Cielo Smart no futuro

1. Implementar `CieloPaymentGateway : PaymentGateway` (`data/payment/`), chamando o SDK da
   Cielo Smart em vez de Retrofit.
2. Trocar a linha `single<PaymentGateway> { RemotePaymentGateway(get()) }` por
   `single<PaymentGateway> { CieloPaymentGateway(...) }` no `RepositoryModule`.
3. Se for necessário guardar o retorno do gateway para conferência/auditoria, usar
   `PaymentInfo` (já modelado, ver seção acima) — sem adicionar nenhum campo de gateway em
   `Purchase`/`PurchaseEntity`.

`PurchaseTicketsUseCase`, `PaymentViewModel`, `PaymentScreen` e `Purchase`/`PurchaseEntity`
não mudam — a fronteira inteira da troca é a implementação de `PaymentGateway`.
