package com.estebanl.talktomeappmobile.data.bluetooth

import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.altbeacon.beacon.Beacon
import org.altbeacon.beacon.BeaconParser
import org.altbeacon.beacon.BeaconTransmitter

class AndroidBluetoothAdvertiser(private val context: Context) : IBluetoothAdvertiser {

    companion object {
        private const val TAG = "AndroidBluetoothAdvertiser"
    }

    private val _isAdvertising = MutableStateFlow(false)
    override val isAdvertising: StateFlow<Boolean> = _isAdvertising
    private val beaconParser = BeaconParser().setBeaconLayout("m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24")
    private var beaconTransmitter: BeaconTransmitter = BeaconTransmitter(context, beaconParser)

    override fun startAdvertising(userId: String) {
        if (isAdvertising.value){
            Log.e(TAG, "Already advertising")
            return
        }

        Log.d(TAG, "Starting iBeacon advertising for user: $userId")

        val (major, minor) = BeaconDataEncoder.encodeUserUuid(userId)

        val beacon = Beacon.Builder()
            .setBluetoothName("TalkToMe User")
            .setId1(IBluetoothManager.IBEACON_UUID)
            .setId2(major.toString())
            .setId3(minor.toString())
            .setManufacturer(0x004C) // Apple Inc.
            .setTxPower(-59)
            .setDataFields(listOf(0L))
            .build()

        beaconTransmitter.startAdvertising(beacon, object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
                Log.d(TAG, "iBeacon advertising started successfully")
                Log.d(TAG, "UUID: ${IBluetoothManager.IBEACON_UUID}, Major: $major, Minor: $minor")
                _isAdvertising.value = true
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e(TAG, "iBeacon advertising failed: $errorCode")
                _isAdvertising.value = false
            }
        })
    }

    override fun stopAdvertising() {
        Log.d(TAG, "Stopping iBeacon advertising")
        beaconTransmitter.stopAdvertising()
        _isAdvertising.value = false
    }
}