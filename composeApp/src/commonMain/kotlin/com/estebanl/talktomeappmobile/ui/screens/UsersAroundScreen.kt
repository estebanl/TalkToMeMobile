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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.people_around_you

@Composable
fun PeopleScreen(
    viewModel: UsersAroundViewModel = koinViewModel()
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
        userName = uiState.userName,
        userUuid = uiState.userId,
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
        hashId = uiState.hashId ?: 0,
        localHashId = uiState.localHashId ?: 0,
        minor = uiState.minor ?: 0,
        major = uiState.major ?: 0
    )
}

@Composable
fun UsersAroundContent(
    devices: List<BluetoothDevice>,
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    error: String?,
    userName: String,
    userUuid: String,
    hashId: Long,
    localHashId: Long,
    minor: Int,
    major: Int,
    onScanToggle: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismissError: () -> Unit,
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
                userName = userName,
                userUuid = userUuid,
                onRequestPermissions = onRequestPermissions,
                hashId = hashId,
                localHashId = localHashId,
                minor = minor,
                major = major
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
                isScanning = isScanning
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
    userName: String,
    userUuid: String,
    onRequestPermissions: () -> Unit = {},
    modifier: Modifier = Modifier,
    hashId: Long,
    localHashId: Long,
    minor: Int,
    major: Int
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
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                BluetoothStatusRow(isBluetoothEnabled = isBluetoothEnabled)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Username: $userName",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Userid: $userUuid",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "HashId: $hashId \n  LocalHashId: $localHashId",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Minor: $minor - Major: $major",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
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
                    contentDescription = "Refresh Status",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check Bluetooth Status")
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
            contentDescription = "Bluetooth Status",
            tint = if (isBluetoothEnabled) Color.Green else Color.Red,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (isBluetoothEnabled) "Bluetooth On" else "Bluetooth Off",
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
                        Text("Grant Permissions")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = Color(0xFFFF5252))
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = Color(0xFFFF5252))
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
                text = "Scanning for devices...",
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
            text = "No devices found\nTap refresh to scan",
            color = Color.White.copy(alpha = 0.6f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun DeviceList(
    devices: List<BluetoothDevice>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        devices.forEach { device ->
            BluetoothDeviceItem(device)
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
        Icon(
            imageVector = if (isScanning) Icons.Default.Stop else Icons.Default.Refresh,
            contentDescription = if (isScanning) "Stop Scanning" else "Start Scanning"
        )
    }
}

@Composable
fun BluetoothDeviceItem(
    device: BluetoothDevice,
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
                    Text(
                        text = device.fullName ?: device.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = device.userHashId.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${device.username}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }

                device.profilePhotoUrl?.let { photoUrl ->
                    Spacer(modifier = Modifier.width(12.dp))
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3A3450))
                            .border(2.dp, Color(0xFF6C5CE7), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                device.rssi?.let { rssi ->
                    DeviceInfoChip(
                        label = "Signal",
                        value = "$rssi dBm",
                        color = when {
                            rssi > -50 -> Color(0xFF4CAF50)
                            rssi > -70 -> Color(0xFFFFC107)
                            else -> Color(0xFFFF5252)
                        }
                    )
                }

                device.bondState?.let { bondState ->
                    DeviceInfoChip(
                        label = "Bond",
                        value = bondState,
                        color = Color(0xFF03A9F4)
                    )
                }
            }

            device.deviceClass?.let { deviceClass ->
                Spacer(modifier = Modifier.height(8.dp))
                DeviceInfoChip(
                    label = "Class",
                    value = deviceClass,
                    color = Color(0xFF9C27B0)
                )
            }

            device.bluetoothName?.let { bluetoothName ->
                Spacer(modifier = Modifier.height(8.dp))
                DeviceInfoChip(
                    label = "Bluetooth Name",
                    value = bluetoothName,
                    color = Color.Green
                )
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
                userName = "JohnDoe",
                userUuid = "123e4567-e89b-12d3-a456-426614174000",
                hashId = 123456789,
                localHashId = 987654321,
                minor = 1,
                major = 2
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
                userName = "JohnDoe",
                userUuid = "123e4567-e89b-12d3-a456-426614174000",
                hashId = 123456789,
                localHashId = 987654321,
                minor = 1,
                major = 2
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
            userName = "JohnDoe",
            userUuid = "123e4567-e89b-12d3-a456-426614174000",
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
            hashId = 123456789,
            localHashId = 987654321,
            minor = 1,
            major = 2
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
            userName = "JohnDoe",
            userUuid = "123e4567-e89b-12d3-a456-426614174000",
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
            hashId = 123456789,
            localHashId = 987654321,
            minor = 1,
            major = 2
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
            userName = "JohnDoe",
            userUuid = "123e4567-e89b-12d3-a456-426614174000",
            onScanToggle = {},
            onRequestPermissions = {},
            onDismissError = {},
            hashId = 123456789,
            localHashId = 987654321,
            minor = 1,
            major = 2
        )
    }
}
