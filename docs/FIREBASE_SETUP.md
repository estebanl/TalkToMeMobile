# Firebase Setup Complete

## Libraries Installed
- `dev.gitlive:firebase-app:2.4.0` - Core Firebase SDK for Kotlin Multiplatform
- `dev.gitlive:firebase-messaging:2.4.0` - Firebase Cloud Messaging for push notifications

**Note**: Currently configured for **Android only**. iOS support requires additional CocoaPods/Swift Package Manager setup in Xcode.

## Changes Made

### 1. Dependencies Added
**File: [gradle/libs.versions.toml](../gradle/libs.versions.toml)**
- Added Firebase version: `firebase-gitlive = "2.4.0"`
- Added Google Services plugin version: `google-services = "4.4.2"`
- Added Firebase libraries: `firebase-app` and `firebase-messaging`
- Added Google Services plugin to plugins section

**File: [composeApp/build.gradle.kts](../composeApp/build.gradle.kts)**
- Applied Google Services plugin
- Added Firebase dependencies to `androidMain` (iOS requires additional native setup)

### 2. Firebase Initialization Code Created

**Common Interface: [FirebaseInitializer.kt](../composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/firebase/FirebaseInitializer.kt)**
```kotlin
expect class FirebaseInitializer {
    fun initialize()
    fun isInitialized(): Boolean
}
```

**Android Implementation: [FirebaseInitializer.android.kt](../composeApp/src/androidMain/kotlin/com/estebanl/talktomeappmobile/firebase/FirebaseInitializer.android.kt)**
- Initializes Firebase using `google-services.json`
- Auto-initialization via Google Services plugin
- Requires Context for initialization

**iOS Implementation: [FirebaseInitializer.ios.kt](../composeApp/src/iosMain/kotlin/com/estebanl/talktomeappmobile/firebase/FirebaseInitializer.ios.kt)**
- Placeholder implementation (requires native Firebase SDK setup)
- Full iOS support requires CocoaPods or Swift Package Manager configuration

**Firebase Service Wrapper: [FirebaseService.kt](../composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/firebase/FirebaseService.kt)**
- Provides a safe wrapper around FirebaseInitializer
- Can be enabled/disabled for testing
- Handles initialization errors gracefully

### 3. Dependency Injection Setup
- Added `FirebaseInitializer` to Koin DI modules:
  - [Android module](../composeApp/src/androidMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.android.kt)
  - [iOS module](../composeApp/src/iosMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.ios.kt)

### 4. App Initialization
**Android: [MainActivity.kt](../composeApp/src/androidMain/kotlin/com/estebanl/talktomeappmobile/MainActivity.kt)**
- Firebase initialized on app startup using `LaunchedEffect`

**iOS: [MainViewController.kt](../composeApp/src/iosMain/kotlin/com/estebanl/talktomeappmobile/MainViewController.kt)**
- Firebase initialization prepared (requires native SDK setup)

## Required Configuration Files

### Android Setup
1. **Download `google-services.json`** from Firebase Console:
   - Go to Firebase Console → Project Settings → Your Android App
   - Download the `google-services.json` file
   - Place it in: `composeApp/google-services.json`

2. **Verify package name matches**: `com.estebanl.talktomeappmobile`

### iOS Setup
1. **Download `GoogleService-Info.plist`** from Firebase Console:
   - Go to Firebase Console → Project Settings → Your iOS App
   - Download the `GoogleService-Info.plist` file
   - Place it in: `iosApp/iosApp/GoogleService-Info.plist`

2. **Add to Xcode project**:
   - Open `iosApp/iosApp.xcodeproj` in Xcode
   - Drag `GoogleService-Info.plist` into the Xcode project
   - Make sure it's added to the target

3. **Verify bundle ID matches**: `com.talktome.app` (or your configured bundle ID)

4. **Add Firebase iOS SDK** (Required for full iOS support):
   
   **Option A: Using CocoaPods**
   - Create a `Podfile` in the `iosApp/` directory:
     ```ruby
     platform :ios, '14.0'
     
     target 'iosApp' do
       use_frameworks!
       
       # Firebase pods
       pod 'FirebaseCore'
       pod 'FirebaseMessaging'
     end
     ```
   - Run `pod install` in the `iosApp/` directory
   - Open the `.xcworkspace` file (not `.xcodeproj`) in Xcode
   
   **Option B: Using Swift Package Manager**
   - Open `iosApp.xcodeproj` in Xcode
   - Go to File → Add Package Dependencies
   - Add: `https://github.com/firebase/firebase-ios-sdk`
   - Select `FirebaseCore` and `FirebaseMessaging` packages

## Testing Firebase Setup

### Verify Installation
Run the tests to ensure compilation works:
```bash
./gradlew test
./gradlew iosX64Test
```

### Check Firebase Initialization
Look for these log messages when running the app:
- Android: "Firebase initialized successfully on Android"
- iOS: "Firebase initialized successfully on iOS"

### Next Steps for Firebase Messaging
To use Firebase Cloud Messaging, you'll need to:

1. **Android**:
   - Add notification permissions to `AndroidManifest.xml`
   - Create a `FirebaseMessagingService` to handle notifications
   - Request notification permission at runtime (Android 13+)

2. **iOS**:
   - Enable Push Notifications capability in Xcode
   - Add APNs key to Firebase Console
   - Request notification permission from user
   - Configure APNs certificate/key in Firebase Console

## Usage Example

```kotlin
// Get Firebase initializer from Koin
val firebaseInitializer = koinInject<FirebaseInitializer>()

// Initialize (already called at app startup)
firebaseInitializer.initialize()

// Check if initialized
if (firebaseInitializer.isInitialized()) {
    // Firebase is ready to use
    // Use Firebase Messaging APIs here
}
```

## Important Notes

1. **Configuration Files Required**: The app will fail to initialize Firebase without the proper config files (`google-services.json` for Android and `GoogleService-Info.plist` for iOS)

2. **Google Services Plugin**: The plugin processes the config files at build time to extract Firebase configuration

3. **KMP Firebase Library**: Using `dev.gitlive:firebase-*` which is a Kotlin Multiplatform wrapper around the native Firebase SDKs

4. **Thread Safety**: Firebase initialization is thread-safe and idempotent (safe to call multiple times)

## Troubleshooting

### Build Errors
- **"google-services.json not found"**: Download and place the file in `composeApp/`
- **"GoogleService-Info.plist not found"**: Add the file to the Xcode project

### Runtime Errors
- Check that package names/bundle IDs match Firebase Console configuration
- Verify Firebase configuration files are properly added to the project
- Check logcat/console for Firebase initialization messages

## Documentation Links
- [Firebase Kotlin SDK](https://github.com/GitLiveApp/firebase-kotlin-sdk)
- [Firebase Console](https://console.firebase.google.com/)
- [Firebase Cloud Messaging](https://firebase.google.com/docs/cloud-messaging)
