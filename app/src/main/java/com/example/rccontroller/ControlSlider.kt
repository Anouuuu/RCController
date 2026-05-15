package com.example.rccontroller

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ControlSlider(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {

    Text(text = title)

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = 0f..100f
    )

    Text(text = value.toInt().toString())

    Spacer(
        modifier = Modifier.height(15.dp)
    )
}