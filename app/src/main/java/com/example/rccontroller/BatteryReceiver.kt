package com.example.rccontroller

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager

class BatteryReceiver(

    private val onBatteryChanged:

        (Int, Boolean) -> Unit

) : BroadcastReceiver() {

    override fun onReceive(

        context: Context?,

        intent: Intent?

    ) {

        //--------------------------------
        // BATTERY LEVEL
        //--------------------------------

        val level = intent?.getIntExtra(

            BatteryManager.EXTRA_LEVEL,

            -1

        ) ?: -1

        //--------------------------------
        // BATTERY SCALE
        //--------------------------------

        val scale = intent?.getIntExtra(

            BatteryManager.EXTRA_SCALE,

            -1

        ) ?: -1

        //--------------------------------
        // BATTERY %
        //--------------------------------

        val batteryPercent =

            (level * 100) / scale

        //--------------------------------
        // CHARGING STATUS
        //--------------------------------

        val status = intent?.getIntExtra(

            BatteryManager.EXTRA_STATUS,

            -1

        ) ?: -1

        val isCharging =

            status == BatteryManager.BATTERY_STATUS_CHARGING

                    ||

                    status == BatteryManager.BATTERY_STATUS_FULL

        //--------------------------------
        // CALLBACK
        //--------------------------------

        onBatteryChanged(

            batteryPercent,

            isCharging
        )
    }
}