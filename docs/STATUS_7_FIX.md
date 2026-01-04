# Status 7 (GATT_INVALID_HANDLE) Error - Fix

## The Problem

After fixing the Status 133 error, a new issue appeared: **Status 7 (GATT_INVALID_HANDLE)** when trying to read the characteristic.

Additionally, when looking at the discovered services on the Android scanner, **our custom service UUID was missing entirely**, showing only generic iOS services.

The logs showed:
```
D/BluetoothManager: Services discovered for 4E:E4:88:C4:FA:51: status=0
D/BluetoothManager: Service: 00001800-0000-1000-8000-00805f9b34fb (Generic Access)
D/BluetoothManager: Service: 00001801-0000-1000-8000-00805f9b34fb (Generic Attribute)
D/BluetoothManager: Service: 0000180a-0000-1000-8000-00805f9b34fb (Device Information)
// BUT NOT: 6e400001-b5a3-f393-e0a9-e50e24dcca9e (Our Service) ❌

D/BluetoothManager: Reading characteristic from 4E:E4:88:C4:FA:51
D/BluetoothManager: Characteristic read (deprecated) for 4E:E4:88:C4:FA:51: status=7
E/BluetoothManager: Characteristic read failed for 4E:E4:88:C4:FA:51 with status: 7
```

## What Status 7 Means

**GATT_INVALID_HANDLE (7)**: The characteristic handle is not valid or the characteristic is not readable at this time. This typically happens when:
1. The characteristic exists but the GATT server isn't ready
2. There's a timing issue between service discovery and characteristic read
3. The service hasn't been fully added on the advertising device

## Root Causes

### 1. Advertising Started Too Early (Both Android and iOS)
**Android:** The code was starting advertising immediately after calling `addService()`, but this is an asynchronous operation. The service might not be fully registered when clients try to connect.

**iOS:** Same issue! The iOS implementation was calling `peripheral.startAdvertising()` immediately after `peripheral.addService()`. On iOS, `addService()` is also asynchronous, and the service isn't available until the `peripheralManager:didAddService:error:` callback is called.

**Result:** Clients would discover the device via advertising, connect, but the service wouldn't be in the GATT server's service list yet.

### 2. No Delay Between Service Discovery and Read (Android)
After discovering services, the code immediately tried to read the characteristic. On some devices, there needs to be a small delay to ensure the GATT server is ready.

### 3. Missing Service Added Callbacks (Both Platforms)
- **Android:** The GATT server callback didn't have an `onServiceAdded` handler
- **iOS:** The peripheral manager delegate didn't implement `peripheralManager:didAddService:error:`

Without these callbacks, we had no way to know when the service was actually ready to be advertised.

## The Fixes

### Fix 1: Wait for Service to be Added (Both Platforms)

#### Android

**Before:**
```kotlin
gattServer?.addService(service)
Log.d("BluetoothManager", "Add service result: $addServiceResult")

// Immediately start advertising
val advertiser = bluetoothAdapter?.bluetoothLeAdvertiser
advertiser.startAdvertising(settings, data, advertiseCallback)
```

**After:**
```kotlin
gattServer = manager.openGattServer(context, object : BluetoothGattServerCallback() {
    override fun onServiceAdded(status: Int, service: BluetoothGattService?) {
        Log.d("BluetoothManager", "Service added: status=$status, uuid=${service?.uuid}")
        if (status == BluetoothGatt.GATT_SUCCESS) {
            // Only start advertising AFTER service is successfully added
            startBleAdvertising()
        } else {
            Log.e("BluetoothManager", "Failed to add service: status=$status")
        }
    }
    
    override fun onCharacteristicReadRequest(...) {
        // Handle read requests
    }
})

// Add service (advertising starts in callback)
gattServer?.addService(service)
```

#### iOS

**Before:**
```kotlin
override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
    if (peripheral.state == CBManagerStatePoweredOn) {
        val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
        // ... create service and characteristic ...
        
        peripheral.addService(service)
        
        // Immediately start advertising ❌
        peripheral.startAdvertising(mapOf(CBAdvertisementDataServiceUUIDsKey to listOf(serviceUUID)))
    }
}
```

**After:**
```kotlin
override fun peripheralManagerDidUpdateState(peripheral: CBPeripheralManager) {
    if (peripheral.state == CBManagerStatePoweredOn) {
        val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
        // ... create service and characteristic ...
        
        // Add service (advertising starts in callback) ✅
        peripheral.addService(service)
    }
}

override fun peripheralManager(peripheral: CBPeripheralManager, didAddService: CBService, error: NSError?) {
    if (error != null) {
        println("Error adding service: ${error.localizedDescription}")
        return
    }
    
    println("Service added successfully: ${didAddService.UUID.UUIDString}")
    
    // Start advertising AFTER service is successfully added ✅
    val serviceUUID = CBUUID.UUIDWithString(BluetoothManager.SERVICE_UUID)
    peripheral.startAdvertising(mapOf(CBAdvertisementDataServiceUUIDsKey to listOf(serviceUUID)))
    println("Started advertising service: ${serviceUUID.UUIDString}")
}
```

### Fix 2: Add Delay Before Reading Characteristic

**Before:**
```kotlin
override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
    val characteristic = service?.getCharacteristic(...)
    if (characteristic != null) {
        gatt.readCharacteristic(characteristic) // Immediate read
    }
}
```

**After:**
```kotlin
override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
    val characteristic = service?.getCharacteristic(...)
    if (characteristic != null) {
        // Add 100ms delay to ensure GATT server is ready
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val readResult = gatt.readCharacteristic(characteristic)
            Log.d("BluetoothManager", "Read characteristic result: $readResult")
        }, 100)
    }
}
```

### Fix 3: Enhanced Debugging

Added comprehensive logging to see exactly what's happening:

```kotlin
override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
    // Log all discovered services
    gatt?.services?.forEach { service ->
        Log.d("BluetoothManager", "Service: ${service.uuid}")
        service.characteristics.forEach { char ->
            Log.d("BluetoothManager", "  Characteristic: ${char.uuid}, properties: ${char.properties}")
        }
    }
    
    // Verify the characteristic exists before reading
    val characteristic = service?.getCharacteristic(...)
    if (characteristic != null) {
        Log.d("BluetoothManager", "Found characteristic, properties: ${characteristic.properties}")
        // Read with delay...
    } else {
        Log.e("BluetoothManager", "Characteristic not found")
    }
}
```

### Fix 4: Better Read Request Handling

Enhanced the GATT server callback to handle offsets properly:

```kotlin
override fun onCharacteristicReadRequest(
    device: BluetoothDevice?,
    requestId: Int,
    offset: Int,
    characteristic: BluetoothGattCharacteristic?
) {
    Log.d("BluetoothManager", "Characteristic read request from ${device?.address}, offset=$offset")
    if (characteristic?.uuid == UUID.fromString(BluetoothManager.CHARACTERISTIC_UUID)) {
        val value = "$username|$userUuid".toByteArray(Charset.forName("UTF-8"))
        gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
        Log.d("BluetoothManager", "Sent data: $username|$userUuid to ${device?.address}")
    } else {
        Log.e("BluetoothManager", "Wrong characteristic UUID: ${characteristic?.uuid}")
        gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_FAILURE, offset, null)
    }
}
```

## Expected Behavior After Fix

### Before:
```
D/BluetoothManager: Services discovered for XX:XX:XX:XX:XX:XX: status=0
D/BluetoothManager: Reading characteristic from XX:XX:XX:XX:XX:XX
D/BluetoothManager: Characteristic read (deprecated): status=7  ❌
E/BluetoothManager: Characteristic read failed: status: 7  ❌
```

### After:
```
D/BluetoothManager: Service added: status=0, uuid=6e400001-...  ✅
D/BluetoothManager: Starting BLE advertising  ✅
D/BluetoothManager: Advertising started successfully  ✅
D/BluetoothManager: Services discovered for XX:XX:XX:XX:XX:XX: status=0  ✅
D/BluetoothManager: Service: 6e400001-b5a3-f393-e0a9-e50e24dcca9e  ✅
D/BluetoothManager:   Characteristic: 6e400002-b5a3-f393-e0a9-e50e24dcca9e, properties: 2  ✅
D/BluetoothManager: Found characteristic, properties: 2  ✅
D/BluetoothManager: Reading characteristic from XX:XX:XX:XX:XX:XX  ✅
D/BluetoothManager: Read characteristic result: true  ✅
D/BluetoothManager: Characteristic read request from XX:XX:XX:XX:XX:XX, offset=0  ✅
D/BluetoothManager: Sent data: username|uuid to XX:XX:XX:XX:XX:XX  ✅
D/BluetoothManager: Characteristic read (deprecated): status=0  ✅
D/BluetoothManager: Read value from XX:XX:XX:XX:XX:XX: username|uuid  ✅
D/BluetoothManager: Added device: username (XX:XX:XX:XX:XX:XX)  ✅
```

## Why These Fixes Work

### 1. Service Ready Before Advertising
By waiting for `onServiceAdded` callback, we ensure the GATT service is fully registered and ready to handle read requests before we start advertising. This prevents clients from connecting before the service is ready.

### 2. Delay Allows Server to Stabilize
The 100ms delay after service discovery gives the GATT server time to be fully ready to handle read requests. This is especially important on devices with slower Bluetooth stacks.

### 3. Better Error Detection
The enhanced logging lets us see exactly what services and characteristics are available, making it easier to debug any remaining issues.

## Testing

To verify the fix worked, look for these logs:

1. **Service added successfully:**
   ```
   D/BluetoothManager: Service added: status=0
   ```

2. **Advertising started after service added:**
   ```
   D/BluetoothManager: Starting BLE advertising
   D/BluetoothManager: Advertising started successfully
   ```

3. **Characteristic found and read successfully:**
   ```
   D/BluetoothManager: Found characteristic on XX:XX:XX:XX:XX:XX, properties: 2
   D/BluetoothManager: Read characteristic result: true
   ```

4. **GATT server received and responded to read request:**
   ```
   D/BluetoothManager: Characteristic read request from XX:XX:XX:XX:XX:XX
   D/BluetoothManager: Sent data: username|uuid to XX:XX:XX:XX:XX:XX
   ```

5. **Client received data successfully:**
   ```
   D/BluetoothManager: Characteristic read (deprecated): status=0
   D/BluetoothManager: Read value from XX:XX:XX:XX:XX:XX: username|uuid
   D/BluetoothManager: Added device: username (XX:XX:XX:XX:XX:XX)
   ```

## Summary

The status 7 error was caused by timing issues in the GATT setup on **both Android and iOS**:
- **Problem 1**: Advertising started before service was ready (both platforms)
- **Problem 2**: Characteristic read happened too quickly after service discovery (Android)

Both have been fixed by:
- **Solution 1**: Using service added callbacks (`onServiceAdded` on Android, `peripheralManager:didAddService:error:` on iOS) to start advertising only when ready
- **Solution 2**: Adding a 100ms delay before reading the characteristic (Android)

The device discovery should now work reliably on both Android and iOS! 🎉

