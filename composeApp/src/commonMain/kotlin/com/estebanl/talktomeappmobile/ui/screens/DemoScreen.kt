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
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothManager
import com.estebanl.talktomeappmobile.logging.Logger
import com.juul.kable.ExperimentalApi
import com.juul.kable.Filter
import com.juul.kable.Peripheral
import com.juul.kable.PlatformAdvertisement
import com.juul.kable.Scanner
import com.juul.kable.logs.Logging
import com.juul.kable.logs.SystemLogEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Composable
fun DemoScreen(viewModel: DemoViewModel = koinViewModel()) {

    val collectAsState = viewModel.uiState.collectAsState()

    Column {
        Button(onClick = { viewModel.start() }) {
            Text(text = "Start")
        }
        
        Button(onClick = { viewModel.stop() }) {
            Text(text = "Stop")
        }

        viewModel.messageFlow.collectAsState().value.let {
            Text(text = it)
        }

        Text(text = collectAsState.value.name)
        Text(text = collectAsState.value.identifier)
        Text(text = collectAsState.value.localDateTime.format(LocalDateTime.Formats.ISO))
        Text(text = collectAsState.value.minutesSinceLastFound.toString())
        for (string in collectAsState.value.ids) {
            Text(text = string)
        }
        if (collectAsState.value.peripheral != null) {
            Button(onClick = {  }) {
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
) {
    val localDateTime = foundAt.toLocalDateTime(TimeZone.currentSystemDefault())
    val minutesSinceLastFound: Long = (Clock.System.now() - foundAt).inWholeMinutes
}

@OptIn(ExperimentalApi::class, ExperimentalUuidApi::class)
class DemoViewModel(private val logger: Logger, private val basicAdvertiser: BasicAdvertiser) : ViewModel() {

    private val _uiState = MutableStateFlow(DemoUiState())
    val uiState: StateFlow<DemoUiState> = _uiState.asStateFlow()
    val messageFlow = basicAdvertiser.myMessageFlow
    
    private var scanningJob: kotlinx.coroutines.Job? = null

    private val scanner = Scanner {
        filters {
            match {
                //services = listOf(Uuid.parse(IBluetoothManager.IBEACON_UUID))
            }
            match {
                //name = Filter.Name.Prefix("TalkToMe")
            }
        }
        logging {
            engine = SystemLogEngine
            level = Logging.Level.Events
        }
    }

    fun start() {
        startScanner()
    }
    
    fun stop() {
        stopScanner()
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun startScanner() {
        // Cancel any existing scanning job
        scanningJob?.cancel()
        
        scanningJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = "", message = "", peripheral = null, ids = emptyList())
            try {
                scanner.advertisements.collect { device ->
                    if ("TalkToMe".equals(device.name, true)) {
                        onDeviceFound(device)
                    } else if (device.uuids.any { IBluetoothManager.isTalkToMeBeacon(it.toString()) }) {
                        onDeviceFound(device)
                    } else {
                        logger.d("Demo", "Unknown device: ${device.name} ${device.identifier} ${device.uuids}")
                    }
                }
            } catch (e: Exception) {
                logger.e("Demo", "Scanning error", e)
                _uiState.value = _uiState.value.copy(error = "Scanning error: ${e.message}")
            }
        }
    }
    
    private fun stopScanner() {
        scanningJob?.cancel()
        scanningJob = null
        _uiState.value = _uiState.value.copy(message = "Scanning stopped")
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
    
    override fun onCleared() {
        super.onCleared()
        stopScanner()
    }
}