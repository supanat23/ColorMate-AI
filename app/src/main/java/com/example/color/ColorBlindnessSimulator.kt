package com.example.color

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.os.Build
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import com.example.model.ColorVisionProfile
import kotlin.math.roundToInt

/**
 * Color matrix transformation utility that simulates how a person with a selected
 * color vision deficiency ([ColorVisionProfile]) perceives colors at a continuous
 * user-controlled [severity] level (`0.0f` = normal trichromatic vision,
 * `1.0f` = complete dichromacy: Protanopia, Deuteranopia, or Tritanopia).
 */
object ColorBlindnessSimulator {

    /**
     * Returns the 3x3 Viénot / Machado sRGB simulation matrix for complete dichromacy (`severity = 1.0f`).
     */
    fun dichromacyMatrix3x3(profile: ColorVisionProfile): FloatArray = when (profile) {
        ColorVisionProfile.PROTAN -> floatArrayOf(
            0.56667f, 0.43333f, 0.00000f,
            0.55833f, 0.44167f, 0.00000f,
            0.00000f, 0.24167f, 0.75833f
        )
        ColorVisionProfile.DEUTAN -> floatArrayOf(
            0.62500f, 0.37500f, 0.00000f,
            0.70000f, 0.30000f, 0.00000f,
            0.00000f, 0.30000f, 0.70000f
        )
        ColorVisionProfile.TRITAN -> floatArrayOf(
            0.95000f, 0.05000f, 0.00000f,
            0.00000f, 0.43333f, 0.56667f,
            0.00000f, 0.47500f, 0.52500f
        )
        ColorVisionProfile.ACHROMATOPSIA -> floatArrayOf(
            0.21260f, 0.71520f, 0.07220f,
            0.21260f, 0.71520f, 0.07220f,
            0.21260f, 0.71520f, 0.07220f
        )
        ColorVisionProfile.NONE -> floatArrayOf(
            1f, 0f, 0f,
            0f, 1f, 0f,
            0f, 0f, 1f
        )
    }

    /**
     * Computes a 20-element (4x5 row-major) ColorMatrix array simulating [profile] at [severity]:
     * `M_sim(s) = (1 - s) * I + s * S_profile`.
     */
    fun buildSimulationMatrixValues(
        profile: ColorVisionProfile,
        severity: Float
    ): FloatArray {
        val s = severity.coerceIn(0f, 1f)
        if (s <= 0.001f || profile == ColorVisionProfile.NONE) {
            return identityMatrix()
        }

        val sim = dichromacyMatrix3x3(profile)
        val inv = 1f - s

        val m = FloatArray(9) { idx ->
            val identityVal = if (idx % 4 == 0) 1f else 0f
            inv * identityVal + s * sim[idx]
        }

        return floatArrayOf(
            m[0], m[1], m[2], 0f, 0f,
            m[3], m[4], m[5], 0f, 0f,
            m[6], m[7], m[8], 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    /**
     * Builds an [android.graphics.ColorMatrix] configured for [profile] and [severity].
     */
    fun buildAndroidColorMatrix(
        profile: ColorVisionProfile,
        severity: Float
    ): ColorMatrix = ColorMatrix(buildSimulationMatrixValues(profile, severity))

    /**
     * Builds a Jetpack Compose [ColorFilter] for previewing simulated color vision without
     * mutating the underlying source bitmap.
     */
    fun buildComposeColorFilter(
        profile: ColorVisionProfile,
        severity: Float
    ): ColorFilter = ColorFilter.colorMatrix(ComposeColorMatrix(buildSimulationMatrixValues(profile, severity)))

    /**
     * Transforms [source] bitmap pixels through the simulated color matrix for [profile] and [severity],
     * returning a new [Bitmap] without modifying [source].
     */
    fun transformBitmap(
        source: Bitmap,
        profile: ColorVisionProfile,
        severity: Float
    ): Bitmap {
        val readableSource = if (
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && source.config == Bitmap.Config.HARDWARE) ||
            source.config != Bitmap.Config.ARGB_8888
        ) {
            source.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            source
        }

        val width = readableSource.width.coerceAtLeast(1)
        val height = readableSource.height.coerceAtLeast(1)
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        val s = severity.coerceIn(0f, 1f)
        if (s <= 0.001f || profile == ColorVisionProfile.NONE) {
            val canvas = Canvas(output)
            canvas.drawBitmap(readableSource, 0f, 0f, Paint())
            val pixels = IntArray(width * height)
            readableSource.getPixels(pixels, 0, width, 0, 0, width, height)
            output.setPixels(pixels, 0, width, 0, 0, width, height)
            return output
        }

        val m = buildSimulationMatrixValues(profile, s)
        // Fixed-point (1 << 10 = 1024) coefficients for fast, deterministic ColorMatrix transform
        val m0 = (m[0] * 1024f).roundToInt()
        val m1 = (m[1] * 1024f).roundToInt()
        val m2 = (m[2] * 1024f).roundToInt()
        val m4 = m[4].roundToInt()

        val m5 = (m[5] * 1024f).roundToInt()
        val m6 = (m[6] * 1024f).roundToInt()
        val m7 = (m[7] * 1024f).roundToInt()
        val m9 = m[9].roundToInt()

        val m10 = (m[10] * 1024f).roundToInt()
        val m11 = (m[11] * 1024f).roundToInt()
        val m12 = (m[12] * 1024f).roundToInt()
        val m14 = m[14].roundToInt()

        val pixels = IntArray(width * height)
        readableSource.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val px = pixels[i]
            val a = px and 0xFF000000.toInt()
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF

            val outR = (((m0 * r + m1 * g + m2 * b + 512) shr 10) + m4).coerceIn(0, 255)
            val outG = (((m5 * r + m6 * g + m7 * b + 512) shr 10) + m9).coerceIn(0, 255)
            val outB = (((m10 * r + m11 * g + m12 * b + 512) shr 10) + m14).coerceIn(0, 255)

            pixels[i] = a or (outR shl 16) or (outG shl 8) or outB
        }

        output.setPixels(pixels, 0, width, 0, 0, width, height)
        return output
    }

    /**
     * Pure Kotlin ARGB integer color transformation using the simulation ColorMatrix.
     * Useful for swatch previews and fast pixel calculations.
     */
    fun transformRgbInt(
        rgbInt: Int,
        profile: ColorVisionProfile,
        severity: Float
    ): Int {
        val m = buildSimulationMatrixValues(profile, severity)
        val a = (rgbInt ushr 24) and 0xFF
        val r = ((rgbInt ushr 16) and 0xFF).toFloat()
        val g = ((rgbInt ushr 8) and 0xFF).toFloat()
        val b = (rgbInt and 0xFF).toFloat()

        val outR = (m[0] * r + m[1] * g + m[2] * b + m[4]).roundToInt().coerceIn(0, 255)
        val outG = (m[5] * r + m[6] * g + m[7] * b + m[9]).roundToInt().coerceIn(0, 255)
        val outB = (m[10] * r + m[11] * g + m[12] * b + m[14]).roundToInt().coerceIn(0, 255)

        return (a shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    private fun identityMatrix(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
}
