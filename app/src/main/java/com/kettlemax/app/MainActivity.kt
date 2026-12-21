package com.kettlemax.app

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kettlemax.app.audio.HardwareControlAction
import com.kettlemax.app.audio.HardwareControlBus
import com.kettlemax.app.ui.KettleMaxApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KettleMaxApp()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (HardwareControlBus.captureVolumeButtons && event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    HardwareControlBus.emit(HardwareControlAction.COMPLETE_OR_SKIP)
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    HardwareControlBus.emit(HardwareControlAction.TOGGLE_PAUSE)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
