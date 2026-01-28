package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.estebanl.talktomeappmobile.data.file.ImagePicker
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun PlatformProfileScreen(
    onEditProfileClick: () -> Unit,
    onViewAllPhotosClick: () -> Unit
) {
    val viewModel: ProfileViewModel = koinViewModel()
    val imagePicker = remember { ImagePicker() }
    val coroutineScope = rememberCoroutineScope()

    ProfileScreen(
        viewModel = viewModel,
        onEditProfileClick = onEditProfileClick,
        onViewAllPhotosClick = onViewAllPhotosClick,
        onImagePick = { _, callback ->
            coroutineScope.launch {
                val fileData = imagePicker.pickImage()
                fileData?.let {
                    viewModel.uploadUserPhoto(
                        photoData = it.data,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        description = null
                    )
                    callback(it)
                }
            }
        }
    )
}
