package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.estebanl.talktomeappmobile.data.file.ImagePicker
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun PlatformUpdateProfileScreen(
    onLogout: () -> Unit,
    onBackClick: () -> Unit
) {
    val viewModel: ProfileViewModel = koinViewModel()
    val imagePicker = remember { ImagePicker() }
    val coroutineScope = rememberCoroutineScope()

    UpdateProfileScreen(
        viewModel = viewModel,
        onLogout = onLogout,
        onBack = onBackClick,
        onImagePick = { description, callback ->
            coroutineScope.launch {
                val fileData = imagePicker.pickImage()
                fileData?.let {
                    viewModel.uploadPhoto(
                        photoData = it.data,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        description = description
                    )
                    callback(it)
                }
            }
        }
    )
}
