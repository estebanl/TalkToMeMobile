# Chat ViewModels Refactoring

## Overview
This refactoring separates the responsibilities of `ChatViewModel` by creating dedicated ViewModels for different chat-related screens.

## Changes Made

### 1. New ViewModels Created

#### ChatMessageViewModel
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/ChatMessageViewModel.kt`

**Responsibilities:**
- Loading messages for a specific chat
- Sending messages within an existing chat conversation
- Managing message input state
- Tracking current user ID for message display

**State Objects:**
- `ChatMessageUiState`: Handles message input, sending status, and UI messages
- `MessagesUiState`: Manages the list of messages and loading state
- `loggedInUserId`: Tracks the currently logged-in user

#### StartChatViewModel
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/StartChatViewModel.kt`

**Responsibilities:**
- Initiating new chats with a user by their ID
- Sending the first message to start a conversation
- Managing message input state for new chats

**State Objects:**
- `StartChatUiState`: Handles message input, sending status, and UI messages

### 2. Updated ViewModels

#### ChatViewModel
**File:** `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/ChatViewModel.kt`

**Updated Responsibilities (simplified):**
- Loading the list of all chat conversations
- Managing chat list state
- No longer handles message sending or individual message loading

**Removed:**
- `MessagesUiState` (moved to `ChatMessageViewModel`)
- `sendMessage()` methods (moved to respective ViewModels)
- `loadMessages()` method (moved to `ChatMessageViewModel`)
- `message` and `isSending` fields from `ChatUiState`

**Retained:**
- `ChatsUiState`: Manages the list of chats
- `loadChats()`: Loads all chat conversations
- `loggedInUserId`: Tracks current user for chat filtering

### 3. Screen Updates

#### ChatScreen.kt
**No changes needed** - Already using `ChatViewModel` correctly for displaying the list of chats.

#### ChatMessageScreen.kt
**Updated to use:** `ChatMessageViewModel`
- Changed import from `ChatViewModel` to `ChatMessageViewModel`
- All functionality remains the same, now using the dedicated ViewModel

#### StartChatScreen.kt
**Updated to use:** `StartChatViewModel`
- Changed import from `ChatViewModel` to `StartChatViewModel`
- All functionality remains the same, now using the dedicated ViewModel

### 4. Dependency Injection Updates

#### AppModule.kt
**Added registrations:**
```kotlin
viewModelOf(::ChatMessageViewModel)
viewModelOf(::StartChatViewModel)
```

## Architecture Benefits

### 1. **Separation of Concerns**
- Each ViewModel now has a single, well-defined responsibility
- Easier to understand and maintain each component

### 2. **Reduced Coupling**
- Screens no longer share state through a single ViewModel
- Changes to one screen's logic don't affect others

### 3. **Better Testability**
- Each ViewModel can be tested independently
- Smaller, focused ViewModels are easier to mock and test

### 4. **Clearer Code Organization**
```
ChatViewModel          → Manages chat list
ChatMessageViewModel   → Manages messages in a chat
StartChatViewModel     → Manages starting new chats
```

## Testing Status

✅ **Android Compilation:** Successful  
✅ **iOS Compilation:** Successful  
✅ **Build:** Successful  
⚠️ **Unit Tests:** Pre-existing test failures in `MockBeaconRepositoryTest` (unrelated to this refactoring)

## Migration Guide

### For ChatScreen
No changes needed - continues to use `ChatViewModel`.

### For ChatMessageScreen
```kotlin
// Before
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatViewModel
viewModel: ChatViewModel = koinViewModel()

// After
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatMessageViewModel
viewModel: ChatMessageViewModel = koinViewModel()
```

### For StartChatScreen
```kotlin
// Before
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatViewModel
viewModel: ChatViewModel = koinViewModel()

// After
import com.estebanl.talktomeappmobile.ui.viewmodel.StartChatViewModel
viewModel: StartChatViewModel = koinViewModel()
```

## Files Modified

### Created
1. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/ChatMessageViewModel.kt`
2. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/StartChatViewModel.kt`

### Modified
1. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/viewmodel/ChatViewModel.kt`
2. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/ChatMessageScreen.kt`
3. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/ui/screens/StartChatScreen.kt`
4. `composeApp/src/commonMain/kotlin/com/estebanl/talktomeappmobile/di/AppModule.kt`

## Summary

This refactoring successfully separates chat-related functionality into three dedicated ViewModels, following the Single Responsibility Principle. Each ViewModel now handles a specific aspect of the chat feature:

- **ChatViewModel**: List of conversations
- **ChatMessageViewModel**: Messages within a conversation
- **StartChatViewModel**: Starting new conversations

All changes compile successfully on both Android and iOS platforms, and the application build completes without errors.
