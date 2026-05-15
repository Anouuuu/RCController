package com.example.rccontroller

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {

    //--------------------------------
    // ON CREATE
    //--------------------------------

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        //--------------------------------
        // REQUEST BLUETOOTH PERMISSIONS
        //--------------------------------

        requestBluetoothPermissions()

        //--------------------------------
        // UI
        //--------------------------------

        setContent {

            MaterialTheme {

                MainScreen()
            }
        }
    }

    //--------------------------------
    // REQUEST PERMISSIONS
    //--------------------------------

    private fun requestBluetoothPermissions() {

        //--------------------------------
        // ANDROID 12+
        //--------------------------------

        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.S
        ) {

            if (

                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                )

                != PackageManager.PERMISSION_GRANTED

                ||

                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_SCAN
                )

                != PackageManager.PERMISSION_GRANTED

            ) {

                ActivityCompat.requestPermissions(

                    this,

                    arrayOf(

                        Manifest.permission.BLUETOOTH_CONNECT,

                        Manifest.permission.BLUETOOTH_SCAN

                    ),

                    1
                )
            }
        }
    }
}