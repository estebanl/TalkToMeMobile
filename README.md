# TalkToMe Mobile 📱

A proximity-based social discovery app using iBeacon technology for Android and iOS.

Discover people around you using Bluetooth Low Energy (BLE) iBeacon technology. TalkToMe is a cross-platform mobile app built with Kotlin Multiplatform that enables real-time user discovery with profile enrichment via a backend API.

---

## ✨ Key Features

- 📡 **iBeacon-based proximity discovery** - No pairing required
- 👥 **Real-time nearby user detection** - With distance estimation
- 🔐 **Secure authentication & user profiles** - JWT-based auth system
- 📱 **Native Android & iOS support** - Shared business logic, platform-specific implementations
- ⚡ **Low power consumption** - Optimized BLE advertising and scanning
- 🌍 **Bilingual support** - English and Spanish

---

## 🚀 Quick Start

### Prerequisites

- **Android Studio Ladybug+** or **IntelliJ IDEA 2024.2+**
- **JDK 17 or higher**
- **For iOS:** Xcode 15+ on macOS
- **Physical devices** - Bluetooth testing requires real hardware (simulators have limited BLE support)
- **Backend API running** - See [Configuration](#️-configuration) section

### Installation

```bash
# 1. Clone the repository
git clone <repo-url>
cd TalkToMeMobile

# 2. Configure API endpoint (see Configuration section below)

# 3. Build and run
./gradlew :composeApp:assembleDebug  # Android
# or open iosApp/ in Xcode for iOS
```

### First Run

1. Grant **Bluetooth** and **Location** permissions when prompted
2. Create an account or log in
3. Start broadcasting your presence and discover nearby users

---

## 📱 Build & Run

### Android

```bash
# Debug build
./gradlew :composeApp:assembleDebug

# Release build
./gradlew :composeApp:assembleRelease

# Run on connected device
# Use Android Studio run configuration or adb install
```

### iOS

```bash
# Compile for iOS
./gradlew :composeApp:compileKotlinIosArm64

# Or open in Xcode
open iosApp/iosApp.xcodeproj
# Then run from Xcode (⌘R)
```

---

## ⚙️ Configuration

### API Endpoint Setup

The backend API endpoint is configured in:

**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/ApiConstants.kt`

```kotlin
object ApiConstants {
    const val BASE_URL = "https://bluetoothchat.azurewebsites.net"
    // Change this to your backend API URL
}
```

### Backend Requirements

The app requires a running backend API for user authentication and profile data.

- **Default endpoint:** `https://bluetoothchat.azurewebsites.net`
- **Required API endpoints:**
  - `/api/user/register` - User registration
  - `/api/user/login` - Authentication with JWT tokens
  - `/api/UsersByHashes` - Beacon user lookup (converts beacon hash to user profile)
  - `/api/user/refresh-token` - Token refresh
  - (See `ApiConstants.kt` for full endpoint list)

### iBeacon Configuration

- **UUID:** `E2C56DB5-DFFB-48D2-B060-D0F5A71096E0` (fixed, shared across all users)
- **Major/Minor:** Encoded from user UUID (automatic via `BeaconDataEncoder`)
- **Identifier:** `com.talktome.beacon`

> **Note:** The iBeacon UUID is the same for all users. Individual users are identified by the Major/Minor values, which are derived from their unique user UUID.

---

## 🏗️ Architecture Overview

### Technology Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 2.3.0 |
| UI Framework | Compose Multiplatform 1.9.3 |
| Architecture | MVVM + Repository Pattern |
| Networking | Ktor 3.0.2 |
| Dependency Injection | Koin 4.1.1 |
| Bluetooth (Android) | AltBeacon 2.20.6 |
| Bluetooth (iOS) | CoreLocation + CoreBluetooth |
| Persistence | DataStore 1.2.0 |
| Image Loading | Coil 3.0.4 |
| Serialization | Kotlinx Serialization 1.7.3 |
| Async | Coroutines 1.9.0 |

### Project Structure

```
TalkToMeMobile/
├── composeApp/src/
│   ├── commonMain/kotlin/        # Shared code (Android + iOS)
│   │   ├── data/
│   │   │   ├── bluetooth/        # iBeacon discovery logic
│   │   │   ├── network/          # API services & models
│   │   │   ├── repository/       # Data repositories
│   │   │   └── datastore/        # Local persistence
│   │   ├── ui/
│   │   │   ├── screens/          # Screen composables
│   │   │   ├── viewmodel/        # ViewModels
│   │   │   ├── components/       # Reusable UI components
│   │   │   └── theme/            # Material theme
│   │   └── di/                   # Koin DI modules
│   ├── androidMain/kotlin/       # Android-specific implementations
│   │   └── data/bluetooth/       # AltBeacon implementation
│   └── iosMain/kotlin/           # iOS-specific implementations
│       └── data/bluetooth/       # CoreLocation implementation
├── iosApp/                       # iOS app entry point (SwiftUI wrapper)
├── docs/                         # Detailed documentation
└── gradle/                       # Dependency management
```

### How iBeacon Discovery Works

```
┌─────────────────────────────────────────────────────────┐
│ Device A                    │ Device B                   │
├─────────────────────────────┼────────────────────────────┤
│ 1. User logs in             │                            │
│ 2. Start advertising        │                            │
│    - UUID: E2C56DB5...      │                            │
│    - Major/Minor: Encoded   │                            │
│      from user UUID hash    │                            │
│                             │ 3. Scanning for beacons    │
│                             │ 4. Detects Device A beacon │
│                             │ 5. Extracts Major/Minor    │
│                             │ 6. Calls API with hash     │
│                             │    GET /UsersByHashes      │
│                             │ 7. Receives user profile   │
│                             │ 8. Displays in UI          │
│                             │    - Name, photo, distance │
└─────────────────────────────┴────────────────────────────┘
```

**Key Points:**

- **No pairing required** - iBeacon uses one-way broadcasting
- **10x faster** than traditional GATT connections
- **Low power consumption** - Optimized for mobile devices
- **Cross-platform** - Android and iOS compatible
- **Hash encoding** - User UUID → 32-bit hash → Major (16-bit) + Minor (16-bit)

For detailed implementation docs, see [`/docs/BEACON_USER_IDENTIFICATION_FLOW.md`](docs/BEACON_USER_IDENTIFICATION_FLOW.md)

---

## 📚 Documentation

Comprehensive documentation is available in the `/docs` folder:

- **[COMPLETE_SYSTEM_STATUS.md](docs/COMPLETE_SYSTEM_STATUS.md)** - Full system overview and implementation status
- **[BEACON_USER_IDENTIFICATION_FLOW.md](docs/BEACON_USER_IDENTIFICATION_FLOW.md)** - Detailed iBeacon discovery flow
- **[API_INTEGRATION_COMPLETE.md](docs/API_INTEGRATION_COMPLETE.md)** - Backend API integration guide
- **[AGENTS.md](AGENTS.md)** - Developer guide with build commands, code style, and best practices

**For Contributors:** Please read [`AGENTS.md`](AGENTS.md) before making changes - it contains critical development guidelines including code style, testing requirements, and platform-specific patterns.

---

## 🧪 Testing

### Run All Tests

```bash
./gradlew test                           # All common + Android tests
./gradlew iosX64Test                    # iOS simulator tests
```

### Platform-Specific Tests

```bash
./gradlew :composeApp:testDebugUnitTest          # Android only
./gradlew test --tests "ClassName.testName"      # Single test
```

### Manual Testing

- **Important:** Bluetooth functionality requires physical devices (simulators have limited BLE support)
- Test with at least one Android and one iOS device for cross-platform discovery
- Ensure Bluetooth and Location permissions are granted on both devices
- Verify backend API is accessible from mobile devices

### Test Coverage

- Network layer (API services with Ktor mock client)
- Data repositories
- ViewModels
- Bluetooth beacon encoding/decoding
- Token refresh mechanism

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

### Code Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use **stateless composables** with state hoisting (see [`AGENTS.md`](AGENTS.md))
- All user-facing strings must use `stringResource()` - **no hardcoded text**
- Provide English and Spanish translations for all strings
- Remove unused imports before committing

### Before Committing

```bash
# Run tests
./gradlew test

# Verify Android compilation
./gradlew :composeApp:compileDebugKotlinAndroid

# Verify iOS compilation
./gradlew :composeApp:compileKotlinIosArm64
```

### Localization

Strings are located in `composeApp/src/commonMain/composeResources/`:
- `values/strings.xml` - English (default)
- `values-es/strings.xml` - Spanish

**Example:**
```kotlin
// ❌ Wrong - hardcoded string
Text(text = "Welcome Back")

// ✅ Correct - localized string
Text(text = stringResource(Res.string.welcome_back))
```

See [`AGENTS.md`](AGENTS.md) for complete development guidelines.

---

## 📄 License

MIT License

Copyright (c) 2026 Esteban Lopez

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

---

## 📖 Learn More

### Kotlin Multiplatform

- [Official Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [KMP Samples](https://www.jetbrains.com/help/kotlin-multiplatform-dev/multiplatform-samples.html)

### iBeacon Technology

- [Apple iBeacon Specification](https://developer.apple.com/ibeacon/)
- [AltBeacon Android Library](https://altbeacon.github.io/android-beacon-library/)
- [AltBeacon Specification](https://github.com/AltBeacon/spec)

### Project Resources

- [Backend API](https://bluetoothchat.azurewebsites.net)
- [Issue Tracker](../../issues)
