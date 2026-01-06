# Photo Upload - Developer Guide

## Overview
This guide explains how to use the photo upload functionality in the TalkToMe mobile app.

## For End Users

### How to Upload a Photo to Your Profile

1. **Navigate to Profile Screen**
   - Open the app and tap the "Profile" tab in the bottom navigation

2. **Select a Photo**
   - In the "Upload Photo" card, tap the "Pick Photo" button
   - Your device's photo gallery will open
   - Select the image you want to upload

3. **Add Description (Optional)**
   - After selecting a photo, the file name will be displayed
   - You can optionally add a description in the text field
   - The description is optional and can be left blank

4. **Upload the Photo**
   - Tap the "Upload" button (checkmark icon)
   - A progress indicator will appear during upload
   - Upon success, you'll see a confirmation message
   - The profile will automatically refresh with the new photo

## For Developers

### Architecture

The photo upload feature follows the MVVM architecture:

```
UI Layer (ProfileScreen)
    ↓
ViewModel (ProfileViewModel)
    ↓
Repository (ProfileRepository)
    ↓
API Service (ProfileApiService)
    ↓
Backend API
```

### Adding Photo Upload to Other Screens

If you need to add photo upload functionality to other screens:

1. **Use the Image Picker (Android)**
```kotlin
import com.estebanl.talktomeappmobile.data.file.rememberImagePickerLauncher

@Composable
fun YourScreen() {
    val imagePickerLauncher = rememberImagePickerLauncher { fileData ->
        fileData?.let {
            // Handle the selected photo
            // it.data: ByteArray
            // it.fileName: String
            // it.mimeType: String
        }
    }
    
    Button(onClick = { imagePickerLauncher() }) {
        Text("Pick Photo")
    }
}
```

2. **Call the Repository Method**
```kotlin
class YourViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {
    
    fun uploadPhoto(photoData: ByteArray, fileName: String, description: String?) {
        viewModelScope.launch {
            val result = profileRepository.uploadPhoto(photoData, fileName, description)
            result.fold(
                onSuccess = { profile -> 
                    // Handle success
                },
                onFailure = { exception -> 
                    // Handle error
                }
            )
        }
    }
}
```

### API Details

**Endpoint**: `POST /api/profile/addPhotoToProfile`

**Request Format**: `multipart/form-data`

**Required Fields**:
- `model.userName`: User's username (String)
- `model.userEmail`: User's email (String)
- `model.photo`: Photo file (Binary)

**Optional Fields**:
- `model.description`: Photo description (String)

**Response**: 
```kotlin
CustomResponse<ProfileResponse>
```

### File Size and Type Constraints

According to the API model:
- **Max file size**: 4 MB
- **Allowed types**: Images only (jpg, png, gif, etc.)
- These validations are performed on the backend

### Platform Support

#### Android
- ✅ Full support with native gallery picker
- Uses `ActivityResultContracts.GetContent()`
- Supports all image MIME types

#### iOS
- ⚠️ Stub implementation (returns null)
- UI is displayed but picker doesn't work yet
- Can be enhanced with native iOS image picker

### Error Handling

The implementation handles several error scenarios:

1. **No user credentials**: If username or email is not found in preferences
2. **Network errors**: Connection issues, timeouts
3. **API errors**: Backend validation errors (file too large, wrong type, etc.)
4. **File read errors**: Issues reading the selected file

All errors are displayed to the user with appropriate messages.

### Testing

To test the photo upload feature:

1. **Run the app on Android device/emulator**
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```

2. **Navigate to Profile screen**

3. **Test scenarios**:
   - Upload photo without description
   - Upload photo with description
   - Cancel photo selection
   - Test with different image types
   - Test with large images (near 4MB limit)

### Extending for iOS

To add iOS image picker support:

1. Update `ImagePicker.ios.kt` with native implementation
2. Use Swift/UIKit's `UIImagePickerController` or SwiftUI's `PhotosPicker`
3. Bridge the data back to Kotlin through expect/actual

Example structure:
```kotlin
// ImagePicker.ios.kt
actual class ImagePicker {
    actual suspend fun pickImage(): FileData? {
        // Call Swift/Objective-C image picker
        // Convert UIImage to ByteArray
        // Return FileData
    }
}
```

### Future Enhancements

Potential improvements for the photo upload feature:

1. **Image Preview**: Show thumbnail before upload
2. **Compression**: Reduce file size before upload
3. **Multiple Selection**: Upload multiple photos at once
4. **Progress Percentage**: Show upload percentage
5. **Camera Integration**: Take photo directly from camera
6. **Crop/Edit**: Basic image editing before upload
7. **Local Cache**: Store photos locally before upload

## Troubleshooting

### Photo picker doesn't open on Android
- Check that the app has READ_EXTERNAL_STORAGE permission (Android < 13)
- Check that the app has READ_MEDIA_IMAGES permission (Android 13+)
- Verify Activity is properly configured

### Upload fails with "User credentials not found"
- User needs to be logged in
- Check that UserPreferencesManager has stored username and email

### Upload fails with 400 Bad Request
- Photo may be too large (>4MB)
- Photo format may not be supported
- Check backend logs for validation errors

### iOS picker doesn't work
- This is expected - iOS implementation is not yet complete
- Follow "Extending for iOS" section to add support

## Related Files

- **UI**: `ProfileScreen.kt`, `PlatformProfileScreen.kt`
- **ViewModel**: `ProfileViewModel.kt`
- **Repository**: `ProfileRepository.kt`
- **API**: `ProfileApiService.kt`
- **Models**: `Profile.kt`
- **File Handling**: `FileData.kt`, `ImagePicker.android.kt`, `ImagePicker.ios.kt`

