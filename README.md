<p align="center">
  <img src="docs/assets/logo.svg" width="96" alt="Hungry People logo">
</p>

<h1 align="center">Hungry People</h1>

<p align="center"><em>Android restaurant app with a searchable menu and table reservation requests.</em></p>

<p align="center">
  <a href="README.ru.md">Русский</a>
</p>

<p align="center">
  <a href="#overview">Overview</a> ·
  <a href="#features">Features</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#getting-started">Getting Started</a> ·
  <a href="#testing--code-quality">Testing</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-1.9.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 1.9.0">
  <img src="https://img.shields.io/badge/Compose-BOM%202024.06-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android API 24+">
  <img src="https://img.shields.io/badge/Supabase-PostgREST-3ECF8E?style=flat-square&logo=supabase&logoColor=white" alt="Supabase">
  <img src="https://img.shields.io/badge/License-MIT-2F6F9F?style=flat-square" alt="MIT license">
</p>

## Overview

Hungry People is an Android app for a restaurant. Guests can check opening hours, browse the menu and send a table reservation request.

The app is written in Kotlin with Jetpack Compose. The menu is stored locally, so it remains available without a network connection. Reservation requests use Supabase when a backend is configured; otherwise the app runs in demo mode.

A request is not a confirmed reservation. The app checks the restaurant's schedule, but it does not know which tables are available.

## Screenshots & Demo

<p align="center">
  <img src="docs/assets/showcase.png" alt="Hungry People 2.0.0 — Home, Menu, Booking and About screens" width="100%">
</p>

Screenshots from version 2.0.0 on a TECNO KM7 running Android 15.

<p align="center">
  <img src="docs/assets/demo.gif" alt="Short navigation and reservation demo" width="300">
</p>

Browsing the app, viewing a dish and filling out a reservation request.

| Home | Menu |
| --- | --- |
| ![Home](docs/assets/screenshots/home.png) | ![Menu](docs/assets/screenshots/menu.png) |
| **Dish details** | **Booking** |
| ![Dish details](docs/assets/screenshots/dish-details.png) | ![Booking](docs/assets/screenshots/booking.png) |
| **Review** | **Demo result** |
| ![Review](docs/assets/screenshots/booking-review.png) | ![Demo result](docs/assets/screenshots/booking-result.png) |
| **About** | |
| ![About](docs/assets/screenshots/about.png) | |

## Features

### Restaurant

- Opening hours, current service status and next opening time.
- Featured dishes and shortcuts to menu categories.
- Restaurant information, photo gallery, private events and a phone dialer action.

### Menu

- Seven categories, with search by dish name, description or category.
- Dish details with prices and descriptions.
- Search, selected category and scroll position are preserved when switching tabs.

### Reservations

- Requests for 1–7 guests, with future time slots based on the restaurant's opening hours.
- Contact validation and a review screen before submission.
- Supabase integration, a demo mode and retry on failure.

### Interface

- Four tabs: Home, Menu, Book and About.
- Layouts for portrait, landscape and compact screens.
- Support for system light and dark themes, keyboard insets and accessibility semantics.

## Technology Stack

| Area | Technology | Used for |
| --- | --- | --- |
| Language | Kotlin 1.9.0 | Application and tests |
| UI | Jetpack Compose (BOM 2024.06.00), Material 3 | Screens, components and themes |
| Navigation | Navigation Compose 2.7.7, Activity Compose 1.9.0 | Navigation and Activity host |
| State | Lifecycle 2.8.2, ViewModel, StateFlow, SavedStateHandle | Screen state and restoration |
| Concurrency | Kotlin coroutines | Repository calls and status updates |
| Backend | Supabase Kotlin SDK (BOM 2.5.0), PostgREST | Reservation requests |
| Networking | Ktor Android 2.3.12 | HTTP client |
| Serialization | KotlinX Serialization | Booking payload |
| Android SDK | minSdk 24, compileSdk 34, targetSdk 34 | Platform configuration |
| Time | `java.time`, desugaring 2.0.4 | Opening hours and time slots |
| Build | JDK 17, Gradle 8.6, AGP 8.4.2, Kotlin DSL | Build and configuration (Java 8 bytecode) |
| Testing | JUnit 4.13.2, Compose UI Test, AndroidX Test, Espresso | JVM and device tests |
| Release | R8 | Code shrinking and optimization |

## Architecture

`MainActivity` hosts the Compose UI. `HungryPeopleApp` manages the navigation graph and bottom navigation. Home, Menu and Booking use ViewModels to expose screen state through `StateFlow`; composables render that state and pass user actions back to the ViewModel.

The menu and booking repositories are separate from the UI. `AppContainer` creates the dependencies once in `HungryPeopleApplication`, and `AppViewModelFactory` provides them to the ViewModels along with `SavedStateHandle`.

```mermaid
flowchart TD
    A[MainActivity] --> B[HungryPeopleApp / NavHost]
    B --> H[HomeScreen]
    B --> M[MenuScreen]
    B --> K[BookingScreen]
    B --> O[AboutScreen]
    H --> HV[HomeViewModel]
    M --> MV[MenuViewModel]
    K --> BV[BookingViewModel]
    HV --> MR[MenuRepository]
    MV --> MR
    BV --> BR[BookingRepository]
    BR --> S[SupabaseBookingRepository]
    BR --> D[DemoBookingRepository]
```

### Reservation requests

The booking form proceeds through four states: `WHEN`, `DETAILS`, `REVIEW` and `RESULT`.

`BookingValidator` checks contact details. Before submission, `RestaurantSchedule` checks that the chosen time is still valid. `BookingViewModel` then calls `BookingRepository.addBooking()`.

```mermaid
sequenceDiagram
    actor User
    participant UI as BookingScreen
    participant VM as BookingViewModel
    participant R as BookingRepository
    User->>UI: Select date, time and guests
    UI->>VM: continueFromWhen()
    User->>UI: Enter contact details
    UI->>VM: continueFromDetails()
    VM-->>UI: Review or validation errors
    User->>UI: Submit request
    UI->>VM: submit()
    VM->>VM: Check selected slot
    VM->>R: addBooking(Booking)
    R-->>VM: Sent / DemoNotSent / Failed
    VM-->>UI: Update result state
```

`SupabaseBookingRepository` inserts a row into the `booking` table. Cancellation is propagated rather than reported as a network error. `DemoBookingRepository` returns `DemoNotSent` without making a network request.

### Schedule and state restoration

The restaurant schedule uses `Europe/Bucharest` regardless of the phone's timezone. Weekend service extends past midnight, so the first hours of Monday belong to Sunday's shift. The injected `Clock` and `ZoneId` allow the schedule and past-slot checks to be tested without relying on the current time.

`SavedStateHandle` stores the booking draft, menu category and search query. Navigation Compose restores tab state.

See [docs/architecture.md](docs/architecture.md) for further implementation details.

## Project Structure

```text
HungryPeople/
├── .github/workflows/build.yml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/io/github/tekuroha/hungrypeople/
│       │   │   ├── MainActivity.kt
│       │   │   ├── HungryPeopleApplication.kt
│       │   │   ├── core/
│       │   │   ├── data/
│       │   │   ├── di/
│       │   │   ├── feature/
│       │   │   └── navigation/
│       │   └── res/
│       ├── test/
│       └── androidTest/
├── docs/
│   ├── architecture.md
│   └── assets/
│       ├── logo.svg
│       ├── showcase.png
│       ├── social-preview.png
│       ├── demo.gif
│       └── screenshots/
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── LICENSE
├── README.md
└── README.ru.md
```

| Package | Responsibility |
| --- | --- |
| `core` | Restaurant models, schedule, validation and shared UI components |
| `data` | Local menu catalogue and booking repositories |
| `di` | Dependency creation and ViewModel factory |
| `feature` | Home, Menu, Booking and About screens |
| `navigation` | Navigation graph and bottom bar |

## Getting Started

### Requirements

- Android Studio with JDK 17.
- Android SDK Platform 34 and Build Tools compatible with AGP 8.4.2.
- A device or emulator running Android 7.0 (API 24) or later.

Gradle Wrapper is included, so there is no need to install Gradle separately.

Open the repository folder in Android Studio, sync the Gradle project and run the `app` configuration. No Supabase account is required to try the demo.

### Command-line build

Linux/macOS:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows:

```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

The device must be connected and available through ADB. If Gradle cannot find the SDK, set `ANDROID_HOME` or `ANDROID_SDK_ROOT`, or open the project in Android Studio to generate `local.properties`.

## Usage

The Home tab shows the restaurant's opening status and featured dishes. In Menu, select a category or enter a search query; tap a dish to read its full description.

To request a table, open Book:

1. Select the number of guests, date and time.
2. Enter your name, email and phone number.
3. Review the details and submit the request.

With Supabase configured, a successful insert stores the request in the database. Without configuration, the result screen indicates that no request was sent. If submission fails, the form offers retry and edit actions.

Selecting a time does not hold a table. Reservation confirmation is handled by the restaurant.

## Configuration

### Supabase

The backend settings are read at build time.

| Gradle property | Environment variable | Purpose |
| --- | --- | --- |
| `hungrypeople.supabase.url` | `SUPABASE_URL` | Project URL |
| `hungrypeople.supabase.key` | `SUPABASE_KEY` | Public anon key |

Set the environment variables or add these properties to `local.properties` in the project root:

```properties
hungrypeople.supabase.url=https://your-project.supabase.co
hungrypeople.supabase.key=your-public-anon-key
```

The values are passed to `BuildConfig`. Empty configuration or an invalid URL selects `DemoBookingRepository` through `BookingRepositoryProvider`.

Only use a public anon key in the Android app. A `service_role` key must never be embedded in the APK. Keep local settings and secrets out of Git.

### Database

The client writes to the `booking` table through PostgREST.

| Field | Format |
| --- | --- |
| `name` | String |
| `email` | String |
| `phone` | String |
| `people` | Integer, 1–7 |
| `date` | `yyyy-MM-dd` |
| `time` | `HH:mm` |

Dates and times refer to the restaurant's timezone. The Supabase project must have the corresponding table and an appropriate row-level security (RLS) policy permitting inserts with the public key. The Android app does not create or alter the database schema.

### Release signing

To sign a release build, set the following properties in the ignored local configuration:

```properties
hungrypeople.release.storeFile=/absolute/path/to/release.jks
hungrypeople.release.storePassword=...
hungrypeople.release.keyAlias=...
hungrypeople.release.keyPassword=...
```

Without all four values, the release APK is unsigned. The debug key is not used as a fallback.

### Opening hours

All time calculations use `Europe/Bucharest`.

| Days | Hours |
| --- | --- |
| Monday–Friday | 20:00–22:00 |
| Saturday–Sunday | 20:00–03:00 the following day |

Monday from 00:00 to 02:59 belongs to Sunday's service. The booking form only offers future hourly slots.

To change the timezone or opening hours, update `RestaurantInfo`, `RestaurantSchedule` and the corresponding tests.

## Testing & Code Quality

Run the following commands from the project root:

```bash
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
./gradlew assembleDebug assembleRelease lintVitalRelease
```

On Windows, replace `./gradlew` with `.\gradlew.bat`. Instrumentation tests require a connected device or emulator.

The JVM tests cover the opening-hours rules, contact validation, menu search, booking state transitions, retry and state restoration. Device tests cover navigation, Back, menu scroll restoration and the booking flow in demo mode.

### Test results

| Check | Result |
| --- | --- |
| JVM unit tests | 24 passed |
| Instrumentation tests | 6 passed on TECNO KM7 |
| Android Lint | 0 errors, 39 dependency/AGP update warnings |
| Debug APK | Built successfully |
| Release APK | Built successfully with R8, unsigned |
| `lintVitalRelease` | Passed |

The [GitHub Actions workflow](.github/workflows/build.yml) checks Gradle configuration, unit tests, lint and both build variants. It has not yet been run on GitHub.

## Performance

Measurements were taken on a TECNO KM7 (Android 15, API 35) using the version 2.0.0 debug build, in portrait orientation and dark theme. The display resolution was 1080 × 2400 at 420 dpi.

| Metric | Result |
| --- | --- |
| Cold start (3 runs, median) | 1,819 ms |
| Warm start (3 runs, median) | 95 ms |
| Process memory after launch (PSS) | 173,093 KB |
| Home scrolling | 377 frames, 4 janky frames (1.06%) |
| Scroll frame time (p50 / p90 / p95 / p99) | 11 / 13 / 13 / 57 ms |
| Debug APK | 16,977,651 bytes |
| Release APK (R8, unsigned) | 6,051,089 bytes |

Startup was measured with `adb shell am start -W`: cold starts followed `am force-stop`, while warm starts followed backgrounding the app. Cold-start samples were 1884, 1819 and 1741 ms; warm-start samples were 97, 95 and 84 ms. Memory was measured using `dumpsys meminfo`; the scrolling sample used `dumpsys gfxinfo` after resetting its counters and performing eight vertical swipes.

These are debug-build measurements on one device, not release benchmarks.

## Platform Support

| Platform or configuration | Status |
| --- | --- |
| Android 7.0 (API 24) and later | Minimum SDK |
| Compile SDK / target SDK | 34 / 34 |
| TECNO KM7, Android 15 (API 35) | Tested on device |
| Portrait and landscape | Tested |
| Compact screen (360 dp) | Tested with density override |
| System font scale 1.3× | Tested |
| Light and dark themes | Tested |
| Android API 24/25 | Build compatibility only; not tested at runtime |
| Tablets | No dedicated layout |

## Known Limitations

- The Supabase integration has not been tested against a live backend. The demo mode does not send requests.
- Table availability and reservation confirmation are outside the scope of the client.
- A full TalkBack walkthrough and the predictive Back animation have not been tested. Accessibility semantics and system Back were checked.
- Release signing requires a keystore that is not included in the repository.

## Roadmap

- Test reservation requests against a configured Supabase project and document its RLS policy.
- Improve accessibility testing and tablet layouts.
- Add Macrobenchmark tests for startup and scrolling.
- Prepare signed release builds and replace illustrative photography with owned assets before commercial use.

## Contributing

Keep changes focused. UI changes belong in the corresponding feature package; schedule and validation logic should remain independent of Compose. Add regression tests when changing booking rules or state transitions.

Run the checks in [Testing & Code Quality](#testing--code-quality) before opening a pull request. Do not commit APKs, AABs, keystores, `.env`, `local.properties` or backend secrets. Update both README files and [the architecture notes](docs/architecture.md) if the documented behavior changes.

## License & Acknowledgements

The source code is licensed under the [MIT License](LICENSE).

Hungry People is a restaurant app concept. The restaurant name, menu descriptions and contact information are illustrative content. Third-party libraries, tools and assets retain their respective licenses; the source-code license does not establish rights to third-party photographs.
