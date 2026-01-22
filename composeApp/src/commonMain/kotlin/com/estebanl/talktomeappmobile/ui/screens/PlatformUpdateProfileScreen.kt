package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformUpdateProfileScreen(
    onLogout: () -> Unit = {},
    onBackClick: () -> Unit = {}
)

