package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.bluetooth.BasicAdvertiser
import com.estebanl.talktomeappmobile.logging.Logger
import com.juul.kable.ExperimentalApi
import com.juul.kable.Peripheral
import com.juul.kable.PlatformAdvertisement
import com.juul.kable.Scanner
import com.juul.kable.logs.Logging
import com.juul.kable.logs.SystemLogEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import kotlin.collections.first
import kotlin.math.pow
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Composable
fun DemoScreen(viewModel: DemoViewModel = koinViewModel()) {

    val collectAsState = viewModel.uiState.collectAsState()

    Column {
        Button(onClick = { viewModel.startAdvertising() }) {
            Text(text = "Start Advertising")
        }
        Button(onClick = { viewModel.start() }) {
            Text(text = "Start")
        }

        viewModel.messageFlow.collectAsState().value.let {
            Text(text = it)
        }

        Text(text = collectAsState.value.name)
        Text(text = collectAsState.value.identifier)
        Text(text = collectAsState.value.foundAt.toString())
        for (string in collectAsState.value.ids) {
            Text(text = string)
        }
        if (collectAsState.value.peripheral != null) {
            Button(onClick = { viewModel.connect() }) {
                Text(text = "Connect")
            }
        }
        Card(modifier = Modifier.background(MaterialTheme.colorScheme.onErrorContainer)){
            Text(text = collectAsState.value.error ?: "")
        }
        Text(text = collectAsState.value.message ?: "")
    }
}

data class DemoUiState(
    val name: String = "Not Found",
    val identifier: String = "Not Found",
    val foundAt: Instant = Clock.System.now(),
    val ids: List<String> = emptyList(),
    val peripheral: Peripheral? = null,
    val error: String? = null,
    val message: String? = null
)

@OptIn(ExperimentalApi::class, ExperimentalUuidApi::class)
class DemoViewModel(private val logger: Logger, private val basicAdvertiser: BasicAdvertiser) : ViewModel() {

    private val _uiState = MutableStateFlow(DemoUiState())
    val uiState: StateFlow<DemoUiState> = _uiState.asStateFlow()
    val messageFlow = basicAdvertiser.myMessageFlow

    private val scanner = Scanner {
        filters {

        }
        logging {
            engine = SystemLogEngine
            level = Logging.Level.Events
        }
    }

    fun start() {
        startScanner()
        // connectAndChat()
    }

    suspend fun connectAndChat() {
        try {
            val scanner = Scanner()
            val advertisement = scanner.advertisements
                .filter { it.name == "BluetoothChat" }
                .first() // Get first matching advertisement

            val peripheral = Peripheral(advertisement)
            peripheral.connect()

            // Discover services and characteristics
            val services = peripheral.services.first() // Collect the list of services
            val service = services!!.first { it.serviceUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A1D") }
            val messageChar = service.characteristics.first { it.characteristicUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A3B") }

            // Read a message (if readable)
            val readValue = peripheral.read(messageChar)
            val message = readValue.decodeToString()
            _uiState.value = _uiState.value.copy(message = message)
            logger.d("Demo", "Received: $message")

            // Write a message
            val data = "Hello from central".encodeToByteArray()
            peripheral.write(messageChar, data)

            // Listen for notifications
            peripheral.observe(messageChar).collect { notificationData ->
                val notifiedMessage = notificationData.decodeToString()
                logger.d("Demo", "Notified: $notifiedMessage")
            }

            peripheral.disconnect()
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(error = e.message)
            logger.e("Demo", "Connection failed or lost: ${e.message}")
        }
    }

    fun connect() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(error = null)
                val peripheral = _uiState.value.peripheral!!
                peripheral.connect()

                val services = peripheral.services.first()!!
                val service = services.first { it.serviceUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A1D") }
                val messageChar = service.characteristics.first { it.characteristicUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A3B") }

                // Read with multiple retries and exponential backoff
                val maxRetries = 5
                var readValue: ByteArray? = null
                for (attempt in 0 until maxRetries) {
                    try {
                        readValue = peripheral.read(messageChar)
                        break // Success, exit loop
                    } catch (e: Exception) {
                        println("Read failed on attempt ${attempt + 1}: ${e.message}")
                        if (attempt < maxRetries - 1) {
                            val delayMs = (1000 * 2.0.pow(attempt)).toLong() // Exponential backoff
                            delay(delayMs)
                        } else {
                            throw e // Re-throw after max retries
                        }
                    }
                }
                val message = readValue?.decodeToString() ?: "No data received"
                println("Received: $message")

                // Rest of the code...
                peripheral.disconnect()



             /*   peripheral!!.connect()
                // Discover services and characteristics
                val services = peripheral.services.first() // Collect the list of services
                val service =
                    services!!.first { it.serviceUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A1D") }
                val messageChar =
                    service.characteristics.first { it.characteristicUuid == Uuid.parse("D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A3B") }

                // Read a message (if readable)
                val readValue = peripheral.read(messageChar)
                val message = readValue.decodeToString()
                _uiState.value = _uiState.value.copy(message = message)
                logger.d("Demo", "Received: $message")

                // Write a message
                val data = "Hello from central".encodeToByteArray()
                peripheral.write(messageChar, data)

                // Listen for notifications
                peripheral.observe(messageChar).collect { notificationData ->
                    val notifiedMessage = notificationData.decodeToString()
                    logger.d("Demo", "Notified: $notifiedMessage")
                }

                peripheral.disconnect()*/

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
                logger.e("Demo", "Connection failed or lost: ${e.message}")
            }
        }
    }

    fun startAdvertising() {
        basicAdvertiser.startAdvertising()
    }


    @OptIn(ExperimentalUuidApi::class)
    private fun startScanner() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = "", message = "", peripheral = null, ids = emptyList())
            scanner.advertisements.collect { device ->
                if ("BluetoothChat".equals(device.name, true)) {
                    onDeviceFound(device)
                } else if (device.uuids.any {
                        "D94F8C8C-9A7E-4AF5-9F51-2E4B2A6F9A1D".equals(
                            it.toString(),
                            true
                        )
                    }) {
                    onDeviceFound(device)
                } else {
                    logger.d("Demo", "Unknown device: ${device.name} ${device.identifier} ${device.uuids}")
                }
            }
        }
    }

    private fun onDeviceFound(advertisement: PlatformAdvertisement) {
        val uuids = advertisement.uuids
        logger.d("Demo", "${advertisement.name} ${advertisement.identifier} ${advertisement.uuids}")
        _uiState.value = _uiState.value.copy(
            name = "${advertisement.name}",
            identifier = "${advertisement.identifier}",
            foundAt = Clock.System.now(),
            ids = uuids.map { it.toString() },
            peripheral = Peripheral(advertisement)
        )
    }
}