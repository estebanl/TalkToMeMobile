package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothPermissions
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.messaging.messaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val profile: ProfileResponse? = null,
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val uploadError: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val preferencesManager: UserPreferencesManager,
    private val bluetoothPermissions: IBluetoothPermissions,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = profileRepository.getUser()

            result.fold(
                onSuccess = { profile ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        profile = profile
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load profile"
                    )
                }
            )
        }
    }

    fun uploadPhoto(photoData: ByteArray, fileName: String, mimeType: String, description: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUploading = true,
                uploadError = null,
                uploadSuccess = false
            )

            val result = profileRepository.uploadPhoto(photoData, fileName, mimeType, description)

            result.fold(
                onSuccess = { photoResponse ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadSuccess = true
                    )
                    loadProfile()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadError = exception.message ?: "Failed to upload photo"
                    )
                }
            )
        }
    }

    fun uploadUserPhoto(photoData: ByteArray, fileName: String, mimeType: String, description: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isUploading = true,
                uploadError = null,
                uploadSuccess = false
            )

            val result = profileRepository.uploadUserPhoto(photoData, fileName, mimeType, description)

            result.fold(
                onSuccess = { userPhotoResponse ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadSuccess = true
                    )
                    loadProfile()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadError = exception.message ?: "Failed to upload user photo"
                    )
                }
            )
        }
    }

    fun clearUploadStatus() {
        _uiState.value = _uiState.value.copy(
            uploadSuccess = false,
            uploadError = null
        )
    }

    fun openBluetoothSettings() {
        bluetoothPermissions.openPermissionsSettings()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun logout() {
        viewModelScope.launch {
            try {
                preferencesManager.clearUserSession()
            } catch (e: Exception) {
                println("Error during logout: ${e.message}")
            }
        }
    }

    fun updateFcmToken() {
        viewModelScope.launch {
            val token = Firebase.messaging.getToken()
            profileRepository.updateFcmToken(token)
        }
    }
}

