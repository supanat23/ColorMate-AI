package com.example.color

import com.example.model.ColorFamily
import com.example.model.FruitColorStageGuide
import com.example.model.FruitRipenessAssessment
import com.example.model.FruitType
import com.example.model.PixelSampleResult
import com.example.model.RipenessStage
import com.example.model.ShadeIntensity

/**
 * Evaluates fruit ripeness from detected pixel color/HSV values and supports both
 * manual fruit selection (instant offline & live preview) and automatic AI fruit recognition.
 */
object FruitRipenessAnalyzer {

    fun detectFruitFromObjectName(objectNameTh: String, objectNameEn: String): FruitType? {
        val combined = "${objectNameTh.lowercase()} ${objectNameEn.lowercase()}"
        return FruitType.entries.firstOrNull { fruit ->
            fruit.aliases.any { alias -> combined.contains(alias.lowercase()) }
        }
    }

    fun evaluate(
        fruitType: FruitType,
        pixelSample: PixelSampleResult,
        isManualSelection: Boolean = false
    ): FruitRipenessAssessment {
        return evaluateByColor(
            fruitType = fruitType,
            family = pixelSample.estimatedFamily,
            shade = pixelSample.estimatedShade,
            hue = pixelSample.hue,
            value = pixelSample.value,
            detectedColorTh = pixelSample.estimatedNameTh,
            detectedColorEn = pixelSample.estimatedNameEn,
            isManualSelection = isManualSelection
        )
    }

    fun evaluateByColor(
        fruitType: FruitType,
        family: ColorFamily,
        shade: ShadeIntensity,
        hue: Float = 0f,
        value: Float = 0.7f,
        detectedColorTh: String = family.labelTh,
        detectedColorEn: String = family.labelEn,
        isManualSelection: Boolean = false
    ): FruitRipenessAssessment {
        val (stage, adviceTh, adviceEn) = when (fruitType) {
            FruitType.BANANA -> when {
                family == ColorFamily.GREEN || (family == ColorFamily.YELLOW && hue >= 56f) -> {
                    if (hue in 56f..74f || (family == ColorFamily.GREEN && shade == ShadeIntensity.LIGHT && hue < 82f)) {
                        Triple(
                            RipenessStage.TURNING,
                            "เปลือกสีเขียวอมเหลือง กำลังเริ่มสุก รออีก 1–2 วันจะหวานพอดี",
                            "Yellow-green peel shows it is ripening; wait 1–2 days for peak sweetness."
                        )
                    } else {
                        Triple(
                            RipenessStage.UNRIPE,
                            "เปลือกยังเป็นสีเขียว กล้วยยังไม่สุก เนื้อแข็งและฝาด วางไว้ 2–4 วันให้สุก",
                            "Green peel indicates an unripe banana with firm, starchy flesh. Let it ripen 2–4 days."
                        )
                    }
                }
                family == ColorFamily.YELLOW -> {
                    if (shade == ShadeIntensity.DARK && value < 0.55f) {
                        Triple(
                            RipenessStage.OVERRIPE,
                            "สีเหลืองคล้ำ/เริ่มมีจุดน้ำตาล กล้วยสุกงอมมาก หวานจัด เหมาะทำขนม",
                            "Dark yellow/spotted peel indicates an overripe, very sweet banana great for baking."
                        )
                    } else {
                        Triple(
                            RipenessStage.RIPE,
                            "เปลือกสีเหลืองสด กล้วยสุกพอดีพร้อมทาน รสชาติหวานหอมกำลังดี",
                            "Bright yellow peel shows a ripe banana ready to eat with ideal sweetness."
                        )
                    }
                }
                family == ColorFamily.BROWN || family == ColorFamily.BLACK -> Triple(
                    RipenessStage.OVERRIPE,
                    "เปลือกสีน้ำตาลเข้ม กล้วยสุกงอมแล้ว เนื้อนิ่มและหวานจัด เหมาะทำเค้กหรือสมูทตี้",
                    "Brown skin indicates an overripe banana—very soft and sweet, best for smoothies or baking."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "สีที่ตรวจพบ (${detectedColorTh}) อาจเป็นส่วนที่กำลังเปลี่ยนสีหรือแสงเงา ลองเล็งที่กลางเปลือกกล้วย",
                    "Detected $detectedColorEn; aim directly at the middle of the banana peel for clearest ripeness."
                )
            }

            FruitType.MANGO -> when {
                family == ColorFamily.GREEN && shade == ShadeIntensity.LIGHT && hue in 66f..78f -> Triple(
                    RipenessStage.TURNING,
                    "ผิวเขียวอมเหลือง มะม่วงเริ่มห่าม ใกล้สุก เนื้อกรอบอมเปรี้ยวอมหวาน",
                    "Yellow-green skin shows the mango is turning half-ripe, lightly sweet and semi-crisp."
                )
                family == ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "ผิวสีเขียว มะม่วงยังดิบ/ยังไม่สุก เนื้อกรอบ รสเปรี้ยว เหมาะทานกับน้ำปลาหวาน",
                    "Green skin indicates an unripe, crisp, and tart mango."
                )
                family == ColorFamily.YELLOW || family == ColorFamily.ORANGE -> Triple(
                    RipenessStage.RIPE,
                    "ผิวสีเหลืองทอง/ส้ม มะม่วงสุกพร้อมทาน เนื้อนุ่ม หวานฉ่ำ กลิ่นหอม",
                    "Golden yellow or orange skin indicates a sweet, juicy, ripe mango."
                )
                family == ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "ผิวสีน้ำตาลคล้ำ มะม่วงสุกงอมมาก ควรตรวจดูจุดช้ำก่อนรับประทาน",
                    "Brown tone suggests an overripe mango; check for soft spots before eating."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่เปลือกด้านเรียบของมะม่วงเพื่อประเมินความสุก",
                    "Detected $detectedColorEn; aim at a clean patch of mango skin for accurate ripeness."
                )
            }

            FruitType.PAPAYA -> when (family) {
                ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "ผิวสีเขียว มะละกอยังไม่สุก (ดิบ) เนื้อกรอบ เหมาะทำส้มตำหรือแกง",
                    "Green skin means unripe papaya—firm and crisp, ideal for green papaya salad."
                )
                ColorFamily.YELLOW -> Triple(
                    RipenessStage.TURNING,
                    "ผิวสีเหลือง มะละกอกำลังเริ่มสุก (ห่าม) รออีก 1–2 วันจะนุ่มหวาน",
                    "Yellow skin shows a turning papaya; wait 1–2 days for soft sweetness."
                )
                ColorFamily.ORANGE, ColorFamily.RED -> Triple(
                    RipenessStage.RIPE,
                    "ผิวสีส้ม/แดง มะละกอสุกพร้อมทาน เนื้อนุ่ม หวานฉ่ำ",
                    "Orange or red skin indicates a ripe, sweet, and soft papaya ready to eat."
                )
                ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "ผิวสีน้ำตาลคล้ำ มะละกอสุกงอมจัด ควรรับประทานทันที",
                    "Brownish skin indicates an overripe papaya; enjoy soon."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่เปลือกหรือเนื้อมะละกอโดยตรง",
                    "Detected $detectedColorEn; point directly at the papaya skin or flesh."
                )
            }

            FruitType.TOMATO -> when (family) {
                ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "ผิวสีเขียว มะเขือเทศยังไม่สุก เนื้อแข็งและรสเปรี้ยว",
                    "Green skin indicates an unripe tomato with firm texture and tart flavor."
                )
                ColorFamily.YELLOW, ColorFamily.ORANGE -> Triple(
                    RipenessStage.TURNING,
                    "ผิวสีเหลือง/ส้ม มะเขือเทศใกล้สุก รออีก 1–3 วันจะแดงเต็มที่",
                    "Yellow or orange skin indicates a ripening tomato; 1–3 days until fully red."
                )
                ColorFamily.RED -> {
                    if (shade == ShadeIntensity.DARK && value < 0.38f) {
                        Triple(
                            RipenessStage.OVERRIPE,
                            "สีแดงเข้มจัด มะเขือเทศสุกงอมมาก เนื้อนิ่ม เหมาะทำซอสหรือปรุงสุก",
                            "Very deep dark red suggests an overripe tomato, great for sauces."
                        )
                    } else {
                        Triple(
                            RipenessStage.RIPE,
                            "สีแดงสด มะเขือเทศสุกพอดีพร้อมทาน เนื้อฉ่ำน้ำ รสกลมกล่อม",
                            "Vibrant red indicates a ripe, juicy tomato ready to eat."
                        )
                    }
                }
                ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "สีน้ำตาลคล้ำ มะเขือเทศสุกงอมเกินไป ควรตรวจดูก่อนนำไปปรุงอาหาร",
                    "Brownish color indicates an overripe tomato; inspect for spoilage."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่ผิวผลมะเขือเทศเลี่ยงเงาสะท้อน",
                    "Detected $detectedColorEn; aim away from glossy glare on the tomato skin."
                )
            }

            FruitType.ORANGE -> when {
                family == ColorFamily.GREEN && shade == ShadeIntensity.LIGHT -> Triple(
                    RipenessStage.TURNING,
                    "เปลือกสีเขียวอ่อนอมเหลือง ส้มเริ่มสุก (พันธุ์ส้มเขียวหวานบางชนิดหวานแล้ว)",
                    "Light yellow-green peel indicates a turning orange/tangerine; Thai tangerines may already be sweet."
                )
                family == ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "เปลือกสีเขียวเข้ม ส้มยังไม่สุกเต็มที่ มักมีรสเปรี้ยว",
                    "Deep green peel suggests an unripe, tart orange."
                )
                family == ColorFamily.ORANGE || family == ColorFamily.YELLOW -> Triple(
                    RipenessStage.RIPE,
                    "เปลือกสีส้ม/เหลืองสด ส้มสุกพร้อมทาน กลิ่นหอม ฉ่ำน้ำ",
                    "Bright orange or yellow peel indicates a ripe, juicy orange."
                )
                family == ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "เปลือกสีน้ำตาล ส้มสุกงอมหรือผิวแห้ง ควรตรวจดูความสด",
                    "Brown peel suggests an overripe or dried orange."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} เล็งที่ผิวเปลือกส้มเพื่อให้ประเมินได้ชัดเจน",
                    "Detected $detectedColorEn; sample directly on the orange rind."
                )
            }

            FruitType.AVOCADO -> when {
                family == ColorFamily.GREEN && shade == ShadeIntensity.DARK -> Triple(
                    RipenessStage.TURNING,
                    "เปลือกสีเขียวเข้ม อะโวคาโดใกล้สุก/เริ่มนิ่ม ตรวจสอบโดยกดเบาๆ ได้",
                    "Dark green skin indicates a nearly ripe avocado; check gently for slight softness."
                )
                family == ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "เปลือกสีเขียวสด อะโวคาโดยังไม่สุก เนื้อยังแข็ง วางไว้ 2–4 วัน",
                    "Bright green skin means an unripe, firm avocado. Leave 2–4 days to ripen."
                )
                family == ColorFamily.BROWN || family == ColorFamily.PURPLE || family == ColorFamily.BLACK -> Triple(
                    RipenessStage.RIPE,
                    "เปลือกสีม่วงเข้ม/น้ำตาลดำ อะโวคาโดสุกพร้อมทาน เนื้อครีมมี่นุ่ม",
                    "Dark purple, brown, or near-black skin indicates a ripe, creamy avocado ready to eat."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่เปลือกอะโวคาโดในจุดที่แสงสม่ำเสมอ",
                    "Detected $detectedColorEn; sample avocado skin under even lighting."
                )
            }

            FruitType.PINEAPPLE -> when {
                family == ColorFamily.GREEN && hue < 80f -> Triple(
                    RipenessStage.TURNING,
                    "เปลือกสีเขียวอมเหลือง สับปะรดเริ่มสุก รสหวานอมเปรี้ยว",
                    "Yellow-green shell indicates a turning pineapple—sweet and slightly tangy."
                )
                family == ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "เปลือกสีเขียว สับปะรดยังไม่สุก รสค่อนข้างเปรี้ยว",
                    "Green shell indicates an unripe, sour pineapple."
                )
                family == ColorFamily.YELLOW || family == ColorFamily.ORANGE -> Triple(
                    RipenessStage.RIPE,
                    "เปลือก/เนื้อสีเหลืองทอง สับปะรดสุกหวานพร้อมทาน กลิ่นหอม",
                    "Golden yellow indicates a ripe, sweet, fragrant pineapple."
                )
                family == ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "สีน้ำตาลคล้ำ สับปะรดสุกงอมมาก เนื้อฉ่ำจัด ควรทานทันที",
                    "Brownish shell suggests an overripe pineapple; eat soon."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่ส่วนตาหรือเนื้อสับปะรด",
                    "Detected $detectedColorEn; sample the pineapple shell or flesh directly."
                )
            }

            FruitType.STRAWBERRY, FruitType.APPLE -> when (family) {
                ColorFamily.GREEN, ColorFamily.WHITE -> Triple(
                    RipenessStage.UNRIPE,
                    "สีเขียว/ขาวซีด ผลยังไม่สุก เนื้อแข็งและเปรี้ยว",
                    "Green or pale white indicates an unripe, firm, tart fruit."
                )
                ColorFamily.PINK, ColorFamily.ORANGE, ColorFamily.YELLOW -> Triple(
                    RipenessStage.TURNING,
                    "สีชมพูอ่อน/ส้ม ผลใกล้สุก เริ่มมีรสหวานเล็กน้อย",
                    "Pink or orange blush indicates it is turning ripe."
                )
                ColorFamily.RED -> Triple(
                    RipenessStage.RIPE,
                    "สีแดงสด ผลสุกพร้อมทาน หวานหอมและฉ่ำกำลังดี",
                    "Vibrant red indicates a ripe, sweet fruit ready to eat."
                )
                ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "สีน้ำตาลคล้ำ ผลสุกงอมหรือมีรอยช้ำ ควรตรวจสอบก่อนทาน",
                    "Brown tone suggests overripeness or bruising; check before eating."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่ผิวผลโดยตรง",
                    "Detected $detectedColorEn; aim directly at the fruit surface."
                )
            }

            FruitType.WATERMELON -> when (family) {
                ColorFamily.WHITE, ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "เนื้อสีขาวซีด/เปลือกเขียวอ่อน แตงโมอาจยังไม่สุกจัด (ถ้าวัดจากเนื้อด้านใน)",
                    "Pale white or light green flesh indicates an unripe watermelon (when sampling inside)."
                )
                ColorFamily.PINK -> Triple(
                    RipenessStage.TURNING,
                    "เนื้อสีชมพูอ่อน กำลังเริ่มสุก ความหวานระดับปานกลาง",
                    "Light pink flesh suggests a partially ripe, mildly sweet watermelon."
                )
                ColorFamily.RED -> Triple(
                    RipenessStage.RIPE,
                    "เนื้อสีแดงสด แตงโมสุกหวานฉ่ำพร้อมทาน",
                    "Bright red flesh indicates a sweet, juicy, ripe watermelon."
                )
                ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "เนื้อสีแดงคล้ำ/น้ำตาล แตงโมสุกงอมมาก อาจเริ่มเละ",
                    "Dark brownish red flesh suggests an overripe watermelon."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่เนื้อแตงโมสีแดงหรือจุดเหลืองใต้ลูก",
                    "Detected $detectedColorEn; sample the red flesh or field spot."
                )
            }

            FruitType.MANGOSTEEN -> when (family) {
                ColorFamily.GREEN -> Triple(
                    RipenessStage.UNRIPE,
                    "เปลือกสีเขียว มังคุดยังไม่สุก เปลือกแข็งและมียาง",
                    "Green shell indicates an unripe mangosteen with hard rind."
                )
                ColorFamily.RED, ColorFamily.PINK -> Triple(
                    RipenessStage.TURNING,
                    "เปลือกสีแดงอมม่วง มังคุดใกล้สุก รอ 1–2 วันเปลือกจะเข้มและแกะง่ายขึ้น",
                    "Reddish skin indicates a turning mangosteen; 1–2 days until dark purple."
                )
                ColorFamily.PURPLE, ColorFamily.BLACK -> Triple(
                    RipenessStage.RIPE,
                    "เปลือกสีม่วงเข้ม มังคุดสุกพอดีพร้อมทาน เนื้อขาวหวานฉ่ำ",
                    "Deep purple shell indicates a ripe mangosteen ready to eat."
                )
                ColorFamily.BROWN -> Triple(
                    RipenessStage.OVERRIPE,
                    "เปลือกสีน้ำตาลแข็ง มังคุดสุกงอมหรือเปลือกเริ่มแข็ง ควรลองบีบเบาๆ",
                    "Brownish rind may be overripe or hardened."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} เล็งที่ผิวเปลือกมังคุดโดยตรง",
                    "Detected $detectedColorEn; sample the mangosteen shell directly."
                )
            }

            FruitType.DURIAN -> when {
                family == ColorFamily.GREEN && hue >= 78f -> Triple(
                    RipenessStage.UNRIPE,
                    "เปลือกสีเขียวสด ทุเรียนยังอ่อน/ยังไม่สุก",
                    "Bright green shell indicates an unripe durian."
                )
                family == ColorFamily.GREEN -> Triple(
                    RipenessStage.TURNING,
                    "เปลือกเขียวอมเหลือง ทุเรียนเริ่มแก่/ใกล้สุก",
                    "Olive-yellowish green shell suggests a mature durian nearing ripeness."
                )
                family == ColorFamily.YELLOW || family == ColorFamily.BROWN -> Triple(
                    RipenessStage.RIPE,
                    "สีเหลืองทอง/น้ำตาล ทุเรียนสุกพร้อมทาน เนื้อหอมหวานมัน",
                    "Golden yellow or brownish tone indicates a ripe, sweet, creamy durian."
                )
                else -> Triple(
                    RipenessStage.TURNING,
                    "ตรวจพบ${detectedColorTh} ลองเล็งที่เนื้อสีเหลืองหรือร่องหนามทุเรียน",
                    "Detected $detectedColorEn; sample the yellow flesh or between spines."
                )
            }
        }

        val summaryTh = "${fruitType.nameTh} • ตรวจจับ${detectedColorTh} → ${stage.labelTh}"
        val summaryEn = "${fruitType.nameEn} • Detected $detectedColorEn → ${stage.labelEn}"

        return FruitRipenessAssessment(
            fruitType = fruitType,
            fruitNameTh = fruitType.nameTh,
            fruitNameEn = fruitType.nameEn,
            detectedColorTh = detectedColorTh,
            detectedColorEn = detectedColorEn,
            stage = stage,
            statusSummaryTh = summaryTh,
            statusSummaryEn = summaryEn,
            adviceTh = adviceTh,
            adviceEn = adviceEn,
            stageChart = stageChartFor(fruitType),
            isManualFruitSelection = isManualSelection
        )
    }

    fun buildFromAi(
        fruitNameTh: String,
        fruitNameEn: String,
        detectedColorTh: String,
        detectedColorEn: String,
        stage: RipenessStage,
        adviceTh: String,
        adviceEn: String
    ): FruitRipenessAssessment {
        val matchedFruit = detectFruitFromObjectName(fruitNameTh, fruitNameEn)
        val cleanNameTh = fruitNameTh.ifBlank { matchedFruit?.nameTh ?: "ผลไม้" }
        val cleanNameEn = fruitNameEn.ifBlank { matchedFruit?.nameEn ?: "Fruit" }
        val summaryTh = "$cleanNameTh • ตรวจจับ$detectedColorTh → ${stage.labelTh}"
        val summaryEn = "$cleanNameEn • Detected $detectedColorEn → ${stage.labelEn}"
        return FruitRipenessAssessment(
            fruitType = matchedFruit,
            fruitNameTh = cleanNameTh,
            fruitNameEn = cleanNameEn,
            detectedColorTh = detectedColorTh,
            detectedColorEn = detectedColorEn,
            stage = stage,
            statusSummaryTh = summaryTh,
            statusSummaryEn = summaryEn,
            adviceTh = adviceTh.ifBlank { "${stage.labelTh} ตามสีที่ตรวจพบ ($detectedColorTh)" },
            adviceEn = adviceEn.ifBlank { "${stage.labelEn} based on detected color ($detectedColorEn)." },
            stageChart = matchedFruit?.let { stageChartFor(it) } ?: emptyList(),
            isManualFruitSelection = false
        )
    }

    fun stageChartFor(fruitType: FruitType): List<FruitColorStageGuide> = when (fruitType) {
        FruitType.BANANA -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียว", "Green", "#22C55E"),
            FruitColorStageGuide(RipenessStage.TURNING, "เขียวอมเหลือง", "Yellow-Green", "#A3E635"),
            FruitColorStageGuide(RipenessStage.RIPE, "เหลือง", "Yellow", "#FACC15"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "น้ำตาล", "Brown", "#78350F")
        )
        FruitType.MANGO, FruitType.PINEAPPLE -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียว", "Green", "#16A34A"),
            FruitColorStageGuide(RipenessStage.TURNING, "เขียวอมเหลือง", "Yellow-Green", "#BEF264"),
            FruitColorStageGuide(RipenessStage.RIPE, "เหลืองทอง", "Golden Yellow", "#F59E0B"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "น้ำตาล", "Brown", "#92400E")
        )
        FruitType.PAPAYA -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียว", "Green", "#16A34A"),
            FruitColorStageGuide(RipenessStage.TURNING, "เหลือง", "Yellow", "#FACC15"),
            FruitColorStageGuide(RipenessStage.RIPE, "ส้ม/แดง", "Orange-Red", "#F97316"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "น้ำตาล", "Brown", "#78350F")
        )
        FruitType.TOMATO, FruitType.STRAWBERRY, FruitType.APPLE -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียว", "Green", "#22C55E"),
            FruitColorStageGuide(RipenessStage.TURNING, "เหลือง/ส้ม/ชมพู", "Turning", "#FB923C"),
            FruitColorStageGuide(RipenessStage.RIPE, "แดงสด", "Red", "#DC2626"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "แดงคล้ำ/น้ำตาล", "Dark/Brown", "#7F1D1D")
        )
        FruitType.ORANGE -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียวเข้ม", "Dark Green", "#15803D"),
            FruitColorStageGuide(RipenessStage.TURNING, "เขียวอ่อน", "Light Green", "#84CC16"),
            FruitColorStageGuide(RipenessStage.RIPE, "ส้ม/เหลือง", "Orange", "#F97316"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "น้ำตาล", "Brown", "#78350F")
        )
        FruitType.AVOCADO -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียวสด", "Bright Green", "#22C55E"),
            FruitColorStageGuide(RipenessStage.TURNING, "เขียวเข้ม", "Dark Green", "#166534"),
            FruitColorStageGuide(RipenessStage.RIPE, "ม่วงเข้ม/น้ำตาลดำ", "Dark Brown", "#3F2E26")
        )
        FruitType.WATERMELON -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "ขาว/เขียวอ่อน", "Pale/Green", "#DCFCE7"),
            FruitColorStageGuide(RipenessStage.TURNING, "ชมพูอ่อน", "Light Pink", "#F9A8D4"),
            FruitColorStageGuide(RipenessStage.RIPE, "แดงสด", "Bright Red", "#EF4444"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "แดงคล้ำ", "Dark Red", "#7F1D1D")
        )
        FruitType.MANGOSTEEN -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียว", "Green", "#22C55E"),
            FruitColorStageGuide(RipenessStage.TURNING, "แดงอมม่วง", "Reddish", "#E11D48"),
            FruitColorStageGuide(RipenessStage.RIPE, "ม่วงเข้ม", "Deep Purple", "#581C87"),
            FruitColorStageGuide(RipenessStage.OVERRIPE, "น้ำตาลแข็ง", "Brown", "#78350F")
        )
        FruitType.DURIAN -> listOf(
            FruitColorStageGuide(RipenessStage.UNRIPE, "เขียวสด", "Green", "#16A34A"),
            FruitColorStageGuide(RipenessStage.TURNING, "เขียวอมเหลือง", "Olive", "#84CC16"),
            FruitColorStageGuide(RipenessStage.RIPE, "เหลืองทอง/น้ำตาล", "Golden Yellow", "#EAB308")
        )
    }
}
