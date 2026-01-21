# ChatScreen Refactoring - Stateless/Stateful Components

## Overview
Refactored `ChatScreen.kt` to follow the **state hoisting** pattern with clear separation between stateful and stateless composables, following KMP best practices.

## Architecture

### Stateful Component (1)
**`ChatScreen`** - ViewModel-backed container
- Manages ViewModel state (uiState, chatsState)
- Handles side effects (snackbar messages, LaunchedEffect)
- Maintains local UI state (searchQuery, selectedTabIndex)
- Delegates all rendering to `ChatScreenContent`

### Stateless Components (9)
All components receive data via parameters and communicate via callbacks. No internal state management.

#### 1. `ChatScreenContent`
- **Purpose**: Main layout orchestrator
- **Parameters**: 
  - `chats`, `isLoading` (data)
  - `searchQuery`, `selectedTabIndex` (UI state)
  - `onSearchQueryChange`, `onTabSelected`, `onChatClick`, etc. (callbacks)
- **Responsibilities**: Coordinates layout structure, conditional rendering (loading/empty/list)

#### 2. `ChatHeader`
- **Purpose**: Top navigation bar with title and new chat button
- **Parameters**: `turquoise` (theme color), `onNewChatClick` (callback)
- **Features**: Message icon, title text, create button

#### 3. `ChatSearchBar`
- **Purpose**: Search input field
- **Parameters**: `searchQuery` (state), `onSearchQueryChange` (callback)
- **Features**: Search icon, placeholder text, rounded corners

#### 4. `ChatTabRow`
- **Purpose**: Horizontal scrollable filter tabs
- **Parameters**: `tabs` (list of tab titles), `selectedTabIndex` (state), `onTabSelected` (callback), `turquoise` (theme)
- **Features**: FilterChip components with dynamic styling

#### 5. `EmptyChatState`
- **Purpose**: Empty state UI when no chats exist
- **Parameters**: `turquoise` (theme), `onFindPeopleClick` (callback)
- **Features**: Informative text, "Find People Nearby" CTA button

#### 6. `ChatList`
- **Purpose**: Scrollable list of chat items with footer CTA
- **Parameters**: `chats` (data), `turquoise` (theme), `onChatClick`, `onFindPeopleClick` (callbacks)
- **Features**: LazyColumn with ChatListItem components, footer CTA

#### 7. `ChatListItem`
- **Purpose**: Individual chat row card
- **Parameters**: `chat` (ChatItemDto), `turquoise` (theme), `onClick` (callback)
- **Features**: Composed of Avatar + Info + Metadata sub-components

#### 8. `ChatParticipantAvatar`
- **Purpose**: User avatar with online status indicator
- **Parameters**: `participant` (ChatParticipant?), `turquoise` (theme)
- **Features**: Profile photo or initials fallback, online status badge

#### 9. `ChatItemInfo`
- **Purpose**: Chat participant name and last message text
- **Parameters**: `participantName`, `lastMessage`, `turquoise` (theme)
- **Features**: Bold name, distance indicator, truncated message

#### 10. `ChatItemMetadata`
- **Purpose**: Timestamp and unread badge
- **Parameters**: `timestamp`, `showUnreadBadge` (state)
- **Features**: Formatted timestamp, optional unread count badge

## Preview Components
Each stateless component has a corresponding `@Preview` function for design-time visualization:

1. `ChatHeaderPreview`
2. `ChatSearchBarPreview`
3. `ChatTabRowPreview`
4. `EmptyChatStatePreview`
5. `ChatParticipantAvatarPreview`
6. `ChatItemInfoPreview`
7. `ChatItemMetadataPreview`
8. `ChatListItemPreview`
9. `ChatListPreview`
10. `ChatScreenContentPreview` (with sample data)
11. `ChatScreenContentEmptyPreview`
12. `ChatScreenContentLoadingPreview`

All previews use mock data with `ChatParticipant` and `ChatItemDto` models.

## Benefits

### Testability
- Stateless components are pure functions → easy unit testing
- No ViewModel dependencies in UI components
- Predictable behavior based on parameters

### Reusability
- Components can be used in different contexts
- `ChatHeader`, `ChatSearchBar`, `ChatListItem` can be extracted to shared UI library
- Preview-driven development for rapid iteration

### Maintainability
- Clear separation of concerns
- Single responsibility per component
- Easy to locate and modify specific UI elements

### State Management
- State flows from parent → child (unidirectional)
- Events bubble up via callbacks
- No hidden state in composables

## Data Flow

```
ChatScreen (Stateful)
    ↓ (state + callbacks)
ChatScreenContent (Stateless)
    ↓ (filtered data + callbacks)
    ├── ChatHeader
    ├── ChatSearchBar
    ├── ChatTabRow
    └── ChatList
        └── ChatListItem
            ├── ChatParticipantAvatar
            ├── ChatItemInfo
            └── ChatItemMetadata
```

## Key Patterns Used

1. **State Hoisting**: All state managed at `ChatScreen` level, passed down to `ChatScreenContent`
2. **Single Source of Truth**: ViewModel is the only state holder
3. **Unidirectional Data Flow**: Data flows down, events flow up
4. **Composition over Inheritance**: Small, focused components composed together
5. **Immutable Parameters**: All parameters are read-only (val)

## Migration Notes

### Before (Stateful Monolith)
```kotlin
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.state.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // All UI inline with state management
    Column { /* ... 400 lines ... */ }
}
```

### After (Stateless Components)
```kotlin
// Stateful wrapper
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.state.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    ChatScreenContent(
        chats = state.chats,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        // ... other params
    )
}

// Stateless content
@Composable
fun ChatScreenContent(
    chats: List<ChatItemDto>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    // ... other params
) {
    // Pure UI rendering
}
```

## Testing Strategy

### Stateless Component Tests
```kotlin
@Test
fun `ChatHeader displays correct title`() {
    composeTestRule.setContent {
        ChatHeader(
            turquoise = Color.Cyan,
            onNewChatClick = {}
        )
    }
    composeTestRule.onNodeWithText("Messages").assertExists()
}
```

### Integration Tests
```kotlin
@Test
fun `ChatScreenContent shows empty state when no chats`() {
    composeTestRule.setContent {
        ChatScreenContent(
            chats = emptyList(),
            isLoading = false,
            // ... other params
        )
    }
    composeTestRule.onNodeWithText("No conversations yet").assertExists()
}
```

## Future Enhancements

1. **Search Filtering**: Implement actual filtering based on `searchQuery` in `ChatScreenContent`
2. **Tab Filtering**: Apply `selectedTabIndex` to filter chats by proximity/events
3. **Pagination**: Add infinite scroll support in `ChatList`
4. **Optimistic Updates**: Handle real-time message updates
5. **Accessibility**: Add semantic properties for screen readers
6. **Animations**: Add enter/exit animations for list items

## Related Files

- **Main File**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/ChatScreen.kt`
- **ViewModel**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/ChatViewModel.kt`
- **Models**: `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/data/network/models/ChatModels.kt`
- **Architecture Docs**: `.github/copilot-instructions.md`
