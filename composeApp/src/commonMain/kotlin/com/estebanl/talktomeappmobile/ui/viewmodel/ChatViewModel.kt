package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.repository.ChatRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.estebanl.talktomeappmobile.data.network.models.ChatItemDto

data class ChatUiState(
    val message: String = "",
    val isSending: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

data class ChatsUiState(
    val chats: List<ChatItemDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onMessageChanged(message: String) {
        _uiState.value = _uiState.value.copy(message = message)
    }

    fun sendMessage(recipientId: String?) {
        if (recipientId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Recipient not available")
            return
        }

        val msg = _uiState.value.message.trim()
        if (msg.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Message cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true, errorMessage = null, successMessage = null)

            val result = chatRepository.sendMessage(recipientId, msg)

            if (result.isSuccess) {
                _uiState.value = ChatUiState(successMessage = "Message sent")
            } else {
                val err = result.exceptionOrNull()?.message ?: "Send message failed"
                _uiState.value = _uiState.value.copy(isSending = false, errorMessage = err)
                logger.e("ChatViewModel", "Failed to send message: $err")
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    private val _chatsState = MutableStateFlow(ChatsUiState())
    val chatsState: StateFlow<ChatsUiState> = _chatsState.asStateFlow()

    init {
        loadChats()
    }

    fun loadChats(page: Int = 1, limit: Int = 20) {
        viewModelScope.launch {
            _chatsState.value = _chatsState.value.copy(isLoading = true, errorMessage = null)
            val result = chatRepository.getChats(page, limit)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _chatsState.value = _chatsState.value.copy(chats = data?.chats ?: emptyList(), isLoading = false)
            } else {
                val err = result.exceptionOrNull()?.message ?: "Failed to load chats"
                _chatsState.value = _chatsState.value.copy(isLoading = false, errorMessage = err)
                logger.e("ChatViewModel", "Failed to load chats: $err")
            }
        }
    }

    fun clearChatsError() {
        _chatsState.value = _chatsState.value.copy(errorMessage = null)
    }
}
