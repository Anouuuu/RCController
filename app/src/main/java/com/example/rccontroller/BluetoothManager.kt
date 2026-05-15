package com.example.rccontroller

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.OutputStream
import java.util.UUID

class BluetoothManager {

    //--------------------------------
    // BLUETOOTH ADAPTER
    //--------------------------------

    private val bluetoothAdapter:

            BluetoothAdapter? =

        BluetoothAdapter.getDefaultAdapter()

    //--------------------------------
    // SOCKET
    //--------------------------------

    private var socket:

            BluetoothSocket? = null

    //--------------------------------
    // OUTPUT STREAM
    //--------------------------------

    private var outputStream:

            OutputStream? = null

    //--------------------------------
    // CHECK BLUETOOTH
    //--------------------------------

    fun isBluetoothEnabled(): Boolean {

        return bluetoothAdapter?.isEnabled == true
    }

    //--------------------------------
    // GET PAIRED DEVICES
    //--------------------------------

    @SuppressLint("MissingPermission")
    fun getPairedDevices():

            Set<BluetoothDevice>? {

        return bluetoothAdapter?.bondedDevices
    }

    //--------------------------------
    // CONNECT TO DEVICE
    //--------------------------------

    @SuppressLint("MissingPermission")
    fun connect(

        device: BluetoothDevice

    ): Boolean {

        return try {

            //--------------------------------
            // UUID
            //--------------------------------

            val uuid = UUID.fromString(

                "00001101-0000-1000-8000-00805F9B34FB"
            )

            //--------------------------------
            // CREATE SOCKET
            //--------------------------------

            socket =

                device.createRfcommSocketToServiceRecord(
                    uuid
                )

            //--------------------------------
            // CONNECT
            //--------------------------------

            socket?.connect()

            //--------------------------------
            // OUTPUT STREAM
            //--------------------------------

            outputStream =
                socket?.outputStream

            true

        } catch (e: Exception) {

            e.printStackTrace()

            false
        }
    }

    //--------------------------------
    // SEND DATA
    //--------------------------------

    fun sendData(

        data: String

    ) {

        try {

            outputStream?.write(
                data.toByteArray()
            )

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }

    //--------------------------------
    // DISCONNECT
    //--------------------------------

    fun disconnect() {

        try {

            socket?.close()

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }
}