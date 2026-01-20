# ProfileScreen Component Hierarchy

## Component Tree

```
ProfileScreen (Stateful - connects to ProfileViewModel)
│
└── ProfileScreenContent (Stateless - receives props)
    │
    ├── Scaffold
    │   ├── TopAppBar
    │   │   └── ProfileTopBar
    │   │       ├── IconButton (Back)
    │   │       ├── Text (Title: "My Profile")
    │   │       └── IconButton (Settings)
    │   │
    │   └── Column (Content)
    │       │
    │       ├── ProfileHeader
    │       │   ├── Box (Profile Photo Container)
    │       │   │   ├── AsyncImage (Profile Photo)
    │       │   │   └── Box (Online Status Indicator)
    │       │   │
    │       │   ├── Text (Name & Age: "Alex, 26")
    │       │   ├── Row (Distance)
    │       │   │   ├── Text (📍 emoji)
    │       │   │   └── Text ("2 miles away")
    │       │   │
    │       │   ├── Text (Bio/About)
    │       │   │
    │       │   └── Row (Action Buttons)
    │       │       ├── Button ("Edit Profile")
    │       │       └── Button ("Settings")
    │       │
    │       ├── ProfileStats
    │       │   └── Card
    │       │       └── Row
    │       │           ├── StatItem (Friends)
    │       │           │   ├── Text (Count: "1.2k")
    │       │           │   └── Text (Label: "FRIENDS")
    │       │           ├── VerticalDivider
    │       │           ├── StatItem (Following)
    │       │           │   ├── Text (Count: "850")
    │       │           │   └── Text (Label: "FOLLOWING")
    │       │           ├── VerticalDivider
    │       │           └── StatItem (Photos)
    │       │               ├── Text (Count: "42")
    │       │               └── Text (Label: "PHOTOS")
    │       │
    │       └── PhotoGallerySection
    │           ├── Row (Header)
    │           │   ├── Text ("Gallery")
    │           │   └── Row (Actions)
    │           │       ├── Text ("+ Add")
    │           │       └── Text ("View All")
    │           │
    │           └── LazyVerticalGrid (3 columns)
    │               ├── AddPhotoCard
    │               │   └── Column
    │               │       ├── Text (🖼️ emoji)
    │               │       └── Text ("ADD NEW")
    │               │
    │               ├── PhotoCard (item 1)
    │               │   └── AsyncImage
    │               ├── PhotoCard (item 2)
    │               │   └── AsyncImage
    │               ├── ...
    │               ├── PhotoCard (item 8)
    │               │   └── AsyncImage
    │               │
    │               └── MorePhotosCard (if more than 8)
    │                   └── Text ("+37")
    │
    └── (Loading State) → CircularProgressIndicator
    └── (Error State) → Column with error message + retry button
```

## Component Responsibilities

### Stateful Components
| Component | Responsibility |
|-----------|---------------|
| ProfileScreen | - Connects to ProfileViewModel<br>- Observes uiState<br>- Passes callbacks to content<br>- Single source of truth for state |

### Stateless Components (Pure UI)
| Component | Responsibility | Props |
|-----------|---------------|-------|
| ProfileScreenContent | Main content orchestrator | profile, isLoading, error, callbacks |
| ProfileTopBar | Navigation and title | onBackClick, onMoreClick |
| ProfileHeader | User info display | profile, onEditProfileClick, onSettingsClick |
| ProfileStats | Statistics display | friendsCount, followingCount, photosCount |
| StatItem | Single stat display | count, label |
| PhotoGallerySection | Photo grid container | photos, onAddPhotoClick, onViewAllClick |
| AddPhotoCard | Add photo button | onClick |
| PhotoCard | Single photo display | photoUrl |
| MorePhotosCard | Overflow indicator | count |

## Data Types

### ProfileResponse (from API)
```kotlin
data class ProfileResponse(
    val id: String,
    val email: String,
    val name: String,
    val surname: String,
    val genderId: String?,
    val genderName: String?,
    val birthday: String?,
    val displayedBirthday: String?,
    val creationDate: String?,
    val profilePhotoUrl: String?,
    val photoOfTheDay: String?,
    val photos: List<Photo>?,
    val photosCounter: Int,
    val about: String?,
    val username: String?,
    val userIdHash: Long?,
    val fcmToken: String?
)
```

### Photo (nested in ProfileResponse)
```kotlin
data class Photo(
    val id: String,
    val photoUrl: String?,
    val description: String?,
    val profileId: String?
)
```

### ProfileUiState (ViewModel state)
```kotlin
data class ProfileUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val profile: ProfileResponse? = null,
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val uploadError: String? = null
)
```

## Navigation Flow

```
┌─────────────────┐
│   ProfileScreen │
└────────┬────────┘
         │
    User Actions
         │
    ┌────┴─────────────────────────────────┐
    │                                      │
    ├─ onBackClick ──────────► popBackStack
    │
    ├─ onEditProfileClick ──► navigate("edit_profile")
    │
    ├─ onSettingsClick ─────► navigate("settings")
    │
    ├─ onAddPhotoClick ─────► Show photo picker
    │
    └─ onViewAllPhotosClick ► navigate("photo_gallery")
```

## Preview Functions (Android)

All components have dedicated preview functions for isolated testing:

```kotlin
// Full screen previews
@Preview ProfileScreenPreview()
@Preview ProfileScreenLoadingPreview()
@Preview ProfileScreenErrorPreview()

// Component previews
@Preview ProfileTopBarPreview()
@Preview ProfileHeaderPreview()
@Preview ProfileStatsPreview()
@Preview StatItemPreview()
@Preview PhotoGallerySectionPreview()
@Preview AddPhotoCardPreview()
@Preview PhotoCardPreview()
@Preview MorePhotosCardPreview()
```

## Styling Constants

### Colors
```kotlin
val PrimaryTeal = Color(0xFF00BCD4)
val BackgroundWhite = Color.White
val TextBlack = Color.Black
val TextGray = Color.Gray
val CardBackground = Color.White
val AddPhotoBackground = Color(0xFFF0F9FA)
val DividerColor = Color(0xFFE0E0E0)
val SettingsButtonBackground = Color(0xFFF5F5F5)
val OverlayBlack = Color(0x80000000)
```

### Dimensions
```kotlin
val HorizontalPadding = 24.dp
val SectionSpacing = 24.dp / 32.dp
val CardPadding = 24.dp
val GridSpacing = 8.dp
val ProfilePhotoSize = 180.dp
val OnlineIndicatorSize = 40.dp
val ButtonHeight = 56.dp
val StatDividerHeight = 60.dp
val BorderRadius = 16.dp
val PhotoRadius = 12.dp
```

### Typography
```kotlin
val TitleSize = 20.sp
val NameSize = 32.sp
val StatCountSize = 28.sp
val StatLabelSize = 12.sp
val BodySize = 14.sp
val DistanceSize = 16.sp
val AddNewSize = 10.sp
```
