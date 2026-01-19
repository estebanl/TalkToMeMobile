package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.models.ChatItemDto
import com.estebanl.talktomeappmobile.data.network.models.MessageDto
import com.estebanl.talktomeappmobile.data.repository.ChatRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessageUiState(
    val message: String = "",
    val isSending: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

data class MessagesUiState(
    val messages: List<MessageDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ChatDetailsUiState(
    val chatDetails: ChatItemDto? = null,
    val recipientName: String = "",
    val recipientPhotoUrl: String? = null,
    val isLoading: Boolean = false
)

class ChatMessageViewModel(
    private val chatRepository: ChatRepository,
    private val logger: Logger,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatMessageUiState())
    val uiState: StateFlow<ChatMessageUiState> = _uiState.asStateFlow()

    private val _messagesState = MutableStateFlow(MessagesUiState())
    val messagesState: StateFlow<MessagesUiState> = _messagesState.asStateFlow()

    private val _chatDetailsState = MutableStateFlow(ChatDetailsUiState())
    val chatDetailsState: StateFlow<ChatDetailsUiState> = _chatDetailsState.asStateFlow()

    private val _loggedInUserId = MutableStateFlow<String?>(null)
    val loggedInUserId: StateFlow<String?> = _loggedInUserId.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesManager.userId.collect {
                _loggedInUserId.value = it
            }
        }
    }

    fun onMessageChanged(message: String) {
        _uiState.value = _uiState.value.copy(message = message)
    }

    fun sendMessage(chatId: String) {
        val loggedInUser = _loggedInUserId.value
        if (loggedInUser == null) {
            _uiState.value = _uiState.value.copy(isSending = false, errorMessage = "User not logged in")
            return
        }

        val recipientId = _messagesState.value.messages
            .firstOrNull { it.senderId != loggedInUser }
            ?.senderId

        if (recipientId == null) {
            _uiState.value = _uiState.value.copy(isSending = false, errorMessage = "Recipient not available")
            return
        }
        sendMessage(recipientId, chatId)
    }

    private fun sendMessage(recipientId: String, chatId: String) {
        val msg = _uiState.value.message.trim()
        if (msg.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Message cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true, errorMessage = null, successMessage = null)

            val result = chatRepository.sendMessage(recipientId, msg)

            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(message = "", isSending = false, successMessage = "Message sent")
                loadMessages(chatId)
            } else {
                val err = result.exceptionOrNull()?.message ?: "Send message failed"
                _uiState.value = _uiState.value.copy(isSending = false, errorMessage = err)
                logger.e("ChatMessageViewModel", "Failed to send message: $err")
            }
        }
    }

    fun loadMessages(chatId: String, page: Int = 1, limit: Int = 50) {
        viewModelScope.launch {
            _messagesState.value = _messagesState.value.copy(isLoading = true, errorMessage = null)
            val result = chatRepository.getChatMessages(chatId, page, limit)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _messagesState.value = _messagesState.value.copy(messages = data?.messages ?: emptyList(), isLoading = false)
            } else {
                val err = result.exceptionOrNull()?.message ?: "Failed to load messages"
                _messagesState.value = _messagesState.value.copy(isLoading = false, errorMessage = err)
                logger.e("ChatMessageViewModel", "Failed to load messages: $err")
            }
        }
    }

    fun loadChatDetails(chatId: String) {
        viewModelScope.launch {
            _chatDetailsState.value = _chatDetailsState.value.copy(isLoading = true)
            val result = chatRepository.getChatById(chatId)

            if (result.isSuccess) {
                val chatDetails = result.getOrNull()
                val currentUserId = _loggedInUserId.value

                val recipient = chatDetails?.participants?.firstOrNull { it.id != currentUserId }
                val recipientName = if (recipient != null) {
                    "${recipient.name} ${recipient.surname}".trim()
                } else {
                    "Unknown"
                }

                _chatDetailsState.value = _chatDetailsState.value.copy(
                    chatDetails = chatDetails,
                    recipientName = recipientName,
                    recipientPhotoUrl = recipient?.profilePhotoUrl,
                    isLoading = false
                )
            } else {
                val err = result.exceptionOrNull()?.message ?: "Failed to load chat details"
                logger.e("ChatMessageViewModel", "Failed to load chat details: $err")
                _chatDetailsState.value = _chatDetailsState.value.copy(isLoading = false)
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
