package com.example.data.history

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.color.ColorAddCatalog
import com.example.color.FruitRipenessAnalyzer
import com.example.model.ColorAnalysisResult
import com.example.model.ColorConfusionWarning
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.FruitRipenessAssessment
import com.example.model.FruitType
import com.example.model.LightingCondition
import com.example.model.RipenessStage
import com.example.model.ShadeIntensity

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestampMillis: Long = System.currentTimeMillis(),
    val objectNameTh: String,
    val objectNameEn: String,
    val colorNameTh: String,
    val colorNameEn: String,
    val shadeDescriptionTh: String,
    val shadeDescriptionEn: String,
    val hexCode: String,
    val rgbInt: Int,
    val rgbText: String,
    val colorFamilyName: String,
    val shadeIntensityName: String,
    val colorAddKey: String,
    val colorAddFormula: String,
    val colorAddDescriptionTh: String,
    val colorAddDescriptionEn: String,
    val confidence: Float,
    val confidenceLabelTh: String,
    val confidenceLabelEn: String,
    val isLowConfidence: Boolean,
    val analyzedOnline: Boolean,
    val analysisNoteTh: String,
    val analysisNoteEn: String,
    val confusionWarningTh: String?,
    val confusionWarningEn: String?,
    val visionProfileId: String,
    val fruitId: String?,
    val fruitNameTh: String?,
    val fruitNameEn: String?,
    val ripenessStageId: String?,
    val ripenessSummaryTh: String?,
    val ripenessSummaryEn: String?,
    val ripenessAdviceTh: String?,
    val ripenessAdviceEn: String?,
    val thumbnailPath: String? = null,
    val isFavorite: Boolean = false
) {
    val colorFamily: ColorFamily
        get() = ColorFamily.fromStringOrNull(colorFamilyName) ?: ColorFamily.GREY

    val shadeIntensity: ShadeIntensity
        get() = ShadeIntensity.fromStringOrNull(shadeIntensityName) ?: ShadeIntensity.STANDARD

    val visionProfile: ColorVisionProfile
        get() = ColorVisionProfile.fromId(visionProfileId)

    val ripenessStage: RipenessStage?
        get() = RipenessStage.fromStringOrNull(ripenessStageId)

    val fruitType: FruitType?
        get() = FruitType.fromId(fruitId)

    fun toFruitRipenessAssessment(): FruitRipenessAssessment? {
        val stage = ripenessStage ?: return null
        val matchedFruit = fruitType
        return FruitRipenessAssessment(
            fruitType = matchedFruit,
            fruitNameTh = fruitNameTh.orEmpty(),
            fruitNameEn = fruitNameEn.orEmpty(),
            detectedColorTh = colorNameTh,
            detectedColorEn = colorNameEn,
            stage = stage,
            statusSummaryTh = ripenessSummaryTh.orEmpty(),
            statusSummaryEn = ripenessSummaryEn.orEmpty(),
            adviceTh = ripenessAdviceTh.orEmpty(),
            adviceEn = ripenessAdviceEn.orEmpty(),
            stageChart = matchedFruit?.let { FruitRipenessAnalyzer.stageChartFor(it) } ?: emptyList(),
            isManualFruitSelection = matchedFruit != null
        )
    }

    fun toColorAnalysisResult(): ColorAnalysisResult {
        val mapping = ColorAddCatalog.resolve(colorFamily, shadeIntensity)
        val warning = confusionWarningTh?.takeIf { it.isNotBlank() }?.let { msgTh ->
            ColorConfusionWarning(
                profile = visionProfile,
                conflictingColors = emptyList(),
                warningMessageTh = msgTh,
                disclaimerTh = "หมายเหตุ: การประเมินนี้เป็นการช่วยเหลือเบื้องต้นตามโปรไฟล์ที่เลือก",
                warningMessageEn = confusionWarningEn.orEmpty()
            )
        }
        return ColorAnalysisResult(
            objectNameTh = objectNameTh,
            objectNameEn = objectNameEn,
            colorNameTh = colorNameTh,
            colorNameEn = colorNameEn,
            shadeDescriptionTh = shadeDescriptionTh,
            hexCode = hexCode,
            rgbInt = rgbInt,
            rgbText = rgbText,
            colorFamily = colorFamily,
            shadeIntensity = shadeIntensity,
            confidence = confidence,
            confidenceLabelTh = confidenceLabelTh,
            isLowConfidence = isLowConfidence,
            lightingCondition = LightingCondition.NORMAL,
            lightingWarningTh = null,
            colorAddMapping = mapping,
            confusionWarning = warning,
            analysisNoteTh = analysisNoteTh,
            analyzedOnline = analyzedOnline,
            disclaimerTh = "ชื่อสีและสัญลักษณ์เป็นการประเมินจากพิกเซลและ AI สภาพแสงอาจส่งผลต่อสีที่มองเห็น",
            shadeDescriptionEn = shadeDescriptionEn,
            confidenceLabelEn = confidenceLabelEn,
            lightingWarningEn = null,
            analysisNoteEn = analysisNoteEn,
            fruitRipeness = toFruitRipenessAssessment()
        )
    }

    companion object {
        fun fromResult(
            result: ColorAnalysisResult,
            visionProfile: ColorVisionProfile,
            timestampMillis: Long = System.currentTimeMillis(),
            thumbnailPath: String? = null,
            isFavorite: Boolean = false
        ): ScanHistoryEntity {
            val ripeness = result.fruitRipeness
            return ScanHistoryEntity(
                timestampMillis = timestampMillis,
                objectNameTh = result.objectNameTh,
                objectNameEn = result.objectNameEn,
                colorNameTh = result.colorNameTh,
                colorNameEn = result.colorNameEn,
                shadeDescriptionTh = result.shadeDescriptionTh,
                shadeDescriptionEn = result.shadeDescriptionEn,
                hexCode = result.hexCode,
                rgbInt = result.rgbInt,
                rgbText = result.rgbText,
                colorFamilyName = result.colorFamily.name,
                shadeIntensityName = result.shadeIntensity.name,
                colorAddKey = result.colorAddMapping.colorKey,
                colorAddFormula = result.colorAddMapping.formulaExpression,
                colorAddDescriptionTh = result.colorAddMapping.descriptionTh,
                colorAddDescriptionEn = result.colorAddMapping.descriptionEn,
                confidence = result.confidence,
                confidenceLabelTh = result.confidenceLabelTh,
                confidenceLabelEn = result.confidenceLabelEn,
                isLowConfidence = result.isLowConfidence,
                analyzedOnline = result.analyzedOnline,
                analysisNoteTh = result.analysisNoteTh,
                analysisNoteEn = result.analysisNoteEn,
                confusionWarningTh = result.confusionWarning?.warningMessageTh,
                confusionWarningEn = result.confusionWarning?.warningMessageEn,
                visionProfileId = visionProfile.id,
                fruitId = ripeness?.fruitType?.id,
                fruitNameTh = ripeness?.fruitNameTh,
                fruitNameEn = ripeness?.fruitNameEn,
                ripenessStageId = ripeness?.stage?.id,
                ripenessSummaryTh = ripeness?.statusSummaryTh,
                ripenessSummaryEn = ripeness?.statusSummaryEn,
                ripenessAdviceTh = ripeness?.adviceTh,
                ripenessAdviceEn = ripeness?.adviceEn,
                thumbnailPath = thumbnailPath,
                isFavorite = isFavorite
            )
        }
    }
}
