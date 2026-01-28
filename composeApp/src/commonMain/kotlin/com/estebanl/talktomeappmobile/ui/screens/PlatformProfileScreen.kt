package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformProfileScreen(
    onEditProfileClick: () -> Unit,
    onViewAllPhotosClick: () -> Unit
)
