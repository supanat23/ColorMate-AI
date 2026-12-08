package com.example.color

import com.example.model.ColorVisionProfile
import com.example.model.PixelSampleResult
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ColorContrastLevel(val labelTh: String, val labelEn: String) {
    NEARLY_IDENTICAL("แทบไม่ต่างกัน", "Nearly Identical"),
    SIMILAR_TONE("โทนใกล้เคียงกัน", "Similar Tone"),
    MODERATELY_DISTINCT("แยกจากกันได้ปานกลาง", "Moderately Distinct"),
    CLEARLY_CONTRASTING("ตัดกันชัดเจน", "Clearly Contrasting")
}

data class DualColorComparison(
    val sampleA: PixelSampleResult,
    val sampleB: PixelSampleResult,
    val deltaE: Float,
    val contrastLevel: ColorContrastLevel,
    val isSameFamily: Boolean,
    val isCvdConfusionRisk: Boolean,
    val summaryTh: String,
    val summaryEn: String,
    val riskWarningTh: String?,
    val riskWarningEn: String?
)

/**
 * Computes perceptual CIE Lab Delta-E distance, contrast assessment, and CVD confusion risk
 * between two sampled points (A vs B) on a captured image.
 */
object ColorComparator {

    fun compare(
        sampleA: PixelSampleResult,
        sampleB: PixelSampleResult,
        visionProfile: ColorVisionProfile
    ): DualColorComparison {
        val labA = rgbToLab(sampleA.r, sampleA.g, sampleA.b)
        val labB = rgbToLab(sampleB.r, sampleB.g, sampleB.b)
        val dL = labA[0] - labB[0]
        val dA = labA[1] - labB[1]
        val dB = labA[2] - labB[2]
        val deltaE = sqrt(dL * dL + dA * dA + dB * dB).toFloat()

        val contrastLevel = when {
            deltaE < 10f -> ColorContrastLevel.NEARLY_IDENTICAL
            deltaE < 24f -> ColorContrastLevel.SIMILAR_TONE
            deltaE < 46f -> ColorContrastLevel.MODERATELY_DISTINCT
            else -> ColorContrastLevel.CLEARLY_CONTRASTING
        }

        val isSameFamily = sampleA.estimatedFamily == sampleB.estimatedFamily
        val isCvdRisk = ColorConfusionDetector.isConfusionPairForProfile(
            first = sampleA.estimatedFamily,
            second = sampleB.estimatedFamily,
            profile = visionProfile
        )

        val deltaRounded = deltaE.roundToInt().coerceAtLeast(0)
        val summaryTh = if (isSameFamily) {
            "จุด A (${sampleA.estimatedNameTh}) และ จุด B (${sampleB.estimatedNameTh}) อยู่ในกลุ่ม${sampleA.estimatedFamily.labelTh}เหมือนกัน (${contrastLevel.labelTh}, ΔE $deltaRounded)"
        } else {
            "จุด A คือ${sampleA.estimatedNameTh} ส่วน จุด B คือ${sampleB.estimatedNameTh} (${contrastLevel.labelTh}, ΔE $deltaRounded)"
        }

        val summaryEn = if (isSameFamily) {
            "Point A (${sampleA.estimatedNameEn}) and Point B (${sampleB.estimatedNameEn}) share the ${sampleA.estimatedFamily.labelEn} family (${contrastLevel.labelEn}, ΔE $deltaRounded)."
        } else {
            "Point A is ${sampleA.estimatedNameEn} and Point B is ${sampleB.estimatedNameEn} (${contrastLevel.labelEn}, ΔE $deltaRounded)."
        }

        val riskWarningTh = if (isCvdRisk) {
            "ระวังสับสนสำหรับ ${visionProfile.titleEn}: ${sampleA.estimatedFamily.labelTh} กับ ${sampleB.estimatedFamily.labelTh} อาจดูคล้ายกัน แนะนำดูสัญลักษณ์ ColorADD® ควบคู่"
        } else {
            null
        }

        val riskWarningEn = if (isCvdRisk) {
            "Confusion risk for ${visionProfile.titleEn}: ${sampleA.estimatedFamily.labelEn} and ${sampleB.estimatedFamily.labelEn} may look alike. Rely on ColorADD® symbols."
        } else {
            null
        }

        return DualColorComparison(
            sampleA = sampleA,
            sampleB = sampleB,
            deltaE = deltaE,
            contrastLevel = contrastLevel,
            isSameFamily = isSameFamily,
            isCvdConfusionRisk = isCvdRisk,
            summaryTh = summaryTh,
            summaryEn = summaryEn,
            riskWarningTh = riskWarningTh,
            riskWarningEn = riskWarningEn
        )
    }

    internal fun rgbToLab(r: Int, g: Int, b: Int): DoubleArray {
        val sr = linearizeSrgb(r / 255.0)
        val sg = linearizeSrgb(g / 255.0)
        val sb = linearizeSrgb(b / 255.0)

        val x = (sr * 0.4124564 + sg * 0.3575761 + sb * 0.1804375) / 0.95047
        val y = (sr * 0.2126729 + sg * 0.7151522 + sb * 0.0721750) / 1.00000
        val z = (sr * 0.0193339 + sg * 0.1191920 + sb * 0.9503041) / 1.08883

        val fx = labF(x)
        val fy = labF(y)
        val fz = labF(z)

        val l = 116.0 * fy - 16.0
        val a = 500.0 * (fx - fy)
        val bLab = 200.0 * (fy - fz)
        return doubleArrayOf(l, a, bLab)
    }

    private fun linearizeSrgb(c: Double): Double =
        if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun labF(t: Double): Double =
        if (t > 0.008856) t.pow(1.0 / 3.0) else (7.787 * t) + (16.0 / 116.0)
}
