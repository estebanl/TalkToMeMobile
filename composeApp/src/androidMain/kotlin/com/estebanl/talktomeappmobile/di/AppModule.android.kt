package com.estebanl.talktomeappmobile.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBasicAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBluetoothAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBluetoothPermissions
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBluetoothScanner
import com.estebanl.talktomeappmobile.data.bluetooth.BasicAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothAdvertiser
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothPermissions
import com.estebanl.talktomeappmobile.data.bluetooth.IBluetoothScanner
import com.estebanl.talktomeappmobile.data.datastore.createDataStore
import com.estebanl.talktomeappmobile.firebase.FirebaseInitializer
import org.koin.dsl.module

fun androidModule(context: Context) = module {
    single<IBluetoothPermissions> { AndroidBluetoothPermissions(context,get()) }
    single<IBluetoothAdvertiser> { AndroidBluetoothAdvertiser(context) }
    single<IBluetoothScanner> { AndroidBluetoothScanner(context) }
    single<DataStore<Preferences>> { createDataStore(context) }
    single { FirebaseInitializer(context) }
    single<BasicAdvertiser>{AndroidBasicAdvertiser(context = context, logger = get())}
}
