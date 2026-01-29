package com.estebanl.talktomeappmobile.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.estebanl.talktomeappmobile.data.bluetooth.BasicAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.CustomPeripheralDelegate
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothPermissions
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothScanner
import com.estebanl.talktomeappmobile.data.bluetooth.IOSBluetoothAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.IOSBluetoothPermissions
import com.estebanl.talktomeappmobile.data.bluetooth.IOSBluetoothScanner
import com.estebanl.talktomeappmobile.data.bluetooth.IosBasicAdvertiser
import com.estebanl.talktomeappmobile.data.datastore.createDataStore
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import org.koin.dsl.module
import platform.CoreBluetooth.CBPeripheralManager
import platform.CoreBluetooth.CBPeripheralManagerOptionRestoreIdentifierKey
import platform.CoreLocation.CLLocationManager

fun iosModule() = module {
    val locationManager = CLLocationManager()
    val peripheralDelegate = CustomPeripheralDelegate()
    val peripheralManager = CBPeripheralManager(peripheralDelegate, null,
        options = mapOf(CBPeripheralManagerOptionRestoreIdentifierKey to "com.talktome.peripheral"))
    single<IBluetoothPermissions> { IOSBluetoothPermissions(locationManager,peripheralDelegate) }
    single<IBluetoothAdvertiser> { IOSBluetoothAdvertiser(peripheralManager,peripheralDelegate) }
    single<IBluetoothScanner> { IOSBluetoothScanner(locationManager) }
    single<DataStore<Preferences>> { createDataStore() }
    single { FirebaseInitializer() }
    single<BasicAdvertiser> { IosBasicAdvertiser() }
}
