package com.example

import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorConfusionDetector
import com.example.color.DaltonizationEngine
import com.example.color.PixelColorAnalyzer
import com.example.data.LearningContentCatalog
import com.example.data.UserPreferences
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.DetectedColorChip
import com.example.model.LightingCondition
import com.example.model.ShadeIntensity
import com.example.ui.theme.adaptiveSemanticColorsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMateEngineTest {

    @Test
    fun `analyzeRgb detects dark and bright lighting warnings`() {
        val veryDark = PixelColorAnalyzer.analyzeRgb(10, 10, 12)
        assertEquals(LightingCondition.TOO_DARK, veryDark.lightingCondition)
        assertEquals(ColorFamily.BLACK, veryDark.estimatedFamily)

        val veryBright = PixelColorAnalyzer.analyzeRgb(252, 252, 250)
        assertEquals(LightingCondition.TOO_BRIGHT, veryBright.lightingCondition)
        assertEquals(ColorFamily.WHITE, veryBright.estimatedFamily)
    }

    @Test
    fun `analyzeRgb classifies sky blue and dark red shades`() {
        val skyBlue = PixelColorAnalyzer.analyzeRgb(120, 200, 245)
        assertEquals(ColorFamily.BLUE, skyBlue.estimatedFamily)
        assertEquals(ShadeIntensity.LIGHT, skyBlue.estimatedShade)
        assertEquals("สีฟ้า", skyBlue.estimatedNameTh)

        val darkRed = PixelColorAnalyzer.analyzeRgb(105, 18, 22)
        assertEquals(ColorFamily.RED, darkRed.estimatedFamily)
        assertEquals(ShadeIntensity.DARK, darkRed.estimatedShade)
        assertEquals("#691216", darkRed.hexCode)
    }

    @Test
    fun `coloradd catalog resolves standard composition formulas`() {
        val green = ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.STANDARD)
        assertEquals("เหลือง + น้ำเงิน", green.formulaExpression)

        val orange = ColorAddCatalog.resolve(ColorFamily.ORANGE, ShadeIntensity.STANDARD)
        assertEquals("แดง + เหลือง", orange.formulaExpression)

        val purple = ColorAddCatalog.resolve(ColorFamily.PURPLE, ShadeIntensity.STANDARD)
        assertEquals("แดง + น้ำเงิน", purple.formulaExpression)

        val pink = ColorAddCatalog.resolve(ColorFamily.PINK, ShadeIntensity.LIGHT)
        assertEquals("แดง + ขาว", pink.formulaExpression)

        val navy = ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.DARK)
        assertEquals("น้ำเงิน + ดำ", navy.formulaExpression)
    }

    @Test
    fun `confusion detector calibrates alerts by vision profile`() {
        val redChip = DetectedColorChip(
            family = ColorFamily.RED,
            shade = ShadeIntensity.STANDARD,
            nameTh = "สีแดง",
            nameEn = "Red",
            hexCode = "#D92D20",
            rgbInt = 0xFFD92D20.toInt(),
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.RED, ShadeIntensity.STANDARD)
        )
        val greenChip = DetectedColorChip(
            family = ColorFamily.GREEN,
            shade = ShadeIntensity.STANDARD,
            nameTh = "สีเขียว",
            nameEn = "Green",
            hexCode = "#16A34A",
            rgbInt = 0xFF16A34A.toInt(),
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.STANDARD)
        )

        val deutanAlert = ColorConfusionDetector.evaluate(
            profile = ColorVisionProfile.DEUTAN,
            primaryChip = redChip,
            sceneChips = listOf(greenChip)
        )
        assertNotNull(deutanAlert)
        assertEquals(2, deutanAlert!!.conflictingColors.size)
        assertTrue(deutanAlert.warningMessageTh.contains("Deuteranopia"))
        assertTrue(deutanAlert.warningMessageTh.contains("เบื้องต้น"))

        // Red vs Green is not a primary Tritanopia confusion pair
        val tritanAlert = ColorConfusionDetector.evaluate(
            profile = ColorVisionProfile.TRITAN,
            primaryChip = redChip,
            sceneChips = listOf(greenChip)
        )
        assertNull(tritanAlert)
    }

    @Test
    fun `learning catalog quiz questions are well-formed`() {
        assertTrue(LearningContentCatalog.lessons.size >= 4)
        assertTrue(LearningContentCatalog.matchingPairs.size >= 6)
        assertTrue(LearningContentCatalog.quizQuestions.size >= 8)
        LearningContentCatalog.quizQuestions.forEach { q ->
            assertTrue(q.options.size == 4)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanationTh.isNotBlank())
            assertNotNull(q.colorAddMapping)
        }
    }

    @Test
    fun `daltonization engine scales continuously with severity and returns identity at zero`() {
        val identity = DaltonizationEngine.buildColorMatrixValues(ColorVisionProfile.DEUTAN, 0f)
        assertEquals(1f, identity[0], 0.0001f)
        assertEquals(0f, identity[1], 0.0001f)
        assertEquals(1f, identity[6], 0.0001f)

        val mildDeutan = DaltonizationEngine.buildColorMatrixValues(ColorVisionProfile.DEUTAN, 0.3f)
        val strongDeutan = DaltonizationEngine.buildColorMatrixValues(ColorVisionProfile.DEUTAN, 1.0f)
        assertTrue(strongDeutan[1] != mildDeutan[1] || strongDeutan[11] != mildDeutan[11])
        assertTrue(strongDeutan[11] > mildDeutan[11])
    }

    @Test
    fun `adaptive UI palettes differ per color vision profile to keep safe high contrast`() {
        val protan = adaptiveSemanticColorsFor(ColorVisionProfile.PROTAN, darkTheme = false)
        val deutan = adaptiveSemanticColorsFor(ColorVisionProfile.DEUTAN, darkTheme = false)
        val tritan = adaptiveSemanticColorsFor(ColorVisionProfile.TRITAN, darkTheme = false)
        val standard = adaptiveSemanticColorsFor(ColorVisionProfile.NONE, darkTheme = false)

        assertNotEquals(protan.primary, tritan.primary)
        assertNotEquals(deutan.tertiary, tritan.tertiary)
        assertNotEquals(standard.primary, tritan.primary)
    }

    @Test
    fun `color blindness simulator interpolates matrices smoothly by severity and preserves neutral white`() {
        val identity = ColorBlindnessSimulator.buildSimulationMatrixValues(ColorVisionProfile.PROTAN, 0f)
        assertEquals(1f, identity[0], 0.0001f)
        assertEquals(0f, identity[1], 0.0001f)

        val noneFull = ColorBlindnessSimulator.buildSimulationMatrixValues(ColorVisionProfile.NONE, 1f)
        assertEquals(1f, noneFull[0], 0.0001f)

        val mildDeutan = ColorBlindnessSimulator.buildSimulationMatrixValues(ColorVisionProfile.DEUTAN, 0.5f)
        val fullDeutan = ColorBlindnessSimulator.buildSimulationMatrixValues(ColorVisionProfile.DEUTAN, 1.0f)

        // M(0.5) should lie halfway between identity (1.0) and full Deutan (0.625)
        assertEquals(0.8125f, mildDeutan[0], 0.001f)
        assertEquals(0.625f, fullDeutan[0], 0.001f)

        // White (#FFFFFFFF) stays pure white under full simulation
        val white = 0xFFFFFFFF.toInt()
        assertEquals(white, ColorBlindnessSimulator.transformRgbInt(white, ColorVisionProfile.PROTAN, 1.0f))
        assertEquals(white, ColorBlindnessSimulator.transformRgbInt(white, ColorVisionProfile.DEUTAN, 1.0f))
        assertEquals(white, ColorBlindnessSimulator.transformRgbInt(white, ColorVisionProfile.TRITAN, 1.0f))
    }

    @Test
    fun `color blindness simulator brings red and green closer for protan and deutan as severity rises`() {
        val red = 0xFFFF0000.toInt()
        val green = 0xFF00FF00.toInt()

        val simRedMild = ColorBlindnessSimulator.transformRgbInt(red, ColorVisionProfile.DEUTAN, 0.3f)
        val simGreenMild = ColorBlindnessSimulator.transformRgbInt(green, ColorVisionProfile.DEUTAN, 0.3f)
        val simRedFull = ColorBlindnessSimulator.transformRgbInt(red, ColorVisionProfile.DEUTAN, 1.0f)
        val simGreenFull = ColorBlindnessSimulator.transformRgbInt(green, ColorVisionProfile.DEUTAN, 1.0f)

        val mildDiff = kotlin.math.abs(((simRedMild ushr 16) and 0xFF) - ((simGreenMild ushr 16) and 0xFF))
        val fullDiff = kotlin.math.abs(((simRedFull ushr 16) and 0xFF) - ((simGreenFull ushr 16) and 0xFF))

        assertTrue(fullDiff < mildDiff)
    }

    @Test
    fun `achromatopsia simulates full grayscale at 100 percent and warns on distinct chromatic colors`() {
        val red = 0xFFFF0000.toInt()
        val simFull = ColorBlindnessSimulator.transformRgbInt(red, ColorVisionProfile.ACHROMATOPSIA, 1.0f)
        val r = (simFull ushr 16) and 0xFF
        val g = (simFull ushr 8) and 0xFF
        val b = simFull and 0xFF
        assertEquals(r, g)
        assertEquals(g, b)
        assertEquals(54, r) // 0.2126 * 255 ≈ 54

        val achromTheme = adaptiveSemanticColorsFor(ColorVisionProfile.ACHROMATOPSIA, darkTheme = false)
        assertTrue(achromTheme.paletteSummaryTh.contains("Achromatopsia"))

        val redChip = DetectedColorChip(
            family = ColorFamily.RED,
            shade = ShadeIntensity.STANDARD,
            nameTh = "สีแดง",
            nameEn = "Red",
            hexCode = "#D92D20",
            rgbInt = 0xFFD92D20.toInt(),
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.RED, ShadeIntensity.STANDARD)
        )
        val blueChip = DetectedColorChip(
            family = ColorFamily.BLUE,
            shade = ShadeIntensity.STANDARD,
            nameTh = "สีน้ำเงิน",
            nameEn = "Blue",
            hexCode = "#2563EB",
            rgbInt = 0xFF2563EB.toInt(),
            colorAddMapping = ColorAddCatalog.resolve(ColorFamily.BLUE, ShadeIntensity.STANDARD)
        )
        val alert = ColorConfusionDetector.evaluate(
            profile = ColorVisionProfile.ACHROMATOPSIA,
            primaryChip = redChip,
            sceneChips = listOf(blueChip)
        )
        assertNotNull(alert)
        assertTrue(alert!!.warningMessageTh.contains("Achromatopsia"))
    }

    @Test
    fun `effectiveThemeProfile allows normal-vision users to adopt any CVD theme override`() {
        val normalWithTritanTheme = UserPreferences(
            visionProfile = ColorVisionProfile.NONE,
            themeProfileOverride = ColorVisionProfile.TRITAN
        )
        assertEquals(ColorVisionProfile.TRITAN, normalWithTritanTheme.effectiveThemeProfile)

        val protanIgnoresOverride = UserPreferences(
            visionProfile = ColorVisionProfile.PROTAN,
            themeProfileOverride = ColorVisionProfile.TRITAN
        )
        assertEquals(ColorVisionProfile.PROTAN, protanIgnoresOverride.effectiveThemeProfile)
    }

    @Test
    fun `everyday Thai color names and adaptive crosshair contrast adapt to target luminance`() {
        val maroon = PixelColorAnalyzer.analyzeRgb(105, 18, 22)
        assertTrue(maroon.estimatedNameTh.contains("แดงเลือดหมู"))

        val cream = PixelColorAnalyzer.analyzeRgb(250, 240, 195)
        assertTrue(cream.estimatedNameTh.contains("ครีม"))

        val navy = PixelColorAnalyzer.analyzeRgb(20, 38, 110)
        assertTrue(navy.estimatedNameTh.contains("กรมท่า"))

        val darkTargetContrast = PixelColorAnalyzer.computeCrosshairContrastPalette(navy.rgbInt)
        assertEquals(0xFFFFFFFF.toInt(), darkTargetContrast.primaryColorInt)
        assertEquals(0xFF050505.toInt(), darkTargetContrast.haloColorInt)

        val lightTargetContrast = PixelColorAnalyzer.computeCrosshairContrastPalette(cream.rgbInt)
        assertEquals(0xFF050505.toInt(), lightTargetContrast.primaryColorInt)
        assertEquals(0xFFFFFFFF.toInt(), lightTargetContrast.haloColorInt)
    }

    @Test
    fun `all color vision themes maintain strong luminance separation for total color blindness`() {
        fun relLum(color: androidx.compose.ui.graphics.Color): Float =
            0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

        ColorVisionProfile.entries.forEach { profile ->
            listOf(false, true).forEach { dark ->
                val palette = adaptiveSemanticColorsFor(profile, dark)
                val primaryGap = kotlin.math.abs(relLum(palette.primary) - relLum(palette.onPrimary))
                val containerGap = kotlin.math.abs(relLum(palette.primaryContainer) - relLum(palette.onPrimaryContainer))
                assertTrue("Primary luminance gap too small for $profile dark=$dark", primaryGap > 0.55f)
                assertTrue("Container luminance gap too small for $profile dark=$dark", containerGap > 0.45f)
            }
        }
    }

    @Test
    fun `local color analysis fallback builds complete result with ColorADD and confusion warning`() {
        val redSample = PixelColorAnalyzer.analyzeRgb(
            r = 210,
            g = 30,
            b = 30,
            distinctColors = listOf(
                DetectedColorChip(
                    family = ColorFamily.GREEN,
                    shade = ShadeIntensity.STANDARD,
                    nameTh = "สีเขียวใบไม้",
                    nameEn = "Leaf Green",
                    hexCode = "#16A34A",
                    rgbInt = 0xFF16A34A.toInt(),
                    colorAddMapping = ColorAddCatalog.resolve(ColorFamily.GREEN, ShadeIntensity.STANDARD)
                )
            )
        )

        val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = redSample,
            visionProfile = ColorVisionProfile.DEUTAN,
            confusionAlertEnabled = true
        )

        assertEquals(ColorFamily.RED, result.colorFamily)
        assertEquals("red", result.colorAddMapping.colorKey)
        assertEquals(false, result.analyzedOnline)
        assertNotNull(result.confusionWarning)
        assertTrue(result.analysisNoteTh.contains("ColorADD"))
    }

    @Test
    fun `coloradd catalog differentiates light and dark brown and grey keys`() {
        assertEquals("light_brown", ColorAddCatalog.resolve(ColorFamily.BROWN, ShadeIntensity.LIGHT).colorKey)
        assertEquals("brown", ColorAddCatalog.resolve(ColorFamily.BROWN, ShadeIntensity.STANDARD).colorKey)
        assertEquals("dark_brown", ColorAddCatalog.resolve(ColorFamily.BROWN, ShadeIntensity.DARK).colorKey)
        assertEquals("light_grey", ColorAddCatalog.resolve(ColorFamily.GREY, ShadeIntensity.LIGHT).colorKey)
        assertEquals("grey", ColorAddCatalog.resolve(ColorFamily.GREY, ShadeIntensity.STANDARD).colorKey)
        assertEquals("dark_grey", ColorAddCatalog.resolve(ColorFamily.GREY, ShadeIntensity.DARK).colorKey)
    }

    @Test
    fun `analyzeRgb accurately separates muted brown from vivid orange and muted slate grey`() {
        // Exact pixel from user's screenshot (#9D7566)
        val mediumBrown = PixelColorAnalyzer.analyzeRgb(157, 117, 102)
        val mediumBrownColorAdd = ColorAddCatalog.resolve(mediumBrown.estimatedFamily, mediumBrown.estimatedShade)
        assertEquals("#9D7566", mediumBrown.hexCode)
        assertEquals(ColorFamily.BROWN, mediumBrown.estimatedFamily)
        assertEquals("brown", mediumBrownColorAdd.colorKey)
        assertEquals("แดง + เหลือง + น้ำเงิน", mediumBrownColorAdd.formulaExpression)
        assertTrue(mediumBrown.estimatedNameTh.contains("น้ำตาล"))

        val siennaBrown = PixelColorAnalyzer.analyzeRgb(160, 82, 45)
        assertEquals(ColorFamily.BROWN, siennaBrown.estimatedFamily)

        val lightTan = PixelColorAnalyzer.analyzeRgb(196, 164, 132)
        assertEquals(ColorFamily.BROWN, lightTan.estimatedFamily)
        assertEquals(ShadeIntensity.LIGHT, lightTan.estimatedShade)

        val slateGrey = PixelColorAnalyzer.analyzeRgb(110, 120, 128)
        assertEquals(ColorFamily.GREY, slateGrey.estimatedFamily)

        val vividOrange = PixelColorAnalyzer.analyzeRgb(249, 115, 22)
        val vividOrangeColorAdd = ColorAddCatalog.resolve(vividOrange.estimatedFamily, vividOrange.estimatedShade)
        assertEquals(ColorFamily.ORANGE, vividOrange.estimatedFamily)
        assertEquals("แดง + เหลือง", vividOrangeColorAdd.formulaExpression)

        val peachOrange = PixelColorAnalyzer.analyzeRgb(254, 215, 170)
        assertEquals(ColorFamily.ORANGE, peachOrange.estimatedFamily)
        assertEquals(ShadeIntensity.LIGHT, peachOrange.estimatedShade)
    }

    @Test
    fun `ciede2000 perceptual difference is symmetric, zero for identical colors, and populates lab coordinates`() {
        val white = com.example.color.CieLabColorSpace.rgbToLab(255, 255, 255)
        val blue = com.example.color.CieLabColorSpace.rgbToLab(37, 99, 235)
        val lightBlue = com.example.color.CieLabColorSpace.rgbToLab(120, 200, 245)

        assertEquals(0.0, com.example.color.CieLabColorSpace.ciede2000(blue, blue), 0.0001)
        val d1 = com.example.color.CieLabColorSpace.ciede2000(blue, lightBlue)
        val d2 = com.example.color.CieLabColorSpace.ciede2000(lightBlue, blue)
        assertEquals(d1, d2, 0.0001)
        assertTrue(d1 < com.example.color.CieLabColorSpace.ciede2000(blue, white))

        val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = PixelColorAnalyzer.analyzeRgb(37, 99, 235, ambientLux = 420f),
            visionProfile = ColorVisionProfile.DEUTAN,
            confusionAlertEnabled = false
        )
        assertTrue(result.labText.contains("CIE L*a*b*"))
        assertTrue(result.calibrationSummaryTh?.contains("420 lx") == true)
    }

    @Test
    fun `white card calibration neutralizes warm bulb tint while pitch-black is rejected`() {
        assertNull(com.example.color.ColorCalibrationEngine.buildWhiteCardProfile(10, 10, 10))

        // White paper illuminated by warm tungsten light (#F2DCAA)
        val warmProfile = com.example.color.ColorCalibrationEngine.buildWhiteCardProfile(242, 220, 170)
        assertNotNull(warmProfile)
        assertTrue(warmProfile!!.gainB > warmProfile.gainR)

        val gains = com.example.color.ColorCalibrationEngine.resolveEffectiveGains(
            mode = com.example.model.WhiteBalanceMode.WHITE_CARD,
            whiteCard = warmProfile
        )
        val calibratedSample = PixelColorAnalyzer.analyzeRgb(242, 220, 170, gains = gains)
        assertTrue(calibratedSample.whiteBalanceApplied)
        assertEquals("#F2DCAA", calibratedSample.rawHexCode)
        assertEquals(ColorFamily.WHITE, calibratedSample.estimatedFamily)
    }

    @Test
    fun `ambient lux classification handles missing sensor and lighting thresholds cleanly`() {
        assertEquals(
            com.example.model.AmbientLightStatus.UNAVAILABLE,
            com.example.color.ColorCalibrationEngine.classifyAmbientLux(null).status
        )
        assertEquals(
            com.example.model.AmbientLightStatus.VERY_DARK,
            com.example.color.ColorCalibrationEngine.classifyAmbientLux(12f).status
        )
        assertEquals(
            com.example.model.AmbientLightStatus.DIM,
            com.example.color.ColorCalibrationEngine.classifyAmbientLux(75f).status
        )
        assertEquals(
            com.example.model.AmbientLightStatus.OPTIMAL,
            com.example.color.ColorCalibrationEngine.classifyAmbientLux(450f).status
        )
        assertEquals(
            com.example.model.AmbientLightStatus.VERY_BRIGHT,
            com.example.color.ColorCalibrationEngine.classifyAmbientLux(20_000f).status
        )
    }
}
