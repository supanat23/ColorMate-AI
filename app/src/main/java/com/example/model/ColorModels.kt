package com.example.model

enum class ColorVisionProfile(
    val id: String,
    val titleTh: String,
    val titleEn: String,
    val descriptionTh: String
) {
    NONE(
        id = "none",
        titleTh = "ประเมินทั่วไป (ไม่ระบุโปรไฟล์)",
        titleEn = "General Assessment",
        descriptionTh = "แจ้งเตือนคู่สีที่มักสับสนได้ง่ายในภาพรวม (เป็นการประเมินเบื้องต้นเท่านั้น)"
    ),
    PROTAN(
        id = "protan",
        titleTh = "ตาบอดสีแดง (Protanopia)",
        titleEn = "Protanopia (Red-Weak)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีแดง–เขียว แดง–น้ำตาล และม่วง–น้ำเงิน"
    ),
    DEUTAN(
        id = "deutan",
        titleTh = "ตาบอดสีเขียว (Deuteranopia)",
        titleEn = "Deuteranopia (Green-Weak)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีเขียว–แดง เขียว–ส้ม ชมพู–เทา และม่วง–น้ำเงิน"
    ),
    TRITAN(
        id = "tritan",
        titleTh = "ตาบอดสีน้ำเงิน–เหลือง (Tritanopia)",
        titleEn = "Tritanopia (Blue-Yellow)",
        descriptionTh = "เน้นแจ้งเตือนคู่สีน้ำเงิน–เขียว เหลือง–ชมพู และน้ำเงิน–เทา"
    ),
    ACHROMATOPSIA(
        id = "achromatopsia",
        titleTh = "ตาบอดสีทุกสี (Achromatopsia)",
        titleEn = "Achromatopsia (Monochromacy)",
        descriptionTh = "มองเห็นเป็นโทนขาว–ดำ–เทา ไม่เห็นสีสัน เน้นแยกด้วยระดับความสว่างและสัญลักษณ์ ColorADD"
    );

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

enum class LightingCondition(val warningTh: String?) {
    TOO_DARK("ภาพค่อนข้างมืด แสงน้อยอาจทำให้ค่าสีเพี้ยน ควรเพิ่มแสงและถ่ายใหม่"),
    NORMAL(null),
    TOO_BRIGHT("ภาพสว่างจ้าเกินไป แสงสะท้อนอาจทำให้สีซีดลง ควรเลี่ยงแสงจ้าและถ่ายใหม่")
}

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
    val imageDistinctColors: List<DetectedColorChip>
)

data class ColorConfusionWarning(
    val profile: ColorVisionProfile,
    val conflictingColors: List<DetectedColorChip>,
    val warningMessageTh: String,
    val disclaimerTh: String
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
    val disclaimerTh: String
)
