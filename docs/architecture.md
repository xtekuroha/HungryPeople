# HungryPeople Architecture

This document describes the implementation that ships in this repository. It is intentionally
practical: the project uses a single Activity, small feature packages and a manual dependency
container rather than a framework-heavy architecture.

## 1. Runtime composition

```mermaid
flowchart TD
    A[MainActivity] --> B[HungryPeopleTheme]
    B --> C[HungryPeopleApp]
    C --> D[Scaffold + RestaurantBottomBar]
    C --> E[NavHost]
    E --> F[HomeScreen]
    E --> G[MenuScreen]
    E --> H[BookingScreen]
    E --> I[AboutScreen]
    F --> J[HomeViewModel]
    G --> K[MenuViewModel]
    H --> L[BookingViewModel]
    J --> M[MenuRepository]
    K --> M
    L --> N[BookingRepository]
    N --> O[SupabaseBookingRepository]
    N --> P[DemoBookingRepository]
    Q[AppContainer] --> J
    Q --> K
    Q --> L
    R[AppViewModelFactory] --> J
    R --> K
    R --> L
```

`MainActivity` installs the Android splash screen, enables edge-to-edge drawing and hosts Compose.
`HungryPeopleApplication` owns the long-lived `AppContainer`. `HungryPeopleApp` creates one
`NavController` and one `AppViewModelFactory` for the Activity.

The bottom navigation has four top-level routes: `home`, `menu`, `book` and `about`. Menu also accepts
an optional `category` query argument so category shortcuts on Home can open a specific section.

## 2. Package responsibilities

| Package | Responsibility |
| --- | --- |
| `core.designsystem` | Palette, typography, shapes, spacing and reusable buttons, chips, bars and empty state |
| `core.model` | Restaurant, menu and booking models; `RestaurantSchedule`; booking payload contract |
| `core.common` | Contact validation, English date/time labels and phone-dialer intent |
| `data.menu` | In-memory `MenuCatalog` and `MenuRepository` search/lookup operations |
| `data.booking` | Supabase and demo implementations of the booking repository; build-time configuration |
| `di` | `AppContainer` and the ViewModel provider factory |
| `feature.home` | Home state, opening schedule presentation and editorial sections |
| `feature.menu` | Search/category state, dish list and modal dish details |
| `feature.booking` | Step state machine, validation, review and submission result |
| `feature.about` | Static editorial content and restaurant contact actions |
| `navigation` | Destination definitions, NavHost and bottom-bar state |

## 3. State and data flow

The UI is state-driven and uses a unidirectional event flow:

```text
Composable event -> ViewModel method -> immutable state -> recomposition
```

The state holders are:

- `HomeUiState`: current `RestaurantStatus`, highlighted dishes and categories.
- `MenuUiState`: categories, selected category id, query, filtered dishes and search mode.
- `BookingUiState`: step, guests, dates, selected slot, contact fields, validation/submission
  flags, outcome and slot error.
- `BookingOutcomeUi`: `Success`, `DemoMode` or `Failure`, each carrying a `BookingSummaryUi` where
  applicable.

Composables read state with `collectAsStateWithLifecycle()` and send events to the ViewModel. They do
not create Supabase clients, calculate opening hours or perform validation.

`HomeViewModel` exposes a minute-updating `StateFlow` so the opening status stays current while the
Home screen is observed. `MenuViewModel` is synchronous because the catalogue is local.
`BookingViewModel` launches repository work in `viewModelScope` and ignores duplicate submissions
while `isSubmitting` is true.

## 4. Dependency injection

There is no DI framework. `AppContainer` constructs the shared `MenuRepository`, chooses the booking
repository and supplies the restaurant `Clock`. `AppViewModelFactory` receives a
`SavedStateHandle` from `CreationExtras` and passes only the dependencies required by each
ViewModel.

This keeps construction explicit and testable without adding Hilt modules, generated code or a
second lifecycle layer. The tradeoff is that adding a new ViewModel requires updating the factory and
the container when new dependencies appear.

## 5. Navigation and restoration

`HungryPeopleApp` uses Navigation Compose:

- the start destination is Home;
- tab navigation calls `popUpTo(startDestination) { saveState = true }`, `launchSingleTop = true`
  and `restoreState = true`;
- Menu uses the optional route `menu?category={category}`;
- dialogs/sheets are local Compose state rather than separate routes;
- `BookingScreen` installs a `BackHandler` while it is inside the request flow;
- the Activity manifest enables `OnBackInvokedCallback`.

The home/about/menu lists use `rememberLazyListState`. Menu also remembers the last category/search
key so a list is only scrolled to the top when the selected content actually changes. Booking fields
and the selected slot are written to `SavedStateHandle`, so configuration changes recreate the
screen in the same step with the draft intact.

## 6. Restaurant time and schedule rules

All schedule calculations use `RestaurantInfo.zoneId`, currently `Europe/Bucharest`. The injected
`Clock` supplies an instant; the schedule converts it to a `ZonedDateTime` in the restaurant zone.
Device timezone is never used for displayed service times.

`RestaurantSchedule` models **service dates** rather than plain calendar dates:

- Monday–Friday service starts at 20:00 and ends at 22:00 the same day.
- Saturday and Sunday service starts at 20:00 and ends at 03:00 the next morning.
- 00:00–02:59 on Monday therefore belongs to Sunday’s service.
- `bookableDays()` returns hourly slots for the next 14 days, grouped by calendar date.
- `statusAt()` checks the current and previous service date to decide whether the restaurant is open.
- `isBookable()` accepts a slot only if it is in the future and belongs to a valid service window.

`BookingUiState.today` is the restaurant-local date used by the date strip labels. If a selected slot
expires before submission, the ViewModel returns to the `WHEN` step with a visible error instead of
submitting a stale time.

## 7. Booking request lifecycle

```mermaid
sequenceDiagram
    actor User
    participant UI as BookingScreen
    participant VM as BookingViewModel
    participant V as BookingValidator
    participant S as RestaurantSchedule
    participant Repo as BookingRepository
    participant DB as Supabase / Demo

    User->>UI: Choose guests, date and time
    UI->>VM: continueFromWhen()
    VM->>VM: state = DETAILS
    User->>UI: Enter name, email, phone
    UI->>VM: continueFromDetails()
    VM->>V: validateContact()
    V-->>VM: ContactValidation
    VM->>VM: state = REVIEW
    User->>UI: Send request
    UI->>VM: submit()
    VM->>S: isBookable(selectedSlot, now)
    S-->>VM: Boolean
    VM->>Repo: addBooking(Booking)
    Repo->>DB: insert booking
    DB-->>Repo: success / failure
    Repo-->>VM: Sent / DemoNotSent / Failed
    VM->>VM: state = RESULT + outcome
    UI-->>User: confirmation, demo warning or retry
```

The payload remains:

```kotlin
Booking(
    name = String,
    email = String,
    phone = String,
    people = Int,
    date = "yyyy-MM-dd",
    time = "HH:mm"
)
```

`SupabaseBookingRepository` inserts into the `booking` table through PostgREST. It rethrows
`CancellationException` so coroutine cancellation is not converted into a network error. The demo
repository delays briefly and returns `DemoNotSent`; it never claims a reservation was accepted.

## 8. Error handling and result semantics

`BookingResult` separates three states:

- `Sent` — PostgREST accepted the insert.
- `DemoNotSent` — no backend is configured; the request was deliberately not transmitted.
- `Failed(reason)` — the request could not be sent. The result screen maps `network` to a connection
  message and otherwise shows a generic error.

A failed or ambiguous first request may already have reached PostgREST. The retry path therefore
warns that a new attempt may create a duplicate. The client does not perform availability checks.

## 9. Validation and formatting

`BookingValidator` validates a trimmed name, a practical email shape and an international phone
number containing 8–15 digits with common separators. Guest bounds are 1–7 and are enforced by the
ViewModel and the stepper controls.

`DateFormatting.kt` centralizes the English labels used by the interface:
`TODAY`, `TOMORROW`, weekday/month abbreviations, full dates and hour labels. Keeping these functions
outside Composables makes the formatting behavior reusable and testable.

## 10. Testing seams

- `RestaurantSchedule` accepts a `ZoneId`, so service windows and after-midnight behavior are unit
  tested without touching the device clock.
- `BookingViewModel` accepts a `Clock` and a `BookingRepository`, allowing deterministic tests for
  validation, demo mode, failure and retry.
- `MenuViewModel` accepts a `SavedStateHandle`, so category/search restoration is tested directly.
- Compose tests exercise bottom navigation, system Back, category and scroll restoration, the complete
  booking flow, and the explicit demo result on a physical device.

## 11. Deliberate tradeoffs

- **Manual DI instead of Hilt**: the graph is small and explicit; Hilt would add code generation and
  lifecycle machinery without solving a current problem.
- **No use-case layer**: the repository calls are small and feature-specific; an extra layer would
  only forward methods.
- **In-memory menu**: the catalogue is intentionally local and deterministic; there is no menu API
  contract in this repository.
- **One Activity**: all four destinations share the same navigation and bottom bar.
- **No live availability service**: the app sends table requests, not confirmed reservations. The UI
  wording and demo mode reflect that limitation.
- **No offline database**: menu data is static and booking requests require a network when configured.
