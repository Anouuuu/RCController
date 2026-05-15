package com.example.rccontroller.viewmodel

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class RCViewModel : ViewModel() {

    val throttle = mutableFloatStateOf(0f)

    val yaw = mutableFloatStateOf(0f)

    val pitch = mutableFloatStateOf(0f)

    val roll = mutableFloatStateOf(0f)

    fun reset() {

        throttle.value = 0f
        yaw.value = 0f
        pitch.value = 0f
        roll.value = 0f
    }
}