# EventTickets

> App Android para descobrir eventos, escolher ingressos e concluir compras com uma
> experiencia mobile moderna, feita em Kotlin, Jetpack Compose e Clean Architecture.

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Android" src="https://img.shields.io/badge/Android-minSdk%2024-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Architecture" src="https://img.shields.io/badge/Clean%20Architecture-MVVM-111827?style=for-the-badge">
</p>

<p align="center">
  <a href="#sumario">Sumario</a> ·
  <a href="#processo-criativo">Processo criativo</a> ·
  <a href="#funcionalidades">Funcionalidades</a> ·
  <a href="#arquitetura">Arquitetura</a> ·
  <a href="#como-rodar">Como rodar</a>
</p>

---

## Sumario

- [Visao Geral](#visao-geral)
- [Preview Do Projeto](#preview-do-projeto)
- [Processo Criativo](#processo-criativo)
- [Funcionalidades](#funcionalidades)
- [Experiencia Do App](#experiencia-do-app)
- [Tecnologias](#tecnologias)
- [Como Rodar](#como-rodar)
- [Scripts](#scripts)
- [Estrutura Do Projeto](#estrutura-do-projeto)
- [Arquitetura](#arquitetura)
- [Pagamento E Login](#pagamento-e-login)
- [Testes](#testes)
- [Tratamento De Erro](#tratamento-de-erro)
- [Design System](#design-system)
- [Variaveis De Ambiente](#variaveis-de-ambiente)
- [Decisoes Tecnicas](#decisoes-tecnicas)
- [Status Do Projeto](#status-do-projeto)
- [Roadmap Natural](#roadmap-natural)

---

## Visao Geral

O **EventTickets** centraliza o fluxo de compra de ingressos: o usuario escolhe uma
cidade, explora eventos em destaque, busca por categorias, seleciona ingressos, paga e
acompanha suas compras na area de ingressos.

| Area | O que entrega |
| --- | --- |
| Descoberta | Home com banners, eventos em destaque e filtro por cidade |
| Busca | Pesquisa, ordenacao e navegacao para detalhes do evento |
| Checkout | Selecao de quantidade, resumo da compra e pagamento |
| Ingressos | Lista reativa de compras ativas/finalizadas com QR Code |
| Perfil | Login, cadastro, sessao do usuario e logout |
| Base local | Catalogo vindo de `assets/events.json`, sincronizado para Room |

---

## Preview Do Projeto

Adicione aqui um video curto ou GIF do fluxo principal do app, como no projeto de
referencia.

```md
https://github.com/user-attachments/assets/seu-video-ou-gif
```

Sugestao de capturas para deixar o README mais visual:

| Home | Detalhes | Pagamento | Ingressos |
| --- | --- | --- | --- |
| `docs/design/app-home.png` | `docs/design/app-details.png` | `docs/design/app-payment.png` | `docs/design/app-tickets.png` |

---

## Processo Criativo

Antes da implementacao em Compose, use esta area para registrar como a interface nasceu:
rascunhos no papel, refinamento no Figma e validacao no app rodando.

### Rascunho inicial

Os desenhos ajudam a explicar as primeiras decisoes de fluxo, hierarquia de informacao e
composicao das telas.

| Rascunho | O que validar |
| --- | --- |
| `docs/design/sketch-home.jpg` | Home, destaque de eventos, busca e cidade selecionada |
| `docs/design/sketch-checkout.jpg` | Selecao de ingresso, resumo da compra e pagamento |
| `docs/design/sketch-ticket.jpg` | Visualizacao do ingresso, status e QR Code |

### Prototipo no Figma

Depois dos rascunhos, adicione os frames exportados do Figma para mostrar a evolucao
visual do app.

| Frame | Objetivo |
| --- | --- |
| `docs/design/figma-home.png` | Validar grid, cards, banners e cores principais |
| `docs/design/figma-details.png` | Validar informacoes do evento e chamada para compra |
| `docs/design/figma-payment.png` | Validar resumo, metodo de pagamento e feedback |

Link do Figma:

```md
https://figma.com/file/seu-arquivo
```

### Resultado implementado

Quando tiver prints do app rodando, adicione uma comparacao entre o Figma e o Compose.

| Tela | Evidencia |
| --- | --- |
| Home implementada | `docs/design/app-home.png` |
| Detalhes implementado | `docs/design/app-details.png` |
| Pagamento implementado | `docs/design/app-payment.png` |
| Ingressos implementado | `docs/design/app-tickets.png` |

Checklist para completar depois:

- [ ] Adicionar fotos dos desenhos iniciais.
- [ ] Adicionar exports do Figma.
- [ ] Adicionar link do arquivo Figma.
- [ ] Adicionar prints ou GIF do app implementado.
- [ ] Escrever as principais decisoes visuais.

---

## Funcionalidades

- Escolha de cidade para filtrar eventos disponiveis.
- Home com eventos em destaque e banners.
- Busca textual de eventos.
- Ordenacao de resultados.
- Tela de detalhes com local, data, horario, preco e disponibilidade.
- Selecao de quantidade de ingressos.
- Checkout com resumo de compra.
- Pagamento via Cielo Smart por deep link.
- Callback de pagamento por `order://response`.
- Login e cadastro com Firebase Authentication.
- Dados do usuario em Firestore.
- Area de ingressos com compras ativas/finalizadas.
- QR Code associado ao ingresso.
- Estados de loading, vazio e erro usando componentes reutilizaveis.

---

## Tecnologias

<details>
<summary><strong>Stack principal</strong></summary>

- **UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coil
- **Estado:** MVVM, StateFlow, Channel para efeitos de navegacao
- **DI:** Koin
- **Dados locais:** Room, DataStore Preferences, JSON em assets
- **Autenticacao:** Firebase Authentication + Firestore
- **Pagamento:** Cielo Smart via deep link e callback `order://response`
- **Rede:** Retrofit, OkHttp, Kotlin Serialization
- **Testes:** JUnit, Coroutines Test, Turbine, Koin Test

</details>

---

## Como Rodar

### Requisitos

- Android Studio Koala ou superior
- JDK 17
- Android SDK com `compileSdk 34`
- Um dispositivo/emulador Android com minSdk 24+
- Firebase configurado para autenticar usuarios
- Emulador/ambiente Cielo Smart instalado se for testar pagamento

### Rodando pelo Android Studio

1. Abra o projeto no Android Studio.
2. Aguarde o Gradle sincronizar.
3. Configure as variaveis locais, se for testar Cielo.
4. Rode o modulo `app` em um dispositivo ou emulador.

### Gerando APK debug

```bash
./gradlew :app:assembleDebug
```

O APK debug sera gerado em:

```text
app/build/outputs/apk/debug
```

---

## Scripts

Gerar APK debug:

```bash
./gradlew :app:assembleDebug
```

Rodar testes unitarios:

```bash
./gradlew :app:testDebugUnitTest
```

Compilar o projeto sem instalar no dispositivo:

```bash
./gradlew :app:compileDebugKotlin
```

Limpar builds locais:

```bash
./gradlew clean
```

---

## Experiencia Do App

```mermaid
journey
  title Jornada de compra no EventTickets
  section Descoberta
    Escolhe cidade: 5: Usuario
    Explora eventos em destaque: 5: Usuario
    Pesquisa por evento: 4: Usuario
  section Decisao
    Abre detalhes do evento: 5: Usuario
    Seleciona quantidade de ingressos: 4: Usuario
  section Compra
    Confere resumo do pagamento: 4: Usuario
    Paga com Cielo Smart: 3: Usuario, Cielo
    Recebe confirmacao: 5: Usuario
  section Pos-compra
    Visualiza ingresso: 5: Usuario
    Acessa QR Code: 5: Usuario
```

```mermaid
flowchart LR
    Home[Home] --> City[Selecionar cidade]
    Home --> Details[Detalhes do evento]
    Search[Busca] --> Details
    Details --> Payment[Pagamento]
    Payment --> Login[Login, se necessario]
    Login --> Register[Cadastro]
    Login --> Home
    Register --> Home
    Payment --> Success[Compra aprovada]
    Success --> Tickets[Meus ingressos]
    Tickets --> City
    Profile[Perfil] --> Login
```

<details open>
<summary><strong>Telas principais</strong></summary>

| Tela | Responsabilidade |
| --- | --- |
| `home` | Destaques, eventos por cidade e acesso ao seletor de cidade |
| `search` | Busca textual, ordenacao e acesso aos detalhes |
| `event_details/{eventId}` | Informacoes completas, tipos de ingresso e inicio do checkout |
| `payment` | Metodo de pagamento, buyer info e integracao com Cielo |
| `purchase_success` | Confirmacao e atalho para ingressos |
| `tickets` | Compras do usuario com status, detalhes e QR Code |
| `profile` | Dados do usuario autenticado e logout |
| `login` / `register` | Entrada e criacao de conta |

</details>

---

## Estrutura Do Projeto

```text
app/src/main/java/com/eventickets/app/
  core/            # Design system, erros, formatadores e helpers de UI
  data/            # Room, DataStore, Firebase, Cielo, DTOs, mappers e repositories
  di/              # Modulos Koin
  domain/          # Modelos, portas, casos de uso e regras de negocio
  presentation/    # Telas Compose, contratos, ViewModels e navegacao
```

---

## Arquitetura

O projeto segue **Clean Architecture** com fluxo de dependencia:

```mermaid
flowchart TB
    UI[Presentation\nCompose + ViewModels] --> Domain[Domain\nModels + UseCases + Ports]
    Data[Data\nRepositories + Local + Remote + Payment] --> Domain
    DI[Koin Modules] --> UI
    DI --> Data

    subgraph Core[Core compartilhado]
      Result[Resource + AppError]
      DS[Design System]
      Format[Formatadores e UI Text]
    end

    UI --> Core
    Data --> Core
```

```mermaid
flowchart LR
    JSON[assets/events.json] --> Source[LocalJsonDataSource]
    Source --> Sync[EventCatalogSynchronizer]
    Sync --> Room[(Room)]
    Room --> Repo[EventRepositoryImpl]
    Repo --> UseCases[UseCases]
    UseCases --> VM[ViewModels]
    VM --> Compose[Compose UI]
```

<details>
<summary><strong>Padroes usados na UI</strong></summary>

- `UiState` imutavel por feature, exposto via `StateFlow`.
- MVI leve: telas enviam eventos para `onEvent(...)`.
- Efeitos one-shot, como navegacao, saem por `Channel`.
- Composables recebem dados e callbacks; regra de negocio fica fora da tela.
- Componentes do design system sao stateless e reutilizaveis.

</details>

<details>
<summary><strong>Por que JSON + Room + DataStore?</strong></summary>

O catalogo nasce em `app/src/main/assets/events.json`, mas o app usa Room como fonte
local consultavel. A sincronizacao e idempotente e centralizada em
`EventCatalogSynchronizer`. Ja cidade selecionada e ordenacao da busca ficam no DataStore,
porque sao preferencias simples do usuario, nao dados relacionais.

Leia mais em [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

</details>

---

## Pagamento E Login

```mermaid
sequenceDiagram
    participant U as Usuario
    participant App as EventTickets
    participant VM as PaymentViewModel
    participant Gateway as PaymentGateway
    participant Cielo as Cielo Smart

    U->>App: Confirma compra
    App->>VM: onEvent(Pay)
    VM->>Gateway: charge(PaymentRequest)
    Gateway->>Cielo: Deep link lio://payment
    Cielo-->>Gateway: Callback order://response
    Gateway-->>VM: PaymentConfirmation
    VM-->>App: Navegar para sucesso
```

Para pagamentos, o app usa `CieloPaymentGateway`, configurado no Koin em
`RepositoryModule`. As credenciais ficam em `local.properties`:

```properties
CIELO_ACCESS_TOKEN=seu_access_token
CIELO_CLIENT_ID=seu_client_id
```

> Nunca versionar tokens reais. O `local.properties` e lido no Gradle e injeta os valores
> no `BuildConfig`.

---

## Testes

```bash
./gradlew :app:testDebugUnitTest
```

Os testes cobrem casos de uso, ViewModels e sincronizacao do catalogo local com Room,
sem depender de instrumentacao.

| Area testada | Exemplos |
| --- | --- |
| Use cases | Busca, compra, regras de negocio |
| ViewModels | Estados de tela, efeitos e retry |
| Persistencia | Sincronizacao `events.json` para Room |

---

## Tratamento De Erro

O app usa uma taxonomia centralizada em `AppError` para evitar mensagens genericas e
facilitar a exibicao correta na UI.

| Cenario | Como aparece no app |
| --- | --- |
| Falha de rede/API | Estado de erro com mensagem e acao de tentar novamente |
| Arquivo local ausente | Erro especifico de fonte local |
| JSON local invalido | Erro de dados corrompidos |
| Erro no Room | Erro de persistencia local |
| Pagamento cancelado | Feedback de cancelamento |
| Pagamento recusado | Feedback com motivo quando disponivel |
| Lista vazia | `EmptyState` com mensagem contextual |
| Carregamento | `LoadingScreen`, `LoadingOverlay` ou skeleton |

---

## Design System

O app possui componentes reutilizaveis em `core/designsystem/component`, incluindo:

| Categoria | Componentes |
| --- | --- |
| Estrutura | `AppTopBar`, `AppBottomNavigation`, `SectionTitle` |
| Feedback | `LoadingScreen`, `LoadingOverlay`, `Skeleton`, `ErrorView`, `EmptyState` |
| Eventos | `EventCard`, `BannerCarousel`, `PriceTag` |
| Compra | `TicketDialog`, `QuantitySelector`, `BuyerInfoCard`, `BuyerInfoRow` |
| Perfil e ingresso | `ProfileHeader`, `ProfileInfoCard`, `TicketCard`, `TicketQRCode` |

A paleta esta centralizada em `core/designsystem/theme/Color.kt`, com identidade baseada
em azul, acentos violetas e estados semanticos para sucesso, alerta e erro.

---

## Variaveis De Ambiente

As credenciais sensiveis devem ficar em `local.properties`, que nao deve ser versionado.

```properties
CIELO_ACCESS_TOKEN=seu_access_token
CIELO_CLIENT_ID=seu_client_id
```

O projeto tambem usa `app/google-services.json` para Firebase. Em projetos reais, gere
esse arquivo no console do Firebase para o pacote `com.eventickets.app`.

---

## Decisoes Tecnicas

- Clean Architecture para isolar regras de negocio de UI, banco e gateways externos.
- Koin para trocar implementacoes por injecao de dependencia.
- Room como fonte local consultavel para catalogo e compras.
- DataStore para preferencias simples do usuario.
- Firebase para autenticacao e dados de perfil.
- Cielo Smart isolada atras de `PaymentGateway`, mantendo checkout e dominio desacoplados.
- `UiState` imutavel e `StateFlow` para telas previsiveis e testaveis.
- Componentes de design system stateless para facilitar previews e reuso.
- Mappers para nao vazar DTOs ou entidades de banco para o dominio.

---

## Status Do Projeto

Implementado:

- Telas principais do fluxo de eventos.
- Navegacao com abas e telas secundarias.
- Catalogo local sincronizado para Room.
- Busca, selecao de cidade e ordenacao.
- Checkout e registro de compras.
- Integracao Cielo Smart por deep link.
- Login/cadastro com Firebase.
- Design system reutilizavel.
- Testes unitarios de casos de uso, ViewModels e persistencia.

Pendente de refinamento:

- Adicionar imagens do processo criativo.
- Adicionar prints finais do app no README.
- Gerar bitmap real do QR Code.
- Expandir catalogo para API remota.

---

## Documentacao Adicional

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md): persistencia local, decisoes de
  arquitetura, Room/DataStore, erros locais e evolucao para API REST.

---

## Roadmap Natural

- Evoluir o catalogo local para uma API remota mantendo os mesmos use cases.
- Expandir tipos/lotes de ingresso por evento.
- Persistir informacoes de auditoria do gateway em um modelo separado, se necessario.
- Gerar o bitmap real do QR Code a partir do payload de cada compra.
- Completar a galeria do processo criativo com sketches, Figma e prints finais.
