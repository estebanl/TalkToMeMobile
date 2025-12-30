package com.estebanl.talktomeappmobile.di

import android.content.Context
import com.estebanl.talktomeappmobile.data.bluetooth.AndroidBluetoothManager
import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import org.koin.dsl.module

fun androidModule(context: Context) = module {
    single<BluetoothManager> { AndroidBluetoothManager(context) }
}
