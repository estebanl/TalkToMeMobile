package com.estebanl.talktomeappmobile.di

import com.estebanl.talktomeappmobile.data.bluetooth.BluetoothManager
import com.estebanl.talktomeappmobile.data.bluetooth.IosBluetoothManager
import org.koin.dsl.module

fun iosModule() = module {
    single<BluetoothManager> { IosBluetoothManager() }
}
