package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothPermissions
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.data.network.models.UserPhotoResponse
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
    val uploadError: String? = null,
    val userPhotos: List<UserPhotoResponse> = emptyList(),
    val isLoadingPhotos: Boolean = false,
    val photosError: String? = null,
    val currentPage: Int = 1,
    val hasMorePhotos: Boolean = false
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
        loadUserPhotos()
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
                    // Reload photos after successful upload
                    loadUserPhotos(page = 1, reset = true)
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

    fun loadUserPhotos(page: Int = 1, pageSize: Int = 10, reset: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingPhotos = true,
                photosError = null
            )

            val result = profileRepository.getUserPhotos(page, pageSize)

            result.fold(
                onSuccess = { response ->
                    val photos = if (reset) {
                        response.photos
                    } else {
                        _uiState.value.userPhotos + response.photos
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoadingPhotos = false,
                        userPhotos = photos,
                        currentPage = response.page,
                        hasMorePhotos = response.hasMorePages
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoadingPhotos = false,
                        photosError = exception.message ?: "Failed to load user photos"
                    )
                }
            )
        }
    }

    fun loadMorePhotos() {
        if (!_uiState.value.isLoadingPhotos && _uiState.value.hasMorePhotos) {
            loadUserPhotos(page = _uiState.value.currentPage + 1, reset = false)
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

