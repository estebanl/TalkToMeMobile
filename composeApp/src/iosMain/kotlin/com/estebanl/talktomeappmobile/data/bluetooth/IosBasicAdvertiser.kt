package com.estebanl.talktomeappmobile.data.bluetooth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class IosBasicAdvertiser() : BasicAdvertiser {

    override var myMessageFlow: StateFlow<String> = MutableStateFlow("")

    override fun startAdvertising() {
    }

    override fun stopAdvertising() {
    }
}