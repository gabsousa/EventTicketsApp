# EventTickets — App de Venda de Ingressos

App Android de venda de ingressos para eventos, construído seguindo **Clean Architecture**
com Jetpack Compose, MVVM, Koin, Retrofit, Room e Material 3.

## Como executar
1. Abrir no Android Studio (Koala+), ou pela linha de comando.
2. `./gradlew :app:assembleDebug` gera o APK (`app/build/outputs/apk/debug`).
3. `./gradlew :app:testDebugUnitTest` roda os testes de unidade.
4. Rodar o módulo `app` em um dispositivo/emulador Android (minSdk 24).

> A `BASE_URL` da API é definida em `app/build.gradle.kts` via `buildConfigField`.
> O backend é fictício; troque a URL pela real para plugar dados de verdade.

## Arquitetura (Clean Architecture)

Fluxo de dependências: **presentation → domain ← data**. O `domain` não conhece
ninguém; `data` e `presentation` dependem dele (Dependency Inversion).

```
core/            # Utilitários transversais, sem regra de negócio
  result/        # Resource<T>, AppError (vocabulário único de erro)
  network/       # safeApiCall (tradução central de exceções -> AppError)
  ui/            # UiText, AppError.toUiText() (mapeamento erro -> mensagem)
  util/          # EventFormatter (data/preço)
  designsystem/  # Tema (cores, tipografia, spacing) + componentes reutilizáveis

domain/          # Puro Kotlin/JVM. Regra de negócio. Sem Android.
  model/         # Event, TicketType, Cart, Ticket, Money, City, Payment...
  repository/    # Portas (interfaces): EventRepository, OrderRepository...
  gateway/       # PaymentGateway (porta de pagamento — provedor plugável)
  usecase/       # Uma intenção de negócio por classe

data/            # Implementações dos contratos do domínio
  remote/        # Retrofit API, DTOs (@Serializable), mappers DTO->domínio
  local/         # Room (database, DAO, entity)
  mapper/        # Entity<->domínio
  repository/    # *RepositoryImpl
  payment/       # RemotePaymentGateway (adaptador da porta de pagamento)

presentation/    # UI (Compose) + ViewModels, separada por feature
  home/ search/ eventdetails/ ticket/ payment/ citypicker/
  navigation/    # Grafo único de navegação (Destinations + AppNavGraph)
  model/         # EventUi (modelos de apresentação já formatados)

di/              # Módulos Koin (network, database, repository, useCase, viewModel)
```

## Design System reutilizável
`core/designsystem/component`: `PrimaryButton`/`SecondaryButton`, `EventCard`,
`AppSearchBar`, `AppTopBar`, `LoadingIndicator`, `SkeletonBox`/`EventListSkeleton`,
`AppDialog`, `ErrorView`, `EmptyState`, `QuantitySelector`. Todos **stateless**
(dados + callbacks) e com `@Preview`.

## Padrões de UI
- **UiState imutável por feature** exposto via `StateFlow` (nunca LiveData).
- **MVI leve**: a tela envia `Event` (intenções) para a ViewModel por um único
  `onEvent(...)`; a ViewModel emite `Effect` (navegação) por um `Channel`.
- **Composable só renderiza**: nenhuma regra/formatação na tela; tudo na ViewModel.
- **Tratamento de erros centralizado**: `safeApiCall` traduz exceção → `AppError`;
  `AppError.toUiText()` traduz → mensagem. Sem `try/catch` espalhado nas telas.

## Stack
Kotlin · Jetpack Compose · Material 3 · MVVM · Koin (DI) · Navigation Compose ·
Coroutines/Flow/StateFlow · Retrofit + OkHttp · Kotlin Serialization · Coil · Room.

## Testes
Testes de unidade puros (JVM) sobre os casos de uso, possíveis graças à inversão de
dependência (fakes das portas). Ver `app/src/test/.../domain/usecase`.

## Extensões naturais (não implementadas)
- Persistir cidade selecionada com DataStore (hoje é estado em memória).
- Trocar `RemotePaymentGateway` por um gateway real (Cielo/Stripe/PagSeguro):
  basta criar outra implementação de `PaymentGateway` e ajustar 1 linha no Koin.
- Geração de bitmap do QR Code do ingresso a partir de `qrCodeContent`.
