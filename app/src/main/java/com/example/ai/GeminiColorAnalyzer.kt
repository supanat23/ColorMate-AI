package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.color.ColorAddCatalog
import com.example.color.ColorConfusionDetector
import com.example.color.FruitRipenessAnalyzer
import com.example.model.ColorAnalysisResult
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.DetectedColorChip
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.model.RipenessStage
import com.example.model.ShadeIntensity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiColorAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

interface ColorAnalysisService {
    suspend fun analyzeColor(
        bitmap: Bitmap,
        normalizedX: Float,
        normalizedY: Float,
        pixelSample: PixelSampleResult,
        visionProfile: ColorVisionProfile,
        confusionAlertEnabled: Boolean
    ): ColorAnalysisResult
}

class GeminiColorAnalyzer : ColorAnalysisService {

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "objectNameTh" to Schema.string(description = "Detected object name in Thai, separate from its color"),
            "objectNameEn" to Schema.string(description = "Detected object name in English"),
            "colorNameTh" to Schema.string(description = "Everyday easy-to-understand Thai color name such as สีแดงเลือดหมู, สีเขียวใบไม้, สีเขียวตอง, สีฟ้า, สีน้ำเงินกรมท่า, สีครีม, สีน้ำตาลโกโก้, สีชมพูบานเย็น"),
            "colorNameEn" to Schema.string(description = "Clear everyday English color name such as Maroon, Leaf Green, Sky Blue, Navy Blue, Cream"),
            "shadeDescriptionTh" to Schema.string(description = "Short Thai shade description such as โทนเข้ม, โทนอ่อน, โทนสว่าง, โทนกลาง"),
            "colorFamily" to Schema.enumeration(
                values = ColorFamily.entries.map { it.name },
                description = "Primary color family enum"
            ),
            "shadeIntensity" to Schema.enumeration(
                values = ShadeIntensity.entries.map { it.name },
                description = "Shade intensity enum: LIGHT, STANDARD, or DARK"
            ),
            "confidence" to Schema.double(description = "Confidence score between 0.0 and 1.0"),
            "lightingQuality" to Schema.enumeration(
                values = listOf("GOOD", "TOO_DARK", "TOO_BRIGHT", "UNEVEN"),
                description = "Lighting assessment at the target area"
            ),
            "secondaryColorFamilies" to Schema.array(
                items = Schema.enumeration(values = ColorFamily.entries.map { it.name }),
                description = "Up to 3 other prominent color families visible elsewhere in the image"
            ),
            "analysisNoteTh" to Schema.string(description = "Concise 1-2 sentence Thai explanation of the color and lighting"),
            "analysisNoteEn" to Schema.string(description = "Concise 1-2 sentence English explanation of the color and lighting"),
            "isFruit" to Schema.boolean(description = "True if the target object at X,Y is a fruit or edible produce whose color reflects ripeness"),
            "fruitNameTh" to Schema.string(description = "Fruit name in Thai if isFruit is true, else empty string"),
            "fruitNameEn" to Schema.string(description = "Fruit name in English if isFruit is true, else empty string"),
            "ripenessStage" to Schema.enumeration(
                values = listOf("UNRIPE", "TURNING", "RIPE", "OVERRIPE", "NOT_APPLICABLE"),
                description = "Estimated fruit ripeness stage based on detected color and appearance"
            ),
            "ripenessDetailTh" to Schema.string(description = "Short Thai explanation of ripeness based on color (e.g. เปลือกสีเขียว ยังไม่สุก), or empty if not a fruit"),
            "ripenessDetailEn" to Schema.string(description = "Short English explanation of ripeness based on color (e.g. Green peel indicates unripe fruit), or empty if not a fruit")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = this@GeminiColorAnalyzer.responseSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    override suspend fun analyzeColor(
        bitmap: Bitmap,
        normalizedX: Float,
        normalizedY: Float,
        pixelSample: PixelSampleResult,
        visionProfile: ColorVisionProfile,
        confusionAlertEnabled: Boolean
    ): ColorAnalysisResult {
        val scaledBitmap = downscaleForVision(bitmap, maxDim = 1024)
        val xPct = (normalizedX * 100f).roundToInt().coerceIn(0, 100)
        val yPct = (normalizedY * 100f).roundToInt().coerceIn(0, 100)

        val promptText = """
            You are ColorMate AI, an accessibility color recognition assistant for people with color vision deficiency.
            Analyze the attached image carefully.
            The user selected a target point at approximately X=$xPct%, Y=$yPct% from top-left.
            Real pixel telemetry sampled at that exact point:
            - HEX: ${pixelSample.hexCode}
            - RGB: (${pixelSample.r}, ${pixelSample.g}, ${pixelSample.b})
            - HSV: (${pixelSample.hue.roundToInt()} deg, ${(pixelSample.saturation * 100).roundToInt()}%, ${(pixelSample.value * 100).roundToInt()}%)
            - Pixel-estimated color: ${pixelSample.estimatedNameEn} (${pixelSample.estimatedNameTh})

            Instructions:
            1. Identify the object or surface at X=$xPct%, Y=$yPct% SEPARATELY from its color (objectNameTh, objectNameEn).
            2. Determine the true perceived color and shade of that selected region using both the visual context (white balance, shadows, material) and the pixel telemetry.
            3. Provide everyday, easy-to-understand Thai and English color names that ordinary people use in daily life (e.g. สีแดงเลือดหมู, สีเขียวใบไม้, สีเขียวตอง, สีครีม, สีน้ำเงินกรมท่า, สีชมพูบานเย็น, สีน้ำตาลโกโก้ — avoid obscure technical jargon) and shadeDescriptionTh.
            4. Map the color accurately to colorFamily and shadeIntensity.
            5. Rate confidence honestly (0.0 to 1.0). Lower confidence (< 0.65) if lighting is harsh, very dark, shadowed, or ambiguous.
            6. List up to 3 other distinct color families visible in the image (secondaryColorFamilies) to assist with color confusion alerts.
            7. Write analysisNoteTh (polite Thai) and analysisNoteEn (clear English) explaining the color and lighting.
            8. If the object at X=$xPct%, Y=$yPct% is a fruit (such as banana/กล้วย, mango/มะม่วง, papaya/มะละกอ, tomato/มะเขือเทศ, avocado/อะโวคาโด, orange/ส้ม, pineapple/สับปะรด, strawberry, apple, durian, mangosteen, etc.), set isFruit=true, identify fruitNameTh and fruitNameEn, classify ripenessStage (UNRIPE, TURNING, RIPE, OVERRIPE) based on its detected skin/flesh color, and give practical ripeness guidance in ripenessDetailTh and ripenessDetailEn. Otherwise set isFruit=false and ripenessStage=NOT_APPLICABLE.
        """.trimIndent()

        val visionPrompt = content {
            image(scaledBitmap)
            text(promptText)
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(visionPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI ไม่สามารถส่งผลลัพธ์กลับมาได้ กรุณาลองใหม่อีกครั้ง")
        }

        val json = JSONObject(jsonText)
        val objectNameTh = json.optString("objectNameTh", "วัตถุที่เลือก").ifBlank { "วัตถุที่เลือก" }
        val objectNameEn = json.optString("objectNameEn", "Selected Object").ifBlank { "Selected Object" }
        val family = ColorFamily.fromStringOrNull(json.optString("colorFamily"))
            ?: pixelSample.estimatedFamily
        val shade = ShadeIntensity.fromStringOrNull(json.optString("shadeIntensity"))
            ?: pixelSample.estimatedShade
        val colorNameTh = json.optString("colorNameTh", pixelSample.estimatedNameTh)
            .ifBlank { pixelSample.estimatedNameTh }
        val colorNameEn = json.optString("colorNameEn", pixelSample.estimatedNameEn)
            .ifBlank { pixelSample.estimatedNameEn }
        val shadeDescriptionTh = json.optString("shadeDescriptionTh", shade.labelTh)
            .ifBlank { shade.labelTh }
        val confidence = json.optDouble("confidence", 0.8).toFloat().coerceIn(0f, 1f)
        val lightingQuality = json.optString("lightingQuality", "GOOD")
        val analysisNoteTh = json.optString("analysisNoteTh", "").trim()
        val analysisNoteEn = json.optString("analysisNoteEn", "").trim()
        val isFruit = json.optBoolean("isFruit", false)
        val fruitNameTh = json.optString("fruitNameTh", "").trim()
        val fruitNameEn = json.optString("fruitNameEn", "").trim()
        val rawRipenessStage = json.optString("ripenessStage", "NOT_APPLICABLE")
        val ripenessDetailTh = json.optString("ripenessDetailTh", "").trim()
        val ripenessDetailEn = json.optString("ripenessDetailEn", "").trim()

        val matchedCatalogFruit = FruitRipenessAnalyzer.detectFruitFromObjectName(
            objectNameTh = fruitNameTh.ifBlank { objectNameTh },
            objectNameEn = fruitNameEn.ifBlank { objectNameEn }
        )

        val fruitRipeness = when {
            isFruit || matchedCatalogFruit != null -> {
                val aiStage = RipenessStage.fromStringOrNull(rawRipenessStage)
                if (aiStage != null) {
                    FruitRipenessAnalyzer.buildFromAi(
                        fruitNameTh = fruitNameTh.ifBlank { matchedCatalogFruit?.nameTh ?: objectNameTh },
                        fruitNameEn = fruitNameEn.ifBlank { matchedCatalogFruit?.nameEn ?: objectNameEn },
                        detectedColorTh = colorNameTh,
                        detectedColorEn = colorNameEn,
                        stage = aiStage,
                        adviceTh = ripenessDetailTh,
                        adviceEn = ripenessDetailEn
                    )
                } else if (matchedCatalogFruit != null) {
                    FruitRipenessAnalyzer.evaluateByColor(
                        fruitType = matchedCatalogFruit,
                        family = family,
                        shade = shade,
                        hue = pixelSample.hue,
                        value = pixelSample.value,
                        detectedColorTh = colorNameTh,
                        detectedColorEn = colorNameEn
                    )
                } else {
                    null
                }
            }
            else -> null
        }

        val effectiveLighting = when {
            pixelSample.lightingCondition != LightingCondition.NORMAL -> pixelSample.lightingCondition
            lightingQuality == "TOO_DARK" -> LightingCondition.TOO_DARK
            lightingQuality == "TOO_BRIGHT" -> LightingCondition.TOO_BRIGHT
            else -> LightingCondition.NORMAL
        }

        val colorAddMapping = ColorAddCatalog.resolve(family, shade)

        val secondaryFamilies = mutableListOf<DetectedColorChip>()
        val secondaryArray = json.optJSONArray("secondaryColorFamilies")
        if (secondaryArray != null) {
            for (i in 0 until secondaryArray.length()) {
                val secFamily = ColorFamily.fromStringOrNull(secondaryArray.optString(i)) ?: continue
                if (secFamily != family && secondaryFamilies.none { it.family == secFamily }) {
                    val matchedPixelChip = pixelSample.imageDistinctColors.firstOrNull { it.family == secFamily }
                    secondaryFamilies.add(
                        matchedPixelChip ?: DetectedColorChip(
                            family = secFamily,
                            shade = ShadeIntensity.STANDARD,
                            nameTh = secFamily.labelTh,
                            nameEn = secFamily.labelEn,
                            hexCode = representativeHexForFamily(secFamily),
                            rgbInt = android.graphics.Color.parseColor(representativeHexForFamily(secFamily)),
                            colorAddMapping = ColorAddCatalog.resolve(secFamily, ShadeIntensity.STANDARD)
                        )
                    )
                }
            }
        }
        // Merge real pixel distinct colors too
        val combinedSceneChips = (pixelSample.imageDistinctColors + secondaryFamilies)
            .distinctBy { it.family }

        val primaryChip = DetectedColorChip(
            family = family,
            shade = shade,
            nameTh = colorNameTh,
            nameEn = colorNameEn,
            hexCode = pixelSample.hexCode,
            rgbInt = pixelSample.rgbInt,
            colorAddMapping = colorAddMapping
        )

        val confusionWarning = if (confusionAlertEnabled) {
            ColorConfusionDetector.evaluate(
                profile = visionProfile,
                primaryChip = primaryChip,
                sceneChips = combinedSceneChips
            )
        } else {
            null
        }

        val isLowConfidence = confidence < 0.65f || effectiveLighting != LightingCondition.NORMAL
        val confidencePct = (confidence * 100f).roundToInt()
        val confidenceLabel = when {
            confidence >= 0.85f -> "มั่นใจสูง ($confidencePct%)"
            confidence >= 0.65f -> "มั่นใจปานกลาง ($confidencePct%)"
            else -> "ความมั่นใจต่ำ ($confidencePct%) — ผลลัพธ์อาจคลาดเคลื่อน แนะนำให้ถ่ายภาพใหม่"
        }
        val confidenceLabelEn = when {
            confidence >= 0.85f -> "High ($confidencePct%)"
            confidence >= 0.65f -> "Moderate ($confidencePct%)"
            else -> "Low ($confidencePct%) — try retaking in clearer lighting"
        }

        return ColorAnalysisResult(
            objectNameTh = objectNameTh,
            objectNameEn = objectNameEn,
            colorNameTh = colorNameTh,
            colorNameEn = colorNameEn,
            shadeDescriptionTh = shadeDescriptionTh,
            hexCode = pixelSample.hexCode,
            rgbInt = pixelSample.rgbInt,
            rgbText = "RGB(${pixelSample.r}, ${pixelSample.g}, ${pixelSample.b})",
            colorFamily = family,
            shadeIntensity = shade,
            confidence = confidence,
            confidenceLabelTh = confidenceLabel,
            isLowConfidence = isLowConfidence,
            lightingCondition = effectiveLighting,
            lightingWarningTh = effectiveLighting.warningTh,
            colorAddMapping = colorAddMapping,
            confusionWarning = confusionWarning,
            analysisNoteTh = analysisNoteTh,
            analyzedOnline = true,
            disclaimerTh = "ค่าสีและสัญลักษณ์เป็นค่าประมาณจากการวิเคราะห์พิกเซลร่วมกับ AI เนื่องจากสภาพแสง กล้อง และสมดุลสีขาวอาจส่งผลต่อสีที่ปรากฏ",
            shadeDescriptionEn = shade.labelEn,
            confidenceLabelEn = confidenceLabelEn,
            lightingWarningEn = effectiveLighting.warningEn,
            analysisNoteEn = analysisNoteEn,
            disclaimerEn = "Color names and symbols are estimated from pixel telemetry and AI. Lighting and white balance may affect appearance.",
            fruitRipeness = fruitRipeness
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun downscaleForVision(source: Bitmap, maxDim: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDim) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val newW = (source.width * scale).roundToInt().coerceAtLeast(1)
        val newH = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    private fun representativeHexForFamily(family: ColorFamily): String = when (family) {
        ColorFamily.RED -> "#D92D20"
        ColorFamily.ORANGE -> "#F97316"
        ColorFamily.YELLOW -> "#EAB308"
        ColorFamily.GREEN -> "#16A34A"
        ColorFamily.BLUE -> "#2563EB"
        ColorFamily.PURPLE -> "#7C3AED"
        ColorFamily.PINK -> "#EC4899"
        ColorFamily.BROWN -> "#854D0E"
        ColorFamily.BLACK -> "#111827"
        ColorFamily.WHITE -> "#F9FAFB"
        ColorFamily.GREY -> "#6B7280"
    }
}
