# Practical Example: Using Retrieved UUID

## Scenario
Device B (Sarah) detects Device A (John) and wants to:
1. Display John's profile
2. Start a chat with John
3. Add John to favorites
4. View John's photos

## Complete Code Example

```kotlin
// In UsersAroundViewModel or any screen that detects beacons

class UsersAroundViewModel(
    private val beaconRepository: BeaconRepository,
    private val profileRepository: ProfileRepository,
    // ... other dependencies
) : ViewModel() {

    // When a beacon is detected
    fun onBeaconDetected(major: Int, minor: Int, rssi: Int) {
        viewModelScope.launch {
            // 1. Convert Major/Minor to hash
            val beaconHash = BeaconDataEncoder.decodeToHash(major, minor)
            
            // 2. Query API to get user details
            beaconRepository.getUserByBeaconHash(beaconHash, rssi).onSuccess { beaconUser ->
                
                // ✅ You now have the ORIGINAL UUID from Device A!
                val userUuid = beaconUser.userUuid
                val userName = beaconUser.userName
                
                // Option 1: Display basic info immediately
                displayUserCard(beaconUser)
                
                // Option 2: Fetch detailed profile using the UUID
                fetchDetailedProfile(userName, userUuid)
                
                // Option 3: Enable actions
                enableUserActions(userName, userUuid)
            }
        }
    }
    
    private fun displayUserCard(user: BeaconUserResponse) {
        _uiState.value = _uiState.value.copy(
            nearbyUsers = _uiState.value.nearbyUsers + NearbyUser(
                uuid = user.userUuid,           // Original UUID ✅
                username = user.userName,
                fullName = "${user.name} ${user.surName}",
                profilePhoto = user.profilePhoto,
                description = user.description,
                distance = user.distance,
                isOnline = true
            )
        )
    }
    
    private suspend fun fetchDetailedProfile(userName: String, userUuid: String) {
        // Fetch full profile with photos, bio, etc.
        profileRepository.getProfileByUsername(userName).onSuccess { profile ->
            println("Got full profile for user $userUuid")
            println("Photos: ${profile.photos?.size}")
            println("Bio: ${profile.description}")
            
            // Update UI with detailed info
            updateUserWithDetailedInfo(userUuid, profile)
        }
    }
    
    private fun enableUserActions(userName: String, userUuid: String) {
        // User can now:
        
        // 1. Start a chat
        fun startChat() {
            navigateToChat(userName)
        }
        
        // 2. View full profile
        fun viewProfile() {
            navigateToProfile(userName)
        }
        
        // 3. Send a connection request
        fun sendConnectionRequest() {
            sendRequest(userUuid)
        }
        
        // 4. Add to favorites
        fun addToFavorites() {
            saveFavorite(userUuid, userName)
        }
    }
}
```

## Usage in UI

```kotlin
@Composable
fun UsersAroundScreen(viewModel: UsersAroundViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    LazyColumn {
        items(uiState.nearbyUsers) { user ->
            NearbyUserCard(
                user = user,
                onChatClick = { 
                    // Use the original UUID
                    viewModel.startChatWithUser(user.uuid, user.username) 
                },
                onProfileClick = { 
                    // Navigate using UUID or username
                    viewModel.viewUserProfile(user.username) 
                },
                onAddFavoriteClick = { 
                    // Save using UUID
                    viewModel.addToFavorites(user.uuid) 
                }
            )
        }
    }
}

@Composable
fun NearbyUserCard(
    user: NearbyUser,
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAddFavoriteClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Profile photo
            AsyncImage(
                model = user.profilePhoto,
                contentDescription = null,
                modifier = Modifier.size(60.dp).clip(CircleShape)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                Text("@${user.username}", style = MaterialTheme.typography.bodySmall)
                Text(user.description ?: "", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "📍 ${user.distance} away",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Column {
                IconButton(onClick = onChatClick) {
                    Icon(Icons.Default.Chat, "Chat")
                }
                IconButton(onClick = onProfileClick) {
                    Icon(Icons.Default.Person, "Profile")
                }
                IconButton(onClick = onAddFavoriteClick) {
                    Icon(Icons.Default.Favorite, "Favorite")
                }
            }
        }
    }
}
```

## Data Model

```kotlin
data class NearbyUser(
    val uuid: String,              // ← Original UUID from Device A's login
    val username: String,
    val fullName: String,
    val profilePhoto: String?,
    val description: String?,
    val distance: String?,
    val isOnline: Boolean,
    val lastSeen: Long = System.currentTimeMillis()
)
```

## Real-World Example: Chat Feature

```kotlin
class ChatViewModel(
    private val chatRepository: ChatRepository
) : ViewModel() {
    
    fun startChatWithDiscoveredUser(userUuid: String, userName: String) {
        viewModelScope.launch {
            // Use the UUID to create or retrieve existing chat
            chatRepository.getOrCreateChat(userUuid).onSuccess { chat ->
                _uiState.value = _uiState.value.copy(
                    currentChat = chat,
                    recipientUuid = userUuid,
                    recipientUserName = userName
                )
            }
        }
    }
}
```

## Important Notes

### ✅ **What You Get from API**

```kotlin
// When Device B queries the API with hash:
BeaconUserResponse(
    userName = "john_doe",
    userUuid = "550e8400-e29b-41d4-a716-446655440000",  // ← ORIGINAL UUID ✅
    name = "John",
    surName = "Doe",
    profilePhoto = "https://...",
    description = "Software developer",
    distance = "2.5m"
)
```

### 🎯 **Use Cases**

1. **Display User Info** - Use `userName`, `name`, `surName`, `profilePhoto`
2. **Fetch More Details** - Use `userName` to call `profileRepository.getProfileByUsername()`
3. **Unique Identification** - Use `userUuid` for database operations, favorites, chats
4. **Navigation** - Use `userName` or `userUuid` to navigate to profile screen
5. **Analytics** - Use `userUuid` to track interactions uniquely

### 🔐 **Security Considerations**

```kotlin
// Always validate the user exists before actions
fun validateAndExecuteAction(userUuid: String, action: suspend () -> Unit) {
    viewModelScope.launch {
        // Verify user still exists and is valid
        profileRepository.getProfileByUsername(userName).onSuccess {
            action()
        }.onFailure {
            showError("User not found or unavailable")
        }
    }
}
```

## Summary

**You DON'T need to reconstruct or "build" the UUID on Device B.**

The C# API **already returns** the original UUID when you query with the hash!

```kotlin
// Device A broadcasts → Major/Minor
// Device B detects → Major/Minor
// Device B queries API → BeaconHash
// API responds → Original UUID + Full User Details ✅
```

**It's that simple!** 🎉

