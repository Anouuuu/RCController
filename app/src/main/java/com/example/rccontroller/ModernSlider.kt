package com.example.rccontroller

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ModernSlider(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = value.toInt().toString(),
                color = Color.Cyan
            )
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..100f
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}