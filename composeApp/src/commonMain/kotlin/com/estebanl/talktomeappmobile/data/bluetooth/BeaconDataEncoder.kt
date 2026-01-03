package com.estebanl.talktomeappmobile.data.bluetooth


object BeaconDataEncoder {

    fun encodeUserUuid(userUuid: String): Pair<Int, Int> {
        val hash = userUuid.hashCode()
        val major = (hash shr 16) and 0xFFFF
        val minor = hash and 0xFFFF
        return Pair(major, minor)
    }

    fun decodeToHash(major: Int, minor: Int): Int {
        return (major shl 16) or minor
    }

    fun isValidBeacon(major: Int, minor: Int): Boolean {
        return major in 0..65535 && minor in 0..65535
    }
}

