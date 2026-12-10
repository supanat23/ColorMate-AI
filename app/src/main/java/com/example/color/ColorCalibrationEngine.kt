package com.example.color

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.AmbientLightReading
import com.example.model.AmbientLightStatus
import com.example.model.WhiteBalanceMode
import com.example.model.WhiteCalibrationProfile
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class RgbChannelGains(
    val rGain: Float = 1f,
    val gGain: Float = 1f,
    val bGain: Float = 1f,
    val mode: WhiteBalanceMode = WhiteBalanceMode.OFF
) {
    val hasAdjustment: Boolean
        get() = kotlin.math.abs(rGain - 1f) > 0.03f ||
            kotlin.math.abs(gGain - 1f) > 0.03f ||
            kotlin.math.abs(bGain - 1f) > 0.03f

    fun applyTo(r: Int, g: Int, b: Int): Triple<Int, Int, Int> {
        if (mode == WhiteBalanceMode.OFF || !hasAdjustment) {
            return Triple(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        }
        val adjR = (r * rGain).roundToInt().coerceIn(0, 255)
        val adjG = (g * gGain).roundToInt().coerceIn(0, 255)
        val adjB = (b * bGain).roundToInt().coerceIn(0, 255)
        return Triple(adjR, adjG, adjB)
    }
}

/**
 * Optical accuracy calibration utilities:
 * 1. Confidence-weighted Gray-World Auto White Balance (neutralizes warm/cool lighting casts without flattening close-up colored objects).
 * 2. Manual White Card von Kries chromatic adaptation from user-sampled white/neutral paper.
 * 3. Ambient Light Sensor (Lux) classification.
 */
object ColorCalibrationEngine {

    /**
     * Estimates gentle illuminant correction gains from a captured scene bitmap.
     * Focuses on near-neutral pixels so strongly colored close-up objects (like a red apple or blue shirt)
     * do not get falsely desaturated toward grey.
     */
    fun estimateAutoWhiteBalanceGains(bitmap: Bitmap): RgbChannelGains {
        val gridCols = 14
        val gridRows = 14
        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)

        var neutralSumR = 0.0
        var neutralSumG = 0.0
        var neutralSumB = 0.0
        var neutralCount = 0

        var allSumR = 0.0
        var allSumG = 0.0
        var allSumB = 0.0
        var allCount = 0

        for (row in 1 until gridRows) {
            val y = (row.toFloat() / gridRows * height).roundToInt().coerceIn(0, height - 1)
            for (col in 1 until gridCols) {
                val x = (col.toFloat() / gridCols * width).roundToInt().coerceIn(0, width - 1)
                val px = bitmap.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                // Skip clipped highlights and deep shadows
                if (maxC < 20 || minC > 246) continue

                allSumR += r
                allSumG += g
                allSumB += b
                allCount++

                val sat = if (maxC == 0) 0f else (maxC - minC).toFloat() / maxC.toFloat()
                if (sat <= 0.38f) {
                    neutralSumR += r
                    neutralSumG += g
                    neutralSumB += b
                    neutralCount++
                }
            }
        }

        if (allCount < 12) return RgbChannelGains(mode = WhiteBalanceMode.AUTO_GRAY_WORLD)

        // Require enough low-saturation pixels to estimate illuminant reliably; otherwise dampen strongly
        val neutralFraction = neutralCount.toFloat() / allCount.toFloat()
        val useNeutralPool = neutralCount >= 8
        val avgR = (if (useNeutralPool) neutralSumR / neutralCount else allSumR / allCount).coerceAtLeast(1.0)
        val avgG = (if (useNeutralPool) neutralSumG / neutralCount else allSumG / allCount).coerceAtLeast(1.0)
        val avgB = (if (useNeutralPool) neutralSumB / neutralCount else allSumB / allCount).coerceAtLeast(1.0)

        val lumaAvg = 0.2126 * avgR + 0.7152 * avgG + 0.0722 * avgB
        if (lumaAvg < 24.0) return RgbChannelGains(mode = WhiteBalanceMode.AUTO_GRAY_WORLD)

        // Chromatic strength dampens toward 0 if frame lacks neutral background (e.g. close-up monochrome object)
        val strength = when {
            neutralFraction >= 0.35f -> 0.85f
            neutralFraction >= 0.15f -> 0.55f
            else -> 0.0f
        }
        if (strength <= 0.01f) {
            return RgbChannelGains(mode = WhiteBalanceMode.AUTO_GRAY_WORLD)
        }

        val rawRGain = (lumaAvg / avgR).toFloat().coerceIn(0.78f, 1.28f)
        val rawGGain = (lumaAvg / avgG).toFloat().coerceIn(0.84f, 1.20f)
        val rawBGain = (lumaAvg / avgB).toFloat().coerceIn(0.78f, 1.32f)

        val dampedR = 1f + (rawRGain - 1f) * strength
        val dampedG = 1f + (rawGGain - 1f) * strength
        val dampedB = 1f + (rawBGain - 1f) * strength

        return RgbChannelGains(
            rGain = dampedR,
            gGain = dampedG,
            bGain = dampedB,
            mode = WhiteBalanceMode.AUTO_GRAY_WORLD
        )
    }

    /**
     * Builds a manual White Card calibration profile from a user-sampled white/neutral surface.
     * Returns null if the tapped patch is too dark to calibrate reliably.
     */
    fun buildWhiteCardProfile(r: Int, g: Int, b: Int): WhiteCalibrationProfile? {
        val cr = r.coerceIn(0, 255)
        val cg = g.coerceIn(0, 255)
        val cb = b.coerceIn(0, 255)
        val maxC = max(cr, max(cg, cb))
        if (maxC < 40) return null

        val refLuma = (0.2126f * cr + 0.7152f * cg + 0.0722f * cb).coerceAtLeast(30f)
        val gainR = (refLuma / cr.coerceAtLeast(18)).coerceIn(0.55f, 1.85f)
        val gainG = (refLuma / cg.coerceAtLeast(18)).coerceIn(0.55f, 1.85f)
        val gainB = (refLuma / cb.coerceAtLeast(18)).coerceIn(0.55f, 1.85f)

        return WhiteCalibrationProfile(
            refR = cr,
            refG = cg,
            refB = cb,
            gainR = gainR,
            gainG = gainG,
            gainB = gainB
        )
    }

    fun resolveEffectiveGains(
        mode: WhiteBalanceMode,
        whiteCard: WhiteCalibrationProfile?,
        bitmap: Bitmap? = null,
        cachedAutoGains: RgbChannelGains? = null
    ): RgbChannelGains {
        return when (mode) {
            WhiteBalanceMode.OFF -> RgbChannelGains(mode = WhiteBalanceMode.OFF)
            WhiteBalanceMode.WHITE_CARD -> {
                if (whiteCard != null) {
                    RgbChannelGains(
                        rGain = whiteCard.gainR,
                        gGain = whiteCard.gainG,
                        bGain = whiteCard.gainB,
                        mode = WhiteBalanceMode.WHITE_CARD
                    )
                } else if (cachedAutoGains != null) {
                    cachedAutoGains
                } else if (bitmap != null) {
                    estimateAutoWhiteBalanceGains(bitmap)
                } else {
                    RgbChannelGains(mode = WhiteBalanceMode.AUTO_GRAY_WORLD)
                }
            }
            WhiteBalanceMode.AUTO_GRAY_WORLD -> {
                cachedAutoGains ?: bitmap?.let { estimateAutoWhiteBalanceGains(it) }
                    ?: RgbChannelGains(mode = WhiteBalanceMode.AUTO_GRAY_WORLD)
            }
        }
    }

    fun classifyAmbientLux(lux: Float?): AmbientLightReading {
        if (lux == null || lux.isNaN() || lux < 0f) {
            return AmbientLightReading(
                lux = null,
                status = AmbientLightStatus.UNAVAILABLE,
                labelTh = "ไม่มีข้อมูลเซนเซอร์แสง",
                labelEn = "Light sensor unavailable"
            )
        }
        val rounded = lux.roundToInt()
        return when {
            lux < 30f -> AmbientLightReading(
                lux = lux,
                status = AmbientLightStatus.VERY_DARK,
                labelTh = "แสงน้อยมาก ($rounded lx) • แนะนำเปิดไฟฉาย",
                labelEn = "Very dark ($rounded lx) • Use flashlight"
            )
            lux < 120f -> AmbientLightReading(
                lux = lux,
                status = AmbientLightStatus.DIM,
                labelTh = "แสงค่อนข้างสลัว ($rounded lx)",
                labelEn = "Dim light ($rounded lx)"
            )
            lux <= 12_000f -> AmbientLightReading(
                lux = lux,
                status = AmbientLightStatus.OPTIMAL,
                labelTh = "แสงเหมาะสม ($rounded lx)",
                labelEn = "Good light ($rounded lx)"
            )
            else -> AmbientLightReading(
                lux = lux,
                status = AmbientLightStatus.VERY_BRIGHT,
                labelTh = "แสงจ้ามาก ($rounded lx) • ระวังเงาสะท้อน",
                labelEn = "Very bright ($rounded lx) • Avoid glare"
            )
        }
    }
}
