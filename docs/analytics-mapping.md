# Mapeamento de Analytics (Firebase Analytics)

> Gerado em 2026-08-03 a partir do código-fonte. Fonte da verdade:
> [`AnalyticsTracker.kt`](../app/src/main/java/com/eventickets/app/domain/analytics/AnalyticsTracker.kt) (contrato)
> e [`FirebaseAnalyticsTracker.kt`](../app/src/main/java/com/eventickets/app/data/firebase/FirebaseAnalyticsTracker.kt) (implementação Firebase).

## Convenção

- Toda instrumentação passa pela interface de domínio `AnalyticsTracker` — nenhuma ViewModel chama `FirebaseAnalytics` diretamente.
- Nunca são enviados e-mail, senha ou outro dado sensível como parâmetro; apenas IDs, categorias, cidades e valores agregados.

## Eventos de Autenticação

| Evento (Firebase) | Método do contrato | Parâmetros | Disparado em |
|---|---|---|---|
| `sign_up` | `logSignUp()` | — | [`RegisterViewModel.kt:58`](../app/src/main/java/com/eventickets/app/presentation/register/RegisterViewModel.kt) — cadastro concluído |
| `signup_failed` | `logSignupFailed(reason)` | `reason` (string) | [`RegisterViewModel.kt:63`](../app/src/main/java/com/eventickets/app/presentation/register/RegisterViewModel.kt) — falha no cadastro |
| `login` | `logLogin()` | — | [`LoginViewModel.kt:51`](../app/src/main/java/com/eventickets/app/presentation/login/LoginViewModel.kt) — login concluído |
| `login_failed` | `logLoginFailed(reason)` | `reason` (string) | [`LoginViewModel.kt:56`](../app/src/main/java/com/eventickets/app/presentation/login/LoginViewModel.kt) — falha no login |
| `logout` | `logLogout()` | — | [`ProfileViewModel.kt:81`](../app/src/main/java/com/eventickets/app/presentation/profile/ProfileViewModel.kt) — logout |

## Eventos de Navegação / Descoberta

| Evento (Firebase) | Método do contrato | Parâmetros | Disparado em |
|---|---|---|---|
| `open_home` | `logOpenHome()` | — | [`HomeViewModel.kt:47`](../app/src/main/java/com/eventickets/app/presentation/home/HomeViewModel.kt) — abertura da Home |
| `open_profile` | `logOpenProfile()` | — | [`ProfileViewModel.kt:38`](../app/src/main/java/com/eventickets/app/presentation/profile/ProfileViewModel.kt) — abertura do Perfil |
| `open_my_tickets` | `logOpenMyTickets()` | — | [`TicketViewModel.kt:56`](../app/src/main/java/com/eventickets/app/presentation/ticket/TicketViewModel.kt) — abertura de "Meus Ingressos" |
| `purchase_success` | `logOpenPurchaseSuccess()` | — | [`PurchaseSuccessViewModel.kt`](../app/src/main/java/com/eventickets/app/presentation/purchasesuccess/PurchaseSuccessViewModel.kt) — tela de confirmação de compra exibida |
| `select_city` | `logSelectCity(cityId)` | `city_id` (`"all"` quando "Todos os lugares") | [`CityPickerViewModel.kt`](../app/src/main/java/com/eventickets/app/presentation/citypicker/CityPickerViewModel.kt) — seleção de cidade no seletor |
| `select_event` | `logSelectEvent(eventId)` | `event_id` | [`HomeViewModel.kt:57`](../app/src/main/java/com/eventickets/app/presentation/home/HomeViewModel.kt), [`SearchViewModel.kt:69`](../app/src/main/java/com/eventickets/app/presentation/search/SearchViewModel.kt) — seleção de um evento na lista/busca |
| `search_event` | `logSearchEvent(query)` | `query` | [`SearchViewModel.kt:145`](../app/src/main/java/com/eventickets/app/presentation/search/SearchViewModel.kt) — busca submetida (não vazia) |
| `filter_event` | `logFilterEvent(filterType, value)` | `filter_type`, `value` | [`SearchViewModel.kt:81`](../app/src/main/java/com/eventickets/app/presentation/search/SearchViewModel.kt) (`sort_order`), [`SearchViewModel.kt:105`](../app/src/main/java/com/eventickets/app/presentation/search/SearchViewModel.kt) (`city`) — mudança de ordenação/filtro |
| `view_event` | `logViewEvent(eventId, category, city)` | `event_id`, `category`, `city` | [`EventDetailsViewModel.kt:81`](../app/src/main/java/com/eventickets/app/presentation/eventdetails/EventDetailsViewModel.kt) — tela de detalhes do evento |

## Eventos de Compra

| Evento (Firebase) | Método do contrato | Parâmetros | Disparado em |
|---|---|---|---|
| `begin_checkout` | `logBeginCheckout(eventId, totalCents)` | `event_id`, `total_cents` | [`PaymentViewModel.kt:131`](../app/src/main/java/com/eventickets/app/presentation/payment/PaymentViewModel.kt) — início do checkout |
| `purchase_ticket` | `logPurchaseTicket(eventId, quantity, totalCents)` | `event_id`, `quantity`, `total_cents` | [`PaymentViewModel.kt:151`](../app/src/main/java/com/eventickets/app/presentation/payment/PaymentViewModel.kt) — compra concluída |
| `purchase_failed` | `logPurchaseFailed(reason)` | `reason` | [`PaymentViewModel.kt:162`](../app/src/main/java/com/eventickets/app/presentation/payment/PaymentViewModel.kt) — falha na compra |
| `cancel_ticket` | `logCancelTicket(ticketId, eventId)` | `ticket_id`, `event_id` | [`TicketViewModel.kt:118`](../app/src/main/java/com/eventickets/app/presentation/ticket/TicketViewModel.kt) — cancelamento de ingresso |

## Eventos de Infraestrutura (erros)

| Evento (Firebase) | Método do contrato | Parâmetros | Disparado em |
|---|---|---|---|
| `firestore_error` | `logFirestoreError(operation, errorType)` | `operation`, `error_type` | [`FirebaseAuthRepositoryImpl.kt:84`](../app/src/main/java/com/eventickets/app/data/repository/FirebaseAuthRepositoryImpl.kt), [`EventRepositoryImpl.kt:84`](../app/src/main/java/com/eventickets/app/data/repository/EventRepositoryImpl.kt), [`PurchaseRepositoryImpl.kt:105,117,164`](../app/src/main/java/com/eventickets/app/data/repository/PurchaseRepositoryImpl.kt) |

## Gaps resolvidos

| Tela | ViewModel | Status |
|---|---|---|
| Confirmação de compra | `PurchaseSuccessViewModel` | ✅ Instrumentado (`purchase_success`) |
| Seletor de cidade | `CityPickerViewModel` | ✅ Instrumentado (`select_city`) |

## Como conferir no Firebase Console

1. Acesse o [Firebase Console](https://console.firebase.google.com/) → projeto do EventTicketsApp → **Analytics**.
2. **DebugView** (recomendado para conferência em tempo real):
   - Ative o modo debug no dispositivo/emulador: `adb shell setprop debug.firebase.analytics.app com.eventickets.app`
   - Abra **Analytics → DebugView** no console e navegue pelo app; os eventos aparecem em poucos segundos.
   - Desative depois com `adb shell setprop debug.firebase.analytics.app .none.`
3. **Relatório de Eventos** (dados agregados, com defasagem de ~24h): **Analytics → Events** lista todos os eventos recebidos, contagem e parâmetros — útil para comparar com a tabela acima e identificar eventos "fantasmas" (não previstos no código) ou ausentes.
4. **BigQuery Export** (opcional, para relatório mais completo): se vinculado, cada evento vira uma linha em `analytics_events_*`, permitindo cruzar com esta tabela via query.
