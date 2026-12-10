package com.example.data

import com.example.color.ColorAddCatalog
import com.example.model.AppLanguage
import com.example.model.ColorAddMapping
import com.example.model.ColorFamily
import com.example.model.ShadeIntensity

data class ColorLessonItem(
    val id: String,
    val levelNumber: Int,
    val levelLabelTh: String,
    val titleTh: String,
    val summaryTh: String,
    val examples: List<LessonColorExample>
) {
    fun levelLabel(language: AppLanguage): String =
        language.pickPrimary("ระดับ $levelNumber", "Level $levelNumber")
}

data class LessonColorExample(
    val colorNameTh: String,
    val colorNameEn: String,
    val previewHex: String,
    val mapping: ColorAddMapping
)

data class MatchingPairItem(
    val id: String,
    val colorNameTh: String,
    val colorNameEn: String,
    val previewHex: String,
    val formulaLabelTh: String,
    val hintTh: String,
    val colorKey: String
)

data class QuizQuestion(
    val id: String,
    val questionTh: String,
    val previewHex: String?,
    val options: List<String>,
    val correctIndex: Int,
    val explanationTh: String,
    val colorAddMapping: ColorAddMapping? = null
)

object LearningContentCatalog {

    val lessons: List<ColorLessonItem> = listOf(
        ColorLessonItem(
            id = "lesson_1_basics",
            levelNumber = 1,
            levelLabelTh = "ระดับ 1",
            titleTh = "บทที่ 1: รู้จักระบบ ColorADD และ 5 สัญลักษณ์พื้นฐาน",
            summaryTh = "ระบบ ColorADD ออกแบบโดย Miguel Neiva เพื่อให้ผู้มีภาวะตาบอดสีระบุสีได้ด้วย 'สัญลักษณ์แม่สี 3 สี' (แดง เหลือง น้ำเงิน) ร่วมกับ 'ขาว' (สว่าง) และ 'ดำ' (เข้ม) รวมเป็น 5 สัญลักษณ์พื้นฐาน",
            examples = listOf(
                LessonColorExample("สีแดง", "Red", "#D92D20", ColorAddCatalog.resolve(ColorFamily.RED, ShadeIntensity.STANDARD)),
                LessonColorExample("สีเหลือง", "Yellow", "#EAB308", ColorAddCatalog.resolve(ColorFamily.YELLOW, ShadeIntensity.STANDARD)),
                LessonColorExample("สีน้ำเงิน", "Blue", "#2563EB", ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.STANDARD)),
                LessonColorExample("สีดำ", "Black", "#111827", ColorAddCatalog.resolve(ColorFamily.BLACK, ShadeIntensity.STANDARD)),
                LessonColorExample("สีขาว", "White", "#F8FAFC", ColorAddCatalog.resolve(ColorFamily.WHITE, ShadeIntensity.STANDARD))
            )
        ),
        ColorLessonItem(
            id = "lesson_2_secondary",
            levelNumber = 2,
            levelLabelTh = "ระดับ 2",
            titleTh = "บทที่ 2: การผสมสัญลักษณ์เพื่อแทนสีขั้นที่ 2",
            summaryTh = "เมื่อเข้าใจแม่สีพื้นฐานแล้ว เราสามารถนำสัญลักษณ์มาประกอบกันเหมือนหลักการผสมสีจริง เช่น แดง + เหลือง = ส้ม, เหลือง + น้ำเงิน = เขียว, แดง + น้ำเงิน = ม่วง",
            examples = listOf(
                LessonColorExample("สีส้ม", "Orange", "#F97316", ColorAddCatalog.resolve(ColorFamily.ORANGE, ShadeIntensity.STANDARD)),
                LessonColorExample("สีเขียว", "Green", "#16A34A", ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.STANDARD)),
                LessonColorExample("สีม่วง", "Purple", "#7C3AED", ColorAddCatalog.resolve(ColorFamily.PURPLE, ShadeIntensity.STANDARD))
            )
        ),
        ColorLessonItem(
            id = "lesson_3_shades",
            levelNumber = 3,
            levelLabelTh = "ระดับ 3",
            titleTh = "บทที่ 3: เฉดสีอ่อน–เข้ม และการแทนสีชมพู น้ำตาล เทา",
            summaryTh = "ต้องการบอกความอ่อนหรือเข้มของสี ให้เพิ่มสัญลักษณ์ 'สีขาว' สำหรับโทนอ่อน (เช่น ชมพู = แดง+ขาว, ฟ้า = น้ำเงิน+ขาว) และเพิ่ม 'สีดำ' สำหรับโทนเข้ม (เช่น กรมท่า = น้ำเงิน+ดำ)",
            examples = listOf(
                LessonColorExample("สีชมพู", "Pink", "#EC4899", ColorAddCatalog.resolve(ColorFamily.PINK, ShadeIntensity.LIGHT)),
                LessonColorExample("สีฟ้า", "Light Blue", "#38BDF8", ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.LIGHT)),
                LessonColorExample("สีเขียวเข้ม", "Dark Green", "#14532D", ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.DARK)),
                LessonColorExample("สีน้ำตาล", "Brown", "#78350F", ColorAddCatalog.resolve(ColorFamily.BROWN, ShadeIntensity.STANDARD)),
                LessonColorExample("สีเทา", "Grey", "#6B7280", ColorAddCatalog.resolve(ColorFamily.GREY, ShadeIntensity.STANDARD))
            )
        ),
        ColorLessonItem(
            id = "lesson_4_daily_life",
            levelNumber = 4,
            levelLabelTh = "ระดับ 4",
            titleTh = "บทที่ 4: การใช้ ColorADD ในชีวิตประจำวันอย่างมั่นใจ",
            summaryTh = "หลัก ColorADD ถูกใช้บนป้ายเสื้อผ้า ดินสอสี กล่องยา และระบบขนส่งสาธารณะ การจำสูตรผสมจะช่วยให้คุณจับคู่สีเสื้อผ้า อ่านแผนภูมิ หรือแยกสีคู่เสี่ยงสับสนได้แม่นยำขึ้น",
            examples = listOf(
                LessonColorExample("สีแดงเข้ม (เสื้อ/ป้าย)", "Dark Red", "#7F1D1D", ColorAddCatalog.resolve(ColorFamily.RED, ShadeIntensity.DARK)),
                LessonColorExample("สีเขียวอ่อน (เอกสาร)", "Light Green", "#86EFAC", ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.LIGHT)),
                LessonColorExample("สีน้ำเงินเข้ม (กรมท่า)", "Navy Blue", "#1E3A8A", ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.DARK))
            )
        )
    )

    val matchingPairs: List<MatchingPairItem> = listOf(
        MatchingPairItem("m_orange", "สีส้ม", "Orange", "#F97316", "แดง + เหลือง", "แม่สีอุ่น 2 สีรวมกัน", "orange"),
        MatchingPairItem("m_green", "สีเขียว", "Green", "#16A34A", "เหลือง + น้ำเงิน", "แม่สีสว่างผสมแม่สีเย็น", "green"),
        MatchingPairItem("m_purple", "สีม่วง", "Purple", "#7C3AED", "แดง + น้ำเงิน", "แม่สีแดงรวมกับน้ำเงิน", "purple"),
        MatchingPairItem("m_pink", "สีชมพู", "Pink", "#EC4899", "แดง + ขาว", "สีแดงโทนสว่าง", "pink"),
        MatchingPairItem("m_navy", "สีน้ำเงินเข้ม", "Dark Blue", "#1E3A8A", "น้ำเงิน + ดำ", "สีน้ำเงินเพิ่มความเข้ม", "dark_blue"),
        MatchingPairItem("m_grey", "สีเทา", "Grey", "#6B7280", "ขาว + ดำ", "สีกลางระหว่างขาวกับดำ", "grey")
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            questionTh = "สัญลักษณ์ ColorADD (เหลือง + น้ำเงิน) ตรงกับชื่อสีใด?",
            previewHex = "#16A34A",
            options = listOf("สีส้ม (Orange)", "สีเขียว (Green)", "สีม่วง (Purple)", "สีฟ้า (Light Blue)"),
            correctIndex = 1,
            explanationTh = "ถูกต้อง! ตามหลัก ColorADD สีเขียวเกิดจากแม่สี 'สีเหลือง' ผสมกับ 'สีน้ำเงิน'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.STANDARD)
        ),
        QuizQuestion(
            id = "q2",
            questionTh = "สัญลักษณ์ ColorADD (แดง + เหลือง) ตรงกับชื่อสีใด?",
            previewHex = "#F97316",
            options = listOf("สีส้ม (Orange)", "สีชมพู (Pink)", "สีเขียว (Green)", "สีเทา (Grey)"),
            correctIndex = 0,
            explanationTh = "สีส้มในระบบ ColorADD แทนด้วยการรวมสัญลักษณ์แม่สี 'สีแดง' และ 'สีเหลือง'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.ORANGE, ShadeIntensity.STANDARD)
        ),
        QuizQuestion(
            id = "q3",
            questionTh = "สัญลักษณ์ ColorADD (แดง + น้ำเงิน) ตรงกับชื่อสีใด?",
            previewHex = "#7C3AED",
            options = listOf("สีน้ำตาล (Brown)", "สีฟ้า (Light Blue)", "สีม่วง (Purple)", "สีเขียวเข้ม (Dark Green)"),
            correctIndex = 2,
            explanationTh = "สีม่วงเกิดจากแม่สี 'สีแดง' ผสมกับ 'สีน้ำเงิน' ตามระบบ ColorADD",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.PURPLE, ShadeIntensity.STANDARD)
        ),
        QuizQuestion(
            id = "q4",
            questionTh = "สัญลักษณ์ ColorADD (แดง + ขาว) ตรงกับชื่อสีใด?",
            previewHex = "#EC4899",
            options = listOf("สีแดงเข้ม (Dark Red)", "สีชมพู (Pink)", "สีส้ม (Orange)", "สีเทา (Grey)"),
            correctIndex = 1,
            explanationTh = "สัญลักษณ์ 'สีขาว' ใช้บอกโทนสว่าง/อ่อน ดังนั้น แดง + ขาว จึงตรงกับ 'สีชมพู'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.PINK, ShadeIntensity.LIGHT)
        ),
        QuizQuestion(
            id = "q5",
            questionTh = "สัญลักษณ์ ColorADD (น้ำเงิน + ขาว) ตรงกับชื่อสีใด?",
            previewHex = "#38BDF8",
            options = listOf("สีกรมท่า (Navy Blue)", "สีม่วง (Purple)", "สีฟ้า (Light Blue)", "สีเขียว (Green)"),
            correctIndex = 2,
            explanationTh = "สัญลักษณ์ 'สีน้ำเงิน' รวมกับ 'สีขาว' (ความสว่าง) ใช้แทน 'สีฟ้า / น้ำเงินอ่อน'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.LIGHT)
        ),
        QuizQuestion(
            id = "q6",
            questionTh = "สัญลักษณ์ ColorADD (น้ำเงิน + ดำ) ตรงกับชื่อสีใด?",
            previewHex = "#1E3A8A",
            options = listOf("สีฟ้า (Light Blue)", "สีน้ำเงินเข้ม / กรมท่า (Navy Blue)", "สีเทา (Grey)", "สีม่วงอ่อน (Lavender)"),
            correctIndex = 1,
            explanationTh = "สัญลักษณ์ 'สีดำ' ทำหน้าที่บอกเฉดเข้ม ดังนั้น น้ำเงิน + ดำ จึงตรงกับ 'สีน้ำเงินเข้ม / กรมท่า'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.DARK)
        ),
        QuizQuestion(
            id = "q7",
            questionTh = "สัญลักษณ์ ColorADD (ขาว + ดำ) ตรงกับชื่อสีใด?",
            previewHex = "#6B7280",
            options = listOf("สีน้ำตาล (Brown)", "สีชมพู (Pink)", "สีเทา (Grey)", "สีเหลือง (Yellow)"),
            correctIndex = 2,
            explanationTh = "สีเทาเป็นสีกลางที่ไม่มีแม่สี จึงแทนด้วยการรวมสัญลักษณ์ 'สีขาว' และ 'สีดำ'",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.GREY, ShadeIntensity.STANDARD)
        ),
        QuizQuestion(
            id = "q8",
            questionTh = "สัญลักษณ์ ColorADD (แดง + เหลือง + น้ำเงิน) ตรงกับชื่อสีใด?",
            previewHex = "#78350F",
            options = listOf("สีส้มอ่อน (Light Orange)", "สีน้ำตาล (Brown)", "สีม่วง (Purple)", "สีฟ้า (Light Blue)"),
            correctIndex = 1,
            explanationTh = "สีน้ำตาลตามมาตรฐาน ColorADD แทนด้วยการรวมสัญลักษณ์แม่สีทั้ง 3 สี (แดง + เหลือง + น้ำเงิน)",
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.BROWN, ShadeIntensity.STANDARD)
        )
    )
}
