package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface BasicAdvertiser {
    var myMessageFlow: StateFlow<String>
    fun startAdvertising()
    fun stopAdvertising()
}