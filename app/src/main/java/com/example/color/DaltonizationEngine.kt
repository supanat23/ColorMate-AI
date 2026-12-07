package com.example.color

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import com.example.model.ColorVisionProfile

/**
 * LMS-derived Daltonization engine that shifts lost red-green or blue-yellow contrast
 * into cone channels that remain functional for the selected color vision profile,
 * scaled continuously by [severity] (0.0f = no compensation, 1.0f = full dichromacy compensation).
 */
object DaltonizationEngine {

    /**
     * Computes a 4x5 row-major Android ColorMatrix for Daltonization.
     */
    fun buildColorMatrixValues(
        profile: ColorVisionProfile,
        severity: Float
    ): FloatArray {
        val s = severity.coerceIn(0f, 1f)
        if (s <= 0.001f) {
            return identityMatrix()
        }

        if (profile == ColorVisionProfile.NONE) {
            // Gentle perceptual vibrance/contrast enhancement when no specific CVD profile is chosen
            val boost = 1f + 0.28f * s
            val off = -0.14f * s
            return floatArrayOf(
                boost, off, off, 0f, 0f,
                off, boost, off, 0f, 0f,
                off, off, boost, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        }

        if (profile == ColorVisionProfile.ACHROMATOPSIA) {
            // Achromatopsia perceives only luminance (no hue). Enhance luminance contrast and
            // channel separation around mid-grey so iso-luminant colors become distinguishable by brightness.
            val contrast = 1f + 0.55f * s
            val offset = 128f * (1f - contrast)
            return floatArrayOf(
                contrast + 0.15f * s, -0.10f * s, -0.05f * s, 0f, offset,
                -0.12f * s, contrast + 0.18f * s, -0.06f * s, 0f, offset,
                -0.08f * s, -0.08f * s, contrast + 0.16f * s, 0f, offset,
                0f, 0f, 0f, 1f, 0f
            )
        }

        // 3x3 simulation matrix S_type (Vienot / Machado approximation in sRGB)
        val sim = ColorBlindnessSimulator.dichromacyMatrix3x3(profile)

        // Error = s * (I - sim)
        val err = FloatArray(9) { idx ->
            val identityVal = if (idx % 4 == 0) 1f else 0f
            s * (identityVal - sim[idx])
        }

        // Projection matrix M_shift mapping lost error into intact cone channels
        val shift = when (profile) {
            ColorVisionProfile.PROTAN -> floatArrayOf(
                0.0f, 0.0f, 0.0f,
                0.7f, 1.0f, 0.0f,
                1.0f, 0.0f, 1.0f
            )
            ColorVisionProfile.DEUTAN -> floatArrayOf(
                1.0f, 0.7f, 0.0f,
                0.0f, 0.0f, 0.0f,
                0.0f, 0.85f, 1.0f
            )
            ColorVisionProfile.TRITAN -> floatArrayOf(
                1.0f, 0.0f, 0.85f,
                0.0f, 1.0f, 0.7f,
                0.0f, 0.0f, 0.0f
            )
            ColorVisionProfile.ACHROMATOPSIA,
            ColorVisionProfile.NONE -> floatArrayOf(
                1f, 0f, 0f,
                0f, 1f, 0f,
                0f, 0f, 1f
            )
        }

        // M_total = I + shift * err
        val total = FloatArray(9)
        for (r in 0..2) {
            for (c in 0..2) {
                var sum = 0f
                for (k in 0..2) {
                    sum += shift[r * 3 + k] * err[k * 3 + c]
                }
                val identityVal = if (r == c) 1f else 0f
                total[r * 3 + c] = identityVal + sum
            }
        }

        return floatArrayOf(
            total[0], total[1], total[2], 0f, 0f,
            total[3], total[4], total[5], 0f, 0f,
            total[6], total[7], total[8], 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    fun buildComposeColorFilter(
        profile: ColorVisionProfile,
        severity: Float
    ): ColorFilter {
        val values = buildColorMatrixValues(profile, severity)
        return ColorFilter.colorMatrix(ComposeColorMatrix(values))
    }

    fun applyToBitmap(
        source: Bitmap,
        profile: ColorVisionProfile,
        severity: Float
    ): Bitmap {
        val output = Bitmap.createBitmap(
            source.width.coerceAtLeast(1),
            source.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(output)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(buildColorMatrixValues(profile, severity)))
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    private fun identityMatrix(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
}
