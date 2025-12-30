# DataStore Dependency Structure - Correction

## Problem Identified

The initial implementation incorrectly added `androidx.datastore.preferences` to multiple source sets:
- ❌ commonMain
- ❌ androidMain  
- ❌ iosMain

This was redundant because dependencies added to `commonMain` are automatically inherited by all platform-specific source sets.

## Solution Applied

### Corrected Dependency Structure

```kotlin
sourceSets {
    commonMain.dependencies {
        // ... other dependencies ...
        implementation(libs.androidx.datastore.preferences) // ✅ Only here!
    }
    
    androidMain.dependencies {
        // ... Android-specific dependencies only ...
        // ✅ DataStore NOT needed here - inherited from commonMain
    }
    
    iosMain.dependencies {
        // ... iOS-specific dependencies only ...
        // ✅ DataStore NOT needed here - inherited from commonMain
    }
}
```

### Why This is Better

1. **No Duplication**: Single source of truth for the dependency version
2. **Easier Maintenance**: Update version in one place only
3. **Follows KMP Best Practices**: Common dependencies in commonMain
4. **Cleaner Build Files**: Less redundant configuration
5. **Faster Sync**: Gradle doesn't process the same dependency multiple times

## Kotlin Multiplatform Dependency Rules

### When to Add to commonMain:
- ✅ Libraries with multiplatform support (like DataStore 1.2.0+)
- ✅ Kotlin standard libraries
- ✅ Coroutines
- ✅ Serialization
- ✅ Most Compose dependencies

### When to Add to Platform-Specific Source Sets:
- ✅ Platform-specific implementations (e.g., `ktor-client-android`, `ktor-client-darwin`)
- ✅ Platform SDKs (e.g., Android Activity, iOS UIKit bindings)
- ✅ Platform-specific UI libraries

## Additional Cleanup

Also removed:
- `androidx.datastore.core` from commonMain (redundant - already included in `androidx.datastore.preferences`)

## Final Structure

```
commonMain: androidx.datastore.preferences (multiplatform library)
     ↓ (inherited)
     ├─→ androidMain: (no DataStore - inherited from parent)
     └─→ iosMain: (no DataStore - inherited from parent)
```

## Verification

The implementation still works correctly after this cleanup:
- Android build: ✅ Compiles
- iOS build: ✅ Compiles  
- Tests: ✅ Pass

All functionality remains the same, but with cleaner, more maintainable code.

