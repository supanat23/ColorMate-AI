package com.example.color

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.ColorAnalysisResult
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.DetectedColorChip
import com.example.model.FruitType
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.model.ShadeIntensity
import com.example.model.WhiteBalanceMode
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CrosshairContrastPalette(
    val primaryColorInt: Int,
    val haloColorInt: Int,
    val backgroundLuminance: Float
)

object PixelColorAnalyzer {

    /**
     * Picks high-luminance-contrast crosshair colors (white-on-dark or black-on-light)
     * plus an opposite-polarity halo so the crosshair stays clearly visible for all
     * color vision profiles including complete achromatopsia.
     */
    fun computeCrosshairContrastPalette(rgbInt: Int): CrosshairContrastPalette {
        val r = ((rgbInt ushr 16) and 0xFF) / 255f
        val g = ((rgbInt ushr 8) and 0xFF) / 255f
        val b = (rgbInt and 0xFF) / 255f
        val luminance = (0.2126f * r + 0.7152f * g + 0.0722f * b).coerceIn(0f, 1f)
        val isLightBackground = luminance >= 0.45f
        val white = 0xFFFFFFFF.toInt()
        val nearBlack = 0xFF050505.toInt()
        return if (isLightBackground) {
            CrosshairContrastPalette(
                primaryColorInt = nearBlack,
                haloColorInt = white,
                backgroundLuminance = luminance
            )
        } else {
            CrosshairContrastPalette(
                primaryColorInt = white,
                haloColorInt = nearBlack,
                backgroundLuminance = luminance
            )
        }
    }

    fun analyzeBitmapRegion(
        bitmap: Bitmap,
        normalizedX: Float = 0.5f,
        normalizedY: Float = 0.5f,
        gains: RgbChannelGains = RgbChannelGains(),
        ambientLux: Float? = null
    ): PixelSampleResult {
        val (r, g, b) = sampleRawMedianRgb(bitmap, normalizedX, normalizedY)
        val distinctColors = extractDistinctImageColors(bitmap, gains)
        return analyzeRgb(
            r = r,
            g = g,
            b = b,
            distinctColors = distinctColors,
            gains = gains,
            ambientLux = ambientLux
        )
    }

    /**
     * Fast single-patch sampler for live camera preview frames and real-time crosshair dragging
     * (reuses cached distinct scene colors when provided instead of re-scanning the 14x14 grid).
     */
    fun analyzeCenterPatchQuick(
        bitmap: Bitmap,
        normalizedX: Float = 0.5f,
        normalizedY: Float = 0.5f,
        distinctColors: List<DetectedColorChip> = emptyList(),
        gains: RgbChannelGains = RgbChannelGains(),
        ambientLux: Float? = null
    ): PixelSampleResult {
        val (r, g, b) = sampleRawMedianRgb(bitmap, normalizedX, normalizedY)
        return analyzeRgb(
            r = r,
            g = g,
            b = b,
            distinctColors = distinctColors,
            gains = gains,
            ambientLux = ambientLux
        )
    }

    fun sampleRawMedianRgb(
        bitmap: Bitmap,
        normalizedX: Float,
        normalizedY: Float
    ): Triple<Int, Int, Int> {
        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)
        val centerX = (normalizedX.coerceIn(0f, 1f) * (width - 1)).roundToInt()
        val centerY = (normalizedY.coerceIn(0f, 1f) * (height - 1)).roundToInt()

        val radius = max(4, min(width, height) / 40).coerceAtMost(14)
        val xStart = (centerX - radius).coerceAtLeast(0)
        val xEnd = (centerX + radius).coerceAtMost(width - 1)
        val yStart = (centerY - radius).coerceAtLeast(0)
        val yEnd = (centerY + radius).coerceAtMost(height - 1)

        val reds = ArrayList<Int>()
        val greens = ArrayList<Int>()
        val blues = ArrayList<Int>()

        for (y in yStart..yEnd) {
            for (x in xStart..xEnd) {
                val pixel = bitmap.getPixel(x, y)
                reds.add(Color.red(pixel))
                greens.add(Color.green(pixel))
                blues.add(Color.blue(pixel))
            }
        }

        // Use median channel values to reject specular highlights / noise spikes
        return Triple(medianOf(reds), medianOf(greens), medianOf(blues))
    }

    fun analyzeRgb(
        r: Int,
        g: Int,
        b: Int,
        distinctColors: List<DetectedColorChip> = emptyList(),
        gains: RgbChannelGains = RgbChannelGains(),
        ambientLux: Float? = null
    ): PixelSampleResult {
        val rawR = r.coerceIn(0, 255)
        val rawG = g.coerceIn(0, 255)
        val rawB = b.coerceIn(0, 255)
        val rawHex = String.format("#%02X%02X%02X", rawR, rawG, rawB)

        val wbApplied = gains.mode != WhiteBalanceMode.OFF && gains.hasAdjustment
        val (clampedR, clampedG, clampedB) = if (wbApplied) {
            gains.applyTo(rawR, rawG, rawB)
        } else {
            Triple(rawR, rawG, rawB)
        }

        val hex = String.format("#%02X%02X%02X", clampedR, clampedG, clampedB)
        val rgbInt = packRgb(clampedR, clampedG, clampedB)

        val (hue, sat, value) = rgbToHsv(clampedR, clampedG, clampedB)
        val luminance = (0.2126f * clampedR + 0.7152f * clampedG + 0.0722f * clampedB) / 255f
        val lab = CieLabColorSpace.rgbToLab(clampedR, clampedG, clampedB)

        val lighting = when {
            value < 0.14f || luminance < 0.08f || (ambientLux != null && ambientLux < 20f && luminance < 0.25f) ->
                LightingCondition.TOO_DARK
            (luminance > 0.94f && sat < 0.12f) || (ambientLux != null && ambientLux > 15_000f && luminance > 0.85f) ->
                LightingCondition.TOO_BRIGHT
            else -> LightingCondition.NORMAL
        }

        val perceptual = CieLabColorSpace.classifyPerceptually(clampedR, clampedG, clampedB)

        return PixelSampleResult(
            hexCode = hex,
            r = clampedR,
            g = clampedG,
            b = clampedB,
            rgbInt = rgbInt,
            hue = hue,
            saturation = sat,
            value = value,
            luminance = luminance,
            lightingCondition = lighting,
            estimatedFamily = perceptual.family,
            estimatedShade = perceptual.shade,
            estimatedNameTh = perceptual.nameTh,
            estimatedNameEn = perceptual.nameEn,
            imageDistinctColors = distinctColors,
            rawHexCode = rawHex,
            rawR = rawR,
            rawG = rawG,
            rawB = rawB,
            labL = lab.l.toFloat(),
            labA = lab.a.toFloat(),
            labB = lab.b.toFloat(),
            whiteBalanceApplied = wbApplied,
            calibrationMode = gains.mode,
            ambientLux = ambientLux
        )
    }

    fun extractDistinctImageColors(
        bitmap: Bitmap,
        gains: RgbChannelGains = RgbChannelGains()
    ): List<DetectedColorChip> {
        val gridCols = 14
        val gridRows = 14
        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)

        val bucketCounts = LinkedHashMap<ColorFamily, MutableList<Triple<Int, Int, Int>>>()
        var totalSamples = 0

        for (row in 1 until gridRows) {
            val y = (row.toFloat() / gridRows * height).roundToInt().coerceIn(0, height - 1)
            for (col in 1 until gridCols) {
                val x = (col.toFloat() / gridCols * width).roundToInt().coerceIn(0, width - 1)
                val px = bitmap.getPixel(x, y)
                val (r, g, b) = gains.applyTo(Color.red(px), Color.green(px), Color.blue(px))
                val match = CieLabColorSpace.classifyPerceptually(r, g, b)
                bucketCounts.getOrPut(match.family) { mutableListOf() }.add(Triple(r, g, b))
                totalSamples++
            }
        }

        if (totalSamples == 0) return emptyList()

        return bucketCounts.entries
            .filter { it.value.size >= max(4, (totalSamples * 0.06f).roundToInt()) }
            .sortedByDescending { it.value.size }
            .take(5)
            .map { (family, samples) ->
                val avgR = samples.map { it.first }.average().roundToInt().coerceIn(0, 255)
                val avgG = samples.map { it.second }.average().roundToInt().coerceIn(0, 255)
                val avgB = samples.map { it.third }.average().roundToInt().coerceIn(0, 255)
                val match = CieLabColorSpace.classifyPerceptually(avgR, avgG, avgB)
                val finalFamily = match.family
                DetectedColorChip(
                    family = finalFamily,
                    shade = match.shade,
                    nameTh = match.nameTh,
                    nameEn = match.nameEn,
                    hexCode = String.format("#%02X%02X%02X", avgR, avgG, avgB),
                    rgbInt = packRgb(avgR, avgG, avgB),
                    colorAddMapping = ColorAddCatalog.resolve(finalFamily, match.shade)
                )
            }
    }

    fun rgbToHsv(r: Int, g: Int, b: Int): Triple<Float, Float, Float> {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val maxC = max(rf, max(gf, bf))
        val minC = min(rf, min(gf, bf))
        val delta = maxC - minC

        val hue = when {
            delta < 0.0001f -> 0f
            maxC == rf -> 60f * (((gf - bf) / delta) % 6f)
            maxC == gf -> 60f * (((bf - rf) / delta) + 2f)
            else -> 60f * (((rf - gf) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        val sat = if (maxC < 0.0001f) 0f else delta / maxC
        return Triple(hue, sat, maxC)
    }

    fun classifyHsv(hue: Float, sat: Float, value: Float): Pair<ColorFamily, ShadeIntensity> {
        if (value < 0.14f) return ColorFamily.BLACK to ShadeIntensity.DARK
        if (sat < 0.13f || (sat < 0.17f && value < 0.65f)) {
            return when {
                value >= 0.85f -> ColorFamily.WHITE to ShadeIntensity.LIGHT
                value <= 0.35f -> ColorFamily.GREY to ShadeIntensity.DARK
                value >= 0.65f -> ColorFamily.GREY to ShadeIntensity.LIGHT
                else -> ColorFamily.GREY to ShadeIntensity.STANDARD
            }
        }

        val family = when {
            hue < 14f || hue >= 344f -> {
                if (sat < 0.55f && value > 0.72f) ColorFamily.PINK
                else if (hue in 7f..14f && (value < 0.45f || (sat < 0.46f && value < 0.72f))) ColorFamily.BROWN
                else ColorFamily.RED
            }
            hue < 38f -> {
                val isBrightPeach = value >= 0.86f && sat >= 0.28f && hue >= 18f
                val isTrueOrange = (value >= 0.68f && sat >= 0.55f) ||
                    (value >= 0.80f && sat >= 0.42f && hue >= 16f) ||
                    isBrightPeach
                if (isTrueOrange) ColorFamily.ORANGE
                else ColorFamily.BROWN
            }
            hue < 66f -> ColorFamily.YELLOW
            hue < 165f -> ColorFamily.GREEN
            hue < 252f -> ColorFamily.BLUE
            hue < 312f -> ColorFamily.PURPLE
            else -> ColorFamily.PINK
        }

        val shade = when {
            family == ColorFamily.PINK -> ShadeIntensity.LIGHT
            value < 0.46f -> ShadeIntensity.DARK
            sat < 0.58f && value > 0.74f -> ShadeIntensity.LIGHT
            else -> ShadeIntensity.STANDARD
        }

        return family to shade
    }

    /**
     * Produces intuitive, everyday Thai & English color names that ordinary people recognize
     * immediately (e.g. สีแดงเลือดหมู, สีครีม, สีเขียวตอง, สีกรมท่า, สีเทาควันบุหรี่).
     */
    fun buildThaiAndEnglishColorName(
        family: ColorFamily,
        shade: ShadeIntensity,
        hue: Float = 0f,
        sat: Float = 0.7f,
        value: Float = 0.7f
    ): Pair<String, String> {
        return when (family) {
            ColorFamily.RED -> when (shade) {
                ShadeIntensity.DARK ->
                    if (value < 0.42f) "สีแดงเลือดหมู (แดงเข้ม)" to "Maroon / Dark Red"
                    else "สีแดงเข้ม" to "Dark Red"
                ShadeIntensity.LIGHT -> "สีแดงอมชมพู (แดงอ่อน)" to "Coral / Light Red"
                ShadeIntensity.STANDARD ->
                    if (sat > 0.78f && value > 0.75f) "สีแดงสด" to "Bright Red"
                    else "สีแดง" to "Red"
            }

            ColorFamily.ORANGE -> when (shade) {
                ShadeIntensity.LIGHT ->
                    if (sat < 0.48f) "สีส้มพีช (สีส้มอ่อน)" to "Peach / Light Orange"
                    else "สีส้มอ่อน" to "Light Orange"
                ShadeIntensity.DARK -> "สีส้มอิฐ (สีส้มเข้ม)" to "Burnt Orange"
                ShadeIntensity.STANDARD ->
                    if (sat > 0.80f && value > 0.82f) "สีส้มสด" to "Bright Orange"
                    else "สีส้ม" to "Orange"
            }

            ColorFamily.YELLOW -> when (shade) {
                ShadeIntensity.LIGHT ->
                    if (sat < 0.36f && value > 0.84f) "สีครีม (เหลืองนวล)" to "Cream / Pale Yellow"
                    else "สีเหลืองอ่อน" to "Light Yellow"
                ShadeIntensity.DARK -> "สีเหลืองมัสตาร์ด (เหลืองเข้ม)" to "Mustard Yellow"
                ShadeIntensity.STANDARD ->
                    if (sat > 0.75f && value > 0.82f) "สีเหลืองสด" to "Bright Yellow"
                    else "สีเหลือง" to "Yellow"
            }

            ColorFamily.GREEN -> when (shade) {
                ShadeIntensity.LIGHT ->
                    if (hue in 66f..98f) "สีเขียวตอง (เขียวอ่อน)" to "Lime / Light Green"
                    else "สีเขียวอ่อน" to "Light Green"
                ShadeIntensity.DARK -> "สีเขียวแก่ (เขียวเข้ม)" to "Forest / Dark Green"
                ShadeIntensity.STANDARD -> when {
                    hue >= 145f -> "สีเขียวมิ้นต์ (เขียวอมฟ้า)" to "Mint Green"
                    hue in 66f..92f -> "สีเขียวตอง" to "Lime Green"
                    else -> "สีเขียวใบไม้" to "Leaf Green"
                }
            }

            ColorFamily.BLUE -> when (shade) {
                ShadeIntensity.LIGHT -> "สีฟ้า" to "Sky Blue"
                ShadeIntensity.DARK -> "สีน้ำเงินกรมท่า (น้ำเงินเข้ม)" to "Navy Blue"
                ShadeIntensity.STANDARD -> when {
                    hue in 165f..202f -> "สีฟ้าอมเขียว" to "Teal Blue"
                    hue in 202f..222f -> "สีฟ้าน้ำทะเล" to "Ocean Blue"
                    else -> "สีน้ำเงิน" to "Blue"
                }
            }

            ColorFamily.PURPLE -> when (shade) {
                ShadeIntensity.LIGHT -> "สีม่วงอ่อน (ลาเวนเดอร์)" to "Lavender / Light Purple"
                ShadeIntensity.DARK -> "สีม่วงเข้ม (ม่วงเปลือกมังคุด)" to "Deep Purple"
                ShadeIntensity.STANDARD ->
                    if (hue >= 285f) "สีม่วงอมชมพู" to "Magenta Purple"
                    else "สีม่วง" to "Purple"
            }

            ColorFamily.PINK -> when {
                sat > 0.72f && value > 0.65f -> "สีชมพูบานเย็น" to "Hot Pink"
                sat < 0.38f && value > 0.82f -> "สีชมพูอ่อน (พาสเทล)" to "Pastel Pink"
                else -> "สีชมพู" to "Pink"
            }

            ColorFamily.BROWN -> when (shade) {
                ShadeIntensity.LIGHT -> "สีน้ำตาลอ่อน (สีเบจ/กากี)" to "Beige / Light Brown"
                ShadeIntensity.DARK -> "สีน้ำตาลเข้ม (สีโกโก้)" to "Dark Chocolate Brown"
                ShadeIntensity.STANDARD -> "สีน้ำตาล" to "Brown"
            }

            ColorFamily.BLACK -> "สีดำ" to "Black"

            ColorFamily.WHITE ->
                if (sat > 0.04f || value < 0.94f) "สีขาวนวล (ขาวครีม)" to "Off-White / Cream"
                else "สีขาว" to "White"

            ColorFamily.GREY -> when (shade) {
                ShadeIntensity.LIGHT -> "สีเทาอ่อน (สีเงิน)" to "Light Grey"
                ShadeIntensity.DARK -> "สีเทาเข้ม (สีถ่าน)" to "Charcoal Grey"
                ShadeIntensity.STANDARD -> "สีเทา" to "Grey"
            }
        }
    }

    fun buildLocalColorAnalysisResult(
        pixelSample: PixelSampleResult,
        visionProfile: ColorVisionProfile,
        confusionAlertEnabled: Boolean,
        selectedFruit: FruitType? = null
    ): ColorAnalysisResult {
        val family = pixelSample.estimatedFamily
        val shade = pixelSample.estimatedShade
        val mapping = ColorAddCatalog.resolve(family, shade)

        val primaryChip = DetectedColorChip(
            family = family,
            shade = shade,
            nameTh = pixelSample.estimatedNameTh,
            nameEn = pixelSample.estimatedNameEn,
            hexCode = pixelSample.hexCode,
            rgbInt = pixelSample.rgbInt,
            colorAddMapping = mapping
        )

        val confusionWarning = if (confusionAlertEnabled) {
            ColorConfusionDetector.evaluate(
                profile = visionProfile,
                primaryChip = primaryChip,
                sceneChips = pixelSample.imageDistinctColors
            )
        } else {
            null
        }

        val isLightingNormal = pixelSample.lightingCondition == LightingCondition.NORMAL
        val confidence = if (isLightingNormal) 0.88f else 0.58f
        val confidencePct = (confidence * 100f).roundToInt()
        val confidenceLabel = if (isLightingNormal) {
            "มั่นใจสูง ($confidencePct%)"
        } else {
            "ความมั่นใจปานกลาง-ต่ำ ($confidencePct%) — สภาพแสงอาจส่งผลต่อสี"
        }
        val confidenceLabelEn = if (isLightingNormal) {
            "High ($confidencePct%)"
        } else {
            "Moderate-Low ($confidencePct%) — lighting may affect accuracy"
        }

        val noteTh = when (pixelSample.lightingCondition) {
            LightingCondition.TOO_DARK ->
                "วัดค่าสีจากพิกเซลที่เลือกเรียบร้อยแล้ว จุดนี้ค่อนข้างมืด แนะนำให้เปิดไฟฉายหรือถ่ายในที่สว่างเพื่อความแม่นยำยิ่งขึ้น"
            LightingCondition.TOO_BRIGHT ->
                "วัดค่าสีจากพิกเซลที่เลือกเรียบร้อยแล้ว จุดนี้มีแสงจ้ามาก แนะนำให้เลี่ยงแสงสะท้อนเพื่อค่าสีที่ตรงขึ้น"
            LightingCondition.NORMAL ->
                "วิเคราะห์ค่าสีจากพิกเซลที่เลือก พร้อมเทียบสัญลักษณ์ ColorADD® และตรวจสอบคู่สีเสี่ยงสับสนเรียบร้อยแล้ว"
        }

        val noteEn = when (pixelSample.lightingCondition) {
            LightingCondition.TOO_DARK ->
                "Sampled pixel color. The area is dark—turn on the flashlight or move to brighter light for better accuracy."
            LightingCondition.TOO_BRIGHT ->
                "Sampled pixel color. Strong glare detected—try avoiding direct reflections for truer color."
            LightingCondition.NORMAL ->
                "Analyzed real pixel color, matched ColorADD® symbol, and checked confusion color pairs."
        }

        val fruitRipeness = selectedFruit?.let { fruit ->
            FruitRipenessAnalyzer.evaluate(
                fruitType = fruit,
                pixelSample = pixelSample,
                isManualSelection = true
            )
        }

        val labText = "CIE L*a*b*: L* ${pixelSample.labL.roundToInt()} • a* ${pixelSample.labA.roundToInt()} • b* ${pixelSample.labB.roundToInt()}"
        val calPartsTh = buildList {
            if (pixelSample.calibrationMode == WhiteBalanceMode.WHITE_CARD) {
                add("เทียบสีขาวอ้างอิงแล้ว")
            } else if (pixelSample.calibrationMode == WhiteBalanceMode.AUTO_GRAY_WORLD) {
                add(if (pixelSample.whiteBalanceApplied) "ปรับสมดุลแสงขาวอัตโนมัติ (จาก ${pixelSample.rawHexCode})" else "สมดุลแสงอัตโนมัติ (แสงปกติ)")
            }
            pixelSample.ambientLux?.let { lux ->
                add("เซนเซอร์แสง ${lux.roundToInt()} lx")
            }
        }
        val calPartsEn = buildList {
            if (pixelSample.calibrationMode == WhiteBalanceMode.WHITE_CARD) {
                add("White card calibrated")
            } else if (pixelSample.calibrationMode == WhiteBalanceMode.AUTO_GRAY_WORLD) {
                add(if (pixelSample.whiteBalanceApplied) "Auto white-balance applied (raw ${pixelSample.rawHexCode})" else "Auto WB active")
            }
            pixelSample.ambientLux?.let { lux ->
                add("Ambient ${lux.roundToInt()} lx")
            }
        }

        return ColorAnalysisResult(
            objectNameTh = selectedFruit?.nameTh ?: "จุดที่เลือกในภาพ",
            objectNameEn = selectedFruit?.nameEn ?: "Selected Target Area",
            colorNameTh = pixelSample.estimatedNameTh,
            colorNameEn = pixelSample.estimatedNameEn,
            shadeDescriptionTh = shade.labelTh,
            hexCode = pixelSample.hexCode,
            rgbInt = pixelSample.rgbInt,
            rgbText = "RGB(${pixelSample.r}, ${pixelSample.g}, ${pixelSample.b})",
            colorFamily = family,
            shadeIntensity = shade,
            confidence = confidence,
            confidenceLabelTh = confidenceLabel,
            isLowConfidence = !isLightingNormal,
            lightingCondition = pixelSample.lightingCondition,
            lightingWarningTh = pixelSample.lightingCondition.warningTh,
            colorAddMapping = mapping,
            confusionWarning = confusionWarning,
            analysisNoteTh = noteTh,
            analyzedOnline = false,
            disclaimerTh = "ค่าสีและสัญลักษณ์คำนวณจากค่าพิกเซลจริงในระบบ CIE L*a*b* และ CIEDE2000 พร้อมการปรับสมดุลแสงขาว",
            shadeDescriptionEn = shade.labelEn,
            confidenceLabelEn = confidenceLabelEn,
            lightingWarningEn = pixelSample.lightingCondition.warningEn,
            analysisNoteEn = noteEn,
            disclaimerEn = "Color names and symbols are calculated using CIE L*a*b*, CIEDE2000, and white-balance telemetry.",
            fruitRipeness = fruitRipeness,
            labText = labText,
            calibrationSummaryTh = calPartsTh.takeIf { it.isNotEmpty() }?.joinToString(" • "),
            calibrationSummaryEn = calPartsEn.takeIf { it.isNotEmpty() }?.joinToString(" • ")
        )
    }

    private fun medianOf(values: List<Int>): Int {
        if (values.isEmpty()) return 0
        val sorted = values.sorted()
        return sorted[sorted.size / 2]
    }

    private fun packRgb(r: Int, g: Int, b: Int): Int =
        (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
}
