package com.example.color

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.model.ColorAddMapping
import com.example.model.ColorFamily
import com.example.model.ShadeIntensity
import org.json.JSONObject

object ColorAddCatalog {

    private const val ASSET_DIR = "coloradd_official"

    fun resolve(family: ColorFamily, shade: ShadeIntensity): ColorAddMapping {
        return when (family) {
            ColorFamily.RED -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "pink",
                    baseColorTh = "สีแดงอ่อน / สีชมพู",
                    baseColorEn = "Light Red / Pink",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีขาว (White)"),
                    formulaExpression = "แดง + ขาว",
                    officialAssetFileName = "coloradd_pink.png",
                    componentAssetFiles = listOf("coloradd_red.png", "coloradd_white.png"),
                    descriptionTh = "ระบบ ColorADD ใช้สัญลักษณ์หลัก 'สีแดง' ร่วมกับสัญลักษณ์ความสว่าง 'สีขาว' เพื่อแทนโทนสีแดงอ่อนหรือสีชมพู",
                    descriptionEn = "ColorADD combines the primary Red symbol with the White (lightness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_red",
                    baseColorTh = "สีแดงเข้ม",
                    baseColorEn = "Dark Red",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีดำ (Black)"),
                    formulaExpression = "แดง + ดำ",
                    officialAssetFileName = "coloradd_dark_red.png",
                    componentAssetFiles = listOf("coloradd_red.png", "coloradd_black.png"),
                    descriptionTh = "ระบบ ColorADD ใช้สัญลักษณ์หลัก 'สีแดง' ร่วมกับสัญลักษณ์ความเข้ม 'สีดำ' เพื่อแทนสีแดงเข้ม",
                    descriptionEn = "ColorADD combines the primary Red symbol with the Black (darkness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "red",
                    baseColorTh = "สีแดง",
                    baseColorEn = "Red",
                    formulaComponentsTh = listOf("สีแดง (Red)"),
                    formulaExpression = "สัญลักษณ์พื้นฐาน: แดง",
                    officialAssetFileName = "coloradd_red.png",
                    componentAssetFiles = listOf("coloradd_red.png"),
                    descriptionTh = "สีแดงเป็นหนึ่งใน 3 แม่สีพื้นฐานของระบบ ColorADD ซึ่งเป็นสัญลักษณ์เดี่ยวต้นฉบับ",
                    descriptionEn = "Red is one of the primary base symbols in the original ColorADD system.",
                    isPrimarySymbol = true
                )
            }

            ColorFamily.YELLOW -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_yellow",
                    baseColorTh = "สีเหลืองอ่อน",
                    baseColorEn = "Light Yellow",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)", "สีขาว (White)"),
                    formulaExpression = "เหลือง + ขาว",
                    officialAssetFileName = "coloradd_light_yellow.png",
                    componentAssetFiles = listOf("coloradd_yellow.png", "coloradd_white.png"),
                    descriptionTh = "ใช้สัญลักษณ์พื้นฐาน 'สีเหลือง' ผสมกับสัญลักษณ์ความสว่าง 'สีขาว' เพื่อแทนโทนสีเหลืองอ่อน",
                    descriptionEn = "Combines the primary Yellow symbol with the White (lightness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_yellow",
                    baseColorTh = "สีเหลืองเข้ม / สีทองหม่น",
                    baseColorEn = "Dark Yellow",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)", "สีดำ (Black)"),
                    formulaExpression = "เหลือง + ดำ",
                    officialAssetFileName = "coloradd_dark_yellow.png",
                    componentAssetFiles = listOf("coloradd_yellow.png", "coloradd_black.png"),
                    descriptionTh = "ใช้สัญลักษณ์พื้นฐาน 'สีเหลือง' ผสมกับสัญลักษณ์ความเข้ม 'สีดำ' เพื่อแทนสีเหลืองเข้ม",
                    descriptionEn = "Combines the primary Yellow symbol with the Black (darkness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "yellow",
                    baseColorTh = "สีเหลือง",
                    baseColorEn = "Yellow",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)"),
                    formulaExpression = "สัญลักษณ์พื้นฐาน: เหลือง",
                    officialAssetFileName = "coloradd_yellow.png",
                    componentAssetFiles = listOf("coloradd_yellow.png"),
                    descriptionTh = "สีเหลืองเป็นสัญลักษณ์แม่สีพื้นฐาน 1 ใน 3 ของระบบ ColorADD",
                    descriptionEn = "Yellow is one of the 3 primary base symbols in ColorADD.",
                    isPrimarySymbol = true
                )
            }

            ColorFamily.BLUE -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_blue",
                    baseColorTh = "สีฟ้า / สีน้ำเงินอ่อน",
                    baseColorEn = "Light Blue / Sky Blue",
                    formulaComponentsTh = listOf("สีน้ำเงิน (Blue)", "สีขาว (White)"),
                    formulaExpression = "น้ำเงิน + ขาว",
                    officialAssetFileName = "coloradd_light_blue.png",
                    componentAssetFiles = listOf("coloradd_blue.png", "coloradd_white.png"),
                    descriptionTh = "ระบบ ColorADD ใช้สัญลักษณ์หลัก 'สีน้ำเงิน' ร่วมกับ 'สีขาว' เพื่อแทนสีฟ้าหรือน้ำเงินโทนสว่าง",
                    descriptionEn = "ColorADD combines the primary Blue symbol with the White (lightness) modifier for sky/light blue.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_blue",
                    baseColorTh = "สีน้ำเงินเข้ม / สีกรมท่า",
                    baseColorEn = "Dark Blue / Navy",
                    formulaComponentsTh = listOf("สีน้ำเงิน (Blue)", "สีดำ (Black)"),
                    formulaExpression = "น้ำเงิน + ดำ",
                    officialAssetFileName = "coloradd_dark_blue.png",
                    componentAssetFiles = listOf("coloradd_blue.png", "coloradd_black.png"),
                    descriptionTh = "ใช้สัญลักษณ์หลัก 'สีน้ำเงิน' ร่วมกับสัญลักษณ์ 'สีดำ' เพื่อระบุว่าเป็นโทนน้ำเงินเข้ม",
                    descriptionEn = "Combines the primary Blue symbol with the Black (darkness) modifier for dark/navy blue.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "blue",
                    baseColorTh = "สีน้ำเงิน",
                    baseColorEn = "Blue",
                    formulaComponentsTh = listOf("สีน้ำเงิน (Blue)"),
                    formulaExpression = "สัญลักษณ์พื้นฐาน: น้ำเงิน",
                    officialAssetFileName = "coloradd_blue.png",
                    componentAssetFiles = listOf("coloradd_blue.png"),
                    descriptionTh = "สีน้ำเงินเป็นสัญลักษณ์แม่สีพื้นฐานของระบบ ColorADD",
                    descriptionEn = "Blue is one of the primary base symbols in ColorADD.",
                    isPrimarySymbol = true
                )
            }

            ColorFamily.ORANGE -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_orange",
                    baseColorTh = "สีส้มอ่อน",
                    baseColorEn = "Light Orange",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)", "สีขาว (White)"),
                    formulaExpression = "(แดง + เหลือง) + ขาว",
                    officialAssetFileName = "coloradd_light_orange.png",
                    componentAssetFiles = listOf("coloradd_orange.png", "coloradd_white.png"),
                    descriptionTh = "สีส้มเกิดจากการผสมสัญลักษณ์ 'แดง + เหลือง' และเพิ่ม 'สีขาว' เพื่อแสดงเฉดสีส้มอ่อน",
                    descriptionEn = "Orange (Red + Yellow) paired with the White modifier indicates light orange.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_orange",
                    baseColorTh = "สีส้มเข้ม",
                    baseColorEn = "Dark Orange",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)", "สีดำ (Black)"),
                    formulaExpression = "(แดง + เหลือง) + ดำ",
                    officialAssetFileName = "coloradd_dark_orange.png",
                    componentAssetFiles = listOf("coloradd_orange.png", "coloradd_black.png"),
                    descriptionTh = "สีส้ม (แดง + เหลือง) ร่วมกับสัญลักษณ์ 'สีดำ' เพื่อแสดงเฉดสีส้มเข้ม",
                    descriptionEn = "Orange (Red + Yellow) paired with the Black modifier indicates dark orange.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "orange",
                    baseColorTh = "สีส้ม",
                    baseColorEn = "Orange",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)"),
                    formulaExpression = "แดง + เหลือง",
                    officialAssetFileName = "coloradd_orange.png",
                    componentAssetFiles = listOf("coloradd_red.png", "coloradd_yellow.png"),
                    descriptionTh = "ตามหลัก ColorADD สีส้มประกอบขึ้นจากสัญลักษณ์แม่สี 'สีแดง' ผสมกับ 'สีเหลือง'",
                    descriptionEn = "In ColorADD, Orange is formed by combining the Red and Yellow primary symbols.",
                    isPrimarySymbol = false
                )
            }

            ColorFamily.GREEN -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_green",
                    baseColorTh = "สีเขียวอ่อน",
                    baseColorEn = "Light Green",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)", "สีขาว (White)"),
                    formulaExpression = "(เหลือง + น้ำเงิน) + ขาว",
                    officialAssetFileName = "coloradd_light_green.png",
                    componentAssetFiles = listOf("coloradd_green.png", "coloradd_white.png"),
                    descriptionTh = "สีเขียว (เหลือง + น้ำเงิน) ร่วมกับสัญลักษณ์ 'สีขาว' เพื่อระบุว่าเป็นสีเขียวโทนอ่อน",
                    descriptionEn = "Green (Yellow + Blue) with the White modifier indicates light green.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_green",
                    baseColorTh = "สีเขียวเข้ม",
                    baseColorEn = "Dark Green",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)", "สีดำ (Black)"),
                    formulaExpression = "(เหลือง + น้ำเงิน) + ดำ",
                    officialAssetFileName = "coloradd_dark_green.png",
                    componentAssetFiles = listOf("coloradd_green.png", "coloradd_black.png"),
                    descriptionTh = "สีเขียว (เหลือง + น้ำเงิน) ร่วมกับสัญลักษณ์ 'สีดำ' เพื่อระบุว่าเป็นสีเขียวโทนเข้ม",
                    descriptionEn = "Green (Yellow + Blue) with the Black modifier indicates dark green.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "green",
                    baseColorTh = "สีเขียว",
                    baseColorEn = "Green",
                    formulaComponentsTh = listOf("สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)"),
                    formulaExpression = "เหลือง + น้ำเงิน",
                    officialAssetFileName = "coloradd_green.png",
                    componentAssetFiles = listOf("coloradd_yellow.png", "coloradd_blue.png"),
                    descriptionTh = "ตามหลัก ColorADD สีเขียวประกอบขึ้นจากสัญลักษณ์ 'สีเหลือง' ผสมกับ 'สีน้ำเงิน'",
                    descriptionEn = "In ColorADD, Green is composed of the Yellow and Blue primary symbols.",
                    isPrimarySymbol = false
                )
            }

            ColorFamily.PURPLE -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_purple",
                    baseColorTh = "สีม่วงอ่อน",
                    baseColorEn = "Light Purple / Lavender",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีน้ำเงิน (Blue)", "สีขาว (White)"),
                    formulaExpression = "(แดง + น้ำเงิน) + ขาว",
                    officialAssetFileName = "coloradd_light_purple.png",
                    componentAssetFiles = listOf("coloradd_purple.png", "coloradd_white.png"),
                    descriptionTh = "สีม่วง (แดง + น้ำเงิน) ผสมกับสัญลักษณ์ 'สีขาว' เพื่อแทนโทนสีม่วงอ่อน",
                    descriptionEn = "Purple (Red + Blue) with the White modifier represents light purple.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_purple",
                    baseColorTh = "สีม่วงเข้ม",
                    baseColorEn = "Dark Purple",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีน้ำเงิน (Blue)", "สีดำ (Black)"),
                    formulaExpression = "(แดง + น้ำเงิน) + ดำ",
                    officialAssetFileName = "coloradd_dark_purple.png",
                    componentAssetFiles = listOf("coloradd_purple.png", "coloradd_black.png"),
                    descriptionTh = "สีม่วง (แดง + น้ำเงิน) ผสมกับสัญลักษณ์ 'สีดำ' เพื่อแทนโทนสีม่วงเข้ม",
                    descriptionEn = "Purple (Red + Blue) with the Black modifier represents dark purple.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "purple",
                    baseColorTh = "สีม่วง",
                    baseColorEn = "Purple",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีน้ำเงิน (Blue)"),
                    formulaExpression = "แดง + น้ำเงิน",
                    officialAssetFileName = "coloradd_purple.png",
                    componentAssetFiles = listOf("coloradd_red.png", "coloradd_blue.png"),
                    descriptionTh = "ตามหลัก ColorADD สีม่วงประกอบขึ้นจากสัญลักษณ์ 'สีแดง' ผสมกับ 'สีน้ำเงิน'",
                    descriptionEn = "In ColorADD, Purple is formed by combining Red and Blue.",
                    isPrimarySymbol = false
                )
            }

            ColorFamily.PINK -> ColorAddMapping(
                colorKey = "pink",
                baseColorTh = "สีชมพู",
                baseColorEn = "Pink",
                formulaComponentsTh = listOf("สีแดง (Red)", "สีขาว (White)"),
                formulaExpression = "แดง + ขาว",
                officialAssetFileName = "coloradd_pink.png",
                componentAssetFiles = listOf("coloradd_red.png", "coloradd_white.png"),
                descriptionTh = "ในระบบ ColorADD สีชมพูใช้สัญลักษณ์ 'สีแดง' ร่วมกับสัญลักษณ์ความสว่าง 'สีขาว'",
                descriptionEn = "In ColorADD, Pink combines Red with the White (lightness) modifier.",
                isPrimarySymbol = false
            )

            ColorFamily.BROWN -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_brown",
                    baseColorTh = "สีน้ำตาลอ่อน / สีกากี",
                    baseColorEn = "Light Brown / Khaki",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)", "สีขาว (White)"),
                    formulaExpression = "น้ำตาล + ขาว",
                    officialAssetFileName = "coloradd_light_brown.png",
                    componentAssetFiles = listOf("coloradd_brown.png", "coloradd_white.png"),
                    descriptionTh = "ตามมาตรฐาน ColorADD สีน้ำตาลอ่อนหรือกากีใช้สัญลักษณ์สีน้ำตาลร่วมกับสัญลักษณ์ความสว่าง 'สีขาว'",
                    descriptionEn = "In ColorADD, Light Brown / Khaki combines the Brown symbol with the White (lightness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_brown",
                    baseColorTh = "สีน้ำตาลเข้ม",
                    baseColorEn = "Dark Brown",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)", "สีดำ (Black)"),
                    formulaExpression = "น้ำตาล + ดำ",
                    officialAssetFileName = "coloradd_dark_brown.png",
                    componentAssetFiles = listOf("coloradd_brown.png", "coloradd_black.png"),
                    descriptionTh = "ตามมาตรฐาน ColorADD สีน้ำตาลเข้มใช้สัญลักษณ์สีน้ำตาลในกรอบความเข้ม 'สีดำ'",
                    descriptionEn = "In ColorADD, Dark Brown places the Brown symbol inside the Black (darkness) modifier.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "brown",
                    baseColorTh = "สีน้ำตาล",
                    baseColorEn = "Brown",
                    formulaComponentsTh = listOf("สีแดง (Red)", "สีเหลือง (Yellow)", "สีน้ำเงิน (Blue)"),
                    formulaExpression = "แดง + เหลือง + น้ำเงิน",
                    officialAssetFileName = "coloradd_brown.png",
                    componentAssetFiles = listOf("coloradd_red.png", "coloradd_yellow.png", "coloradd_blue.png"),
                    descriptionTh = "ตามมาตรฐาน ColorADD สีน้ำตาลแทนด้วยการผสมสัญลักษณ์แม่สี 'แดง + เหลือง + น้ำเงิน' รวมกัน",
                    descriptionEn = "In ColorADD, Brown combines the Red, Yellow, and Blue primary symbols.",
                    isPrimarySymbol = false
                )
            }

            ColorFamily.BLACK -> ColorAddMapping(
                colorKey = "black",
                baseColorTh = "สีดำ",
                baseColorEn = "Black",
                formulaComponentsTh = listOf("สีดำ (Black)"),
                formulaExpression = "สัญลักษณ์พื้นฐาน: ดำ",
                officialAssetFileName = "coloradd_black.png",
                componentAssetFiles = listOf("coloradd_black.png"),
                descriptionTh = "สีดำเป็น 1 ใน 5 สัญลักษณ์พื้นฐานของระบบ ColorADD และใช้บอกความเข้มของสีอื่นด้วย",
                descriptionEn = "Black is one of the 5 fundamental ColorADD symbols and also acts as the darkness modifier.",
                isPrimarySymbol = true
            )

            ColorFamily.WHITE -> ColorAddMapping(
                colorKey = "white",
                baseColorTh = "สีขาว",
                baseColorEn = "White",
                formulaComponentsTh = listOf("สีขาว (White)"),
                formulaExpression = "สัญลักษณ์พื้นฐาน: ขาว",
                officialAssetFileName = "coloradd_white.png",
                componentAssetFiles = listOf("coloradd_white.png"),
                descriptionTh = "สีขาวเป็น 1 ใน 5 สัญลักษณ์พื้นฐานของระบบ ColorADD และใช้บอกความสว่างของสีอื่นด้วย",
                descriptionEn = "White is one of the 5 fundamental ColorADD symbols and also acts as the lightness modifier.",
                isPrimarySymbol = true
            )

            ColorFamily.GREY -> when (shade) {
                ShadeIntensity.LIGHT -> ColorAddMapping(
                    colorKey = "light_grey",
                    baseColorTh = "สีเทาอ่อน",
                    baseColorEn = "Light Grey",
                    formulaComponentsTh = listOf("สีขาว (White)", "สีดำ (Black)"),
                    formulaExpression = "ขาว + ดำ (โทนอ่อน)",
                    officialAssetFileName = "coloradd_light_grey.png",
                    componentAssetFiles = listOf("coloradd_white.png", "coloradd_black.png"),
                    descriptionTh = "ตามหลัก ColorADD สีเทาอ่อนแทนด้วยสัญลักษณ์สีดำอยู่ภายในกรอบสีขาว",
                    descriptionEn = "In ColorADD, Light Grey places the Black square inside the White frame.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.DARK -> ColorAddMapping(
                    colorKey = "dark_grey",
                    baseColorTh = "สีเทาเข้ม",
                    baseColorEn = "Dark Grey",
                    formulaComponentsTh = listOf("สีดำ (Black)", "สีขาว (White)"),
                    formulaExpression = "ดำ + ขาว (โทนเข้ม)",
                    officialAssetFileName = "coloradd_dark_grey.png",
                    componentAssetFiles = listOf("coloradd_black.png", "coloradd_white.png"),
                    descriptionTh = "ตามหลัก ColorADD สีเทาเข้มแทนด้วยสัญลักษณ์สีขาวอยู่ภายในกรอบสีดำ",
                    descriptionEn = "In ColorADD, Dark Grey places the White square inside the Black frame.",
                    isPrimarySymbol = false
                )
                ShadeIntensity.STANDARD -> ColorAddMapping(
                    colorKey = "grey",
                    baseColorTh = "สีเทา",
                    baseColorEn = "Grey",
                    formulaComponentsTh = listOf("สีขาว (White)", "สีดำ (Black)"),
                    formulaExpression = "ขาว + ดำ",
                    officialAssetFileName = "coloradd_grey.png",
                    componentAssetFiles = listOf("coloradd_white.png", "coloradd_black.png"),
                    descriptionTh = "ตามหลัก ColorADD สีเทาแทนด้วยการผสมสัญลักษณ์พื้นฐาน 'สีขาว' และ 'สีดำ'",
                    descriptionEn = "In ColorADD, Grey is represented by combining the White and Black base symbols.",
                    isPrimarySymbol = false
                )
            }
        }
    }

    fun getPrimaryFundamentals(): List<ColorAddMapping> = listOf(
        resolve(ColorFamily.RED, ShadeIntensity.STANDARD),
        resolve(ColorFamily.YELLOW, ShadeIntensity.STANDARD),
        resolve(ColorFamily.BLUE, ShadeIntensity.STANDARD),
        resolve(ColorFamily.BLACK, ShadeIntensity.STANDARD),
        resolve(ColorFamily.WHITE, ShadeIntensity.STANDARD),
    )
}

sealed interface OfficialSymbolAssetStatus {
    data class Installed(val bitmap: Bitmap, val assetFileName: String) : OfficialSymbolAssetStatus
    data class MissingOfficialPack(
        val expectedFileName: String,
        val componentFileNames: List<String>,
        val assetFolderPath: String
    ) : OfficialSymbolAssetStatus
}

class ColorAddAssetRepository(private val context: Context) {

    private val availableAssetFiles: Set<String> by lazy {
        runCatching {
            context.assets.list("coloradd_official")?.toSet().orEmpty()
        }.getOrDefault(emptySet())
    }

    val isLicensedPackMarkedInstalled: Boolean by lazy {
        runCatching {
            context.assets.open("coloradd_official/manifest.json").bufferedReader().use { reader ->
                JSONObject(reader.readText()).optBoolean("licensedPackInstalled", false)
            }
        }.getOrDefault(false)
    }

    fun loadSymbolAsset(mapping: ColorAddMapping): OfficialSymbolAssetStatus {
        val exactMatch = mapping.officialAssetFileName
        val candidateFiles = listOf(exactMatch) + listOf(
            exactMatch.replace(".png", ".webp"),
            exactMatch.replace(".png", ".jpg")
        )
        val matchedFile = candidateFiles.firstOrNull { it in availableAssetFiles }
        if (matchedFile != null) {
            val bitmap = runCatching {
                context.assets.open("coloradd_official/$matchedFile").use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
            if (bitmap != null) {
                return OfficialSymbolAssetStatus.Installed(bitmap, matchedFile)
            }
        }
        return OfficialSymbolAssetStatus.MissingOfficialPack(
            expectedFileName = mapping.officialAssetFileName,
            componentFileNames = mapping.componentAssetFiles,
            assetFolderPath = "app/src/main/assets/coloradd_official/"
        )
    }

    fun installedOfficialCount(): Int =
        availableAssetFiles.count {
            it.endsWith(".png", ignoreCase = true) ||
                it.endsWith(".webp", ignoreCase = true) ||
                it.endsWith(".jpg", ignoreCase = true)
        }
}
