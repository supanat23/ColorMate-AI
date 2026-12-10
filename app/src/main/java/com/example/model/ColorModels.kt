package com.example.model

import java.util.Locale

enum class AppLanguage(
    val id: String,
    val labelTh: String,
    val labelEn: String,
    val shortBadge: String
) {
    THAI(
        id = "th",
        labelTh = "ภาษาไทย",
        labelEn = "Thai",
        shortBadge = "TH"
    ),
    ENGLISH(
        id = "en",
        labelTh = "ภาษาอังกฤษ",
        labelEn = "English",
        shortBadge = "EN"
    );

    fun pick(th: String, en: String): String = when (this) {
        THAI -> th
        ENGLISH -> en
    }

    fun pickPrimary(th: String, en: String): String = when (this) {
        THAI -> th
        ENGLISH -> en
    }

    fun pickSecondaryOrNull(th: String, en: String): String? = null

    companion object {
        fun fromId(id: String?): AppLanguage =
            entries.firstOrNull { it.id == id } ?: THAI

        fun systemDefault(locale: Locale = Locale.getDefault()): AppLanguage =
            if (locale.language.equals("th", ignoreCase = true)) THAI else ENGLISH
    }
}

enum class ColorVisionProfile(
    val id: String,
    val titleTh: String,
    val titleEn: String,
    val descriptionTh: String,
    val descriptionEn: String = ""
) {
    NONE(
        id = "none",
        titleTh = "ประเมินทั่วไป (ไม่ระบุโปรไฟล์)",
        titleEn = "General Assessment",
        descriptionTh = "แจ้งเตือนคู่สีที่มักสับสนได้ง่ายในภาพรวม (เป็นการประเมินเบื้องต้นเท่านั้น)",
        descriptionEn = "Highlights commonly confused color pairs as an initial visual aid."
    ),
    PROTAN(
        id = "protan",
        titleTh = "ตาบอดสีแดง (Protanopia)",
        titleEn = "Protanopia (Red-Weak)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีแดง–เขียว แดง–น้ำตาล และม่วง–น้ำเงิน",
        descriptionEn = "Focuses on Red–Green, Red–Brown, and Purple–Blue confusion pairs."
    ),
    DEUTAN(
        id = "deutan",
        titleTh = "ตาบอดสีเขียว (Deuteranopia)",
        titleEn = "Deuteranopia (Green-Weak)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีเขียว–แดง เขียว–ส้ม ชมพู–เทา และม่วง–น้ำเงิน",
        descriptionEn = "Focuses on Green–Red, Green–Orange, Pink–Grey, and Purple–Blue pairs."
    ),
    TRITAN(
        id = "tritan",
        titleTh = "ตาบอดสีน้ำเงิน–เหลือง (Tritanopia)",
        titleEn = "Tritanopia (Blue-Yellow)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีน้ำเงิน–เขียว เหลือง–ชมพู และน้ำเงิน–เทา",
        descriptionEn = "Focuses on Blue–Green, Yellow–Pink, and Blue–Grey pairs."
    ),
    ACHROMATOPSIA(
        id = "achromatopsia",
        titleTh = "ตาบอดสีทุกสี (Achromatopsia)",
        titleEn = "Achromatopsia (Monochromacy)",
        descriptionTh = "มองเห็นเป็นโทนขาว–ดำ–เทา ไม่เห็นสีสัน เน้นแยกด้วยระดับความสว่างและสัญลักษณ์ ColorADD",
        descriptionEn = "Sees in grayscale luminance only; relies on brightness contrast and ColorADD symbols."
    );

    fun shortBadge(language: AppLanguage): String = when (this) {
        NONE -> language.pickPrimary("ทั่วไป", "General")
        PROTAN -> "Protan"
        DEUTAN -> "Deutan"
        TRITAN -> "Tritan"
        ACHROMATOPSIA -> language.pickPrimary("ขาว-ดำ", "Mono")
    }

    companion object {
        fun fromId(id: String?): ColorVisionProfile =
            entries.firstOrNull { it.id == id } ?: DEUTAN
    }
}

enum class CameraVisionMode(
    val id: String,
    val labelTh: String,
    val labelEn: String
) {
    ORIGINAL(
        id = "original",
        labelTh = "ภาพสีจริง",
        labelEn = "Original"
    ),
    DALTONIZE(
        id = "daltonize",
        labelTh = "ช่วยแยกสี",
        labelEn = "Normal-Vision Aid"
    ),
    HIGHLIGHT(
        id = "highlight",
        labelTh = "เน้นสีที่หา",
        labelEn = "Find Color"
    ),
    SIMULATE(
        id = "simulate",
        labelTh = "จำลองตาบอดสี",
        labelEn = "Simulate CVD"
    );

    companion object {
        fun fromId(id: String?): CameraVisionMode =
            entries.firstOrNull { it.id == id } ?: ORIGINAL
    }
}

enum class ColorFamily(val labelTh: String, val labelEn: String) {
    RED("สีแดง", "Red"),
    ORANGE("สีส้ม", "Orange"),
    YELLOW("สีเหลือง", "Yellow"),
    GREEN("สีเขียว", "Green"),
    BLUE("สีน้ำเงิน", "Blue"),
    PURPLE("สีม่วง", "Purple"),
    PINK("สีชมพู", "Pink"),
    BROWN("สีน้ำตาล", "Brown"),
    BLACK("สีดำ", "Black"),
    WHITE("สีขาว", "White"),
    GREY("สีเทา", "Grey");

    companion object {
        fun fromStringOrNull(raw: String?): ColorFamily? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
    }
}

enum class ShadeIntensity(val labelTh: String, val labelEn: String) {
    LIGHT("โทนอ่อน", "Light"),
    STANDARD("โทนกลาง", "Standard"),
    DARK("โทนเข้ม", "Dark");

    companion object {
        fun fromStringOrNull(raw: String?): ShadeIntensity? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
    }
}

enum class LightingCondition(val warningTh: String?, val warningEn: String?) {
    TOO_DARK(
        warningTh = "ภาพค่อนข้างมืด แสงน้อยอาจทำให้ค่าสีเพี้ยน ควรเพิ่มแสงและถ่ายใหม่",
        warningEn = "The target area is quite dark. Low light may shift colors; try brighter lighting."
    ),
    NORMAL(null, null),
    TOO_BRIGHT(
        warningTh = "ภาพสว่างจ้าเกินไป แสงสะท้อนอาจทำให้สีซีดลง ควรเลี่ยงแสงจ้าและถ่ายใหม่",
        warningEn = "The target area is overexposed. Glare can wash out colors; avoid direct glare."
    )
}

enum class FruitType(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val aliases: List<String>
) {
    BANANA("banana", "กล้วย", "Banana", listOf("กล้วย", "banana", "plantain")),
    MANGO("mango", "มะม่วง", "Mango", listOf("มะม่วง", "mango")),
    PAPAYA("papaya", "มะละกอ", "Papaya", listOf("มะละกอ", "papaya")),
    TOMATO("tomato", "มะเขือเทศ", "Tomato", listOf("มะเขือเทศ", "tomato")),
    ORANGE("orange", "ส้ม", "Orange", listOf("ส้ม", "orange", "tangerine", "citrus", "mandarin")),
    AVOCADO("avocado", "อะโวคาโด", "Avocado", listOf("อะโวคาโด", "avocado")),
    PINEAPPLE("pineapple", "สับปะรด", "Pineapple", listOf("สับปะรด", "pineapple")),
    STRAWBERRY("strawberry", "สตรอว์เบอร์รี", "Strawberry", listOf("สตรอว์เบอร์รี", "strawberry", "berry")),
    APPLE("apple", "แอปเปิล", "Apple", listOf("แอปเปิล", "apple")),
    WATERMELON("watermelon", "แตงโม", "Watermelon", listOf("แตงโม", "watermelon")),
    MANGOSTEEN("mangosteen", "มังคุด", "Mangosteen", listOf("มังคุด", "mangosteen")),
    DURIAN("durian", "ทุเรียน", "Durian", listOf("ทุเรียน", "durian"));

    companion object {
        fun fromId(id: String?): FruitType? =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) }
    }
}

enum class RipenessStage(
    val id: String,
    val labelTh: String,
    val labelEn: String
) {
    UNRIPE("unripe", "ยังไม่สุก (ดิบ)", "Unripe / Raw"),
    TURNING("turning", "ใกล้สุก / เริ่มสุก", "Almost Ripe / Turning"),
    RIPE("ripe", "สุกพอดีพร้อมทาน", "Ripe / Ready to Eat"),
    OVERRIPE("overripe", "สุกงอม", "Overripe");

    companion object {
        fun fromStringOrNull(raw: String?): RipenessStage? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) || it.id.equals(raw?.trim(), ignoreCase = true) }
    }
}

data class FruitColorStageGuide(
    val stage: RipenessStage,
    val colorLabelTh: String,
    val colorLabelEn: String,
    val previewHex: String
)

data class FruitRipenessAssessment(
    val fruitType: FruitType?,
    val fruitNameTh: String,
    val fruitNameEn: String,
    val detectedColorTh: String,
    val detectedColorEn: String,
    val stage: RipenessStage,
    val statusSummaryTh: String,
    val statusSummaryEn: String,
    val adviceTh: String,
    val adviceEn: String,
    val stageChart: List<FruitColorStageGuide> = emptyList(),
    val isManualFruitSelection: Boolean = false
)

data class ColorAddMapping(
    val colorKey: String,
    val baseColorTh: String,
    val baseColorEn: String,
    val formulaComponentsTh: List<String>,
    val formulaExpression: String,
    val officialAssetFileName: String,
    val componentAssetFiles: List<String>,
    val descriptionTh: String,
    val descriptionEn: String,
    val isPrimarySymbol: Boolean
)

data class DetectedColorChip(
    val family: ColorFamily,
    val shade: ShadeIntensity,
    val nameTh: String,
    val nameEn: String,
    val hexCode: String,
    val rgbInt: Int,
    val colorAddMapping: ColorAddMapping
)

enum class WhiteBalanceMode(
    val id: String,
    val labelTh: String,
    val labelEn: String
) {
    OFF(
        id = "off",
        labelTh = "ปิดสมดุลแสง",
        labelEn = "WB Off"
    ),
    AUTO_GRAY_WORLD(
        id = "auto",
        labelTh = "สมดุลแสงอัตโนมัติ",
        labelEn = "Auto WB"
    ),
    WHITE_CARD(
        id = "white_card",
        labelTh = "เทียบสีขาวแล้ว",
        labelEn = "White Card"
    )
}

data class WhiteCalibrationProfile(
    val refR: Int,
    val refG: Int,
    val refB: Int,
    val gainR: Float,
    val gainG: Float,
    val gainB: Float
) {
    val refHexCode: String
        get() = String.format("#%02X%02X%02X", refR.coerceIn(0, 255), refG.coerceIn(0, 255), refB.coerceIn(0, 255))
}

enum class AmbientLightStatus {
    VERY_DARK,
    DIM,
    OPTIMAL,
    VERY_BRIGHT,
    UNAVAILABLE
}

data class AmbientLightReading(
    val lux: Float?,
    val status: AmbientLightStatus,
    val labelTh: String,
    val labelEn: String
)

data class PixelSampleResult(
    val hexCode: String,
    val r: Int,
    val g: Int,
    val b: Int,
    val rgbInt: Int,
    val hue: Float,
    val saturation: Float,
    val value: Float,
    val luminance: Float,
    val lightingCondition: LightingCondition,
    val estimatedFamily: ColorFamily,
    val estimatedShade: ShadeIntensity,
    val estimatedNameTh: String,
    val estimatedNameEn: String,
    val imageDistinctColors: List<DetectedColorChip>,
    val rawHexCode: String = hexCode,
    val rawR: Int = r,
    val rawG: Int = g,
    val rawB: Int = b,
    val labL: Float = 0f,
    val labA: Float = 0f,
    val labB: Float = 0f,
    val whiteBalanceApplied: Boolean = false,
    val calibrationMode: WhiteBalanceMode = WhiteBalanceMode.OFF,
    val ambientLux: Float? = null
)

data class ColorConfusionWarning(
    val profile: ColorVisionProfile,
    val conflictingColors: List<DetectedColorChip>,
    val warningMessageTh: String,
    val disclaimerTh: String,
    val warningMessageEn: String = "",
    val disclaimerEn: String = "Note: This is an initial estimate based on your selected profile. Individual color perception varies."
)

data class ColorAnalysisResult(
    val objectNameTh: String,
    val objectNameEn: String,
    val colorNameTh: String,
    val colorNameEn: String,
    val shadeDescriptionTh: String,
    val hexCode: String,
    val rgbInt: Int,
    val rgbText: String,
    val colorFamily: ColorFamily,
    val shadeIntensity: ShadeIntensity,
    val confidence: Float,
    val confidenceLabelTh: String,
    val isLowConfidence: Boolean,
    val lightingCondition: LightingCondition,
    val lightingWarningTh: String?,
    val colorAddMapping: ColorAddMapping,
    val confusionWarning: ColorConfusionWarning?,
    val analysisNoteTh: String,
    val analyzedOnline: Boolean,
    val disclaimerTh: String,
    val shadeDescriptionEn: String = shadeIntensity.labelEn,
    val confidenceLabelEn: String = "",
    val lightingWarningEn: String? = lightingCondition.warningEn,
    val analysisNoteEn: String = "",
    val disclaimerEn: String = "Color names and symbols are estimated from pixel telemetry and AI. Lighting and white balance may affect appearance.",
    val fruitRipeness: FruitRipenessAssessment? = null,
    val labText: String = "",
    val calibrationSummaryTh: String? = null,
    val calibrationSummaryEn: String? = null
)
