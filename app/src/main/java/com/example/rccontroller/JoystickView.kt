package com.example.rccontroller

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
fun JoystickView(

    title: String,

    onValueChanged: (Float, Float) -> Unit

) {

    var knobPosition by remember {

        mutableStateOf(Offset.Zero)
    }

    Column(

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = title,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(

            modifier = Modifier
                .size(220.dp)

                .pointerInput(Unit) {

                    detectDragGestures(

                        onDragEnd = {

                            knobPosition = Offset.Zero

                            onValueChanged(0f, 0f)
                        }

                    ) { change, dragAmount ->

                        change.consume()

                        val newOffset = Offset(

                            knobPosition.x + dragAmount.x,

                            knobPosition.y + dragAmount.y
                        )

                        val distance = sqrt(

                            newOffset.x * newOffset.x +

                                    newOffset.y * newOffset.y
                        )

                        val maxRadius = 200f

                        knobPosition =
                            if (distance <= maxRadius) {

                                newOffset

                            } else {

                                val ratio =
                                    maxRadius / distance

                                Offset(
                                    newOffset.x * ratio,
                                    newOffset.y * ratio
                                )
                            }

                        //--------------------------------
                        // Convert To Percentage
                        //--------------------------------

                        val xPercent =
                            (knobPosition.x / maxRadius) * 100

                        val yPercent =
                            (-knobPosition.y / maxRadius) * 100

                        onValueChanged(
                            xPercent,
                            yPercent
                        )
                    }
                }

        ) {

            //--------------------------------
            // Outer Circle
            //--------------------------------

            drawCircle(
                color = Color.DarkGray,
                radius = size.minDimension / 2
            )

            //--------------------------------
            // Inner Knob
            //--------------------------------

            drawCircle(
                color = Color.Cyan,
                radius = 60f,
                center = center + knobPosition
            )
        }
    }
}