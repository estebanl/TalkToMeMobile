package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun PlatformProfileScreen(
    onLogout: () -> Unit
) {
    val viewModel: ProfileViewModel = koinViewModel()

    ProfileScreen(
        viewModel = viewModel,
        onLogout = onLogout,
        onImagePick = null
    )
}

