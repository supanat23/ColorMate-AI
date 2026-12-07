package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ColorAnalysisService
import com.example.color.ColorAddAssetRepository
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.OfficialSymbolAssetStatus
import com.example.color.PixelColorAnalyzer
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.haptic.AndroidHapticFeedbackPlayer
import com.example.haptic.HapticFeedbackPlayer
import com.example.haptic.ScanHapticPattern
import com.example.model.CameraVisionMode
import com.example.model.ColorAnalysisResult
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.model.ShadeIntensity
import com.example.ui.screens.ColorLearningScreen
import com.example.ui.screens.ColorResultScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScanColorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VisionSetupScreen
import com.example.ui.theme.ColorMateTheme
import com.example.update.GitHubReleaseChecker
import com.example.update.GitHubReleaseInfo
import com.example.update.ReleaseCheckOutcome
import com.example.update.ReleaseLookupService
import com.example.viewmodel.ColorMateViewModel
import com.example.viewmodel.ResultUiState
import com.example.viewmodel.ScanUiState
import com.example.viewmodel.UpdateCheckUiState
import com.example.voice.ThaiVoiceAssistant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches ColorMate AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ColorMate AI", context.getString(R.string.app_name))
    }

    @Test
    fun `pixel analyzer samples split red and green bitmap regions accurately`() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val red = Color.rgb(210, 30, 30)
        val green = Color.rgb(30, 175, 60)
        for (y in 0 until 100) {
            for (x in 0 until 100) {
                bitmap.setPixel(x, y, if (x < 50) red else green)
            }
        }

        val leftSample = PixelColorAnalyzer.analyzeBitmapRegion(bitmap, 0.25f, 0.5f)
        val rightSample = PixelColorAnalyzer.analyzeBitmapRegion(bitmap, 0.75f, 0.5f)

        assertEquals(ColorFamily.RED, leftSample.estimatedFamily)
        assertEquals(ColorFamily.GREEN, rightSample.estimatedFamily)
        assertEquals(LightingCondition.NORMAL, leftSample.lightingCondition)
        assertTrue(leftSample.imageDistinctColors.any { it.family == ColorFamily.RED })
        assertTrue(leftSample.imageDistinctColors.any { it.family == ColorFamily.GREEN })
    }

    @Test
    fun `coloradd asset repository reports missing official pack honestly when unlicensed`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)
        val redMapping = ColorAddCatalog.resolve(ColorFamily.RED, ShadeIntensity.STANDARD)
        val status = repo.loadSymbolAsset(redMapping)

        assertTrue(status is OfficialSymbolAssetStatus.MissingOfficialPack)
        val missing = status as OfficialSymbolAssetStatus.MissingOfficialPack
        assertEquals("coloradd_red.png", missing.expectedFileName)
    }

    @Test
    fun `home screen renders primary CTA and all four menu tiles`() {
        composeTestRule.setContent {
            ColorMateTheme {
                HomeScreen(
                    preferences = UserPreferences(),
                    onSelectVisionProfile = {},
                    onToggleVoice = {},
                    onOpenScan = {},
                    onOpenLearning = {},
                    onOpenColorAlert = {},
                    onOpenSettings = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("ColorMate AI").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_protan").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_deutan").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_tritan").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_achromatopsia").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_adaptive_hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_scan_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_scan_color").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_color_learning").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_color_alert").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_settings").assertIsDisplayed()
    }

    @Test
    fun `color blindness simulator transforms bitmap colors by profile and severity without mutating source`() {
        val source = Bitmap.createBitmap(20, 10, Bitmap.Config.ARGB_8888)
        val pureRed = Color.rgb(255, 0, 0)
        val pureBlue = Color.rgb(0, 0, 255)
        for (y in 0 until 10) {
            for (x in 0 until 20) {
                source.setPixel(x, y, if (x < 10) pureRed else pureBlue)
            }
        }

        val protanBitmap = ColorBlindnessSimulator.transformBitmap(
            source = source,
            profile = ColorVisionProfile.PROTAN,
            severity = 1.0f
        )

        assertEquals(20, protanBitmap.width)
        assertEquals(10, protanBitmap.height)
        // Original bitmap must remain untouched
        assertEquals(pureRed, source.getPixel(2, 5))

        // Transformed red pixel under full Protanopia shifts heavily from pure red toward muted olive/yellow
        val transformedRed = protanBitmap.getPixel(2, 5)
        assertTrue(Color.red(transformedRed) in 135..155)
        assertTrue(Color.green(transformedRed) in 132..152)

        // Tritanopia at 100% shifts pure blue toward cyan/teal
        val tritanBitmap = ColorBlindnessSimulator.transformBitmap(
            source = source,
            profile = ColorVisionProfile.TRITAN,
            severity = 1.0f
        )
        val transformedBlue = tritanBitmap.getPixel(15, 5)
        assertTrue(Color.green(transformedBlue) > 120)

        // Achromatopsia at 100% converts all pixels to monochrome luminance grayscale (R == G == B)
        val achromBitmap = ColorBlindnessSimulator.transformBitmap(
            source = source,
            profile = ColorVisionProfile.ACHROMATOPSIA,
            severity = 1.0f
        )
        val grayFromRed = achromBitmap.getPixel(2, 5)
        assertEquals(Color.red(grayFromRed), Color.green(grayFromRed))
        assertEquals(Color.green(grayFromRed), Color.blue(grayFromRed))
    }

    @Test
    fun `vision setup screen shows theme picker when general normal vision is selected`() {
        var confirmedProfile: ColorVisionProfile? = null
        var confirmedTheme: ColorVisionProfile? = null

        composeTestRule.setContent {
            ColorMateTheme {
                VisionSetupScreen(
                    initialProfile = ColorVisionProfile.DEUTAN,
                    onComplete = { profile, theme ->
                        confirmedProfile = profile
                        confirmedTheme = theme
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to General / Normal vision -> theme picker chips appear
        composeTestRule.onNodeWithTag("onboarding_profile_none").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_theme_tritan").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("onboarding_confirm_button").performClick()

        assertEquals(ColorVisionProfile.NONE, confirmedProfile)
        assertEquals(ColorVisionProfile.TRITAN, confirmedTheme)
    }

    @Test
    fun `color learning quiz shows ColorADD symbol and provides immediate feedback on selection`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)
        val spokenMessages = mutableListOf<String>()

        composeTestRule.setContent {
            ColorMateTheme {
                ColorLearningScreen(
                    preferences = UserPreferences(voiceEnabled = true),
                    resolveAssetStatus = { mapping -> repo.loadSymbolAsset(mapping) },
                    onToggleLessonCompleted = {},
                    onRecordMatchingScore = {},
                    onRecordQuizResult = {},
                    onSpeakText = { spokenMessages.add(it) },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to the Quiz tab
        composeTestRule.onNodeWithTag("learning_tab_2").performClick()
        composeTestRule.waitForIdle()

        // Q1 displays ColorADD symbol card + graphic badge and hides immediate feedback until answered
        composeTestRule.onNodeWithTag("quiz_coloradd_symbol_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_coloradd_symbol_graphic").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_immediate_feedback").assertDoesNotExist()

        // Tap wrong option on Q1 (option 0; correct is index 1) -> immediate feedback appears
        composeTestRule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quiz_immediate_feedback").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("ยังไม่ถูกต้อง", substring = true).performScrollTo().assertIsDisplayed()
        assertTrue(spokenMessages.last().startsWith("ยังไม่ถูกต้อง"))

        // Advance to Q2
        composeTestRule.onNodeWithTag("quiz_next_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ข้อที่ 2 / 8", substring = true).assertIsDisplayed()

        // Tap correct option on Q2 (option 0 is Orange) -> immediate positive feedback appears
        composeTestRule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quiz_immediate_feedback").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("ถูกต้อง!", substring = true).performScrollTo().assertIsDisplayed()
        assertTrue(spokenMessages.last().startsWith("ถูกต้อง!"))
    }

    @Test
    fun `scan color screen shows flashlight and freeze controls and preview target lock`() {
        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = ScanUiState.LiveCamera,
                    visionProfile = ColorVisionProfile.ACHROMATOPSIA,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    onSetVisionProfile = {},
                    onBitmapCaptured = { _, _, _ -> },
                    onImagePicked = {},
                    onTapSamplePoint = { _, _ -> },
                    onAnalyzeClicked = {},
                    onResetToCamera = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("camera_flashlight_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("camera_freeze_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pick_gallery_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("capture_photo_button").assertIsDisplayed()
    }

    @Test
    fun `preview target section displays everyday color name and toggles target lock`() {
        val sampleBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(250, 240, 195))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.5f, 0.5f)

        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = ScanUiState.PreviewCaptured(
                        bitmap = sampleBmp,
                        normX = 0.5f,
                        normY = 0.5f,
                        pixelSample = sample
                    ),
                    visionProfile = ColorVisionProfile.NONE,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    onSetVisionProfile = {},
                    onBitmapCaptured = { _, _, _ -> },
                    onImagePicked = {},
                    onTapSamplePoint = { _, _ -> },
                    onAnalyzeClicked = {},
                    onResetToCamera = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("ครีม", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_coloradd_symbol").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_lock_target_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_lock_target_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("preview_lock_target_button").assert(hasText("ปลดล็อกจุด"))
    }

    @Test
    fun `color result screen displays inline ColorADD symbol beside color name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(22, 163, 74))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(bmp, 0.5f, 0.5f)
        val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = sample,
            visionProfile = ColorVisionProfile.DEUTAN,
            confusionAlertEnabled = true
        )

        composeTestRule.setContent {
            ColorMateTheme {
                ColorResultScreen(
                    resultState = ResultUiState.Ready(
                        bitmap = bmp,
                        normX = 0.5f,
                        normY = 0.5f,
                        result = result
                    ),
                    visionProfile = ColorVisionProfile.DEUTAN,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    voiceEnabled = false,
                    speechRate = 1.0f,
                    isSpeaking = false,
                    ttsStatusNote = null,
                    resolveAssetStatus = { mapping -> repo.loadSymbolAsset(mapping) },
                    onSpeakResult = {},
                    onStopSpeaking = {},
                    onToggleVoiceEnabled = {},
                    onSpeakConfusionWarning = {},
                    onScanAgain = {},
                    onBackHome = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("result_coloradd_symbol_inline").performScrollTo().assertIsDisplayed()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `view model falls back seamlessly to local analysis when Gemini free tier is unavailable`() {
        val testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val failingAiService = object : ColorAnalysisService {
                override suspend fun analyzeColor(
                    bitmap: Bitmap,
                    normalizedX: Float,
                    normalizedY: Float,
                    pixelSample: PixelSampleResult,
                    visionProfile: ColorVisionProfile,
                    confusionAlertEnabled: Boolean
                ): ColorAnalysisResult {
                    throw IllegalStateException("The Gemini API free tier is not available for this project.")
                }
            }
            val viewModel = ColorMateViewModel(
                appContext = context,
                colorAnalysisService = failingAiService,
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = ThaiVoiceAssistant(context),
                assetRepository = ColorAddAssetRepository(context)
            )
            val greenBmp = Bitmap.createBitmap(30, 30, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(22, 163, 74))
            }

            viewModel.onBitmapCaptured(greenBmp, 0.5f, 0.5f)
            val captureDeadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < captureDeadline) {
                Thread.sleep(15)
            }
            assertTrue(viewModel.scanState.value is ScanUiState.PreviewCaptured)

            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }

            assertTrue("Expected seamless fallback navigation without error", navigated)
            assertTrue(viewModel.scanState.value !is ScanUiState.Error)
            val ready = viewModel.resultState.value as? ResultUiState.Ready
            assertTrue(ready != null)
            assertEquals("green", ready!!.result.colorAddMapping.colorKey)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `post capture crosshair selection updates sampled color in preview and result screen`() {
        val testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val viewModel = ColorMateViewModel(
                appContext = context,
                colorAnalysisService = object : ColorAnalysisService {
                    override suspend fun analyzeColor(
                        bitmap: Bitmap,
                        normalizedX: Float,
                        normalizedY: Float,
                        pixelSample: PixelSampleResult,
                        visionProfile: ColorVisionProfile,
                        confusionAlertEnabled: Boolean
                    ): ColorAnalysisResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                        pixelSample = pixelSample,
                        visionProfile = visionProfile,
                        confusionAlertEnabled = confusionAlertEnabled
                    )
                },
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = ThaiVoiceAssistant(context),
                assetRepository = ColorAddAssetRepository(context)
            )

            // Left half = Blue, Right half = Yellow
            val splitBmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            val blue = Color.rgb(37, 99, 235)
            val yellow = Color.rgb(250, 204, 21)
            for (y in 0 until 100) {
                for (x in 0 until 100) {
                    splitBmp.setPixel(x, y, if (x < 50) blue else yellow)
                }
            }

            viewModel.onBitmapCaptured(splitBmp, 0.25f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            val initialPreview = viewModel.scanState.value as ScanUiState.PreviewCaptured
            assertEquals(ColorFamily.BLUE, initialPreview.pixelSample.estimatedFamily)

            // Move crosshair post-capture to the right half -> updates immediately to Yellow
            viewModel.onTapSamplePoint(0.8f, 0.5f)
            val movedPreview = viewModel.scanState.value as ScanUiState.PreviewCaptured
            assertEquals(0.8f, movedPreview.normX, 0.001f)
            assertEquals(ColorFamily.YELLOW, movedPreview.pixelSample.estimatedFamily)

            // Analyze and then move crosshair directly on result screen back to left half -> Blue
            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)
            assertEquals("yellow", (viewModel.resultState.value as ResultUiState.Ready).result.colorAddMapping.colorKey)

            viewModel.updateResultSamplePoint(0.2f, 0.5f)
            val resampledReady = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(0.2f, resampledReady.normX, 0.001f)
            assertEquals("blue", resampledReady.result.colorAddMapping.colorKey)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `preview target section renders interactive crosshair canvas and center reset button`() {
        val sampleBmp = Bitmap.createBitmap(80, 60, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(22, 163, 74))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.25f, 0.25f)
        var lastTapped: Pair<Float, Float>? = null

        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = ScanUiState.PreviewCaptured(
                        bitmap = sampleBmp,
                        normX = 0.25f,
                        normY = 0.25f,
                        pixelSample = sample
                    ),
                    visionProfile = ColorVisionProfile.NONE,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    onSetVisionProfile = {},
                    onBitmapCaptured = { _, _, _ -> },
                    onImagePicked = {},
                    onTapSamplePoint = { nx, ny -> lastTapped = nx to ny },
                    onAnalyzeClicked = {},
                    onResetToCamera = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("preview_crosshair_canvas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_reset_center_button").performScrollTo().performClick()
        assertEquals(0.5f, lastTapped!!.first, 0.001f)
        assertEquals(0.5f, lastTapped!!.second, 0.001f)
    }

    @Test
    fun `welcome screen remains displayed until user explicitly taps start button`() {
        var navigated = false

        composeTestRule.setContent {
            ColorMateTheme(visionProfile = ColorVisionProfile.ACHROMATOPSIA, darkTheme = true) {
                SplashScreen(onNavigateToHome = { navigated = true })
            }
        }
        composeTestRule.mainClock.advanceTimeBy(3_000L)
        composeTestRule.waitForIdle()

        assertFalse("Welcome screen must not auto-navigate before button tap", navigated)
        composeTestRule.onNodeWithText("ColorMate AI").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_continue_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("splash_continue_button").performClick()
        assertTrue("Welcome screen should navigate when user taps start button", navigated)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `haptic feedback patterns are distinct and fire for photo capture, crosshair shift, and color detection`() {
        // Verify distinct waveform specs exist for key accessibility events
        val captureSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.PHOTO_CAPTURED)
        val detectedSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.COLOR_DETECTED)
        val warningSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.COLOR_WARNING_DETECTED)
        assertTrue(captureSpec.timings.size == 4)
        assertTrue(detectedSpec.timings.size == 6)
        assertTrue(warningSpec.amplitudes.contentEquals(intArrayOf(0, 240, 0, 240)))

        val recordedPatterns = mutableListOf<Pair<ScanHapticPattern, Boolean>>()
        val fakePlayer = object : HapticFeedbackPlayer {
            override fun play(pattern: ScanHapticPattern, enabled: Boolean) {
                recordedPatterns.add(pattern to enabled)
            }
        }

        val testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val viewModel = ColorMateViewModel(
                appContext = context,
                colorAnalysisService = object : ColorAnalysisService {
                    override suspend fun analyzeColor(
                        bitmap: Bitmap,
                        normalizedX: Float,
                        normalizedY: Float,
                        pixelSample: PixelSampleResult,
                        visionProfile: ColorVisionProfile,
                        confusionAlertEnabled: Boolean
                    ): ColorAnalysisResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                        pixelSample = pixelSample,
                        visionProfile = visionProfile,
                        confusionAlertEnabled = confusionAlertEnabled
                    )
                },
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = ThaiVoiceAssistant(context),
                assetRepository = ColorAddAssetRepository(context),
                hapticPlayer = fakePlayer
            )

            // Left = Pure Blue, Right = Pure Yellow
            val splitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
            val blue = Color.rgb(37, 99, 235)
            val yellow = Color.rgb(250, 204, 21)
            for (y in 0 until 80) {
                for (x in 0 until 80) {
                    splitBmp.setPixel(x, y, if (x < 40) blue else yellow)
                }
            }

            // 1. Photo capture triggers PHOTO_CAPTURED
            viewModel.onBitmapCaptured(splitBmp, 0.25f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            assertTrue(recordedPatterns.any { it.first == ScanHapticPattern.PHOTO_CAPTURED && it.second })

            // 2. Moving crosshair into another color family triggers TARGET_TICK
            viewModel.onTapSamplePoint(0.75f, 0.5f)
            assertTrue(recordedPatterns.any { it.first == ScanHapticPattern.TARGET_TICK && it.second })

            // 3. Completing color detection triggers COLOR_DETECTED or COLOR_WARNING_DETECTED
            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)
            assertTrue(
                recordedPatterns.any {
                    (it.first == ScanHapticPattern.COLOR_DETECTED || it.first == ScanHapticPattern.COLOR_WARNING_DETECTED) &&
                        it.second
                }
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `scan color screen dispatches haptic patterns on target lock and center reset`() {
        val sampleBmp = Bitmap.createBitmap(60, 60, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(22, 163, 74))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.3f, 0.3f)
        val emittedHaptics = mutableListOf<ScanHapticPattern>()

        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = ScanUiState.PreviewCaptured(
                        bitmap = sampleBmp,
                        normX = 0.3f,
                        normY = 0.3f,
                        pixelSample = sample
                    ),
                    visionProfile = ColorVisionProfile.NONE,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    hapticEnabled = true,
                    onPlayHaptic = { emittedHaptics.add(it) },
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    onSetVisionProfile = {},
                    onBitmapCaptured = { _, _, _ -> },
                    onImagePicked = {},
                    onTapSamplePoint = { _, _ -> },
                    onAnalyzeClicked = {},
                    onResetToCamera = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("preview_reset_center_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("preview_lock_target_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("preview_lock_target_button").performScrollTo().performClick()

        assertEquals(
            listOf(
                ScanHapticPattern.TARGET_TICK,
                ScanHapticPattern.FREEZE_LOCKED,
                ScanHapticPattern.FREEZE_UNLOCKED
            ),
            emittedHaptics
        )
    }

    @Test
    fun `github release checker normalizes repo urls and parses apk asset and version comparison`() {
        assertEquals(
            "alice/colormate-ai",
            GitHubReleaseChecker.normalizeRepoSlug("https://github.com/alice/colormate-ai/releases")
        )
        assertEquals(
            "alice/colormate-ai",
            GitHubReleaseChecker.normalizeRepoSlug("alice/colormate-ai")
        )
        assertEquals(null, GitHubReleaseChecker.normalizeRepoSlug("invalid-slug"))

        val releaseJson = JSONObject(
            """
            {
              "tag_name": "latest",
              "name": "ColorMate AI Latest APK",
              "body": "Automatic APK build from commit abc1234def5678",
              "html_url": "https://github.com/alice/colormate-ai/releases/tag/latest",
              "target_commitish": "abc1234def5678",
              "published_at": "2026-12-07T02:00:00Z",
              "assets": [
                {
                  "name": "ColorMate-AI-debug.apk",
                  "browser_download_url": "https://github.com/alice/colormate-ai/releases/download/latest/ColorMate-AI-debug.apk"
                }
              ]
            }
            """.trimIndent()
        )
        val parsed = GitHubReleaseChecker.parseReleaseJson(releaseJson)
        assertEquals(
            "https://github.com/alice/colormate-ai/releases/download/latest/ColorMate-AI-debug.apk",
            parsed.preferredOpenUrl
        )
        assertEquals("abc1234def5678", parsed.commitSha)
        assertTrue(GitHubReleaseChecker.isReleaseNewer(parsed, "1.0", "9999999"))
        assertFalse(GitHubReleaseChecker.isReleaseNewer(parsed, "1.0", "abc1234def5678"))
    }

    @Test
    fun `settings screen shows check update button and prompts user to update when newer release found`() {
        val sampleRelease = GitHubReleaseInfo(
            tagName = "latest",
            title = "ColorMate AI Latest APK",
            notes = "Automatic APK build from commit fedcba98",
            releasePageUrl = "https://github.com/alice/colormate-ai/releases/tag/latest",
            apkDownloadUrl = "https://github.com/alice/colormate-ai/releases/download/latest/ColorMate-AI-debug.apk",
            commitSha = "fedcba98",
            publishedAt = "2026-12-07T03:00:00Z"
        )
        var checkedRepo: String? = null
        var dismissed = false

        composeTestRule.setContent {
            ColorMateTheme {
                SettingsScreen(
                    preferences = UserPreferences(githubRepo = "alice/colormate-ai"),
                    installedOfficialSymbolsCount = 0,
                    ttsStatusNote = null,
                    onSetVoiceEnabled = {},
                    onSetAutoSpeakResult = {},
                    onSetSpeechRate = {},
                    onSetFontScale = {},
                    onSetConfusionAlertEnabled = {},
                    updateState = UpdateCheckUiState.UpdateAvailable(
                        release = sampleRelease,
                        showPromptDialog = true
                    ),
                    onCheckLatestUpdate = { checkedRepo = it },
                    onSaveGithubRepo = {},
                    onDismissUpdateDialog = { dismissed = true },
                    onOpenColorAlertSettings = {},
                    onTestThaiVoice = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Confirmation prompt dialog asks whether user wants to update now
        composeTestRule.onNodeWithTag("update_confirm_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("update_dismiss_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("update_dismiss_button").performClick()
        assertTrue(dismissed)

        // Check update button triggers lookup with configured repo
        composeTestRule.onNodeWithTag("settings_check_update_button").performScrollTo().performClick()
        assertEquals("alice/colormate-ai", checkedRepo)
        composeTestRule.onNodeWithTag("inline_update_now_button").performScrollTo().assertIsDisplayed()
    }
}
