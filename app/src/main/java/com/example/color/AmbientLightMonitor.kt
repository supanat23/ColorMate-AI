package com.example.color

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AmbientLightReading

/**
 * Observes the device's hardware Ambient Light Sensor (Sensor.TYPE_LIGHT) while active
 * and automatically unregisters on lifecycle pause/dispose. Gracefully handles devices
 * and emulators without a hardware light sensor.
 */
@Composable
fun rememberAmbientLightReading(
    onLuxUpdated: (Float?) -> Unit = {}
): AmbientLightReading {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var reading by remember {
        mutableStateOf(ColorCalibrationEngine.classifyAmbientLux(null))
    }

    DisposableEffect(context, lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

        if (sensorManager == null || lightSensor == null) {
            reading = ColorCalibrationEngine.classifyAmbientLux(null)
            onLuxUpdated(null)
            return@DisposableEffect onDispose {}
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val lux = event?.values?.firstOrNull() ?: return
                reading = ColorCalibrationEngine.classifyAmbientLux(lux)
                onLuxUpdated(lux)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            runCatching {
                sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        fun unregister() {
            runCatching {
                sensorManager.unregisterListener(listener)
            }
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            register()
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    return reading
}
