# Product Catalog

A native Android app that shows products from the [DummyJSON](https://dummyjson.com/products) API.
It is written in Kotlin with Jetpack Compose, and it also works without internet.

## Features

- Splash screen, product list, product details and favorites screens
- Pull-to-refresh, with loading, empty, error and "no internet" messages
- Saved products are shown when the device is offline
- Favorites stay after the app restarts
- Search by product name and filter by category
- Layout adapts to phones, tablets and landscape

## Requirements

- Android Studio with support for Android Gradle Plugin 9.5
- Android SDK 37
- A device or emulator with Android 7.0 (API 24) or newer

## Setup

1. Clone the repository.
2. Open the project folder in Android Studio and wait for the Gradle sync to finish.
3. Choose a device and click **Run**.

No API key is needed.

## Architecture

The app uses MVVM. Data flows in one direction:

```
DummyJSON API --> Repository --> Room database --> ViewModel --> Compose screen
```

- **Screen**: draws the UI state and sends user actions to the ViewModel.
- **ViewModel**: turns data into one UI state and exposes it as a `StateFlow`.
- **Repository**: downloads products, saves them in Room, and gives the saved data to the ViewModels.
- **Room**: the screens always read from the database, so the app also works offline.

Products use the API id as the primary key, so no product is stored twice.
Favorites are in their own table, so a refresh does not remove them.

### Project structure

| Package | Contents |
|---|---|
| `data/local` | Room database, DAO and entities |
| `data/remote` | Retrofit API and response classes |
| `data/repository` | Repository interface and implementation |
| `data/model` | `Product` model used by the app |
| `di` | Hilt modules |
| `navigation` | Routes and navigation graph |
| `ui` | Screens, ViewModels, shared components and theme |

## Libraries

| Library | Used for |
|---|---|
| Jetpack Compose, Material 3 | User interface |
| Navigation Compose | Moving between screens |
| Hilt | Dependency injection |
| Retrofit, Gson | API calls and JSON |
| Room | Local database |
| Coroutines, Flow | Background work and data streams |
| Coil | Loading images |
| JUnit, MockK, Compose UI Test | Tests |

## Tests

Unit tests for the ViewModels and the Repository:

```
./gradlew testDebugUnitTest
```

UI tests for the product list screen (needs a running device or emulator):

```
./gradlew connectedDebugAndroidTest
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Release build

1. Create a keystore and keep it outside the project folder.
2. Copy `keystore.properties.example` to `keystore.properties` and fill in your values.
3. Build the signed APK:

```
./gradlew assembleRelease
```

The APK is created in `app/build/outputs/apk/release`.
The keystore and `keystore.properties` are ignored by Git and must never be committed.
