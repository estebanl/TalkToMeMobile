package com.estebanl.talktomeappmobile.data.model

data class BluetoothDevice(
    val name: String,
    val bluetoothAddress: String,
    val major: Int,
    val minor: Int,
    val userHashId: Long,
    val rssi: Int?,
    val userId: String? = null,
    val bluetoothName: String? = null,
    val deviceClass: String? = null,
    val bondState: String? = null,
    val username: String? = null,
    val proximityUUID: String? = null,
    val measuredPower: Int? = null,
    val fullName: String? = null,
    val profilePhotoUrl: String? = null,
    val description: String? = null,
    val distance: String? = null,
    val isEnriched: Boolean = false
)
