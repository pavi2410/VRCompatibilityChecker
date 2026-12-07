package me.pavi2410.vrcc

import android.app.ActivityManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Created by Pavitra on 08-03-2018.
 */
class PhoneInfo(context: Context) {
    private val sensorManager: SensorManager = context.getSystemService()!!
    private val activityManager: ActivityManager = context.getSystemService()!!
    private val windowManager: WindowManager = context.getSystemService()!!

    private fun isSensorAvailable(sensor: Int) = sensorManager.getSensorList(sensor).isNotEmpty()

    // Physical pixel density; not deprecated, unlike Display.getRealMetrics()
    private val dpi = context.resources.displayMetrics

    // Full display size in pixels, including system bars
    private val screenPx: Pair<Int, Int> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.maximumWindowMetrics.bounds.let { it.width() to it.height() }
        } else {
            DisplayMetrics().let {
                @Suppress("DEPRECATION")
                ContextCompat.getDisplayOrDefault(context).getRealMetrics(it)
                it.widthPixels to it.heightPixels
            }
        }

    val hasAccelerometer = isSensorAvailable(Sensor.TYPE_ACCELEROMETER)
    val hasCompass = isSensorAvailable(Sensor.TYPE_GRAVITY)
    val hasGyro = isSensorAvailable(Sensor.TYPE_GYROSCOPE)

    val screenSize: Float = run {
        val (widthPx, heightPx) = screenPx
        val wi = widthPx / dpi.xdpi // width in inches
        val hi = heightPx / dpi.ydpi // height in inches
        val diagonal = hypot(wi, hi)

        (diagonal * 10).roundToInt() / 10f
    }

    val ram: Long = with(ActivityManager.MemoryInfo()) {
        activityManager.getMemoryInfo(this)

        totalMem
    }
}