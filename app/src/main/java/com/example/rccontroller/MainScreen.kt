package com.example.rccontroller

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rccontroller.viewmodel.RCViewModel

@Composable
fun MainScreen(
    vm: RCViewModel = viewModel()
) {

    //--------------------------------
    // CONTEXT
    //--------------------------------

    val context = LocalContext.current

    //--------------------------------
    // REAL BATTERY %
    //--------------------------------

    var batteryPercent by remember {

        mutableStateOf(0)
    }

    //--------------------------------
    // CHARGING STATUS
    //--------------------------------

    var isCharging by remember {

        mutableStateOf(false)
    }

    //--------------------------------
    // BATTERY RECEIVER
    //--------------------------------

    LaunchedEffect(Unit) {

        val batteryReceiver =

            BatteryReceiver { percent, charging ->

                batteryPercent = percent

                isCharging = charging
            }

        val intentFilter = IntentFilter(

            Intent.ACTION_BATTERY_CHANGED
        )

        context.registerReceiver(

            batteryReceiver,

            intentFilter
        )
    }

    //--------------------------------
    // JOYSTICK VALUES
    //--------------------------------

    var leftX by remember {
        mutableStateOf(0f)
    }

    var leftY by remember {
        mutableStateOf(0f)
    }

    var rightX by remember {
        mutableStateOf(0f)
    }

    var rightY by remember {
        mutableStateOf(0f)
    }

    //--------------------------------
    // BLUETOOTH
    //--------------------------------

    val bluetoothManager = remember {
        BluetoothManager()
    }

    var deviceList = remember {

        mutableStateListOf<BluetoothDevice>()
    }

    //--------------------------------
    // CONNECTION STATE
    //--------------------------------

    var isConnected by remember {

        mutableStateOf(false)
    }

    var connectedDeviceName by remember {

        mutableStateOf("NONE")
    }

    //--------------------------------
    // ARM STATE
    //--------------------------------

    var isArmed by remember {

        mutableStateOf(false)
    }

    //--------------------------------
    // LIVE DATA TRANSMISSION
    //--------------------------------

    LaunchedEffect(

        leftX,
        leftY,
        rightX,
        rightY,
        isConnected,
        isArmed

    ) {

        //--------------------------------
        // SEND ONLY WHEN:
        // CONNECTED + ARMED
        //--------------------------------

        if (

            isConnected &&
            isArmed

        ) {

            //--------------------------------
            // CREATE RC DATA
            //--------------------------------

            val rcData =

                "T:${leftY.toInt()}," +

                        "Y:${leftX.toInt()}," +

                        "P:${rightY.toInt()}," +

                        "R:${rightX.toInt()}\n"

            //--------------------------------
            // SEND DATA
            //--------------------------------

            bluetoothManager.sendData(
                rcData
            )
        }
    }

    //--------------------------------
    // MAIN UI
    //--------------------------------

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08131F))
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            //--------------------------------
            // TOP BAR
            //--------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "RC Controller",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E2A38)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Text(

                        text =

                            if (isConnected)

                                "CONNECTED"

                            else

                                "DISCONNECTED",

                        color =

                            if (isConnected)

                                Color.Green

                            else

                                Color.Red,

                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // TELEMETRY CARDS
            //--------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                //--------------------------------
                // BATTERY CARD
                //--------------------------------

                TelemetryCard(

                    title = "Battery",

                    value =

                        if (isCharging)

                            "⚡ $batteryPercent%"

                        else

                            when {

                                batteryPercent >= 80 ->

                                    "🔋 $batteryPercent%"

                                batteryPercent >= 30 ->

                                    "🪫 $batteryPercent%"

                                else ->

                                    "❗ $batteryPercent%"
                            }
                )

                //--------------------------------
                // SIGNAL CARD
                //--------------------------------

                TelemetryCard(
                    title = "Signal",

                    value =

                        if (isConnected)

                            "STRONG"

                        else

                            "NO SIGNAL"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // SCAN BUTTON
            //--------------------------------

            Button(

                onClick = {

                    //--------------------------------
                    // CHECK PERMISSION
                    //--------------------------------

                    if (

                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.S

                        &&

                        ContextCompat.checkSelfPermission(

                            context,

                            Manifest.permission
                                .BLUETOOTH_CONNECT

                        ) != PackageManager.PERMISSION_GRANTED

                    ) {

                        return@Button
                    }

                    //--------------------------------
                    // GET DEVICES
                    //--------------------------------

                    val pairedDevices =

                        bluetoothManager
                            .getPairedDevices()

                    deviceList.clear()

                    pairedDevices?.forEach {

                        deviceList.add(it)
                    }
                }

            ) {

                Text("SCAN DEVICES")
            }

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // CONNECTED DEVICE
            //--------------------------------

            Text(

                text =
                    "Connected Device : $connectedDeviceName",

                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // DEVICE LIST
            //--------------------------------

            deviceList.forEach { device ->

                Card(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),

                    onClick = {

                        //--------------------------------
                        // CHECK PERMISSION
                        //--------------------------------

                        if (

                            Build.VERSION.SDK_INT >=
                            Build.VERSION_CODES.S

                            &&

                            ContextCompat.checkSelfPermission(

                                context,

                                Manifest.permission
                                    .BLUETOOTH_CONNECT

                            ) != PackageManager.PERMISSION_GRANTED

                        ) {

                            return@Card
                        }

                        //--------------------------------
                        // CONNECT TO DEVICE
                        //--------------------------------

                        isConnected =

                            bluetoothManager.connect(device)

                        //--------------------------------
                        // SAVE DEVICE NAME
                        //--------------------------------

                        if (isConnected) {

                            connectedDeviceName =

                                device.name
                                    ?: "UNKNOWN"
                        }
                    },

                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E2A38)
                    ),

                    shape = RoundedCornerShape(15.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {

                        Text(
                            text =
                                device.name
                                    ?: "Unknown Device",

                            color = Color.White,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = device.address,

                            color = Color.LightGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // JOYSTICKS
            //--------------------------------

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceEvenly
            ) {

                //--------------------------------
                // LEFT JOYSTICK
                //--------------------------------

                JoystickView(
                    title = "Throttle / Yaw"
                ) { x, y ->

                    leftX = x
                    leftY = y
                }

                //--------------------------------
                // RIGHT JOYSTICK
                //--------------------------------

                JoystickView(
                    title = "Pitch / Roll"
                ) { x, y ->

                    rightX = x
                    rightY = y
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            //--------------------------------
            // LIVE RC VALUES
            //--------------------------------

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E2A38)
                ),

                shape = RoundedCornerShape(20.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text =
                            "Throttle : ${leftY.toInt()}",
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Yaw : ${leftX.toInt()}",
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Pitch : ${rightY.toInt()}",
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Roll : ${rightX.toInt()}",
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    HorizontalDivider()

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    Text(

                        text =

                            "LIVE DATA:\n" +

                                    "T:${leftY.toInt()}," +

                                    "Y:${leftX.toInt()}," +

                                    "P:${rightY.toInt()}," +

                                    "R:${rightX.toInt()}",

                        color = Color.Cyan,

                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            //--------------------------------
            // BUTTONS
            //--------------------------------

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(20.dp)
            ) {

                //--------------------------------
                // ARM BUTTON
                //--------------------------------

                Button(

                    onClick = {

                        //--------------------------------
                        // TOGGLE ARM
                        //--------------------------------

                        isArmed = !isArmed

                        //--------------------------------
                        // SEND BLUETOOTH COMMAND
                        //--------------------------------

                        if (isConnected) {

                            if (isArmed) {

                                bluetoothManager
                                    .sendData("ARM\n")

                            } else {

                                bluetoothManager
                                    .sendData("DISARM\n")
                            }
                        }
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor =

                            if (isArmed)

                                Color.Green

                            else

                                Color.Red
                    ),

                    shape = RoundedCornerShape(15.dp)

                ) {

                    Text(

                        text =

                            if (isArmed)

                                "ARMED"

                            else

                                "ARM"
                    )
                }

                //--------------------------------
                // RESET BUTTON
                //--------------------------------

                Button(

                    onClick = {

                        //--------------------------------
                        // RESET VALUES
                        //--------------------------------

                        leftX = 0f
                        leftY = 0f

                        rightX = 0f
                        rightY = 0f

                        //--------------------------------
                        // RESET ARM
                        //--------------------------------

                        isArmed = false

                        //--------------------------------
                        // SEND RESET COMMAND
                        //--------------------------------

                        if (isConnected) {

                            bluetoothManager
                                .sendData("RESET\n")
                        }

                        //--------------------------------
                        // VIEWMODEL RESET
                        //--------------------------------

                        vm.reset()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00C853)
                    ),

                    shape = RoundedCornerShape(15.dp)

                ) {

                    Text("RESET")
                }
            }
        }
    }
}