package com.example.color

import com.example.model.ColorFamily
import com.example.model.ShadeIntensity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LabColor(
    val l: Double,
    val a: Double,
    val b: Double
) {
    val chroma: Double
        get() = sqrt(a * a + b * b)
}

data class PerceptualColorMatch(
    val family: ColorFamily,
    val shade: ShadeIntensity,
    val nameTh: String,
    val nameEn: String,
    val deltaE00: Double
)

private data class LabColorAnchor(
    val r: Int,
    val g: Int,
    val b: Int,
    val family: ColorFamily,
    val shade: ShadeIntensity,
    val nameTh: String,
    val nameEn: String,
    val lab: LabColor = CieLabColorSpace.rgbToLab(r, g, b)
)

/**
 * Perceptual CIE L*a*b* (D65) color space utilities and CIEDE2000 (ΔE00) color difference
 * calculation, plus perceptual everyday Thai & English color classification.
 */
object CieLabColorSpace {

    fun rgbToLab(r: Int, g: Int, b: Int): LabColor {
        val sr = linearizeSrgb(r.coerceIn(0, 255) / 255.0)
        val sg = linearizeSrgb(g.coerceIn(0, 255) / 255.0)
        val sb = linearizeSrgb(b.coerceIn(0, 255) / 255.0)

        // sRGB (D65) -> CIE XYZ normalized to D65 white point (0.95047, 1.00000, 1.08883)
        val x = (sr * 0.4124564 + sg * 0.3575761 + sb * 0.1804375) / 0.95047
        val y = (sr * 0.2126729 + sg * 0.7151522 + sb * 0.0721750) / 1.00000
        val z = (sr * 0.0193339 + sg * 0.1191920 + sb * 0.9503041) / 1.08883

        val fx = labF(x)
        val fy = labF(y)
        val fz = labF(z)

        val l = (116.0 * fy - 16.0).coerceIn(0.0, 100.0)
        val a = 500.0 * (fx - fy)
        val bLab = 200.0 * (fy - fz)
        return LabColor(l, a, bLab)
    }

    /**
     * Computes standard CIEDE2000 perceptual color difference (kL = kC = kH = 1.0).
     * More accurate than CIE76 Euclidean distance in blues, grays, purples, and shadowed hues.
     */
    fun ciede2000(lab1: LabColor, lab2: LabColor): Double {
        val l1 = lab1.l
        val a1 = lab1.a
        val b1 = lab1.b
        val l2 = lab2.l
        val a2 = lab2.a
        val b2 = lab2.b

        val c1 = sqrt(a1 * a1 + b1 * b1)
        val c2 = sqrt(a2 * a2 + b2 * b2)
        val cBar = 0.5 * (c1 + c2)
        val cBar7 = cBar.pow(7)
        val twentyFive7 = 25.0.pow(7)
        val g = 0.5 * (1.0 - sqrt(cBar7 / (cBar7 + twentyFive7)))

        val a1Prime = (1.0 + g) * a1
        val a2Prime = (1.0 + g) * a2
        val c1Prime = sqrt(a1Prime * a1Prime + b1 * b1)
        val c2Prime = sqrt(a2Prime * a2Prime + b2 * b2)

        val h1Prime = hueAngleDegrees(b1, a1Prime)
        val h2Prime = hueAngleDegrees(b2, a2Prime)

        val dLPrime = l2 - l1
        val dCPrime = c2Prime - c1Prime

        val dhPrime = when {
            c1Prime * c2Prime == 0.0 -> 0.0
            abs(h2Prime - h1Prime) <= 180.0 -> h2Prime - h1Prime
            (h2Prime - h1Prime) > 180.0 -> (h2Prime - h1Prime) - 360.0
            else -> (h2Prime - h1Prime) + 360.0
        }
        val dHPrime = 2.0 * sqrt(c1Prime * c2Prime) * sin(degToRad(dhPrime / 2.0))

        val lBarPrime = 0.5 * (l1 + l2)
        val cBarPrime = 0.5 * (c1Prime + c2Prime)
        val hBarPrime = when {
            c1Prime * c2Prime == 0.0 -> h1Prime + h2Prime
            abs(h1Prime - h2Prime) <= 180.0 -> 0.5 * (h1Prime + h2Prime)
            (h1Prime + h2Prime) < 360.0 -> 0.5 * (h1Prime + h2Prime + 360.0)
            else -> 0.5 * (h1Prime + h2Prime - 360.0)
        }

        val t = 1.0 -
            0.17 * cos(degToRad(hBarPrime - 30.0)) +
            0.24 * cos(degToRad(2.0 * hBarPrime)) +
            0.32 * cos(degToRad(3.0 * hBarPrime + 6.0)) -
            0.20 * cos(degToRad(4.0 * hBarPrime - 63.0))

        val deltaTheta = 30.0 * exp(-(((hBarPrime - 275.0) / 25.0).pow(2)))
        val cBarPrime7 = cBarPrime.pow(7)
        val rc = 2.0 * sqrt(cBarPrime7 / (cBarPrime7 + twentyFive7))

        val lTerm = (lBarPrime - 50.0).pow(2)
        val sl = 1.0 + (0.015 * lTerm) / sqrt(20.0 + lTerm)
        val sc = 1.0 + 0.045 * cBarPrime
        val sh = 1.0 + 0.015 * cBarPrime * t
        val rt = -sin(degToRad(2.0 * deltaTheta)) * rc

        val lRatio = dLPrime / sl
        val cRatio = dCPrime / sc
        val hRatio = dHPrime / sh

        return sqrt(
            (lRatio * lRatio + cRatio * cRatio + hRatio * hRatio + rt * cRatio * hRatio)
                .coerceAtLeast(0.0)
        )
    }

    /**
     * Classifies an sRGB pixel perceptually in CIE L*a*b* space using CIEDE2000
     * against a curated palette of everyday Thai/English reference colors, guarded
     * by luminance & achromatic chroma thresholds so shadows/neutrals stay stable.
     */
    fun classifyPerceptually(r: Int, g: Int, b: Int): PerceptualColorMatch {
        val cr = r.coerceIn(0, 255)
        val cg = g.coerceIn(0, 255)
        val cb = b.coerceIn(0, 255)
        val lab = rgbToLab(cr, cg, cb)
        val (_, hsvSat, hsvVal) = PixelColorAnalyzer.rgbToHsv(cr, cg, cb)

        // Deep shadows or near-achromatic low-chroma tones resolve cleanly by L* & chroma
        if (lab.l < 11.5 || hsvVal < 0.14f) {
            return PerceptualColorMatch(
                family = ColorFamily.BLACK,
                shade = ShadeIntensity.DARK,
                nameTh = "สีดำ",
                nameEn = "Black",
                deltaE00 = ciede2000(lab, LabColor(0.0, 0.0, 0.0))
            )
        }

        // Strict near-neutral check: avoids false hue classification under slight sensor noise
        if (lab.chroma < 7.5 || (hsvSat < 0.13f && lab.chroma < 12.0)) {
            val neutralAnchor = neutralAnchors.minBy { ciede2000(lab, it.lab) }
            val delta = ciede2000(lab, neutralAnchor.lab)
            return PerceptualColorMatch(
                family = neutralAnchor.family,
                shade = neutralAnchor.shade,
                nameTh = neutralAnchor.nameTh,
                nameEn = neutralAnchor.nameEn,
                deltaE00 = delta
            )
        }

        var bestAnchor = referenceAnchors.first()
        var bestDelta = Double.MAX_VALUE
        for (anchor in referenceAnchors) {
            val d = ciede2000(lab, anchor.lab)
            if (d < bestDelta) {
                bestDelta = d
                bestAnchor = anchor
            }
        }

        return PerceptualColorMatch(
            family = bestAnchor.family,
            shade = bestAnchor.shade,
            nameTh = bestAnchor.nameTh,
            nameEn = bestAnchor.nameEn,
            deltaE00 = bestDelta
        )
    }

    private val neutralAnchors = listOf(
        LabColorAnchor(18, 18, 20, ColorFamily.BLACK, ShadeIntensity.DARK, "สีดำ", "Black"),
        LabColorAnchor(70, 74, 78, ColorFamily.GREY, ShadeIntensity.DARK, "สีเทาเข้ม (สีถ่าน)", "Charcoal Grey"),
        LabColorAnchor(120, 126, 132, ColorFamily.GREY, ShadeIntensity.STANDARD, "สีเทา", "Grey"),
        LabColorAnchor(188, 194, 200, ColorFamily.GREY, ShadeIntensity.LIGHT, "สีเทาอ่อน (สีเงิน)", "Light Grey"),
        LabColorAnchor(238, 236, 228, ColorFamily.WHITE, ShadeIntensity.LIGHT, "สีขาวนวล (ขาวครีม)", "Off-White / Cream"),
        LabColorAnchor(250, 250, 250, ColorFamily.WHITE, ShadeIntensity.LIGHT, "สีขาว", "White")
    )

    private val referenceAnchors = neutralAnchors + listOf(
        // Red
        LabColorAnchor(105, 18, 22, ColorFamily.RED, ShadeIntensity.DARK, "สีแดงเลือดหมู (แดงเข้ม)", "Maroon / Dark Red"),
        LabColorAnchor(155, 28, 32, ColorFamily.RED, ShadeIntensity.DARK, "สีแดงเข้ม", "Dark Red"),
        LabColorAnchor(215, 35, 35, ColorFamily.RED, ShadeIntensity.STANDARD, "สีแดงสด", "Bright Red"),
        LabColorAnchor(190, 52, 52, ColorFamily.RED, ShadeIntensity.STANDARD, "สีแดง", "Red"),
        LabColorAnchor(238, 108, 102, ColorFamily.RED, ShadeIntensity.LIGHT, "สีแดงอมชมพู (แดงอ่อน)", "Coral / Light Red"),

        // Orange
        LabColorAnchor(188, 72, 26, ColorFamily.ORANGE, ShadeIntensity.DARK, "สีส้มอิฐ (สีส้มเข้ม)", "Burnt Orange"),
        LabColorAnchor(249, 115, 22, ColorFamily.ORANGE, ShadeIntensity.STANDARD, "สีส้มสด", "Bright Orange"),
        LabColorAnchor(232, 128, 48, ColorFamily.ORANGE, ShadeIntensity.STANDARD, "สีส้ม", "Orange"),
        LabColorAnchor(254, 198, 142, ColorFamily.ORANGE, ShadeIntensity.LIGHT, "สีส้มพีช (สีส้มอ่อน)", "Peach / Light Orange"),

        // Brown & Beige
        LabColorAnchor(78, 46, 32, ColorFamily.BROWN, ShadeIntensity.DARK, "สีน้ำตาลเข้ม (สีโกโก้)", "Dark Chocolate Brown"),
        LabColorAnchor(124, 72, 42, ColorFamily.BROWN, ShadeIntensity.STANDARD, "สีน้ำตาล", "Brown"),
        LabColorAnchor(157, 117, 102, ColorFamily.BROWN, ShadeIntensity.STANDARD, "สีน้ำตาลอมเทา", "Muted Brown"),
        LabColorAnchor(160, 82, 45, ColorFamily.BROWN, ShadeIntensity.STANDARD, "สีน้ำตาลอมส้ม", "Sienna Brown"),
        LabColorAnchor(196, 164, 132, ColorFamily.BROWN, ShadeIntensity.LIGHT, "สีน้ำตาลอ่อน (สีเบจ/กากี)", "Beige / Light Brown"),

        // Yellow & Cream
        LabColorAnchor(184, 146, 26, ColorFamily.YELLOW, ShadeIntensity.DARK, "สีเหลืองมัสตาร์ด (เหลืองเข้ม)", "Mustard Yellow"),
        LabColorAnchor(245, 208, 28, ColorFamily.YELLOW, ShadeIntensity.STANDARD, "สีเหลืองสด", "Bright Yellow"),
        LabColorAnchor(230, 196, 62, ColorFamily.YELLOW, ShadeIntensity.STANDARD, "สีเหลือง", "Yellow"),
        LabColorAnchor(250, 238, 152, ColorFamily.YELLOW, ShadeIntensity.LIGHT, "สีเหลืองอ่อน", "Light Yellow"),
        LabColorAnchor(250, 240, 195, ColorFamily.YELLOW, ShadeIntensity.LIGHT, "สีครีม (เหลืองนวล)", "Cream / Pale Yellow"),

        // Green
        LabColorAnchor(24, 92, 46, ColorFamily.GREEN, ShadeIntensity.DARK, "สีเขียวแก่ (เขียวเข้ม)", "Forest / Dark Green"),
        LabColorAnchor(34, 156, 68, ColorFamily.GREEN, ShadeIntensity.STANDARD, "สีเขียวใบไม้", "Leaf Green"),
        LabColorAnchor(128, 198, 42, ColorFamily.GREEN, ShadeIntensity.STANDARD, "สีเขียวตอง", "Lime Green"),
        LabColorAnchor(162, 224, 112, ColorFamily.GREEN, ShadeIntensity.LIGHT, "สีเขียวตอง (เขียวอ่อน)", "Lime / Light Green"),
        LabColorAnchor(62, 194, 152, ColorFamily.GREEN, ShadeIntensity.STANDARD, "สีเขียวมิ้นต์ (เขียวอมฟ้า)", "Mint Green"),
        LabColorAnchor(142, 222, 168, ColorFamily.GREEN, ShadeIntensity.LIGHT, "สีเขียวอ่อน", "Light Green"),

        // Blue & Cyan
        LabColorAnchor(20, 38, 110, ColorFamily.BLUE, ShadeIntensity.DARK, "สีน้ำเงินกรมท่า (น้ำเงินเข้ม)", "Navy Blue"),
        LabColorAnchor(37, 99, 235, ColorFamily.BLUE, ShadeIntensity.STANDARD, "สีน้ำเงิน", "Blue"),
        LabColorAnchor(22, 134, 174, ColorFamily.BLUE, ShadeIntensity.STANDARD, "สีฟ้าน้ำทะเล", "Ocean Blue"),
        LabColorAnchor(20, 148, 138, ColorFamily.BLUE, ShadeIntensity.STANDARD, "สีฟ้าอมเขียว", "Teal Blue"),
        LabColorAnchor(120, 200, 245, ColorFamily.BLUE, ShadeIntensity.LIGHT, "สีฟ้า", "Sky Blue"),

        // Purple
        LabColorAnchor(68, 28, 112, ColorFamily.PURPLE, ShadeIntensity.DARK, "สีม่วงเข้ม (ม่วงเปลือกมังคุด)", "Deep Purple"),
        LabColorAnchor(124, 58, 237, ColorFamily.PURPLE, ShadeIntensity.STANDARD, "สีม่วง", "Purple"),
        LabColorAnchor(174, 48, 184, ColorFamily.PURPLE, ShadeIntensity.STANDARD, "สีม่วงอมชมพู", "Magenta Purple"),
        LabColorAnchor(192, 156, 238, ColorFamily.PURPLE, ShadeIntensity.LIGHT, "สีม่วงอ่อน (ลาเวนเดอร์)", "Lavender / Light Purple"),

        // Pink
        LabColorAnchor(232, 42, 138, ColorFamily.PINK, ShadeIntensity.LIGHT, "สีชมพูบานเย็น", "Hot Pink"),
        LabColorAnchor(238, 122, 168, ColorFamily.PINK, ShadeIntensity.LIGHT, "สีชมพู", "Pink"),
        LabColorAnchor(248, 192, 212, ColorFamily.PINK, ShadeIntensity.LIGHT, "สีชมพูอ่อน (พาสเทล)", "Pastel Pink")
    )

    private fun linearizeSrgb(c: Double): Double =
        if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun labF(t: Double): Double =
        if (t > 0.008856) t.pow(1.0 / 3.0) else (7.787 * t) + (16.0 / 116.0)

    private fun hueAngleDegrees(b: Double, aPrime: Double): Double {
        if (b == 0.0 && aPrime == 0.0) return 0.0
        val deg = atan2(b, aPrime) * (180.0 / PI)
        return if (deg >= 0.0) deg else deg + 360.0
    }

    private fun degToRad(deg: Double): Double = deg * (PI / 180.0)
}
