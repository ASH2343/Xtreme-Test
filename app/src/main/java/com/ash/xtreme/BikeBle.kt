package com.ash.xtreme

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

/**
 * Holds the Bluetooth connection to the bike outside any screen, so it stays
 * connected while you move between Home, Ride, Garage, Navigation and More.
 */
object BikeBle {
    var status by mutableStateOf("Not connected")
        private set
    var connected by mutableStateOf(false)
        private set
    var connecting by mutableStateOf(false)
        private set
    var deviceName by mutableStateOf<String?>(null)
        private set
    var address by mutableStateOf<String?>(null)
        private set
    val services = mutableStateListOf<String>()

    private var gatt: BluetoothGatt? = null
    private var appContext: Context? = null
    private val main = Handler(Looper.getMainLooper())

    private fun canConnect(context: Context) =
        Build.VERSION.SDK_INT < 31 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    private fun startKeepAlive(app: Context, label: String) {
        try {
            ContextCompat.startForegroundService(app, Intent(app, BikeService::class.java).putExtra(BikeService.EXTRA_NAME, label))
        } catch (_: Exception) { }
    }

    private fun stopKeepAlive() {
        val app = appContext ?: return
        try { app.stopService(Intent(app, BikeService::class.java)) } catch (_: Exception) { }
    }

    private fun cleanup(g: BluetoothGatt) {
        stopKeepAlive()
        try { g.close() } catch (_: Exception) { }
        if (gatt === g) gatt = null
        connected = false
        connecting = false
        deviceName = null
        address = null
        services.clear()
    }

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, statusCode: Int, newState: Int) {
            main.post {
                if (g !== gatt) {
                    try { g.close() } catch (_: Exception) { }
                    return@post
                }
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    connected = true
                    connecting = false
                    status = "Connected · discovering services"
                    try { g.discoverServices() } catch (_: SecurityException) { status = "Connected · Bluetooth permission missing" }
                } else {
                    status = if (statusCode == BluetoothGatt.GATT_SUCCESS) "Disconnected" else "Disconnected (code $statusCode)"
                    cleanup(g)
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, statusCode: Int) {
            main.post {
                if (g !== gatt) return@post
                services.clear()
                if (statusCode != BluetoothGatt.GATT_SUCCESS) {
                    status = "Connected · service discovery failed (code $statusCode)"
                    return@post
                }
                var characteristicCount = 0
                g.services.forEach { service ->
                    services.add("SERVICE: ${service.uuid}")
                    service.characteristics.forEach { characteristic ->
                        characteristicCount++
                        val p = characteristic.properties
                        val supported = mutableListOf<String>()
                        if (p and BluetoothGattCharacteristic.PROPERTY_READ != 0) supported.add("READ")
                        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE != 0) supported.add("WRITE")
                        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) supported.add("WRITE WITHOUT RESPONSE")
                        if (p and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0) supported.add("NOTIFY")
                        if (p and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0) supported.add("INDICATE")
                        services.add("CHARACTERISTIC: ${characteristic.uuid} | " + supported.joinToString(", ").ifEmpty { "NO SUPPORTED PROPERTIES" })
                    }
                }
                status = "Connected · ${g.services.size} services · $characteristicCount characteristics"
            }
        }
    }

    fun connect(context: Context, device: BluetoothDevice, label: String) {
        val app = context.applicationContext
        appContext = app
        if (!canConnect(app)) { status = "Allow Nearby devices permission first."; return }
        try {
            gatt?.let { old -> try { old.disconnect(); old.close() } catch (_: Exception) { } }
            gatt = null
            services.clear()
            connected = false
            deviceName = label
            address = device.address
            connecting = true
            status = "Connecting…"
            gatt = device.connectGatt(app, false, callback, BluetoothDevice.TRANSPORT_LE)
            startKeepAlive(app, label)
        } catch (_: SecurityException) {
            connecting = false
            deviceName = null
            address = null
            status = "Bluetooth connect permission missing."
        }
    }

    fun disconnect() {
        val g = gatt ?: return
        status = "Disconnecting…"
        try { g.disconnect() } catch (_: SecurityException) { status = "Disconnected"; cleanup(g); return }
        // If Android never reports the disconnect, make sure we still clean up.
        main.postDelayed({ if (gatt === g) { status = "Disconnected"; cleanup(g) } }, 2000)
    }
}
