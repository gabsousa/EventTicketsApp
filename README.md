# EventTickets — App de Venda de Ingressos

App Android de venda de ingressos para eventos, construído seguindo **Clean Architecture**
com Jetpack Compose, MVVM, Koin, Room, DataStore e Material 3.

## Como executar
1. Abrir no Android Studio (Koala+), ou pela linha de comando.
2. `./gradlew :app:assembleDebug` gera o APK (`app/build/outputs/apk/debug`).
3. `./gradlew :app:testDebugUnitTest` roda os testes de unidade.
4. Rodar o módulo `app` em um dispositivo/emulador Android (minSdk 24).

> O app **não tem backend**. O catálogo de eventos vem de `app/src/main/assets/events.json`,
> sincronizado para o Room na primeira leitura. Ver `docs/ARCHITECTURE.md` para o fluxo
> completo e as decisões por trás dele (inclusive como trocar o JSON por uma API REST no
> futuro sem tocar em UseCases/ViewModels/telas).

## Arquitetura (Clean Architecture)

Fluxo de dependências: **presentation → domain ← data**. O `domain` não conhece
ninguém; `data` e `presentation` dependem dele (Dependency Inversion).

```
core/            # Utilitários transversais, sem regra de negócio
  result/        # Resource<T>, AppError (vocabulário único de erro, inclusive local)
  network/       # safeApiCall (tradução central de exceções de rede -> AppError)
  ui/            # UiText, AppError.toUiText() (mapeamento erro -> mensagem)
  util/          # EventFormatter (data/preço)
  designsystem/  # Tema (cores, tipografia, spacing) + componentes reutilizáveis

domain/          # Puro Kotlin/JVM. Regra de negócio. Sem Android.
  model/         # Event, TicketType, Cart, Purchase, PaymentInfo, Money, City...
  repository/    # Portas (interfaces): EventRepository, PurchaseRepository...
  gateway/       # PaymentGateway (porta de pagamento — provedor plugável)
  usecase/       # Uma intenção de negócio por classe

data/            # Implementações dos contratos do domínio
  local/         # Fonte de dados local: JSON (assets) + Room + DataStore
    database/    # AppDatabase, TypeConverters
    dao/         # EventDao, PurchaseDao (tudo em Flow)
    entity/      # EventEntity, PurchaseEntity
    datasource/  # LocalJsonDataSource (lê assets/events.json)
    datastore/   # UserPreferencesDataSource (cidade selecionada, ordenação da busca)
  remote/        # Retrofit — hoje só usado pelo gateway de pagamento (ver docs/ARCHITECTURE.md)
  mapper/        # JSON DTO -> Entity -> Domínio, Domínio <-> Entity
  repository/    # *RepositoryImpl
  payment/       # RemotePaymentGateway (adaptador da porta de pagamento)

presentation/    # UI (Compose) + ViewModels, separada por feature
  home/ search/ eventdetails/ ticket/ payment/ purchasesuccess/ citypicker/
  navigation/    # Grafo único de navegação (Destinations + AppNavGraph)
  model/         # EventUi (modelos de apresentação já formatados)

di/              # Módulos Koin (network, database, repository, useCase, viewModel)
```

## Design System reutilizável
`core/designsystem/component`: `PrimaryButton`/`SecondaryButton`, `EventCard`/`TicketCard`,
`AppSearchBar`, `AppTopBar`/`FilterHeader`, `LoadingScreen`/`LoadingOverlay`,
`SkeletonBox`/`SkeletonCard`/`SkeletonBanner`/`SkeletonList` (+ variantes por tela), `AppDialog`,
`ErrorView`, `EmptyState`, `QuantitySelector`, `SectionTitle`. Todos **stateless**
(dados + callbacks), com `@Preview` e `@Immutable` nos modelos de UI que os alimentam.

## Padrões de UI
- **UiState imutável por feature** exposto via `StateFlow` (nunca LiveData).
- **MVI leve**: a tela envia `Event` (intenções) para a ViewModel por um único
  `onEvent(...)`; a ViewModel emite `Effect` (navegação) por um `Channel`.
- **Composable só renderiza**: nenhuma regra/formatação na tela; tudo na ViewModel.
- **Tratamento de erros centralizado e específico**: `AppError` distingue causas locais
  (`LocalFileNotFound`, `LocalDataCorrupted`, `LocalDatabaseError`) de causas de rede
  (`Network`, `Server`) — nunca uma mensagem genérica escondendo a causa real.

## Stack
Kotlin · Jetpack Compose · Material 3 · MVVM · Koin (DI) · Navigation Compose ·
Coroutines/Flow/StateFlow · Room · DataStore Preferences · Kotlin Serialization · Coil ·
Retrofit (só para o gateway de pagamento).

## Testes
Testes de unidade puros (JVM) sobre casos de uso, ViewModels e a sincronização
JSON→Room, possíveis graças à inversão de dependência (fakes das portas — sem Robolectric
nem instrumentação). Ver `app/src/test`.

## Documentação adicional
- `docs/ARCHITECTURE.md` — decisões da camada de persistência local (JSON + Room +
  DataStore), taxonomia de erros, e como evoluir para uma API REST e para a Cielo Smart.

## Extensões naturais (não implementadas)
- Trocar `LocalJsonDataSource` por uma fonte remota (ver `docs/ARCHITECTURE.md`).
- Trocar `RemotePaymentGateway` por um gateway real (Cielo Smart/Stripe/PagSeguro), ou por
  um `LocalPaymentGateway` mock enquanto não há integração real — troca de uma linha no
  Koin, sem tocar em `PurchaseTicketsUseCase`/`PaymentViewModel`/telas.
- Geração de bitmap do QR Code do ingresso a partir de `qrCode`.
