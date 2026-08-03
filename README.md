# 🎟️ EventTickets

> App Android para descobrir eventos, escolher ingressos e concluir compras com uma
> experiência mobile moderna, feita em Kotlin, Jetpack Compose e Clean Architecture.

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Android" src="https://img.shields.io/badge/Android-minSdk%2024-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Architecture" src="https://img.shields.io/badge/Clean%20Architecture-MVVM-111827?style=for-the-badge">
  <img alt="Cielo LIO" src="https://img.shields.io/badge/Pagamento-Cielo%20LIO-2CA01C?style=for-the-badge">
</p>

<p align="center">
  <a href="#-visão-geral">Visão geral</a> ·
  <a href="#-preview-do-app">Preview</a> ·
  <a href="#-como-rodar">Como rodar</a> ·
  <a href="#-instalando-o-simulador-cielo-lio-obrigatório">Simulador Cielo</a> ·
  <a href="#-arquitetura">Arquitetura</a>
</p>

---

## 📑 Sumário

<details>
<summary><strong>Clique para expandir</strong></summary>

- [Visão Geral](#-visão-geral)
- [Preview Do App](#-preview-do-app)
- [Processo Criativo](#-processo-criativo)
- [Funcionalidades](#-funcionalidades)
- [Tecnologias](#-tecnologias)
- [Como Rodar](#-como-rodar)
- [Instalando O Simulador Cielo LIO (Obrigatório)](#-instalando-o-simulador-cielo-lio-obrigatório)
- [Testando Um Pagamento](#-testando-um-pagamento-ponta-a-ponta)
- [Scripts](#-scripts)
- [Experiência Do App](#-experiência-do-app)
- [Estrutura Do Projeto](#-estrutura-do-projeto)
- [Arquitetura](#-arquitetura)
- [Analytics](#-analytics)
- [Testes](#-testes)
- [Tratamento De Erro](#-tratamento-de-erro)
- [Design System](#-design-system)
- [Variáveis De Ambiente](#-variáveis-de-ambiente)
- [Decisões Técnicas](#-decisões-técnicas)
- [Status Do Projeto](#-status-do-projeto)
- [Roadmap Natural](#-roadmap-natural)

</details>

---

## 🔎 Visão Geral

O **EventTickets** centraliza o fluxo de compra de ingressos: o usuário escolhe uma
cidade, explora eventos em destaque, busca por categorias, seleciona ingressos, paga e
acompanha suas compras na área de ingressos.

| Área | O que entrega |
| --- | --- |
| 🏠 Descoberta | Home com banners, eventos em destaque e filtro por cidade |
| 🔍 Busca | Pesquisa, ordenação e navegação para detalhes do evento |
| 💳 Checkout | Seleção de quantidade, resumo da compra e pagamento via Cielo LIO |
| 🎫 Ingressos | Lista reativa de compras ativas/finalizadas com QR Code |
| 👤 Perfil | Login, cadastro, sessão do usuário e logout |
| ☁️ Catálogo | Eventos e compras direto do Cloud Firestore, com cache offline nativo do SDK |

> ⚠️ **Importante:** o app depende do **Simulador Cielo LIO** instalado no
> dispositivo/emulador para concluir qualquer compra. Sem ele, o pagamento não tem para
> onde ser encaminhado. Veja o passo a passo em [Instalando o Simulador Cielo LIO](#-instalando-o-simulador-cielo-lio-obrigatório).

---

## 🖼️ Preview Do App

<p align="center">
  <img src="docs/images/apresentacao-eventticketapp.gif" width="280" alt="Apresentação completa do app em GIF">
</p>

<p align="center">
  <a href="docs/videos/acessibilidade.mp4">▶️ Assistir à demo de acessibilidade (com narração do TalkBack)</a>
</p>

> 💡 O GIF acima cobre o fluxo completo do app. O vídeo de acessibilidade fica como link
> (em [`docs/videos`](docs/videos)) para preservar o áudio da narração do TalkBack — GIF
> não tem trilha de áudio. No GitHub, clique no link para abrir o player.

---

## 🎨 Processo Criativo

Antes de implementar, foi feito um estudo de UX/UI em apps de referência do mercado de
ingressos (Eventim, Fever e Sympla), seguido de rascunho em papel e prototipação no Figma.

<details>
<summary><strong>📱 Benchmark — Eventim</strong></summary>
<br>
<p align="center">
  <img src="docs/images/eventim-1.jpg" width="260" alt="Referência Eventim 1">
  <img src="docs/images/eventim-2.jpg" width="260" alt="Referência Eventim 2">
  <img src="docs/images/eventim-3.jpg" width="260" alt="Referência Eventim 3">
</p>
</details>

<details>
<summary><strong>📱 Benchmark — Fever</strong></summary>
<br>
<p align="center">
  <img src="docs/images/fever-1.jpg" width="260" alt="Referência Fever 1">
  <img src="docs/images/fever-2.jpg" width="260" alt="Referência Fever 2">
  <img src="docs/images/fever-3.jpg" width="260" alt="Referência Fever 3">
</p>
</details>

<details>
<summary><strong>📱 Benchmark — Sympla</strong></summary>
<br>
<p align="center">
  <img src="docs/images/sympla-1.jpg" width="260" alt="Referência Sympla 1">
  <img src="docs/images/sympla-2.jpg" width="260" alt="Referência Sympla 2">
  <img src="docs/images/sympla-3.jpg" width="260" alt="Referência Sympla 3">
</p>
</details>

<details>
<summary><strong>✏️ Rascunho inicial → 🖌️ Protótipo no Figma</strong></summary>
<br>
<p align="center">
  <img src="docs/images/img.png" width="280" alt="Rascunho inicial em papel">
  <img src="docs/images/prototipo-figma.png" width="420" alt="Protótipo no Figma">
</p>
</details>

> 📄 Os principais prompts de IA usados para acelerar esse processo estão documentados em
> [`docs/files/principais prompts.pdf`](<docs/files/principais prompts.pdf>).

---

## ✅ Funcionalidades

- 🏙️ Escolha de cidade para filtrar eventos disponíveis
- ⭐ Home com eventos em destaque e banners
- 🔍 Busca textual de eventos, com ordenação de resultados
- 📄 Tela de detalhes com local, data, horário, preço e disponibilidade
- 🔢 Seleção de quantidade de ingressos e checkout com resumo de compra
- 💳 Pagamento via **Cielo LIO** por deep link
- 🔐 Login e cadastro com Firebase Authentication
- ☁️ Dados do usuário em Firestore
- 🎫 Área de ingressos com compras ativas/finalizadas e QR Code
- ⏳ Estados de loading, vazio e erro usando componentes reutilizáveis

---

## 🧰 Tecnologias

<details>
<summary><strong>Stack principal</strong></summary>

- **UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coil
- **Estado:** MVVM, StateFlow, Channel para efeitos de navegação
- **DI:** Koin
- **Dados locais:** DataStore Preferences (cidade selecionada, ordenação da busca)
- **Autenticação:** Firebase Authentication + Firestore
- **Pagamento:** Cielo LIO via deep link e callback `order://response`
- **Serialização:** Kotlin Serialization (payloads do gateway Cielo)
- **Animações:** Lottie Compose
- **Observabilidade:** Firebase Crashlytics
- **Testes:** JUnit, Coroutines Test, Turbine, Koin Test, MockK

</details>

---

## 🚀 Como Rodar

### Requisitos

| Requisito | Versão / Observação |
| --- | --- |
| Android Studio | Koala ou superior |
| JDK | 17 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| Dispositivo/emulador | Android 7+ (para rodar o app) |
| Firebase | Projeto configurado para autenticar usuários |
| **Simulador Cielo LIO** | **Obrigatório** para concluir pagamentos — ver seção abaixo |

### Passo a passo

1. Clone o repositório e abra o projeto no Android Studio.
2. Aguarde o Gradle sincronizar.
3. **Crie o arquivo `local.properties`** na raiz do projeto (ele não é versionado — veja
   [Variáveis de Ambiente](#-variáveis-de-ambiente)) e adicione as duas chaves obrigatórias:

   ```properties
   CIELO_ACCESS_TOKEN=seu_access_token
   CIELO_CLIENT_ID=seu_client_id
   ```

   > ⚠️ Sem essas duas chaves o build compila, mas o pagamento falha com
   > `code=2 "Parâmetros inválidos: Json inválido"`, porque o Emulador Cielo exige que
   > `accessToken`/`clientID` sejam strings não vazias. **Para rodar localmente/testar não
   > precisa de credenciais reais da Cielo — qualquer valor não vazio (ex.: `teste123`)
   > funciona**, já que o Simulador só valida se o formato é uma string preenchida.
4. **Instale o Simulador Cielo LIO** no mesmo dispositivo/emulador em que o app vai rodar — passo a passo completo na [próxima seção](#-instalando-o-simulador-cielo-lio-obrigatório). Sem isso o checkout falha com `ActivityNotFoundException`.
5. Rode o módulo `app` em um dispositivo ou emulador.

### Gerando APK debug

```bash
./gradlew :app:assembleDebug
```

O APK debug será gerado em:

```text
app/build/outputs/apk/debug
```

---

## 💳 Instalando O Simulador Cielo LIO (Obrigatório)

O checkout do app **não usa um mock local** — ele abre de verdade o app da Cielo via
`Intent`/deep link (`lio://payment`) e espera o callback em `order://response`
([`CieloPaymentGateway.kt`](app/src/main/java/com/eventickets/app/data/payment/CieloPaymentGateway.kt)).
Por isso, **sem o simulador instalado no mesmo dispositivo/emulador, o pagamento nunca
vai completar** — o Android não encontra ninguém para resolver o Intent e o app retorna
erro (`Emulador Cielo não encontrado`).

### 1. Baixe o APK do emulador

📥 **[lio-emulator.apk](https://s3-sa-east-1.amazonaws.com/cielo-lio-store/apps/lio-emulator/1.61.8/lio-emulator.apk)**
— link oficial da documentação da Cielo
([manual de integração Cielo LIO](https://developercielo.github.io/manual/cielo-lio)).

### 2. Requisitos do simulador

- Dispositivo físico ou emulador com **Android 7 ou Android 10**
- Bateria acima de 50% (recomendado pela Cielo, se for dispositivo físico)
- Conexão com a internet ativa (Wi-Fi ou dados móveis)

### 3. Instale o APK

```bash
adb install lio-emulator.apk
```

Ou, se preferir instalar manualmente pelo dispositivo:

1. Habilite **"Fontes desconhecidas"** em `Configurações → Segurança → Administração do dispositivo`.
2. Toque no arquivo `lio-emulator.apk` baixado e siga as instruções na tela.

### 4. Abra o simulador e configure a integração

1. Abra o app **Emulador Cielo LIO** — ele mostra uma tela de boas-vindas com as opções
   **"Configurações"** e **"Limpar dados"**.
2. Selecione o tipo de integração **"Integração via Deep Link"** — é o modo que o
   EventTickets usa (o app dispara `lio://payment?request=<base64>&urlCallback=order://response`).
3. Mantenha o simulador instalado no mesmo dispositivo/emulador onde o EventTickets será
   executado — o Android resolve o Intent por pacote instalado
   (`com.ads.lio.uriappclient`), então os dois apps precisam estar lado a lado.

> ℹ️ O EventTickets já declara essa dependência no `AndroidManifest.xml`
> ([linha 13](app/src/main/AndroidManifest.xml#L13)), obrigatório a partir do Android 11 para
> que o sistema permita detectar o Intent do simulador.

---

## 🧪 Testando Um Pagamento Ponta a Ponta

1. Abra o EventTickets, escolha um evento e avance até a tela de **Pagamento**.
2. Confirme a compra — o app chama `charge()` e dispara o deep link para o simulador.
3. O **Emulador Cielo LIO** abre automaticamente por cima do EventTickets.
4. No simulador, preencha os dados de teste (valor e estabelecimento já vêm preenchidos
   pelo deep link) e escolha o cenário de resposta:
   - ✅ **Sucesso** → o app recebe `order://response` e navega para a tela de confirmação.
   - ❌ **Cancelado** → o app trata como cancelamento pelo usuário.
   - ⚠️ **Erro** → o app exibe o motivo retornado pela Cielo, quando disponível.
5. Volte ao EventTickets para ver o resultado refletido na UI (sucesso, cancelamento ou erro).

Veja o fluxo completo em [Pagamento E Login](#-pagamento-e-login-1).

---

## 📜 Scripts

Gerar APK debug:

```bash
./gradlew :app:assembleDebug
```

Rodar testes unitários:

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

## 🧭 Experiência Do App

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
    Paga com Cielo LIO: 3: Usuario, Cielo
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
| `search` | Busca textual, ordenação e acesso aos detalhes |
| `event_details/{eventId}` | Informações completas, tipos de ingresso e início do checkout |
| `payment` | Método de pagamento, buyer info e integração com Cielo LIO |
| `purchase_success` | Confirmação e atalho para ingressos |
| `tickets` | Compras do usuário com status, detalhes e QR Code |
| `profile` | Dados do usuário autenticado e logout |
| `login` / `register` | Entrada e criação de conta |

</details>

---

## 📁 Estrutura Do Projeto

```text
app/src/main/java/com/eventickets/app/
  core/            # Design system, erros, formatadores e helpers de UI
  data/            # DataStore, Firebase (Auth/Firestore), Cielo, DTOs, mappers e repositories
  di/              # Modulos Koin
  domain/          # Modelos, portas, casos de uso e regras de negocio
  presentation/    # Telas Compose, contratos, ViewModels e navegacao
```

---

## 🏗️ Arquitetura

O projeto segue **Clean Architecture** com fluxo de dependência:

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
    Firestore[(Cloud Firestore)] --> Repo[EventRepositoryImpl]
    Repo --> UseCases[UseCases]
    UseCases --> VM[ViewModels]
    VM --> Compose[Compose UI]
```

<details>
<summary><strong>Padrões usados na UI</strong></summary>

- `UiState` imutável por feature, exposto via `StateFlow`.
- MVVM: cada tela chama métodos públicos da ViewModel diretamente (sem dispatcher genérico).
- Efeitos one-shot, como navegação, saem por `Channel`.
- Composables recebem dados e callbacks individuais por ação; regra de negócio fica fora da tela.
- Componentes do design system são stateless e reutilizáveis.

</details>

<details>
<summary><strong>Por que Firestore + DataStore?</strong></summary>

O catálogo de eventos e as compras vivem inteiramente no Cloud Firestore — o próprio SDK
já resolve cache offline, então não há camada de sincronização local para manter. Já
cidade selecionada e ordenação da busca ficam no DataStore, porque são preferências
simples do usuário, sem consulta relacional nenhuma.

Leia mais em [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

</details>

---

## 💳 Pagamento E Login

```mermaid
sequenceDiagram
    participant U as Usuario
    participant App as EventTickets
    participant VM as PaymentViewModel
    participant Gateway as PaymentGateway
    participant Cielo as Cielo LIO (Simulador)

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

> Nunca versionar tokens reais. O `local.properties` é lido no Gradle e injeta os valores
> no `BuildConfig`. Lembre-se: sem o **Simulador Cielo LIO** instalado
> (ver [seção de instalação](#-instalando-o-simulador-cielo-lio-obrigatório)), esse fluxo
> não tem para onde enviar o deep link.

---

## 📊 Analytics

Toda a instrumentação de eventos passa pela interface de domínio `AnalyticsTracker`,
implementada com Firebase Analytics em
[`FirebaseAnalyticsTracker.kt`](app/src/main/java/com/eventickets/app/data/firebase/FirebaseAnalyticsTracker.kt).
Nenhuma ViewModel chama o Firebase diretamente, e nenhum dado sensível (e-mail, senha) é
enviado como parâmetro.

<p align="center">
  <img src="docs/images/tagueamento.png" width="700" alt="Mapeamento de tagueamento de eventos">
</p>

<p align="center">
  <img src="docs/images/events-firebase.png" width="500" alt="Eventos chegando no console do Firebase">
</p>

📄 Mapeamento completo evento a evento em [`docs/analytics-mapping.md`](docs/analytics-mapping.md).

---

## ✅ Testes

```bash
./gradlew :app:testDebugUnitTest
```

Os testes cobrem casos de uso, ViewModels e repositories, sem depender de instrumentação.

| Área testada | Exemplos |
| --- | --- |
| Use cases | Busca, compra, regras de negócio |
| ViewModels | Estados de tela, efeitos e retry |
| Persistência | Repositories sobre Firestore/DataStore |

<p align="center">
  <img src="docs/images/cobertura-teste.png" width="700" alt="Relatório de cobertura de testes">
</p>

---

## ⚠️ Tratamento De Erro

O app usa uma taxonomia centralizada em `AppError` para evitar mensagens genéricas e
facilitar a exibição correta na UI.

| Cenário | Como aparece no app |
| --- | --- |
| Falha de rede/API | Estado de erro com mensagem e ação de tentar novamente |
| Erro no Firestore | Erro específico de persistência remota |
| Documento não encontrado | Erro de dados ausentes |
| Pagamento cancelado | Feedback de cancelamento |
| Pagamento recusado | Feedback com motivo quando disponível |
| Lista vazia | `EmptyState` com mensagem contextual |
| Carregamento | `LoadingScreen`, `LoadingOverlay` ou skeleton |

---

## 🎨 Design System

O app possui componentes reutilizáveis em `core/designsystem/component`, incluindo:

| Categoria | Componentes |
| --- | --- |
| Estrutura | `AppTopBar`, `AppBottomNavigation`, `SectionTitle` |
| Feedback | `LoadingScreen`, `LoadingOverlay`, `Skeleton`, `ErrorView`, `EmptyState` |
| Eventos | `EventCard`, `BannerCarousel`, `PriceTag` |
| Compra | `TicketDialog`, `QuantitySelector`, `BuyerInfoCard`, `BuyerInfoRow` |
| Perfil e ingresso | `ProfileHeader`, `ProfileInfoCard`, `TicketCard`, `TicketQRCode` |

A paleta está centralizada em `core/designsystem/theme/Color.kt`, com identidade baseada
em azul, acentos violetas e estados semânticos para sucesso, alerta e erro.

---

## 🔑 Variáveis De Ambiente

As credenciais sensíveis devem ficar em `local.properties`, na raiz do projeto (arquivo
não versionado — se você apagou o seu, é só recriar do zero).

```properties
CIELO_ACCESS_TOKEN=seu_access_token
CIELO_CLIENT_ID=seu_client_id
```

> 💡 **Para rodar/testar localmente, não é preciso ter credenciais reais da Cielo** — o
> Emulador Cielo só valida se `accessToken`/`clientID` são strings não vazias, então
> qualquer valor aleatório (ex.: `CIELO_ACCESS_TOKEN=teste` e `CIELO_CLIENT_ID=teste`)
> já é suficiente para o pagamento simulado funcionar. Sem essas duas chaves definidas,
> o app compila normalmente, mas o pagamento é rejeitado com
> `code=2 "Parâmetros inválidos: Json inválido"`.

O projeto também usa `app/google-services.json` para Firebase. Em projetos reais, gere
esse arquivo no console do Firebase para o pacote `com.eventickets.app`.

---

## 🧠 Decisões Técnicas

- Clean Architecture para isolar regras de negócio de UI, banco e gateways externos.
- Koin para trocar implementações por injeção de dependência.
- Cloud Firestore como fonte de dados para catálogo, compras e perfil (com cache offline nativo do SDK).
- DataStore para preferências simples do usuário.
- Firebase Authentication para login/cadastro.
- Cielo LIO isolada atrás de `PaymentGateway`, mantendo checkout e domínio desacoplados.
- `UiState` imutável e `StateFlow` para telas previsíveis e testáveis.
- Componentes de design system stateless para facilitar previews e reuso.
- Mappers para não vazar DTOs ou entidades de banco para o domínio.

---

## 📌 Status Do Projeto

Implementado:

- Telas principais do fluxo de eventos.
- Navegação com abas e telas secundárias.
- Catálogo e compras servidos direto do Cloud Firestore.
- Busca, seleção de cidade e ordenação.
- Checkout e registro de compras via Simulador Cielo LIO.
- Login/cadastro com Firebase.
- Design system reutilizável.
- Instrumentação de Analytics ponta a ponta.
- Testes unitários de casos de uso, ViewModels e persistência.

Pendente de refinamento:

- **Automação de CI/CD**: build, lint e suíte de testes ainda rodam manualmente a cada
  alteração; integrar GitHub Actions traria feedback automático em todo PR.
- **Testes instrumentados/UI**: as dependências de Espresso e Compose UI Testing já estão
  configuradas no projeto — escrever os testes de fato é o próximo passo natural para
  cobrir os fluxos ponta a ponta direto na tela.
- **Paginação nas consultas ao Firestore**: home, busca e catálogo hoje trazem a coleção
  inteira de uma vez; adicionar paginação (`limit`/`startAfter`) prepara o app para escalar
  com uma base maior de eventos.
- **Análise estática de código**: incorporar detekt/ktlint padronizaria o estilo e
  pegaria problemas cedo, especialmente valioso se o time crescer.

---

## 📚 Documentação Adicional

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md): persistência (Firestore/DataStore),
  decisões de arquitetura e tratamento de erros.
- [`docs/analytics-mapping.md`](docs/analytics-mapping.md): mapeamento evento a evento do
  Firebase Analytics.

---

## 🛣️ Roadmap Natural

Pontos já mapeados como evolução natural do projeto — documentá-los aqui deixa claro o que
já foi pensado e priorizado, mesmo antes de virar código.

**Técnico**

- Expandir o catálogo com múltiplos lotes/tipos de ingresso por evento (ex. "Pista" e
  "VIP" com preços diferentes) — o domínio já trabalha com `List<TicketType>`, falta o
  Firestore modelar lotes reais em vez de um único preço por evento (passo a passo em
  [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md#como-o-catálogo-poderia-evoluir-para-múltiplos-lotes-de-ingresso)).
- Persistir os dados retornados pelo gateway de pagamento (NSU, TID, código de autorização)
  em um modelo de auditoria separado — `PaymentInfo` já existe no domínio pronto para isso,
  só falta ser gravado; também é pré-requisito para suportar estorno de verdade.
- Evoluir do acesso direto ao Firestore para uma API própria, caso regras de negócio mais
  complexas ou um painel administrativo de eventos passem a ser necessários.
- Suportar múltiplos idiomas, reaproveitando a mesma estrutura de `strings.xml` já usada em
  todo o app.
- Toggle manual de tema claro/escuro — o parâmetro já existe em `EventTicketsTheme`, hoje
  segue apenas a preferência do sistema.
- Notificações push via Firebase Cloud Messaging, para lembrete de evento e atualização de
  status de compra.

**Funcional**

- Edição de perfil (nome, foto, senha) — hoje a tela de perfil só exibe dados do usuário e
  permite logout.
- Favoritos/lista de desejos de eventos.
- Filtros avançados na busca (categoria, faixa de preço, data), além da ordenação já
  existente.
- Estorno de pagamento integrado ao cancelamento de ingresso, uma vez persistidos os dados
  do gateway (item técnico acima).
- Suporte a múltiplos gateways de pagamento — a arquitetura já isola isso atrás de
  `PaymentGateway`, então adicionar um segundo provedor não exige tocar em UseCase nem em
  tela.
