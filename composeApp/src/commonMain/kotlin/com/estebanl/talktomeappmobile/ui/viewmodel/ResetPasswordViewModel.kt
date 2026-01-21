package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResetPasswordUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val successMessage: String? = null
)

class ResetPasswordViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = ResetPasswordUiState(isLoading = true)

            val result = userRepository.forgotPassword(email)

            result.fold(
                onSuccess = { message ->
                    _uiState.value = ResetPasswordUiState(
                        isLoading = false,
                        isSuccess = true,
                        successMessage = message
                    )
                },
                onFailure = { exception ->
                    _uiState.value = ResetPasswordUiState(
                        isLoading = false,
                        error = exception.message ?: "Failed to send reset password email"
                    )
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = ResetPasswordUiState()
    }
}
