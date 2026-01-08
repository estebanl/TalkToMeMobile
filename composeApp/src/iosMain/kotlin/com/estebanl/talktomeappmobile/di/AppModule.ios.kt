package com.estebanl.talktomeappmobile.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.bluetooth.IosBluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.createDataStore
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import org.koin.dsl.module

fun iosModule() = module {
    single<BluetoothManager> { IosBluetoothManager() }
    single<DataStore<Preferences>> { createDataStore() }
    single { FirebaseInitializer() }
}
