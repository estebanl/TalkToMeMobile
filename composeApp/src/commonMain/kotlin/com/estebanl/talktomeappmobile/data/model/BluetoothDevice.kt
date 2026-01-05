package com.estebanl.talktomeappmobile.data.model

data class BluetoothDevice(
    val name: String?,
    val bluetoothAddress: String,
    val rssi: Int?,
    val bluetoothName: String? = null,
    val isPaired: Boolean = false,
    val deviceClass: String? = null,
    val bondState: String? = null,
    val username: String? = null,
    val userUuid: String? = null,
    val major: Int? = null,
    val minor: Int? = null,
    val proximityUUID: String? = null,
    val measuredPower: Int? = null,
    val fullName: String? = null,
    val profilePhoto: String? = null,
    val description: String? = null,
    val distance: String? = null,
    val isEnriched: Boolean = false
)
