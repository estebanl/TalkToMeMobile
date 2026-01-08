package com.estebanl.talktomeappmobile.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBluetoothManager
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.datastore.createDataStore
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import org.koin.dsl.module

fun androidModule(context: Context) = module {
    single<BluetoothManager> { AndroidBluetoothManager(context) }
    single<DataStore<Preferences>> { createDataStore(context) }
    single { FirebaseInitializer(context) }
}
