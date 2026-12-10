package com.example.color

import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

enum class IshiharaPlateCategory {
    CONTROL,
    RED_GREEN_TRANSFORMATION,
    RED_GREEN_VANISHING,
    PROTAN_DEUTAN_DIFFERENTIAL
}

data class IshiharaAnswerOption(
    val id: String,
    val labelTh: String,
    val labelEn: String
)

data class IshiharaPlateSpec(
    val id: String,
    val plateNumber: Int,
    val category: IshiharaPlateCategory,
    val wikimediaFileTitle: String,
    val fallbackImageUrl: String,
    val sourcePageUrl: String,
    val expectedNormalAnswer: String,
    val redGreenAnswer: String? = null,
    val protanHintAnswer: String? = null,
    val deutanHintAnswer: String? = null,
    val options: List<IshiharaAnswerOption>
)

data class IshiharaScreeningResult(
    val recommendedProfile: ColorVisionProfile,
    val confidenceTh: String,
    val confidenceEn: String,
    val summaryTh: String,
    val summaryEn: String,
    val controlPassed: Boolean,
    val redGreenCorrectCount: Int,
    val redGreenTotalCount: Int,
    val differentialAnswerId: String?,
    val protanSignals: Int,
    val deutanSignals: Int,
    val unseenCount: Int
)

object IshiharaRemoteRepository {

    private const val WIKIMEDIA_API_BASE = "https://commons.wikimedia.org/w/api.php"
    internal const val USER_AGENT = "ColorSenseAI-Android/1.0 (https://commons.wikimedia.org)"

    /**
     * Queries Wikimedia Commons MediaWiki API at runtime to resolve canonical CDN URLs
     * for the verified genuine Ishihara test plates.
     */
    suspend fun fetchPlateImageUrls(
        plates: List<IshiharaPlateSpec> = IshiharaScreeningEngine.plates
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        try {
            val titlesParam = plates.joinToString("|") { it.wikimediaFileTitle }
            val encodedTitles = URLEncoder.encode(titlesParam, "UTF-8")
            val apiUrl =
                "$WIKIMEDIA_API_BASE?action=query&titles=$encodedTitles&prop=imageinfo&iiprop=url&iiurlwidth=720&format=json"

            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            val code: Int
            val body: String
            try {
                code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            } finally {
                conn.disconnect()
            }

            if (code !in 200..299 || body.isBlank()) {
                return@withContext Result.failure(
                    IOException("Wikimedia Commons HTTP $code")
                )
            }

            val parsed = parseWikimediaImageUrlsJson(body, plates)
            if (parsed.isEmpty()) {
                return@withContext Result.failure(
                    IOException("No Wikimedia plate URLs resolved")
                )
            }
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    internal fun parseWikimediaImageUrlsJson(
        jsonString: String,
        plates: List<IshiharaPlateSpec> = IshiharaScreeningEngine.plates
    ): Map<String, String> {
        val root = JSONObject(jsonString)
        val query = root.optJSONObject("query") ?: return emptyMap()
        val pages = query.optJSONObject("pages") ?: return emptyMap()

        val normalizedTargets = HashMap<String, String>()
        val normalizedArray = query.optJSONArray("normalized")
        if (normalizedArray != null) {
            for (i in 0 until normalizedArray.length()) {
                val entry = normalizedArray.optJSONObject(i) ?: continue
                val from = entry.optString("from", "")
                val to = entry.optString("to", "")
                if (from.isNotBlank() && to.isNotBlank()) {
                    normalizedTargets[to] = from
                }
            }
        }

        val urlByTitle = HashMap<String, String>()
        val keys = pages.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val page = pages.optJSONObject(key) ?: continue
            val pageTitle = page.optString("title", "")
            val imageInfoArray = page.optJSONArray("imageinfo") ?: continue
            val firstInfo = imageInfoArray.optJSONObject(0) ?: continue
            val thumbUrl = firstInfo.optString("thumburl", "").trim()
            val fullUrl = firstInfo.optString("url", "").trim()
            val chosenUrl = thumbUrl.ifBlank { fullUrl }
            if (chosenUrl.isNotBlank() && pageTitle.isNotBlank()) {
                urlByTitle[pageTitle] = chosenUrl
                urlByTitle[pageTitle.replace(' ', '_')] = chosenUrl
                normalizedTargets[pageTitle]?.let { orig ->
                    urlByTitle[orig] = chosenUrl
                    urlByTitle[orig.replace(' ', '_')] = chosenUrl
                }
            }
        }

        val resolved = LinkedHashMap<String, String>()
        plates.forEach { plate ->
            val match = urlByTitle[plate.wikimediaFileTitle]
                ?: urlByTitle[plate.wikimediaFileTitle.replace('_', ' ')]
            if (!match.isNullOrBlank()) {
                resolved[plate.id] = match
            }
        }
        return resolved
    }
}

object IshiharaScreeningEngine {

    const val OPTION_UNSEEN_ID = "unseen"

    /**
     * Verified real Ishihara / pseudoisochromatic plates hosted on Wikimedia Commons
     * with standard clinical answers.
     */
    val plates: List<IshiharaPlateSpec> = listOf(
        // Plate 1: Ishihara Plate 1 — Control / Demonstration ("12")
        IshiharaPlateSpec(
            id = "plate_1_control",
            plateNumber = 1,
            category = IshiharaPlateCategory.CONTROL,
            wikimediaFileTitle = "File:Ishihara_1.PNG",
            fallbackImageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Ishihara_1.PNG?width=720",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Ishihara_1.PNG",
            expectedNormalAnswer = "12",
            redGreenAnswer = "12",
            options = listOf(
                IshiharaAnswerOption("12", "12", "12"),
                IshiharaAnswerOption("18", "18", "18"),
                IshiharaAnswerOption("42", "42", "42"),
                IshiharaAnswerOption(OPTION_UNSEEN_ID, "มองไม่เห็น / ไม่แน่ใจ", "Not visible / Unsure")
            )
        ),
        // Plate 2: Ishihara Plate 9 — Red-Green Transformation ("74" normal vs "21" red-green CVD)
        IshiharaPlateSpec(
            id = "plate_2_rg_74",
            plateNumber = 2,
            category = IshiharaPlateCategory.RED_GREEN_TRANSFORMATION,
            wikimediaFileTitle = "File:Ishihara_9.png",
            fallbackImageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Ishihara_9.png?width=720",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Ishihara_9.png",
            expectedNormalAnswer = "74",
            redGreenAnswer = "21",
            options = listOf(
                IshiharaAnswerOption("74", "74", "74"),
                IshiharaAnswerOption("21", "21", "21"),
                IshiharaAnswerOption("71", "71", "71"),
                IshiharaAnswerOption(OPTION_UNSEEN_ID, "มองไม่เห็น / ไม่แน่ใจ", "Not visible / Unsure")
            )
        ),
        // Plate 3: Ishihara Plate 11 — Red-Green Vanishing ("6" normal vs invisible for R-G CVD)
        IshiharaPlateSpec(
            id = "plate_3_rg_6",
            plateNumber = 3,
            category = IshiharaPlateCategory.RED_GREEN_VANISHING,
            wikimediaFileTitle = "File:Ishihara_11.PNG",
            fallbackImageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Ishihara_11.PNG?width=720",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Ishihara_11.PNG",
            expectedNormalAnswer = "6",
            redGreenAnswer = OPTION_UNSEEN_ID,
            options = listOf(
                IshiharaAnswerOption("6", "6", "6"),
                IshiharaAnswerOption("8", "8", "8"),
                IshiharaAnswerOption("5", "5", "5"),
                IshiharaAnswerOption(OPTION_UNSEEN_ID, "มองไม่เห็น / ไม่แน่ใจ", "Not visible / Unsure")
            )
        ),
        // Plate 4: Wikimedia Pseudoisochromatic Plate ("47" normal vs "17" red-green CVD)
        IshiharaPlateSpec(
            id = "plate_4_rg_47",
            plateNumber = 4,
            category = IshiharaPlateCategory.RED_GREEN_TRANSFORMATION,
            wikimediaFileTitle = "File:47-rg12.jpg",
            fallbackImageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/47-rg12.jpg?width=720",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:47-rg12.jpg",
            expectedNormalAnswer = "47",
            redGreenAnswer = "17",
            options = listOf(
                IshiharaAnswerOption("47", "47", "47"),
                IshiharaAnswerOption("17", "17", "17"),
                IshiharaAnswerOption("41", "41", "41"),
                IshiharaAnswerOption(OPTION_UNSEEN_ID, "มองไม่เห็น / ไม่แน่ใจ", "Not visible / Unsure")
            )
        ),
        // Plate 5: Ishihara Plate 23 — Protan vs Deutan Classification ("42" normal, "2" Protan, "4" Deutan)
        IshiharaPlateSpec(
            id = "plate_5_diff_42",
            plateNumber = 5,
            category = IshiharaPlateCategory.PROTAN_DEUTAN_DIFFERENTIAL,
            wikimediaFileTitle = "File:Ishihara_23.PNG",
            fallbackImageUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Ishihara_23.PNG?width=720",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Ishihara_23.PNG",
            expectedNormalAnswer = "42",
            protanHintAnswer = "2",
            deutanHintAnswer = "4",
            options = listOf(
                IshiharaAnswerOption("42", "42 (เห็นทั้งคู่)", "42 (Both)"),
                IshiharaAnswerOption("2", "เห็นเฉพาะ 2", "Only 2"),
                IshiharaAnswerOption("4", "เห็นเฉพาะ 4", "Only 4"),
                IshiharaAnswerOption(OPTION_UNSEEN_ID, "มองไม่เห็นทั้งคู่", "Neither visible")
            )
        )
    )

    fun buildRandomizedOptionsMap(
        plateList: List<IshiharaPlateSpec> = plates,
        shuffler: (List<IshiharaAnswerOption>) -> List<IshiharaAnswerOption> = { it.shuffled() }
    ): Map<String, List<IshiharaAnswerOption>> =
        plateList.associate { plate ->
            plate.id to shuffler(plate.options)
        }

    fun evaluateResponses(answersByPlateId: Map<String, String>): IshiharaScreeningResult {
        val controlPlate = plates.first { it.category == IshiharaPlateCategory.CONTROL }
        val controlPassed = answersByPlateId[controlPlate.id] == controlPlate.expectedNormalAnswer

        val rgPlates = plates.filter { it.category != IshiharaPlateCategory.CONTROL }
        val rgCorrect = rgPlates.count { answersByPlateId[it.id] == it.expectedNormalAnswer }

        val diffPlate = plates.first { it.category == IshiharaPlateCategory.PROTAN_DEUTAN_DIFFERENTIAL }
        val diffAnswer = answersByPlateId[diffPlate.id]

        var protanSignals = 0
        var deutanSignals = 0
        if (diffAnswer != null && diffAnswer == diffPlate.protanHintAnswer) protanSignals += 2
        if (diffAnswer != null && diffAnswer == diffPlate.deutanHintAnswer) deutanSignals += 2

        val unseenCount = rgPlates.count { answersByPlateId[it.id] == OPTION_UNSEEN_ID }
        val allChromaticMissed = rgCorrect == 0

        val recommended = when {
            allChromaticMissed && unseenCount >= 3 -> ColorVisionProfile.ACHROMATOPSIA
            rgCorrect == rgPlates.size -> ColorVisionProfile.NONE
            protanSignals > deutanSignals -> ColorVisionProfile.PROTAN
            deutanSignals > protanSignals -> ColorVisionProfile.DEUTAN
            rgCorrect < rgPlates.size -> ColorVisionProfile.DEUTAN // Deutan is ~3x more common when diff ties
            else -> ColorVisionProfile.NONE
        }

        val (confidenceTh, confidenceEn) = when {
            !controlPassed && recommended != ColorVisionProfile.ACHROMATOPSIA ->
                "ความมั่นใจต่ำ (กรุณาทดสอบใหม่ในที่แสงสว่างสม่ำเสมอ)" to
                    "Low confidence (retest in even lighting)"
            recommended == ColorVisionProfile.NONE ->
                "ความมั่นใจสูง • ไม่พบสัญญาณความบกพร่องแกนแดง–เขียว" to
                    "High confidence • Normal red–green discrimination"
            recommended == ColorVisionProfile.PROTAN || recommended == ColorVisionProfile.DEUTAN ->
                "ความมั่นใจปานกลาง-สูง (แนวโน้มเฉพาะแกนแดง–เขียว)" to
                    "Moderate–High confidence (Red–Green axis)"
            else ->
                "ความมั่นใจปานกลาง (การแยกเฉดสีจำกัดมากทุกแผ่นภาพ)" to
                    "Moderate confidence (Severe multi-plate color loss)"
        }

        val (summaryTh, summaryEn) = when (recommended) {
            ColorVisionProfile.NONE ->
                "คุณอ่านแผ่นภาพ Ishihara มาตรฐานครบทุกแผ่น แนะนำใช้โปรไฟล์สายตาปกติ (General) — หมายเหตุ: แบบทดสอบ Ishihara เน้นคัดกรองแกนแดง–เขียว หากสงสัยตาบอดสีน้ำเงิน–เหลือง (Tritan) สามารถกด \"ปรับเองก่อน\" ได้" to
                    "You read all standard Ishihara plates accurately. General profile recommended. (Note: Standard Ishihara plates screen the Red–Green axis; tap Adjust Manually if you suspect Blue–Yellow / Tritan deficiency.)"
            ColorVisionProfile.PROTAN ->
                "พบแนวโน้มภาวะตาบอดสีแดง (Protanopia) จากแผ่นภาพจำแนกชนิด (เห็นเฉพาะเลข 2 จาก 42) แนะนำเปิดโปรไฟล์ Protan พร้อมแจ้งเตือนคู่สีแดง–เขียว/น้ำตาล" to
                    "Results suggest Protanopia (red-weakness) tendencies on the classification plate (reading 2 instead of 42). Protan profile recommended."
            ColorVisionProfile.DEUTAN ->
                "พบแนวโน้มภาวะตาบอดสีเขียว (Deuteranopia) จากการแยกเฉดเขียว–แดง–น้ำตาล แนะนำเปิดโปรไฟล์ Deutan เพื่อช่วยแยกสีและแจ้งเตือนคู่สีสับสน" to
                    "Results suggest Deuteranopia (green-weakness) tendencies on the Ishihara plates. Deutan profile recommended."
            ColorVisionProfile.ACHROMATOPSIA ->
                "มองไม่เห็นตัวเลขในแผ่นภาพสีส่วนใหญ่ แนะนำโปรไฟล์ขาว–ดำ (Achromatopsia) ที่เน้นคอนทราสต์ความสว่างและสัญลักษณ์ ColorADD" to
                    "Multiple chromatic plates appeared invisible. Achromatopsia high-luminance mode recommended."
            ColorVisionProfile.TRITAN ->
                "แนะนำปรับโปรไฟล์ Tritan เพื่อช่วยแยกสีน้ำเงิน–เขียว และเหลือง–ชมพู" to
                    "Tritan profile recommended for blue–green and yellow–pink separation."
        }

        return IshiharaScreeningResult(
            recommendedProfile = recommended,
            confidenceTh = confidenceTh,
            confidenceEn = confidenceEn,
            summaryTh = summaryTh,
            summaryEn = summaryEn,
            controlPassed = controlPassed,
            redGreenCorrectCount = rgCorrect,
            redGreenTotalCount = rgPlates.size,
            differentialAnswerId = diffAnswer,
            protanSignals = protanSignals,
            deutanSignals = deutanSignals,
            unseenCount = unseenCount
        )
    }

    fun formatPlateQuestionTitle(plate: IshiharaPlateSpec, language: AppLanguage): String =
        language.pickPrimary(
            "แผ่นภาพที่ ${plate.plateNumber} / ${plates.size}: คุณเห็นตัวเลขใด?",
            "Plate ${plate.plateNumber} of ${plates.size}: What number do you see?"
        )
}
