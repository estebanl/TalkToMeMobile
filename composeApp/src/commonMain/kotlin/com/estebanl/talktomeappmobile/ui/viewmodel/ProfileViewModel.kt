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

data class ProfileInfoState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val profile: ProfileResponse? = null
)

data class PhotoGalleryState(
    val photos: List<UserPhotoResponse> = emptyList(),
    val isLoadingPhotos: Boolean = false,
    val photosError: String? = null,
    val currentPage: Int = 1,
    val hasMorePhotos: Boolean = false,
    val totalCount: Int = 0
)

data class UploadState(
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val uploadError: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val preferencesManager: UserPreferencesManager,
    private val bluetoothPermissions: IBluetoothPermissions,
) : ViewModel() {

    private val _profileInfoState = MutableStateFlow(ProfileInfoState())
    val profileInfoState: StateFlow<ProfileInfoState> = _profileInfoState.asStateFlow()

    private val _photoGalleryState = MutableStateFlow(PhotoGalleryState())
    val photoGalleryState: StateFlow<PhotoGalleryState> = _photoGalleryState.asStateFlow()

    private val _uploadState = MutableStateFlow(UploadState())
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    init {
        loadProfile()
        loadUserPhotos()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profileInfoState.value = _profileInfoState.value.copy(isLoading = true, error = null)

            val result = profileRepository.getUser()

            result.fold(
                onSuccess = { profile ->
                    _profileInfoState.value = _profileInfoState.value.copy(
                        isLoading = false,
                        profile = profile
                    )
                },
                onFailure = { exception ->
                    _profileInfoState.value = _profileInfoState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to load profile"
                    )
                }
            )
        }
    }

    fun uploadPhoto(photoData: ByteArray, fileName: String, mimeType: String, description: String? = null) {
        viewModelScope.launch {
            _uploadState.value = _uploadState.value.copy(
                isUploading = true,
                uploadError = null,
                uploadSuccess = false
            )

            val result = profileRepository.uploadPhoto(photoData, fileName, mimeType, description)

            result.fold(
                onSuccess = { photoResponse ->
                    _uploadState.value = _uploadState.value.copy(
                        isUploading = false,
                        uploadSuccess = true
                    )
                    loadProfile()
                },
                onFailure = { exception ->
                    _uploadState.value = _uploadState.value.copy(
                        isUploading = false,
                        uploadError = exception.message ?: "Failed to upload photo"
                    )
                }
            )
        }
    }

    fun uploadUserPhoto(photoData: ByteArray, fileName: String, mimeType: String, description: String? = null) {
        viewModelScope.launch {
            _uploadState.value = _uploadState.value.copy(
                isUploading = true,
                uploadError = null,
                uploadSuccess = false
            )

            val result = profileRepository.uploadUserPhoto(photoData, fileName, mimeType, description)

            result.fold(
                onSuccess = { userPhotoResponse ->
                    _uploadState.value = _uploadState.value.copy(
                        isUploading = false,
                        uploadSuccess = true
                    )
                    // Only reload photos, not the entire profile
                    loadUserPhotos(page = 1, reset = true)
                },
                onFailure = { exception ->
                    _uploadState.value = _uploadState.value.copy(
                        isUploading = false,
                        uploadError = exception.message ?: "Failed to upload user photo"
                    )
                }
            )
        }
    }

    fun loadUserPhotos(page: Int = 1, pageSize: Int = 10, reset: Boolean = false) {
        viewModelScope.launch {
            _photoGalleryState.value = _photoGalleryState.value.copy(
                isLoadingPhotos = true,
                photosError = null
            )

            val result = profileRepository.getUserPhotos(page, pageSize)

            result.fold(
                onSuccess = { response ->
                    val photos = if (reset) {
                        response.photos
                    } else {
                        _photoGalleryState.value.photos + response.photos
                    }

                    _photoGalleryState.value = _photoGalleryState.value.copy(
                        isLoadingPhotos = false,
                        photos = photos,
                        currentPage = response.page,
                        hasMorePhotos = response.hasMorePages,
                        totalCount = response.totalCount
                    )
                },
                onFailure = { exception ->
                    _photoGalleryState.value = _photoGalleryState.value.copy(
                        isLoadingPhotos = false,
                        photosError = exception.message ?: "Failed to load user photos"
                    )
                }
            )
        }
    }

    fun loadMorePhotos() {
        if (!_photoGalleryState.value.isLoadingPhotos && _photoGalleryState.value.hasMorePhotos) {
            loadUserPhotos(page = _photoGalleryState.value.currentPage + 1, reset = false)
        }
    }

    fun deletePhoto(photoId: String) {
        viewModelScope.launch {
            _photoGalleryState.value = _photoGalleryState.value.copy(
                isLoadingPhotos = true,
                photosError = null
            )

            val result = profileRepository.deleteUserPhoto(photoId)

            result.fold(
                onSuccess = {
                    // Remove the photo from the list and update totalCount
                    val updatedPhotos = _photoGalleryState.value.photos.filter { it.id != photoId }
                    val newTotalCount = (_photoGalleryState.value.totalCount - 1).coerceAtLeast(0)
                    
                    _photoGalleryState.value = _photoGalleryState.value.copy(
                        isLoadingPhotos = false,
                        photos = updatedPhotos,
                        totalCount = newTotalCount
                    )
                },
                onFailure = { exception ->
                    _photoGalleryState.value = _photoGalleryState.value.copy(
                        isLoadingPhotos = false,
                        photosError = exception.message ?: "Failed to delete photo"
                    )
                }
            )
        }
    }

    fun clearUploadStatus() {
        _uploadState.value = _uploadState.value.copy(
            uploadSuccess = false,
            uploadError = null
        )
    }

    fun openBluetoothSettings() {
        bluetoothPermissions.openPermissionsSettings()
    }

    fun clearError() {
        _profileInfoState.value = _profileInfoState.value.copy(error = null)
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

