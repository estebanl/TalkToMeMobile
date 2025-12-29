# TalkToMe App Mobile - Instructions

## Project Overview
This is a Kotlin Multiplatform project targeting Android and iOS platforms. It uses Compose Multiplatform for shared UI code.

## Prerequisites
- **Java Development Kit (JDK)**: Version 17 or higher
- **Android Studio**: For Android development and running the Android app
- **Xcode**: For iOS development (macOS only)
- **Kotlin**: Version 2.3.0 (included in the project setup)

## Setup
1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd TalkToMeAppMobile
   ```

2. Ensure you have the required SDKs installed:
   - Android SDK (API 36)
   - iOS SDK (via Xcode)

## Building the Project

### Android
To build the Android app:
```bash
./gradlew :composeApp:assembleDebug
```

### iOS
To build the iOS app, open the `iosApp` directory in Xcode and build from there.

## Running the Application

### Android
- Use Android Studio to run the app on an emulator or device.
- Or from terminal:
  ```bash
  ./gradlew :composeApp:installDebug
  ```

### iOS
- Open `iosApp/iosApp.xcodeproj` in Xcode.
- Select a simulator or device and run.

## Project Structure
- `composeApp/`: Shared code for Android, iOS, and potentially other platforms.
  - `src/commonMain/`: Common Kotlin code.
  - `src/androidMain/`: Android-specific code.
  - `src/iosMain/`: iOS-specific code.
- `iosApp/`: iOS-specific application entry point.

## Testing
Run tests using Gradle:
```bash
./gradlew test
```

## Contributing
- Follow the coding standards.
- Add comments only for critical logic as per guidelines.
- Ensure code compiles on both platforms.

## Additional Resources
- [Kotlin Multiplatform Documentation](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
