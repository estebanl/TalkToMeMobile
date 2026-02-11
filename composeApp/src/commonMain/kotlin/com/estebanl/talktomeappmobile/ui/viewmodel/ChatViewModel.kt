package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.repository.ChatRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.estebanl.talktomeappmobile.data.network.models.ChatItemDto

data class ChatUiState(
    val successMessage: String? = null,
    val errorMessage: String? = null
)

data class ChatsUiState(
    val chats: List<ChatItemDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val logger: Logger,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _chatsState = MutableStateFlow(ChatsUiState())
    val chatsState: StateFlow<ChatsUiState> = _chatsState.asStateFlow()

    private val _loggedInUserId = MutableStateFlow<String?>(null)
    val loggedInUserId: StateFlow<String?> = _loggedInUserId.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesManager.userId.collect {
                _loggedInUserId.value = it
                loadChats()
            }
        }
    }

    fun loadChats(page: Int = 1, limit: Int = 20) {
        viewModelScope.launch {
            _chatsState.value = _chatsState.value.copy(isLoading = true, errorMessage = null)
            val result = chatRepository.getChats(page, limit)
            result.onSuccess { data ->
                data.chats.forEach { chat ->
                 //   chat.chatWith = chat.participantIds.firstOrNull { it != _loggedInUserId.value }
                }
                _chatsState.value = _chatsState.value.copy(chats = data.chats, isLoading = false)
            }.onFailure {
                val err = result.exceptionOrNull()?.message ?: "Failed to load chats"
                _chatsState.value = _chatsState.value.copy(isLoading = false, errorMessage = err)
                logger.e("ChatViewModel", "Failed to load chats: $err")
            }
        }
    }

    fun refreshChats() {
        viewModelScope.launch {
            _chatsState.value = _chatsState.value.copy(isRefreshing = true, errorMessage = null)
            val result = chatRepository.getChats(page = 1, limit = 20)
            result.onSuccess { data ->
                data.chats.forEach { chat ->
                 //   chat.chatWith = chat.participantIds.firstOrNull { it != _loggedInUserId.value }
                }
                _chatsState.value = _chatsState.value.copy(chats = data.chats, isRefreshing = false)
            }.onFailure {
                val err = result.exceptionOrNull()?.message ?: "Failed to refresh chats"
                _chatsState.value = _chatsState.value.copy(isRefreshing = false, errorMessage = err)
                logger.e("ChatViewModel", "Failed to refresh chats: $err")
            }
        }
    }

    fun clearChatsError() {
        _chatsState.value = _chatsState.value.copy(errorMessage = null)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
