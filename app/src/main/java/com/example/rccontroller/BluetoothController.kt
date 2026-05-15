package com.example.rccontroller.bluetooth

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.OutputStream
import java.util.UUID

class BluetoothController {

    private var socket: BluetoothSocket? = null
    private var output: OutputStream? = null

    fun connect(device: BluetoothDevice): Boolean {

        return try {

            val uuid = UUID.fromString(
                "00001101-0000-1000-8000-00805F9B34FB"
            )

            socket = device.createRfcommSocketToServiceRecord(uuid)

            socket?.connect()

            output = socket?.outputStream

            true

        } catch (e: Exception) {
            false
        }
    }

    fun send(data: String) {
        output?.write(data.toByteArray())
    }

    fun disconnect() {
        socket?.close()
    }
}