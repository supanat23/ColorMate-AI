package com.example.color

import com.example.model.ColorVisionProfile
import com.example.model.PixelSampleResult
import kotlin.math.roundToInt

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
 * Computes perceptual CIEDE2000 (ΔE00) distance, contrast assessment, and CVD confusion risk
 * between two sampled points (A vs B) on a captured image.
 */
object ColorComparator {

    fun compare(
        sampleA: PixelSampleResult,
        sampleB: PixelSampleResult,
        visionProfile: ColorVisionProfile
    ): DualColorComparison {
        val labA = CieLabColorSpace.rgbToLab(sampleA.r, sampleA.g, sampleA.b)
        val labB = CieLabColorSpace.rgbToLab(sampleB.r, sampleB.g, sampleB.b)
        val deltaE = CieLabColorSpace.ciede2000(labA, labB).toFloat()

        val contrastLevel = when {
            deltaE < 6f -> ColorContrastLevel.NEARLY_IDENTICAL
            deltaE < 16f -> ColorContrastLevel.SIMILAR_TONE
            deltaE < 35f -> ColorContrastLevel.MODERATELY_DISTINCT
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
            "จุด A (${sampleA.estimatedNameTh}) และ จุด B (${sampleB.estimatedNameTh}) อยู่ในกลุ่ม${sampleA.estimatedFamily.labelTh}เหมือนกัน (${contrastLevel.labelTh}, ΔE₀₀ $deltaRounded)"
        } else {
            "จุด A คือ${sampleA.estimatedNameTh} ส่วน จุด B คือ${sampleB.estimatedNameTh} (${contrastLevel.labelTh}, ΔE₀₀ $deltaRounded)"
        }

        val summaryEn = if (isSameFamily) {
            "Point A (${sampleA.estimatedNameEn}) and Point B (${sampleB.estimatedNameEn}) share the ${sampleA.estimatedFamily.labelEn} family (${contrastLevel.labelEn}, ΔE₀₀ $deltaRounded)."
        } else {
            "Point A is ${sampleA.estimatedNameEn} and Point B is ${sampleB.estimatedNameEn} (${contrastLevel.labelEn}, ΔE₀₀ $deltaRounded)."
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
        val lab = CieLabColorSpace.rgbToLab(r, g, b)
        return doubleArrayOf(lab.l, lab.a, lab.b)
    }
}
