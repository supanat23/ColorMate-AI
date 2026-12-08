package com.example.color

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.ColorFamily
import kotlin.math.roundToInt

/**
 * Real-time "Find My Color" highlighter lens:
 * Keeps pixels matching the chosen target ColorFamily vivid (and gently boosted),
 * while desaturating and dimming non-target pixels toward monochrome grayscale.
 */
object ColorHighlighterEngine {

    val highlightableColors: List<ColorFamily> = listOf(
        ColorFamily.RED,
        ColorFamily.ORANGE,
        ColorFamily.YELLOW,
        ColorFamily.GREEN,
        ColorFamily.BLUE,
        ColorFamily.PURPLE,
        ColorFamily.PINK,
        ColorFamily.BROWN
    )

    fun swatchRgbFor(family: ColorFamily): Int = when (family) {
        ColorFamily.RED -> Color.rgb(220, 38, 38)
        ColorFamily.ORANGE -> Color.rgb(249, 115, 22)
        ColorFamily.YELLOW -> Color.rgb(234, 179, 8)
        ColorFamily.GREEN -> Color.rgb(22, 163, 74)
        ColorFamily.BLUE -> Color.rgb(37, 99, 235)
        ColorFamily.PURPLE -> Color.rgb(147, 51, 234)
        ColorFamily.PINK -> Color.rgb(236, 72, 153)
        ColorFamily.BROWN -> Color.rgb(146, 64, 14)
        ColorFamily.BLACK -> Color.rgb(24, 24, 27)
        ColorFamily.WHITE -> Color.rgb(248, 250, 252)
        ColorFamily.GREY -> Color.rgb(148, 163, 184)
    }

    fun highlightBitmap(
        source: Bitmap,
        targetFamily: ColorFamily,
        strength: Float = 0.85f
    ): Bitmap {
        val w = source.width
        val h = source.height
        val s = strength.coerceIn(0.1f, 1.0f)
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val hsv = FloatArray(3)
        for (i in pixels.indices) {
            val px = pixels[i]
            val a = (px ushr 24) and 0xFF
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF

            Color.RGBToHSV(r, g, b, hsv)
            val hue = hsv[0]
            val sat = hsv[1]
            val value = hsv[2]

            val matchWeight = computeTargetMatchWeight(
                targetFamily = targetFamily,
                hue = hue,
                sat = sat,
                value = value
            )

            if (matchWeight >= 0.55f) {
                // Keep target hue vivid and boost contrast slightly against dimmed background
                val boostedSat = (sat + (1f - sat) * 0.25f * s).coerceIn(0f, 1f)
                val boostedVal = (value * (1f + 0.08f * s)).coerceIn(0f, 1f)
                hsv[1] = boostedSat
                hsv[2] = boostedVal
                val boostedRgb = Color.HSVToColor(a, hsv)
                pixels[i] = boostedRgb
            } else {
                // Desaturate and dim non-target pixels proportionally to strength
                val luma = (0.2126f * r + 0.7152f * g + 0.0722f * b)
                val dimFactor = 1f - (0.52f * s * (1f - matchWeight))
                val gray = (luma * dimFactor).roundToInt().coerceIn(0, 255)
                val desatBlend = (s * (1f - matchWeight)).coerceIn(0f, 1f)
                val outR = (r + (gray - r) * desatBlend).roundToInt().coerceIn(0, 255)
                val outG = (g + (gray - g) * desatBlend).roundToInt().coerceIn(0, 255)
                val outB = (b + (gray - b) * desatBlend).roundToInt().coerceIn(0, 255)
                pixels[i] = (a shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }

        val out = Bitmap.createBitmap(w, h, source.config ?: Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun computeTargetMatchWeight(
        targetFamily: ColorFamily,
        hue: Float,
        sat: Float,
        value: Float
    ): Float {
        return when (targetFamily) {
            ColorFamily.BLACK -> if (value < 0.22f) 1f else 0f
            ColorFamily.WHITE -> if (sat < 0.14f && value > 0.80f) 1f else 0f
            ColorFamily.GREY -> if (sat < 0.16f && value in 0.22f..0.80f) 1f else 0f
            ColorFamily.BROWN -> {
                if (sat >= 0.20f && (hue in 12f..46f) && value in 0.15f..0.58f) 1f else 0f
            }
            ColorFamily.PINK -> {
                if (sat >= 0.16f && value >= 0.50f && (hue >= 308f || hue < 12f)) {
                    if (sat < 0.72f || hue >= 308f) 1f else 0.45f
                } else {
                    0f
                }
            }
            ColorFamily.RED -> {
                if (sat < 0.22f || value < 0.15f) 0f
                else if (hue <= 16f || hue >= 342f) 1f
                else 0f
            }
            ColorFamily.ORANGE -> {
                if (sat >= 0.25f && hue in 16f..42f && value > 0.45f) 1f else 0f
            }
            ColorFamily.YELLOW -> {
                if (sat >= 0.22f && hue in 42f..68f && value > 0.35f) 1f else 0f
            }
            ColorFamily.GREEN -> {
                if (sat >= 0.16f && hue in 68f..168f && value >= 0.14f) 1f else 0f
            }
            ColorFamily.BLUE -> {
                if (sat >= 0.16f && hue in 168f..258f && value >= 0.14f) 1f else 0f
            }
            ColorFamily.PURPLE -> {
                if (sat >= 0.16f && hue in 258f..318f && value >= 0.15f) 1f else 0f
            }
        }
    }
}
