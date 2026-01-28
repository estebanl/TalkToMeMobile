package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import com.estebanl.talktomeappmobile.data.file.rememberImagePickerLauncher
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun PlatformProfileScreen(
    onEditProfileClick: () -> Unit,
    onViewAllPhotosClick: () -> Unit
) {
    val viewModel: ProfileViewModel = koinViewModel()

    val imagePickerLauncher = rememberImagePickerLauncher { fileData ->
        fileData?.let {
            viewModel.uploadUserPhoto(
                photoData = it.data,
                fileName = it.fileName,
                mimeType = it.mimeType,
                description = null
            )
        }
    }

    ProfileScreen(
        viewModel = viewModel,
        onEditProfileClick = onEditProfileClick,
        onViewAllPhotosClick = onViewAllPhotosClick,
        onImagePick = { _, callback ->
            imagePickerLauncher()
        }
    )
}
