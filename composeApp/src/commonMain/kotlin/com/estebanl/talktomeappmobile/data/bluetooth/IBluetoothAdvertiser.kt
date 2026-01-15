package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface IBluetoothAdvertiser {
    val isAdvertising: StateFlow<Boolean>
    fun startAdvertising(userId: String)
    fun stopAdvertising()
}