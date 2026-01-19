package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.repository.ChatRepository
import com.estebanl.talktomeappmobile.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StartChatUiState(
    val message: String = "",
    val isSending: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class StartChatViewModel(
    private val chatRepository: ChatRepository,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(StartChatUiState())
    val uiState: StateFlow<StartChatUiState> = _uiState.asStateFlow()

    fun onMessageChanged(message: String) {
        _uiState.value = _uiState.value.copy(message = message)
    }

    fun sendMessage(recipientId: String) {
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
            } else {
                val err = result.exceptionOrNull()?.message ?: "Send message failed"
                _uiState.value = _uiState.value.copy(isSending = false, errorMessage = err)
                logger.e("StartChatViewModel", "Failed to send message: $err")
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
