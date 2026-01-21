package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.model.BluetoothDevice
import com.estebanl.talktomeappmobile.ui.viewmodel.UsersAroundViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.*
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.bluetooth_off
import talktomeappmobile.composeapp.generated.resources.bluetooth_on
import talktomeappmobile.composeapp.generated.resources.check_bluetooth_status
import talktomeappmobile.composeapp.generated.resources.content_desc_bluetooth_status
import talktomeappmobile.composeapp.generated.resources.content_desc_message
import talktomeappmobile.composeapp.generated.resources.content_desc_profile_photo
import talktomeappmobile.composeapp.generated.resources.content_desc_refresh_status
import talktomeappmobile.composeapp.generated.resources.dismiss
import talktomeappmobile.composeapp.generated.resources.grant_permissions
import talktomeappmobile.composeapp.generated.resources.message
import talktomeappmobile.composeapp.generated.resources.no_users_found_tap_refresh
import talktomeappmobile.composeapp.generated.resources.people_around_you
import talktomeappmobile.composeapp.generated.resources.scanning_for_devices
import talktomeappmobile.composeapp.generated.resources.search
import talktomeappmobile.composeapp.generated.resources.stop

@Composable
fun PeopleScreen(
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
    error: String?,
    onScanToggle: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismissError: () -> Unit,
    onSendMessage: (device: BluetoothDevice) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1A33))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            HeaderSection(
                isBluetoothEnabled = isBluetoothEnabled,
                onRequestPermissions = onRequestPermissions,
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                error?.let {
                    ErrorCard(
                        error = it,
                        onRequestPermissions = onRequestPermissions,
                        onDismiss = onDismissError
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            DeviceListContent(
                devices = devices,
                isScanning = isScanning,
                onSendMessage = onSendMessage
            )
        }

        ScanFab(
            isScanning = isScanning,
            isBluetoothEnabled = isBluetoothEnabled,
            onClick = onScanToggle,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
fun HeaderSection(
    isBluetoothEnabled: Boolean,
    onRequestPermissions: () -> Unit = {},
    modifier: Modifier = Modifier,
    ) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.people_around_you),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(minFontSize = MaterialTheme.typography.headlineSmall.fontSize, maxFontSize = MaterialTheme.typography.headlineMedium.fontSize, stepSize = 1.sp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                BluetoothStatusRow(isBluetoothEnabled = isBluetoothEnabled)
            }
        }

        if (!isBluetoothEnabled) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRequestPermissions,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6C63FF)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(Res.string.content_desc_refresh_status),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(Res.string.check_bluetooth_status))
            }
        }
    }
}

@Composable
fun BluetoothStatusRow(
    isBluetoothEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isBluetoothEnabled) Icons.Default.Bluetooth else Icons.Default.BluetoothDisabled,
            contentDescription = stringResource(Res.string.content_desc_bluetooth_status),
            tint = if (isBluetoothEnabled) Color.Green else Color.Red,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (isBluetoothEnabled) stringResource(Res.string.bluetooth_on) else stringResource(Res.string.bluetooth_off),
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (isBluetoothEnabled) Color.Green else Color.Red
            )
        )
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
            containerColor = Color(0xFFFF5252).copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = error,
                color = Color(0xFFFF5252),
                modifier = Modifier.fillMaxWidth()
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
                            containerColor = Color(0xFFFF5252)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(Res.string.grant_permissions))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.dismiss), color = Color(0xFFFF5252))
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.dismiss), color = Color(0xFFFF5252))
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceListContent(
    devices: List<BluetoothDevice>,
    isScanning: Boolean,
    onSendMessage: (device: BluetoothDevice) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    when {
        isScanning && devices.isEmpty() -> {
            ScanningIndicator(modifier = modifier)
        }
        devices.isEmpty() -> {
            EmptyDeviceState(modifier = modifier)
        }
        else -> {
            DeviceList(
                devices = devices,
                onSendMessage = onSendMessage,
                modifier = modifier
            )
        }
    }
} 

@Composable
fun ScanningIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFF6C63FF))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(Res.string.scanning_for_devices),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun EmptyDeviceState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.no_users_found_tap_refresh),
            color = Color.White.copy(alpha = 0.6f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun DeviceList(
    devices: List<BluetoothDevice>,
    onSendMessage: (device: BluetoothDevice) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        devices.forEach { device ->
            BluetoothDeviceItem(device, onMessageClick = onSendMessage)
        }
    }
} 

@Composable
fun ScanFab(
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = if (isBluetoothEnabled) Color(0xFF6C63FF) else Color.Gray,
        contentColor = Color.White
    ) {
        Text(
            text = if (isScanning) stringResource(Res.string.stop) else stringResource(Res.string.search),
            style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothDeviceItem(
    device: BluetoothDevice,
    onMessageClick: (device: BluetoothDevice) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2440)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TooltipBox(
                        modifier = modifier,
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = {
                            PlainTooltip { Text(device.userHashId.toString()) }
                        },
                        state = rememberTooltipState()
                    ) {
                        Text(
                            text = device.fullName ?: device.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${device.username} (${device.rssi} dBm)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        Button(
                            onClick = { onMessageClick(device) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6C63FF)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = stringResource(Res.string.content_desc_message),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.message), color = Color.White)
                        }
                    }
                }

                val color: Color = device.rssi?.let { rssi ->
                    when {
                        rssi > -50 -> Color(0xFF4CAF50)
                        rssi > -70 -> Color(0xFFFFC107)
                        else -> Color(0xFFFF5252)
                    }
                } ?: Color(0xFF3A3450)


                // Profile photo or initials fallback
                val initials = device.fullName?.trim()?.take(2)?.uppercase().let { if (it.isNullOrBlank()) "AB" else it }
                Spacer(modifier = Modifier.width(12.dp))
                if (device.profilePhotoUrl != null) {
                    AsyncImage(
                        model = device.profilePhotoUrl,
                        contentDescription = stringResource(Res.string.content_desc_profile_photo),
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(2.dp, Color(0xFF6C5CE7), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(2.dp, Color(0xFF6C5CE7), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }


            }
        }
    }
}

@Composable
fun DeviceInfoChip(
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        )
    }
}

@Preview
@Composable
fun PreviewHeaderSection() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            HeaderSection(
                isBluetoothEnabled = true,
            )
        }
    }
}

@Preview
@Composable
fun PreviewHeaderSectionBluetoothOff() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            HeaderSection(
                isBluetoothEnabled = false,
            )
        }
    }
}

@Preview
@Composable
fun PreviewBluetoothStatusRow() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            BluetoothStatusRow(isBluetoothEnabled = true)
        }
    }
}

@Preview
@Composable
fun PreviewErrorCard() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            ErrorCard(
                error = "Bluetooth permissions are required to scan for devices",
                onRequestPermissions = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun PreviewErrorCardGeneric() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            ErrorCard(
                error = "Failed to start Bluetooth scanning",
                onRequestPermissions = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun PreviewScanningIndicator() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).size(300.dp)) {
            ScanningIndicator()
        }
    }
}

@Preview
@Composable
fun PreviewEmptyDeviceState() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).size(300.dp)) {
            EmptyDeviceState()
        }
    }
}

@Preview
@Composable
fun PreviewScanFab() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            ScanFab(
                isScanning = false,
                isBluetoothEnabled = true,
                onClick = {}
            )
        }
    }
}

@Preview
@Composable
fun PreviewScanFabScanning() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            ScanFab(
                isScanning = true,
                isBluetoothEnabled = true,
                onClick = {}
            )
        }
    }
}

@Preview
@Composable
fun PreviewBluetoothDeviceItem() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            BluetoothDeviceItem(
                device = BluetoothDevice(
                    name = "iPhone 13 Pro",
                    bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                    rssi = -65,
                    deviceClass = "Phone",
                    bondState = "Bonded",
                    username = "JohnDoe",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                )
            )
        }
    }
}

@Preview
@Composable
fun PreviewBluetoothDeviceItemUnpaired() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            BluetoothDeviceItem(
                device = BluetoothDevice(
                    name = "Galaxy Watch",
                    bluetoothAddress = "11:22:33:44:55:66",
                    rssi = -85,
                    deviceClass = "Wearable",
                    bondState = "None",
                    username = "JaneDoe",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                )
            )
        }
    }
}

@Preview
@Composable
fun PreviewDeviceList() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            DeviceList(
                devices = listOf(
                    BluetoothDevice(
                        name = "iPhone 13 Pro",
                        bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                        rssi = -65,
                        deviceClass = "Phone",
                        bondState = "Bonded",
                        major = 10,
                        minor = 1,
                        userHashId = 111L
                    ),
                    BluetoothDevice(
                        name = "Galaxy Watch",
                        bluetoothAddress = "11:22:33:44:55:66",
                        rssi = -85,
                        deviceClass = "Wearable",
                        bondState = "None",
                        major = 10,
                        minor = 1,
                        userHashId = 111L
                    )
                )
            )
        }
    }
}

@Preview
@Composable
fun PreviewDeviceInfoChip() {
    MaterialTheme {
        Box(modifier = Modifier.background(Color(0xFF1E1A33)).padding(16.dp)) {
            DeviceInfoChip(
                label = "Signal",
                value = "-65 dBm",
                color = Color(0xFF4CAF50)
            )
        }
    }
}

@Preview
@Composable
fun PreviewUsersAroundContent() {
    MaterialTheme {
        UsersAroundContent(
            devices = listOf(
                BluetoothDevice(
                    name = "iPhone 13 Pro",
                    bluetoothAddress = "AA:BB:CC:DD:EE:FF",
                    rssi = -65,
                    deviceClass = "Phone",
                    bondState = "Bonded",
                    username = "JohnDoe",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                ),
                BluetoothDevice(
                    name = "Galaxy Watch",
                    bluetoothAddress = "11:22:33:44:55:66",
                    rssi = -85,
                    deviceClass = "Wearable",
                    major = 10,
                    minor = 1,
                    userHashId = 111L
                )
            ),
            isScanning = false,
            isBluetoothEnabled = true,
            error = null,
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
        )
    }
}

@Preview
@Composable
fun PreviewUsersAroundContentScanning() {
    MaterialTheme {
        UsersAroundContent(
            devices = emptyList(),
            isScanning = true,
            isBluetoothEnabled = true,
            error = null,
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
        )
    }
}

@Preview
@Composable
fun PreviewUsersAroundContentEmpty() {
    MaterialTheme {
        UsersAroundContent(
            devices = emptyList(),
            isScanning = false,
            isBluetoothEnabled = true,
            error = null,
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
        )
    }
}
