package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.UsersAroundViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.active
import talktomeappmobile.composeapp.generated.resources.away
import talktomeappmobile.composeapp.generated.resources.bluetooth_disabled
import talktomeappmobile.composeapp.generated.resources.bluetooth_disabled_message
import talktomeappmobile.composeapp.generated.resources.bluetooth_discovery
import talktomeappmobile.composeapp.generated.resources.chat
import talktomeappmobile.composeapp.generated.resources.content_desc_profile_photo
import talktomeappmobile.composeapp.generated.resources.dismiss
import talktomeappmobile.composeapp.generated.resources.found
import talktomeappmobile.composeapp.generated.resources.grant_permissions
import talktomeappmobile.composeapp.generated.resources.inactive
import talktomeappmobile.composeapp.generated.resources.nearby_people
import talktomeappmobile.composeapp.generated.resources.open_settings
import talktomeappmobile.composeapp.generated.resources.permissions_required
import talktomeappmobile.composeapp.generated.resources.permissions_required_message
import talktomeappmobile.composeapp.generated.resources.ready_to_discover
import talktomeappmobile.composeapp.generated.resources.scanning_for_nearby_friends
import talktomeappmobile.composeapp.generated.resources.settings
import talktomeappmobile.composeapp.generated.resources.start_search
import talktomeappmobile.composeapp.generated.resources.stop_search
import talktomeappmobile.composeapp.generated.resources.tap_button_to_start

@Composable
fun FindUsersScreen(
    viewModel: UsersAroundViewModel = koinViewModel(),
    onSendMessage: (device: BluetoothDevice) -> Unit = { _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME){
        println("UsersAroundScreen: ON_RESUME")
        viewModel.checkPermissions()
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopScanning()
        }
    }

    UsersAroundContent(
        devices = uiState.devices,
        isScanning = uiState.isScanning,
        isBluetoothEnabled = uiState.isBluetoothEnabled,
        hasPermissions = uiState.hasPermissions,
        error = uiState.error,
        onScanToggle = {
            if (uiState.isBluetoothEnabled) {
                if (uiState.isScanning) {
                    viewModel.stopScanning()
                } else {
                    viewModel.startScanning()
                }
            }
        },
        onRequestPermissions = { viewModel.requestPermissions() },
        onDismissError = { viewModel.clearError() },
        onSendMessage = onSendMessage
    )
}

@Composable
fun UsersAroundContent(
    devices: List<BluetoothDevice>,
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    hasPermissions: Boolean,
    error: String?,
    onScanToggle: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismissError: () -> Unit,
    onSendMessage: (device: BluetoothDevice) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HeaderSection(
                isBluetoothEnabled = isBluetoothEnabled,
                onRequestPermissions = onRequestPermissions
            )

            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                error?.let {
                    ErrorCard(
                        error = it,
                        onRequestPermissions = onRequestPermissions,
                        onDismiss = onDismissError,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            when {
                !isBluetoothEnabled || !hasPermissions -> {
                    BluetoothDisabledState(
                        isBluetoothDisabled = !isBluetoothEnabled,
                        isMissingPermissions = !hasPermissions,
                        onActionClick = onRequestPermissions,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                !isScanning && devices.isEmpty() -> {
                    IdleState(
                        onStartSearch = onScanToggle,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                isScanning -> {
                    ScanningState(
                        devices = devices,
                        isScanning = true,
                        onToggleSearch = onScanToggle,
                        onSendMessage = onSendMessage,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    ScanningState(
                        devices = devices,
                        isScanning = false,
                        onToggleSearch = onScanToggle,
                        onSendMessage = onSendMessage,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderSection(
    isBluetoothEnabled: Boolean,
    onRequestPermissions: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Column {
                    Text(
                        text = stringResource(Res.string.bluetooth_discovery),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isBluetoothEnabled)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isBluetoothEnabled)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                            )
                            Text(
                                text = if (isBluetoothEnabled)
                                    stringResource(Res.string.active)
                                else
                                    stringResource(Res.string.inactive),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isBluetoothEnabled)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onRequestPermissions) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(Res.string.settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun BluetoothDisabledState(
    isBluetoothDisabled: Boolean,
    isMissingPermissions: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isBluetoothDisabled) Icons.Default.Bluetooth else Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(
                if (isBluetoothDisabled) Res.string.bluetooth_disabled else Res.string.permissions_required
            ),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(
                if (isBluetoothDisabled) Res.string.bluetooth_disabled_message else Res.string.permissions_required_message
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onActionClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isBluetoothDisabled) Res.string.open_settings else Res.string.grant_permissions
                ),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun IdleState(
    onStartSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {

        BluetoothRippleIcon()

        Text(
            text = stringResource(Res.string.ready_to_discover),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(Res.string.tap_button_to_start),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        LargeSearchButton(
            text = stringResource(Res.string.start_search),
            icon = Icons.Default.Search,
            onClick = onStartSearch
        )
    }
}

@Composable
fun BluetoothRippleIcon() {
    val infiniteTransition = rememberInfiniteTransition()

    val ripple1Scale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val ripple1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val ripple2Scale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing, delayMillis = 500),
            repeatMode = RepeatMode.Restart
        )
    )

    val ripple2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing, delayMillis = 500),
            repeatMode = RepeatMode.Restart
        )
    )

    val ripple3Scale by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing, delayMillis = 1000),
            repeatMode = RepeatMode.Restart
        )
    )

    val ripple3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing, delayMillis = 1000),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier.size(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(ripple3Scale)
                .alpha(ripple3Alpha)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(ripple2Scale)
                .alpha(ripple2Alpha)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(ripple1Scale)
                .alpha(ripple1Alpha)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
        )

        Surface(
            modifier = Modifier.size(140.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 8.dp
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun LargeSearchButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(160.dp),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ScanningState(
    devices: List<BluetoothDevice>,
    isScanning: Boolean,
    onToggleSearch: () -> Unit,
    onSendMessage: (device: BluetoothDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onToggleSearch,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(
                imageVector = if (isScanning) Icons.Default.Close else Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isScanning) Res.string.stop_search else Res.string.start_search
                ),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isScanning) {
            ScanningIndicatorText()
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.nearby_people),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${devices.size} ${stringResource(Res.string.found)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (devices.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                devices.forEach { device ->
                    UserCard(device = device, onChatClick = { onSendMessage(device) })
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ScanningIndicatorText() {
    val infiniteTransition = rememberInfiniteTransition()

    val dotAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val dotAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        )
    )

    val dotAlpha3 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing, delayMillis = 400),
            repeatMode = RepeatMode.Reverse
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.scanning_for_nearby_friends),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = ".",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(dotAlpha1)
        )
        Text(
            text = ".",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(dotAlpha2)
        )
        Text(
            text = ".",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(dotAlpha3)
        )
    }
}

@Composable
fun UserCard(
    device: BluetoothDevice,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val initials = device.fullName?.trim()?.take(2)?.uppercase() ?: "?"

            if (device.profilePhotoUrl != null) {
                AsyncImage(
                    model = device.profilePhotoUrl,
                    contentDescription = stringResource(Res.string.content_desc_profile_photo),
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = device.fullName ?: device.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    val distance = device.rssi?.let { rssi ->
                        when {
                            rssi > -50 -> "5m"
                            rssi > -70 -> "12m"
                            rssi > -80 -> "18m"
                            else -> "24m"
                        }
                    } ?: "?"

                    Text(
                        text = "$distance ${stringResource(Res.string.away)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onChatClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(Res.string.chat),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun ErrorCard(
    error: String,
    onRequestPermissions: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            if (error.contains("permissions", ignoreCase = true)) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRequestPermissions,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(Res.string.grant_permissions))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(
                            stringResource(Res.string.dismiss),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            stringResource(Res.string.dismiss),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}


@Preview
@Composable
fun PreviewHeaderSection() {
    AppTheme {
        HeaderSection(
            isBluetoothEnabled = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHeaderSectionInactive() {
    AppTheme {
        HeaderSection(
            isBluetoothEnabled = false
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewIdleState() {
    AppTheme {
        IdleState(onStartSearch = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBluetoothRippleIcon() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).fillMaxSize()) {
            BluetoothRippleIcon()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLargeSearchButton() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            LargeSearchButton(
                text = "Start Search",
                icon = Icons.Default.Search,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewScanningIndicatorText() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            ScanningIndicatorText()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUserCard() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            UserCard(
                device = BluetoothDevice(
                    name = "iPhone 13 Pro",
                    bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                    rssi = -65,
                    deviceClass = "Phone",
                    bondState = "Bonded",
                    username = "JohnDoe",
                    fullName = "Alex Rivera",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                ),
                onChatClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewErrorCard() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            ErrorCard(
                error = "Bluetooth permissions are required to scan for devices",
                onRequestPermissions = {},
                onDismiss = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewScanningState() {
    AppTheme {
        ScanningState(
            devices = listOf(
                BluetoothDevice(
                    name = "iPhone 13 Pro",
                    bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                    rssi = -65,
                    deviceClass = "Phone",
                    bondState = "Bonded",
                    username = "JohnDoe",
                    fullName = "Alex Rivera",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                ),
                BluetoothDevice(
                    name = "Galaxy Watch",
                    bluetoothAddress = "11:22:33:44:55:66",
                    rssi = -85,
                    deviceClass = "Wearable",
                    fullName = "Jordan Smith",
                    username = "JordanS",
                    major = 10,
                    minor = 1,
                    userHashId = 112L
                )
            ),
            isScanning = true,
            onToggleSearch = {},
            onSendMessage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUsersAroundContent() {
    AppTheme {
        UsersAroundContent(
            devices = listOf(
                BluetoothDevice(
                    name = "iPhone 13 Pro",
                    bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                    rssi = -65,
                    deviceClass = "Phone",
                    bondState = "Bonded",
                    username = "JohnDoe",
                    fullName = "Alex Rivera",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                ),
                BluetoothDevice(
                    name = "Galaxy Watch",
                    bluetoothAddress = "11:22:33:44:55:66",
                    rssi = -85,
                    deviceClass = "Wearable",
                    fullName = "Jordan Smith",
                    username = "JordanS",
                    major = 10,
                    minor = 1,
                    userHashId = 112L
                )
            ),
            isScanning = true,
            isBluetoothEnabled = true,
            hasPermissions = true,
            error = null,
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
            onSendMessage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUsersAroundContentIdle() {
    AppTheme {
        UsersAroundContent(
            devices = emptyList(),
            isScanning = false,
            isBluetoothEnabled = true,
            hasPermissions = true,
            error = null,
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
            onSendMessage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBluetoothDisabledState() {
    AppTheme {
        BluetoothDisabledState(
            isBluetoothDisabled = true,
            isMissingPermissions = false,
            onActionClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPermissionsRequiredState() {
    AppTheme {
        BluetoothDisabledState(
            isBluetoothDisabled = false,
            isMissingPermissions = true,
            onActionClick = {}
        )
    }
}

