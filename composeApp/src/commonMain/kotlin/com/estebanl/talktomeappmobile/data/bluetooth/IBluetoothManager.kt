package com.estebanl.talktomeappmobile.data.bluetooth

internal interface IBluetoothManager {

    companion object Companion {
        const val IBEACON_UUID = "E2C56DB5-DFFB-48D2-B060-D0F5A71096E0"
        const val IBEACON_IDENTIFIER = "com.talktome.beacon"

        fun isTalkToMeBeacon(deviceId: String?): Boolean {
            return IBEACON_UUID.equals(deviceId, ignoreCase = true)
        }
    }
}
