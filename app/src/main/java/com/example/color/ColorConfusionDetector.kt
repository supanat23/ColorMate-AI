package com.example.color

import com.example.model.ColorConfusionWarning
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.DetectedColorChip

object ColorConfusionDetector {

    private val protanConfusionPairs: Set<Pair<ColorFamily, ColorFamily>> = setOf(
        ColorFamily.RED to ColorFamily.GREEN,
        ColorFamily.RED to ColorFamily.BROWN,
        ColorFamily.RED to ColorFamily.BLACK,
        ColorFamily.ORANGE to ColorFamily.GREEN,
        ColorFamily.PURPLE to ColorFamily.BLUE,
        ColorFamily.PINK to ColorFamily.GREY,
        ColorFamily.PINK to ColorFamily.BLUE
    )

    private val deutanConfusionPairs: Set<Pair<ColorFamily, ColorFamily>> = setOf(
        ColorFamily.RED to ColorFamily.GREEN,
        ColorFamily.GREEN to ColorFamily.BROWN,
        ColorFamily.ORANGE to ColorFamily.GREEN,
        ColorFamily.PURPLE to ColorFamily.BLUE,
        ColorFamily.PINK to ColorFamily.GREY,
        ColorFamily.GREEN to ColorFamily.YELLOW
    )

    private val tritanConfusionPairs: Set<Pair<ColorFamily, ColorFamily>> = setOf(
        ColorFamily.BLUE to ColorFamily.GREEN,
        ColorFamily.YELLOW to ColorFamily.PINK,
        ColorFamily.YELLOW to ColorFamily.WHITE,
        ColorFamily.YELLOW to ColorFamily.PURPLE,
        ColorFamily.BLUE to ColorFamily.GREY,
        ColorFamily.ORANGE to ColorFamily.RED
    )

    private val achromatopsiaConfusionPairs: Set<Pair<ColorFamily, ColorFamily>> = setOf(
        ColorFamily.RED to ColorFamily.GREEN,
        ColorFamily.BLUE to ColorFamily.GREEN,
        ColorFamily.RED to ColorFamily.BLUE,
        ColorFamily.ORANGE to ColorFamily.GREEN,
        ColorFamily.PURPLE to ColorFamily.BROWN,
        ColorFamily.PINK to ColorFamily.GREY,
        ColorFamily.YELLOW to ColorFamily.WHITE
    )

    private val neutralFamilies = setOf(ColorFamily.BLACK, ColorFamily.WHITE, ColorFamily.GREY)

    fun evaluate(
        profile: ColorVisionProfile,
        primaryChip: DetectedColorChip,
        sceneChips: List<DetectedColorChip>
    ): ColorConfusionWarning? {
        val uniqueByFamily = LinkedHashMap<ColorFamily, DetectedColorChip>()
        uniqueByFamily[primaryChip.family] = primaryChip
        for (chip in sceneChips) {
            if (!uniqueByFamily.containsKey(chip.family)) {
                uniqueByFamily[chip.family] = chip
            }
        }

        val candidatePairs = when (profile) {
            ColorVisionProfile.PROTAN -> protanConfusionPairs
            ColorVisionProfile.DEUTAN -> deutanConfusionPairs
            ColorVisionProfile.TRITAN -> tritanConfusionPairs
            ColorVisionProfile.ACHROMATOPSIA -> achromatopsiaConfusionPairs
            ColorVisionProfile.NONE -> protanConfusionPairs + deutanConfusionPairs
        }

        val familiesPresent = uniqueByFamily.keys.toList()
        for (pair in candidatePairs) {
            if (pair.first in familiesPresent && pair.second in familiesPresent) {
                val firstChip = uniqueByFamily.getValue(pair.first)
                val secondChip = uniqueByFamily.getValue(pair.second)
                val messageTh = buildWarningMessage(profile, firstChip, secondChip)
                val messageEn = buildWarningMessageEn(profile, firstChip, secondChip)
                return ColorConfusionWarning(
                    profile = profile,
                    conflictingColors = listOf(firstChip, secondChip),
                    warningMessageTh = messageTh,
                    disclaimerTh = "หมายเหตุ: เป็นการประเมินเบื้องต้นตามโปรไฟล์ที่เลือกเท่านั้น ความสามารถในการแยกสีจริงแตกต่างกันในแต่ละบุคคล",
                    warningMessageEn = messageEn,
                    disclaimerEn = "Note: This is an initial estimate based on your selected profile. Individual color perception varies."
                )
            }
        }

        // For Achromatopsia, any 2 distinct chromatic colors in the scene can look like shades of grey
        if (profile == ColorVisionProfile.ACHROMATOPSIA) {
            val chromaticChips = uniqueByFamily.values.filter { it.family !in neutralFamilies }
            if (chromaticChips.size >= 2) {
                val firstChip = chromaticChips[0]
                val secondChip = chromaticChips[1]
                return ColorConfusionWarning(
                    profile = profile,
                    conflictingColors = listOf(firstChip, secondChip),
                    warningMessageTh = buildWarningMessage(profile, firstChip, secondChip),
                    disclaimerTh = "หมายเหตุ: เป็นการประเมินเบื้องต้นตามโปรไฟล์ที่เลือกเท่านั้น ความสามารถในการแยกสีจริงแตกต่างกันในแต่ละบุคคล",
                    warningMessageEn = buildWarningMessageEn(profile, firstChip, secondChip),
                    disclaimerEn = "Note: This is an initial estimate based on your selected profile. Individual color perception varies."
                )
            }
        }
        return null
    }

    fun getReferencePairsForProfile(profile: ColorVisionProfile): List<Pair<ColorFamily, ColorFamily>> {
        return when (profile) {
            ColorVisionProfile.PROTAN -> protanConfusionPairs.toList()
            ColorVisionProfile.DEUTAN -> deutanConfusionPairs.toList()
            ColorVisionProfile.TRITAN -> tritanConfusionPairs.toList()
            ColorVisionProfile.ACHROMATOPSIA -> achromatopsiaConfusionPairs.toList()
            ColorVisionProfile.NONE -> listOf(
                ColorFamily.RED to ColorFamily.GREEN,
                ColorFamily.PURPLE to ColorFamily.BLUE,
                ColorFamily.BLUE to ColorFamily.GREEN,
                ColorFamily.YELLOW to ColorFamily.PINK
            )
        }
    }

    fun isConfusionPairForProfile(
        first: ColorFamily,
        second: ColorFamily,
        profile: ColorVisionProfile
    ): Boolean {
        if (first == second) return false
        if (profile == ColorVisionProfile.ACHROMATOPSIA) {
            return first !in neutralFamilies && second !in neutralFamilies
        }
        val pairs = when (profile) {
            ColorVisionProfile.PROTAN -> protanConfusionPairs
            ColorVisionProfile.DEUTAN -> deutanConfusionPairs
            ColorVisionProfile.TRITAN -> tritanConfusionPairs
            ColorVisionProfile.NONE -> protanConfusionPairs + deutanConfusionPairs
            ColorVisionProfile.ACHROMATOPSIA -> achromatopsiaConfusionPairs
        }
        return pairs.any { (a, b) -> (a == first && b == second) || (a == second && b == first) }
    }

    private fun buildWarningMessage(
        profile: ColorVisionProfile,
        first: DetectedColorChip,
        second: DetectedColorChip
    ): String {
        val c1 = first.family.labelTh
        val c2 = second.family.labelTh
        return when (profile) {
            ColorVisionProfile.NONE ->
                "คำเตือนเบื้องต้น: ตรวจพบ${c1}และ${c2}ในภาพ ซึ่งอาจเป็นคู่สีที่แยกแยะได้ยากสำหรับผู้มีภาวะตาบอดสีบางประเภท (เป็นการประเมินเบื้องต้นเท่านั้น)"
            ColorVisionProfile.PROTAN ->
                "คำเตือนสำหรับโปรไฟล์ ${profile.titleEn}: ตรวจพบ${c1}และ${c2}ในภาพ ซึ่งอาจแยกแยะได้ยากสำหรับผู้มีภาวะตาบอดสีแดงบางราย (เป็นการประเมินเบื้องต้นเท่านั้น)"
            ColorVisionProfile.DEUTAN ->
                "คำเตือนสำหรับโปรไฟล์ ${profile.titleEn}: ตรวจพบ${c1}และ${c2}ในภาพ ซึ่งอาจแยกแยะได้ยากสำหรับผู้มีภาวะตาบอดสีเขียวบางราย (เป็นการประเมินเบื้องต้นเท่านั้น)"
            ColorVisionProfile.TRITAN ->
                "คำเตือนสำหรับโปรไฟล์ ${profile.titleEn}: ตรวจพบ${c1}และ${c2}ในภาพ ซึ่งอาจแยกแยะได้ยากสำหรับผู้มีภาวะตาบอดสีน้ำเงิน–เหลืองบางราย (เป็นการประเมินเบื้องต้นเท่านั้น)"
            ColorVisionProfile.ACHROMATOPSIA ->
                "คำเตือนสำหรับโปรไฟล์ ${profile.titleEn}: ตรวจพบ${c1}และ${c2}ในภาพ ซึ่งผู้ที่มองไม่เห็นสีเลยอาจเห็นเป็นโทนสีเทาใกล้เคียงกัน แนะนำให้ตรวจสอบสัญลักษณ์ ColorADD (เป็นการประเมินเบื้องต้นเท่านั้น)"
        }
    }

    private fun buildWarningMessageEn(
        profile: ColorVisionProfile,
        first: DetectedColorChip,
        second: DetectedColorChip
    ): String {
        val c1 = first.family.labelEn
        val c2 = second.family.labelEn
        return when (profile) {
            ColorVisionProfile.NONE ->
                "Initial alert: $c1 and $c2 appear together in this scene and may be hard to tell apart for some color vision profiles."
            ColorVisionProfile.PROTAN,
            ColorVisionProfile.DEUTAN,
            ColorVisionProfile.TRITAN ->
                "Alert for ${profile.titleEn}: $c1 and $c2 were both detected and may look similar. Verify with ColorADD symbols."
            ColorVisionProfile.ACHROMATOPSIA ->
                "Alert for ${profile.titleEn}: $c1 and $c2 may appear as similar grayscale tones. Check ColorADD symbols to tell them apart."
        }
    }
}
