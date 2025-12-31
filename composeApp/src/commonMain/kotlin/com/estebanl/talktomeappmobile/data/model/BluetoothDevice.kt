package com.estebanl.talktomeappmobile.data.model

data class BluetoothDevice(
    val name: String?,
    val address: String,
    val rssi: Int?,
    val isPaired: Boolean = false,
    val deviceClass: String? = null,
    val bondState: String? = null,
    val username: String? = null,
    val userUuid: String? = null
)
