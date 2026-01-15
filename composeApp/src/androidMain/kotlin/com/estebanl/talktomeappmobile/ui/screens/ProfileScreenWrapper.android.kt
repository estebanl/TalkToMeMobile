package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.estebanl.talktomeappmobile.data.file.rememberImagePickerLauncher
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun PlatformProfileScreen(
    onLogout: () -> Unit
) {
    val viewModel: ProfileViewModel = koinViewModel()
    var pendingDescription by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberImagePickerLauncher { fileData ->
        fileData?.let {
            viewModel.uploadPhoto(
                photoData = it.data,
                fileName = it.fileName,
                mimeType = it.mimeType,
                description = pendingDescription
            )
            pendingDescription = null
        }
    }

    ProfileScreen(
        viewModel = viewModel,
        onLogout = onLogout,
        onImagePick = { description, _ ->
            pendingDescription = description
            imagePickerLauncher()
        }
    )
}

