package com.kettlemax.app.audio

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class HardwareControlAction {
    COMPLETE_OR_SKIP,
    TOGGLE_PAUSE
}

/**
 * Lightweight bridge allowing foreground Activity hardware volume keys (including Shokz Bluetooth
 * headset volume buttons) to control the Workout Player hands-free without touching the screen.
 */
object HardwareControlBus {
    @Volatile
    var captureVolumeButtons: Boolean = false

    private val _actions = MutableSharedFlow<HardwareControlAction>(extraBufferCapacity = 4)
    val actions: SharedFlow<HardwareControlAction> = _actions.asSharedFlow()

    fun emit(action: HardwareControlAction) {
        _actions.tryEmit(action)
    }
}
