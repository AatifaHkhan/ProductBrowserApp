# Product Browser App

A Kotlin Multiplatform (KMP) application for Android and iOS that lets users browse products with login, search, category filter, sort, pagination, and product detail. The UI is built with Compose Multiplatform and shared between both platforms.

---

## 1. Summary of business requirements

- **Authentication:** Simple login screen (email/password). No backend validation; successful submit grants access to the product list.
- **Product list:** Display products with search, category filter, and sort. Support quantity selection per product in the list.
- **Pagination:** Load more products as the user scrolls when viewing the full catalog (“All” mode).
- **Category filter:** Filter products by category via chips; categories come from the API where possible.
- **Product detail:** Tap a product to view its details (title, brand, description, price, rating). Image display uses a placeholder for reliability across platforms.
- **Data source:** [DummyJSON](https://dummyjson.com/docs/products) Products API for products, search, categories, and product-by-id.

---

## 2. Project architecture overview

The app follows **Clean Architecture** in the shared module (`composeApp`), with clear separation between data, domain, and presentation.

### High-level structure

```
Product Browser App/
├── composeApp/                    # Shared KMP module (Android + iOS)
│   ├── src/
│   │   ├── commonMain/kotlin/     # Shared code (data, domain, presentation)
│   │   ├── androidMain/kotlin/     # Android entry (MainActivity)
│   │   └── iosMain/kotlin/        # iOS entry (MainViewController)
│   └── build.gradle.kts
├── iosApp/                        # Xcode project for iOS app (hosts Compose UI)
│   └── iosApp/
│       ├── iOSApp.swift
│       └── ContentView.swift      # Wraps MainViewControllerKt.MainViewController()
├── gradle/
├── settings.gradle.kts
└── README.md
```

### Shared module (`composeApp/src/commonMain`)

| Layer | Role | Main pieces |
|-------|------|-------------|
| **Data** | API and persistence | `data/remote/` (Ktor `HttpClient`, `ProductApi`), `data/model/` (DTOs), `data/repository/ProductRepositoryImpl`, `data/mapper/ProductMapper` |
| **Domain** | Business rules and contracts | `domain/model/Product`, `domain/repository/ProductRepository`, `domain/usecase/` (GetProducts, Search, GetByCategory, GetCategoryList, GetProductDetail) |
| **Presentation** | UI and state | `presentation/login/LoginScreen`, `presentation/productlist/ProductListScreen`, `ProductViewModel`, `ProductListState`, `presentation/productdetail/ProductDetailScreen`, `presentation/theme/AppTheme`, `presentation/components/ProductItem` |

- **Data:** Ktor client with JSON serialization; DTOs and repository implementation map API responses to domain.
- **Domain:** `Product` entity, `ProductRepository` interface, and use cases that the ViewModel calls.
- **Presentation:** Single `App()` composable (Login → List → Detail). ViewModel holds `StateFlow` state, loads products (with pagination when in “All” mode), applies search/category/sort, and drives list and detail screens.

### Platform entry points

- **Android:** `composeApp` is an Android application module; `MainActivity` sets Compose content to `App()`.
- **iOS:** `composeApp` builds a static framework; `iosApp` is an Xcode app that hosts `MainViewControllerKt.MainViewController()` (which shows `App()`) via SwiftUI.

---

## 3. How to build and run

### Prerequisites

- **JDK 11+**
- **Android Studio** (or Android SDK + Gradle) for Android
- **Xcode** (macOS) for iOS
- **Network** access (app calls DummyJSON over HTTPS)

### Android

From the project root:

**Build debug APK (macOS/Linux):**
```bash
./gradlew :composeApp:assembleDebug
```

**Build debug APK (Windows):**
```cmd
.\gradlew.bat :composeApp:assembleDebug
```

**Run on device/emulator:** Use the run configuration in Android Studio (e.g. “composeApp” or your device), or install the APK from `composeApp/build/outputs/apk/debug/`.

### iOS

1. **Build the Kotlin framework** from the project root (macOS):

   **Simulator (e.g. Apple Silicon):**
   ```bash
   ./gradlew :composeApp:linkReleaseFrameworkIosSimulatorArm64
   ```
   For Intel simulator:
   ```bash
   ./gradlew :composeApp:linkReleaseFrameworkIosX64
   ```

2. **Open the iOS app in Xcode:**
   - Open `iosApp/iosApp.xcodeproj` in Xcode.
   - Select a simulator or device and run (▶).

The iOS app uses the framework built above and displays the same Compose UI as Android.

---

## 4. Trade-offs and assumptions

- **Login:** No real authentication. Any email/password combination is accepted; login state is in-memory only (lost on process kill).
- **Product images:** Placeholder only (no remote image loading). This avoids extra dependencies (e.g. Coil/Kamel) and keeps the app stable across platforms; images can be added later with a KMP-compatible image library.
- **Pagination:** Implemented only for the full product list (“All”). Category and search results are loaded in a single request (DummyJSON category/search endpoints used as provided).
- **Categories:** Filter chips use the API category list when available; until it loads, a fixed fallback list of slugs is used so the filter works immediately.
- **Sort:** Sort options are applied when loading the main list; search and category responses are used as returned by the API.
- **AGP/Kotlin:** AGP is set to a version compatible with the project (e.g. 8.8.0-beta01); Kotlin and Compose versions are aligned for KMP.
- **Ktor:** Only Android, iOS, and JVM (and JS if used) are configured; no wasmJs target for Ktor.
- **Error handling:** API errors are surfaced as a simple “Oops!” message and logged (e.g. under tag `ProductBrowser`) for debugging.

---

## 5. Architecture and technical task compliance

### Architecture and code structure

| Requirement | Implementation |
|-------------|----------------|
| **Clean Architecture** (data, domain, presentation) | `commonMain` is split into `data/` (API, DTOs, `ProductRepositoryImpl`, mappers), `domain/` (entities, `ProductRepository` interface, use cases), and `presentation/` (screens, ViewModel, state, theme). |
| **Kotlin Compose Multiplatform** for shared UI | All UI lives in `commonMain`: `App()`, `LoginScreen`, `ProductListScreen`, `ProductDetailScreen`, `ProductItem`, `AppTheme`. Same composables run on Android and iOS. |
| **Ktor Client** for API requests | `data/remote/HttpClientFactory` creates the Ktor `HttpClient`; `ProductApi` uses it for DummyJSON (get products, search, category, product by id). |
| **kotlinx.serialization** for JSON | DTOs use `@Serializable`; Ktor `ContentNegotiation` with `kotlinx.json` and `Json { ignoreUnknownKeys = true }` in `HttpClientFactory`. |
| **StateFlow** for UI state in ViewModels | `ProductViewModel` holds `MutableStateFlow<ProductListState>` and exposes `state: StateFlow<ProductListState>`; UI collects via `collectAsState()`. |
| **Dependency injection** (optional; manual acceptable) | No DI framework. Dependencies are wired manually in `App()` with `remember { ... }` (HttpClient, ProductApi, Repository, ViewModel with use cases). |

### Technical task: Product Browser App (KMP)

| Requirement | Implementation |
|-------------|----------------|
| **Android and iOS support** | Android via `composeApp` (application module) and `MainActivity`; iOS via `iosApp` Xcode project that uses the Compose framework built from `composeApp`. |
| **Product list screen** | `ProductListScreen`: list of products, search bar, category chips, sort, quantity controls, pagination when in "All" mode. |
| **Product detail screen** | `ProductDetailScreen`: title, brand, description, price, rating; placeholder for image. |
| **Search integrated with API** | Search bar calls `viewModel.search(query)`; ViewModel uses `SearchProductsUseCase` / DummyJSON search endpoint. |
| **At least one business use case** | Multiple: `GetProductsUseCase`, `SearchProductsUseCase`, `GetProductsByCategoryUseCase`, `GetCategoryListUseCase`, `GetProductDetailUseCase`. |
| **At least one unit test (use case or repository)** | Unit tests in `commonTest`: `GetProductsUseCaseTest` (invoke returns repository result; custom params forwarded) and `SearchProductsUseCaseTest` (blank query -> getProducts, non-blank -> searchProducts). Run with `./gradlew :composeApp:jvmTest` (or `:composeApp:test` for all targets). |

---

## Repository

This GitHub repository contains the full source code for the Product Browser App, including the shared Compose Multiplatform module, Android configuration, and the iOS Xcode project. Clone the repo and follow the build and run steps above for Android and iOS.
