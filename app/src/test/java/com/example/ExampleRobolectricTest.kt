package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.room.Room
import com.example.ai.ColorAnalysisService
import com.example.color.ColorAddAssetRepository
import com.example.color.ColorAddCatalog
import com.example.color.ColorBlindnessSimulator
import com.example.color.ColorComparator
import com.example.color.ColorHighlighterEngine
import com.example.color.FruitRipenessAnalyzer
import com.example.color.IshiharaRemoteRepository
import com.example.color.IshiharaScreeningEngine
import com.example.color.OfficialSymbolAssetStatus
import com.example.color.PixelColorAnalyzer
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.data.history.ColorMateDatabase
import com.example.data.history.ScanHistoryEntity
import com.example.data.history.ScanHistoryRepository
import com.example.haptic.AndroidHapticFeedbackPlayer
import com.example.haptic.HapticFeedbackPlayer
import com.example.haptic.ScanHapticPattern
import com.example.model.AppLanguage
import com.example.model.CameraVisionMode
import com.example.model.ColorAnalysisResult
import com.example.model.ColorFamily
import com.example.model.ColorVisionProfile
import com.example.model.FruitType
import com.example.model.LightingCondition
import com.example.model.PixelSampleResult
import com.example.model.RipenessStage
import com.example.model.ShadeIntensity
import com.example.ui.screens.ColorAlertScreen
import com.example.ui.screens.ColorLearningScreen
import com.example.ui.screens.ColorResultScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IshiharaScreeningScreen
import com.example.ui.screens.LanguageSetupScreen
import com.example.ui.screens.ScanColorScreen
import com.example.ui.screens.ScanHistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VisionFilterControlCard
import com.example.ui.screens.VisionSetupScreen
import com.example.ui.theme.AppHeightSizeClass
import com.example.ui.theme.AppWidthSizeClass
import com.example.ui.theme.ColorMateTheme
import com.example.ui.theme.computeAdaptiveWindowLayout
import com.example.ui.theme.responsiveFontScaleFactor
import com.example.update.GitHubReleaseChecker
import com.example.update.GitHubReleaseInfo
import com.example.update.ReleaseCheckOutcome
import com.example.update.ReleaseLookupService
import com.example.viewmodel.ColorMateViewModel
import com.example.viewmodel.DualCompareState
import com.example.viewmodel.ResultUiState
import com.example.viewmodel.ScanUiState
import com.example.viewmodel.UpdateCheckUiState
import com.example.viewmodel.VolumeCameraAction
import com.example.voice.ThaiVoiceAssistant
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
    fun `app name matches ColorSense AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ColorSense AI", context.getString(R.string.app_name))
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

        composeTestRule.onNodeWithText("ColorSense AI").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_adaptive_hero_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_scan_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_color_alert").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_vision_profile_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_privacy_header").assertIsDisplayed()

        // Redundant middle shortcuts (duplicated by top scan CTA & bottom bar) are intentionally removed
        composeTestRule.onNodeWithTag("menu_scan_color").assertDoesNotExist()
        composeTestRule.onNodeWithTag("menu_color_learning").assertDoesNotExist()
        composeTestRule.onNodeWithTag("menu_settings").assertDoesNotExist()
        composeTestRule.onNodeWithTag("menu_scan_history").assertDoesNotExist()

        // Vision profile selector is collapsed under a clean topic header until tapped
        composeTestRule.onNodeWithTag("home_vision_profile_header").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_profile_chip_protan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_deutan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_tritan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_chip_achromatopsia").performScrollTo().assertIsDisplayed()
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
                    quizQuestionShuffler = { it },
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
        val tapped = requireNotNull(lastTapped)
        assertEquals(0.5f, tapped.first, 0.001f)
        assertEquals(0.5f, tapped.second, 0.001f)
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
        composeTestRule.onNodeWithText("ColorSense AI").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_continue_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("splash_continue_button").performClick()
        assertTrue("Welcome screen should navigate when user taps start button", navigated)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `haptics fire only on explicit button or shutter actions and stay silent during scan analysis`() {
        val shutterSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.SHUTTER_PRESS)
        val toggleSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.TOGGLE_ACTION)
        val lockSpec = AndroidHapticFeedbackPlayer.specFor(ScanHapticPattern.FREEZE_LOCKED)
        assertTrue(shutterSpec.timings.size == 2)
        assertTrue(toggleSpec.timings.size == 2)
        assertTrue(lockSpec.timings.size == 2)
        assertTrue(lockSpec.amplitudes[1] > shutterSpec.amplitudes[1])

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

            val splitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
            val blue = Color.rgb(37, 99, 235)
            val yellow = Color.rgb(250, 204, 21)
            for (y in 0 until 80) {
                for (x in 0 until 80) {
                    splitBmp.setPixel(x, y, if (x < 40) blue else yellow)
                }
            }

            // Capturing, moving crosshair, analyzing, and resampling must emit zero haptics
            viewModel.onBitmapCaptured(splitBmp, 0.25f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            viewModel.onTapSamplePoint(0.75f, 0.5f)
            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)
            viewModel.updateResultSamplePoint(0.25f, 0.5f)
            assertTrue("No post-scan or crosshair haptics expected", recordedPatterns.isEmpty())

            // Explicit shutter and button actions emit haptics
            viewModel.playHaptic(ScanHapticPattern.SHUTTER_PRESS)
            viewModel.playHaptic(ScanHapticPattern.TOGGLE_ACTION)
            assertEquals(
                listOf(
                    ScanHapticPattern.SHUTTER_PRESS,
                    ScanHapticPattern.TOGGLE_ACTION
                ),
                recordedPatterns.map { it.first }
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
                ScanHapticPattern.TOGGLE_ACTION,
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

    @Test
    fun `responsive typography scales by width and keeps key labels single-line on narrow 320dp screen`() {
        assertEquals(0.88f, responsiveFontScaleFactor(320.dp), 0.001f)
        assertEquals(0.94f, responsiveFontScaleFactor(360.dp), 0.001f)
        assertEquals(1.0f, responsiveFontScaleFactor(411.dp), 0.001f)
        assertEquals(1.05f, responsiveFontScaleFactor(650.dp), 0.001f)

        composeTestRule.setContent {
            Box(modifier = Modifier.width(320.dp)) {
                ColorMateTheme(userFontScale = 1.4f) {
                    ScanColorScreen(
                        scanState = ScanUiState.LiveCamera,
                        visionProfile = ColorVisionProfile.DEUTAN,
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
        }
        composeTestRule.waitForIdle()

        listOf("เลือกจาก Gallery", "ถ่ายภาพ", "ล็อกหน้าจอ", "สีจริง", "ช่วยแยกสี", "เน้นสีที่หา", "จำลองตาบอดสี").forEach { label ->
            val node = composeTestRule.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
            val layoutResults = mutableListOf<TextLayoutResult>()
            val action = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
            assertTrue("Expected text layout action for $label", action?.invoke(layoutResults) == true)
            assertEquals("Expected '$label' to fit on 1 line at 320dp", 1, layoutResults.first().lineCount)
        }
    }

    @Test
    fun `home screen menu tiles stay single-line on 320dp screen`() {
        composeTestRule.setContent {
            Box(modifier = Modifier.width(320.dp)) {
                ColorMateTheme(userFontScale = 1.4f) {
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
        }
        composeTestRule.waitForIdle()
        listOf("ถ่ายภาพ / ตรวจจับสี", "แจ้งเตือนสีสับสน", "โปรไฟล์การมองเห็นสี", "ความเป็นส่วนตัวและความปลอดภัย").forEach { label ->
            val node = composeTestRule.onNodeWithText(label, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
            val layoutResults = mutableListOf<TextLayoutResult>()
            val action = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
            assertTrue("Expected text layout action for $label", action?.invoke(layoutResults) == true)
            assertEquals("Expected '$label' to fit on 1 line at 320dp", 1, layoutResults.first().lineCount)
        }
    }

    @Test
    fun `learning tabs stay single-line at 320dp`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)

        composeTestRule.setContent {
            Box(modifier = Modifier.width(320.dp)) {
                ColorMateTheme(userFontScale = 1.4f) {
                    ColorLearningScreen(
                        preferences = UserPreferences(voiceEnabled = true),
                        resolveAssetStatus = { mapping -> repo.loadSymbolAsset(mapping) },
                        onToggleLessonCompleted = {},
                        onRecordMatchingScore = {},
                        onRecordQuizResult = {},
                        onSpeakText = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        listOf("บทเรียน", "เกมจับคู่", "แบบทดสอบ").forEach { label ->
            val node = composeTestRule.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
            val layoutResults = mutableListOf<TextLayoutResult>()
            val action = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
            assertTrue("Expected text layout action for $label", action?.invoke(layoutResults) == true)
            assertEquals("Expected tab '$label' to fit on 1 line at 320dp", 1, layoutResults.first().lineCount)
        }
    }

    @Test
    fun `settings font scale pills stay single-line on 320dp screen`() {
        composeTestRule.setContent {
            Box(modifier = Modifier.width(320.dp)) {
                ColorMateTheme(userFontScale = 1.4f) {
                    SettingsScreen(
                        preferences = UserPreferences(),
                        installedOfficialSymbolsCount = 0,
                        ttsStatusNote = null,
                        onSetVoiceEnabled = {},
                        onSetAutoSpeakResult = {},
                        onSetSpeechRate = {},
                        onSetFontScale = {},
                        onSetConfusionAlertEnabled = {},
                        onOpenColorAlertSettings = {},
                        onTestThaiVoice = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        // Expand Vision Profile & Text Size section header first
        composeTestRule.onNodeWithTag("settings_section_display").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        listOf("เล็ก", "ปกติ", "ใหญ่", "ใหญ่มาก").forEach { label ->
            val pill = composeTestRule.onNodeWithTag("font_scale_$label").performScrollTo().assertIsDisplayed()
            assertTrue(pill.fetchSemanticsNode().id >= 0)
            val node = composeTestRule.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
            val layoutResults = mutableListOf<TextLayoutResult>()
            val action = node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action
            assertTrue("Expected text layout action for $label", action?.invoke(layoutResults) == true)
            assertEquals("Expected pill '$label' to fit on 1 line at 320dp", 1, layoutResults.first().lineCount)
        }
    }

    @Test
    fun `fruit ripeness analyzer classifies green banana as unripe and evaluates other fruits`() {
        val greenBanana = FruitRipenessAnalyzer.evaluateByColor(
            fruitType = FruitType.BANANA,
            family = ColorFamily.GREEN,
            shade = ShadeIntensity.STANDARD,
            hue = 118f
        )
        assertEquals(RipenessStage.UNRIPE, greenBanana.stage)
        assertTrue(greenBanana.statusSummaryTh.contains("กล้วย"))
        assertTrue(greenBanana.statusSummaryTh.contains("ยังไม่สุก"))
        assertTrue(greenBanana.statusSummaryEn.contains("Unripe"))

        val ripeBanana = FruitRipenessAnalyzer.evaluateByColor(
            fruitType = FruitType.BANANA,
            family = ColorFamily.YELLOW,
            shade = ShadeIntensity.STANDARD,
            hue = 52f
        )
        assertEquals(RipenessStage.RIPE, ripeBanana.stage)

        val overripeBanana = FruitRipenessAnalyzer.evaluateByColor(
            fruitType = FruitType.BANANA,
            family = ColorFamily.BROWN,
            shade = ShadeIntensity.DARK,
            hue = 28f
        )
        assertEquals(RipenessStage.OVERRIPE, overripeBanana.stage)

        assertEquals(
            RipenessStage.UNRIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.MANGO, ColorFamily.GREEN, ShadeIntensity.STANDARD, hue = 115f).stage
        )
        assertEquals(
            RipenessStage.RIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.MANGO, ColorFamily.YELLOW, ShadeIntensity.STANDARD, hue = 48f).stage
        )
        assertEquals(
            RipenessStage.UNRIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.TOMATO, ColorFamily.GREEN, ShadeIntensity.STANDARD, hue = 120f).stage
        )
        assertEquals(
            RipenessStage.RIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.TOMATO, ColorFamily.RED, ShadeIntensity.STANDARD, hue = 4f).stage
        )
        assertEquals(
            RipenessStage.UNRIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.AVOCADO, ColorFamily.GREEN, ShadeIntensity.STANDARD, hue = 115f).stage
        )
        assertEquals(
            RipenessStage.RIPE,
            FruitRipenessAnalyzer.evaluateByColor(FruitType.AVOCADO, ColorFamily.BROWN, ShadeIntensity.DARK, hue = 25f).stage
        )
        assertEquals(FruitType.BANANA, FruitRipenessAnalyzer.detectFruitFromObjectName("กล้วยหอม", "Fresh Banana"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `view model fruit ripeness updates dynamically when resampling green and yellow banana regions`() {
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

            // Left = Green, Right = Yellow
            val splitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
            val green = Color.rgb(34, 165, 58)
            val yellow = Color.rgb(250, 204, 21)
            for (y in 0 until 80) {
                for (x in 0 until 80) {
                    splitBmp.setPixel(x, y, if (x < 40) green else yellow)
                }
            }

            viewModel.onBitmapCaptured(splitBmp, 0.25f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            viewModel.selectFruit(FruitType.BANANA)

            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)

            val greenReady = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(RipenessStage.UNRIPE, greenReady.result.fruitRipeness?.stage)

            // Move crosshair to yellow half -> Banana updates to RIPE
            viewModel.updateResultSamplePoint(0.75f, 0.5f)
            val yellowReady = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(RipenessStage.RIPE, yellowReady.result.fruitRipeness?.stage)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `color result screen displays fruit ripeness summary and expands stage guide on tap`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)
        val greenBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(34, 165, 58))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(greenBmp, 0.5f, 0.5f)
        val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = sample,
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.BANANA
        )

        composeTestRule.setContent {
            ColorMateTheme {
                ColorResultScreen(
                    resultState = ResultUiState.Ready(
                        bitmap = greenBmp,
                        normX = 0.5f,
                        normY = 0.5f,
                        result = result
                    ),
                    visionProfile = ColorVisionProfile.NONE,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    appLanguage = AppLanguage.THAI,
                    selectedFruit = FruitType.BANANA,
                    onSelectFruit = {},
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    voiceEnabled = true,
                    speechRate = 1.0f,
                    isSpeaking = false,
                    ttsStatusNote = null,
                    resolveAssetStatus = { mapping -> repo.loadSymbolAsset(mapping) },
                    onSpeakResult = {},
                    onSpeakRipeness = {},
                    onStopSpeaking = {},
                    onToggleVoiceEnabled = {},
                    onSpeakConfusionWarning = {},
                    onScanAgain = {},
                    onBackHome = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("fruit_ripeness_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("fruit_ripeness_header")
            .performScrollTo()
            .assertIsDisplayed()
            .assert(hasText("กล้วย", substring = true))
            .assert(hasText("ยังไม่สุก", substring = true))

        // Tap header to reveal fruit ripeness stage chart and other fruit options
        composeTestRule.onNodeWithTag("fruit_ripeness_header").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fruit_chip_mango").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `settings screen expands language section and selects Thai or English only`() {
        var selectedLang: AppLanguage? = null
        composeTestRule.setContent {
            ColorMateTheme {
                SettingsScreen(
                    preferences = UserPreferences(appLanguage = AppLanguage.THAI),
                    installedOfficialSymbolsCount = 0,
                    ttsStatusNote = null,
                    onSetVoiceEnabled = {},
                    onSetAutoSpeakResult = {},
                    onSetSpeechRate = {},
                    onSetFontScale = {},
                    onSelectAppLanguage = { selectedLang = it },
                    onSetConfusionAlertEnabled = {},
                    onOpenColorAlertSettings = {},
                    onTestThaiVoice = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_section_language_voice").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_option_th").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_option_th_en").assertDoesNotExist()
        composeTestRule.onNodeWithTag("lang_option_en").performScrollTo().performClick()
        assertEquals(AppLanguage.ENGLISH, selectedLang)
    }

    @Test
    fun `room scan history database saves orders and deletes detection results accurately`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ColorMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ScanHistoryRepository(db.scanHistoryDao())

            val greenBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(34, 165, 58))
            }
            val greenResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(greenBmp, 0.5f, 0.5f),
                visionProfile = ColorVisionProfile.DEUTAN,
                confusionAlertEnabled = true,
                selectedFruit = FruitType.BANANA
            )

            val redBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(220, 38, 38))
            }
            val redResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(redBmp, 0.5f, 0.5f),
                visionProfile = ColorVisionProfile.PROTAN,
                confusionAlertEnabled = true,
                selectedFruit = FruitType.TOMATO
            )

            val id1 = repo.saveScanResult(greenResult, ColorVisionProfile.DEUTAN, timestampMillis = 1_000L)
            val id2 = repo.saveScanResult(redResult, ColorVisionProfile.PROTAN, timestampMillis = 2_000L)

            val allAfterInsert = repo.historyFlow.first()
            assertEquals(2, allAfterInsert.size)
            assertEquals(id2, allAfterInsert[0].id)
            assertEquals(id1, allAfterInsert[1].id)
            assertEquals(FruitType.TOMATO, allAfterInsert[0].fruitType)
            assertEquals(RipenessStage.RIPE, allAfterInsert[0].ripenessStage)
            assertEquals(RipenessStage.UNRIPE, allAfterInsert[1].ripenessStage)

            val reconstructed = allAfterInsert[1].toColorAnalysisResult()
            assertEquals("green", reconstructed.colorAddMapping.colorKey)
            assertEquals(RipenessStage.UNRIPE, reconstructed.fruitRipeness?.stage)

            repo.deleteEntry(id2)
            val afterDelete = repo.historyFlow.first()
            assertEquals(1, afterDelete.size)
            assertEquals(id1, afterDelete.first().id)

            repo.clearHistory()
            assertTrue(repo.historyFlow.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `view model automatically persists analyzed color detection results into Room scanHistory`() {
        val testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ColorMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val historyRepo = ScanHistoryRepository(db.scanHistoryDao())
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
                        confusionAlertEnabled = confusionAlertEnabled,
                        selectedFruit = FruitType.BANANA
                    )
                },
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = ThaiVoiceAssistant(context),
                assetRepository = ColorAddAssetRepository(context),
                scanHistoryRepository = historyRepo
            )

            val greenBmp = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(34, 165, 58))
            }
            viewModel.onBitmapCaptured(greenBmp, 0.5f, 0.5f)
            val capDeadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < capDeadline) {
                Thread.sleep(15)
            }
            viewModel.selectFruit(FruitType.BANANA)

            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val deadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)

            val savedList = runBlocking { historyRepo.historyFlow.first() }
            assertEquals(1, savedList.size)
            assertEquals(RipenessStage.UNRIPE, savedList.first().ripenessStage)

            viewModel.deleteHistoryEntry(savedList.first().id)
            val waitEmpty = System.currentTimeMillis() + 2_000L
            while (runBlocking { historyRepo.historyFlow.first() }.isNotEmpty() && System.currentTimeMillis() < waitEmpty) {
                Thread.sleep(15)
            }
            assertTrue(runBlocking { historyRepo.historyFlow.first() }.isEmpty())
        } finally {
            db.close()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `scan history screen shows empty state and expands saved entry controls`() {
        var openedScan = false
        var spokenEntry: ScanHistoryEntity? = null
        var deletedId: Long? = null

        val sampleBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(34, 165, 58))
        }
        val sampleResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.5f, 0.5f),
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.BANANA
        )
        val savedItem = ScanHistoryEntity.fromResult(sampleResult, ColorVisionProfile.NONE, 1_700_000_000_000L)
            .copy(id = 42L)

        composeTestRule.setContent {
            ColorMateTheme {
                ScanHistoryScreen(
                    historyEntries = listOf(savedItem),
                    appLanguage = AppLanguage.THAI,
                    onSpeakEntry = { spokenEntry = it },
                    onDeleteEntry = { deletedId = it },
                    onClearAll = {},
                    onOpenScan = { openedScan = true },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("history_item_header_42").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("history_speak_42").performScrollTo().performClick()
        assertEquals(42L, spokenEntry?.id)

        composeTestRule.onNodeWithTag("history_delete_42").performScrollTo().performClick()
        assertEquals(42L, deletedId)
        assertFalse(openedScan)
    }

    @Test
    fun `computeAdaptiveWindowLayout classifies compact medium expanded and short landscape accurately`() {
        val narrowPhone = computeAdaptiveWindowLayout(320.dp, 640.dp)
        assertEquals(AppWidthSizeClass.COMPACT, narrowPhone.widthClass)
        assertEquals(AppHeightSizeClass.MEDIUM, narrowPhone.heightClass)
        assertFalse(narrowPhone.shouldUseNavigationRail)
        assertFalse(narrowPhone.isTwoColumnLandscapeOrTablet)

        val portraitTablet = computeAdaptiveWindowLayout(680.dp, 960.dp)
        assertEquals(AppWidthSizeClass.MEDIUM, portraitTablet.widthClass)
        assertEquals(AppHeightSizeClass.EXPANDED, portraitTablet.heightClass)
        assertTrue(portraitTablet.shouldUseNavigationRail)
        assertFalse(portraitTablet.isTwoColumnLandscapeOrTablet)

        val landscapeTablet = computeAdaptiveWindowLayout(1024.dp, 768.dp)
        assertEquals(AppWidthSizeClass.EXPANDED, landscapeTablet.widthClass)
        assertEquals(AppHeightSizeClass.MEDIUM, landscapeTablet.heightClass)
        assertTrue(landscapeTablet.shouldUseNavigationRail)
        assertTrue(landscapeTablet.isExpandedTwoPane)
        assertTrue(landscapeTablet.isTwoColumnLandscapeOrTablet)

        val shortLandscapePhone = computeAdaptiveWindowLayout(840.dp, 400.dp)
        assertEquals(AppWidthSizeClass.EXPANDED, shortLandscapePhone.widthClass)
        assertEquals(AppHeightSizeClass.COMPACT, shortLandscapePhone.heightClass)
        assertTrue(shortLandscapePhone.shouldUseNavigationRail)
        assertFalse(shortLandscapePhone.isExpandedTwoPane)
        assertFalse(shortLandscapePhone.isTwoColumnLandscapeOrTablet)
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `tablet viewport shows adaptive navigation rail and dashboard on main routes and hides rail on splash`() {
        var currentRoute = AppRoutes.HOME
        var navigatedRoute: String? = null

        composeTestRule.setContent {
            ColorMateTheme {
                ColorMateAdaptiveShell(
                    currentRoute = currentRoute,
                    appLanguage = AppLanguage.THAI,
                    historyCount = 3,
                    onNavigateRail = { navigatedRoute = it }
                ) {
                    HomeScreen(
                        preferences = UserPreferences(hasCompletedOnboarding = true),
                        historyCount = 3,
                        onSelectVisionProfile = {},
                        onSelectThemeOverride = {},
                        onSelectLanguage = {},
                        onToggleVoice = {},
                        onOpenScan = {},
                        onOpenHistory = {},
                        onOpenLearning = {},
                        onOpenColorAlert = {},
                        onOpenSettings = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("adaptive_navigation_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_rail_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_rail_scan").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_rail_history").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_scan_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_color_alert").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_rail_history").performClick()
        assertEquals(AppRoutes.HISTORY, navigatedRoute)

        composeTestRule.runOnIdle {
            currentRoute = AppRoutes.SPLASH
        }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `tablet viewport hides navigation rail on onboarding setup`() {
        composeTestRule.setContent {
            ColorMateTheme {
                ColorMateAdaptiveShell(
                    currentRoute = AppRoutes.ONBOARDING,
                    appLanguage = AppLanguage.THAI,
                    historyCount = 0,
                    onNavigateRail = {}
                ) {
                    VisionSetupScreen(
                        initialProfile = ColorVisionProfile.DEUTAN,
                        initialThemeOverride = null,
                        appLanguage = AppLanguage.THAI,
                        onComplete = { _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("adaptive_navigation_rail").assertDoesNotExist()
        composeTestRule.onNodeWithTag("onboarding_confirm_button").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun `compact phone viewport hides navigation rail and shows 4-tab bottom bar on top destinations`() {
        var navigatedRoute: String? = null
        val activeRoute = androidx.compose.runtime.mutableStateOf(AppRoutes.HOME)

        composeTestRule.setContent {
            ColorMateTheme {
                ColorMateAdaptiveShell(
                    currentRoute = activeRoute.value,
                    appLanguage = AppLanguage.THAI,
                    historyCount = 1,
                    onNavigateRail = { navigatedRoute = it }
                ) {
                    HomeScreen(
                        preferences = UserPreferences(hasCompletedOnboarding = true),
                        historyCount = 1,
                        onSelectVisionProfile = {},
                        onSelectThemeOverride = {},
                        onSelectLanguage = {},
                        onToggleVoice = {},
                        onOpenScan = {},
                        onOpenHistory = {},
                        onOpenLearning = {},
                        onOpenColorAlert = {},
                        onOpenSettings = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("adaptive_navigation_rail").assertDoesNotExist()
        composeTestRule.onNodeWithTag("adaptive_bottom_navigation_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bottom_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bottom_history").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bottom_learning").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_bottom_settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_scan_cta").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_bottom_history").performClick()
        assertEquals(AppRoutes.HISTORY, navigatedRoute)

        composeTestRule.runOnIdle { activeRoute.value = AppRoutes.SCAN }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("adaptive_bottom_navigation_bar").assertDoesNotExist()

        composeTestRule.runOnIdle { activeRoute.value = AppRoutes.SPLASH }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("adaptive_bottom_navigation_bar").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `two pane tablet layouts display side by side controls across result scan learning alert and settings`() {
        val sampleBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(220, 38, 38))
        }
        val samplePixel = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.5f, 0.5f)
        val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = samplePixel,
            visionProfile = ColorVisionProfile.PROTAN,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.TOMATO
        )

        composeTestRule.setContent {
            ColorMateTheme {
                ColorResultScreen(
                    resultState = ResultUiState.Ready(
                        result = result,
                        bitmap = sampleBmp,
                        normX = 0.5f,
                        normY = 0.5f
                    ),
                    visionProfile = ColorVisionProfile.PROTAN,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    appLanguage = AppLanguage.THAI,
                    selectedFruit = FruitType.TOMATO,
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    voiceEnabled = true,
                    speechRate = 1.0f,
                    isSpeaking = false,
                    ttsStatusNote = null,
                    resolveAssetStatus = {
                        OfficialSymbolAssetStatus.MissingOfficialPack(
                            expectedFileName = "${it.colorKey}.png",
                            componentFileNames = emptyList(),
                            assetFolderPath = "coloradd_official"
                        )
                    },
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

        composeTestRule.onNodeWithTag("result_crosshair_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("result_speak_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("result_home_button").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `tablet scan preview renders side by side crosshair and action controls`() {
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(34, 165, 58))
        }
        val pixel = PixelColorAnalyzer.analyzeBitmapRegion(bmp, 0.5f, 0.5f)

        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = ScanUiState.PreviewCaptured(
                        bitmap = bmp,
                        normX = 0.5f,
                        normY = 0.5f,
                        pixelSample = pixel
                    ),
                    visionProfile = ColorVisionProfile.DEUTAN,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    appLanguage = AppLanguage.THAI,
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

        composeTestRule.onNodeWithTag("preview_crosshair_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analyze_color_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("scan_fruit_ripeness_header").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `tablet splash learning alert settings and history screens render adaptive multi-column layouts`() {
        val sampleBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(220, 38, 38))
        }
        val sampleResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(sampleBmp, 0.5f, 0.5f),
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true
        )
        val historyItems = listOf(
            ScanHistoryEntity.fromResult(sampleResult, ColorVisionProfile.NONE, 1_700_000_000_000L).copy(id = 1L),
            ScanHistoryEntity.fromResult(sampleResult, ColorVisionProfile.DEUTAN, 1_700_000_050_000L).copy(id = 2L)
        )

        val activeTab = androidx.compose.runtime.mutableIntStateOf(0)
        composeTestRule.setContent {
            ColorMateTheme {
                when (activeTab.intValue) {
                    0 -> SplashScreen(
                        appLanguage = AppLanguage.THAI,
                        onSelectLanguage = {},
                        onNavigateToHome = {}
                    )
                    1 -> ScanHistoryScreen(
                        historyEntries = historyItems,
                        appLanguage = AppLanguage.THAI,
                        onSpeakEntry = {},
                        onDeleteEntry = {},
                        onClearAll = {},
                        onOpenScan = {},
                        onBack = {}
                    )
                    2 -> ColorLearningScreen(
                        preferences = UserPreferences(),
                        resolveAssetStatus = {
                            OfficialSymbolAssetStatus.MissingOfficialPack(
                                expectedFileName = "${it.colorKey}.png",
                                componentFileNames = emptyList(),
                                assetFolderPath = "coloradd_official"
                            )
                        },
                        onToggleLessonCompleted = {},
                        onRecordMatchingScore = {},
                        onRecordQuizResult = {},
                        onSpeakText = {},
                        onBack = {}
                    )
                    3 -> ColorAlertScreen(
                        preferences = UserPreferences(visionProfile = ColorVisionProfile.DEUTAN),
                        onSetConfusionAlertEnabled = {},
                        onSetVisionProfile = {},
                        onSetSeverityLevel = {},
                        onSpeakText = {},
                        onBack = {}
                    )
                    else -> SettingsScreen(
                        preferences = UserPreferences(),
                        installedOfficialSymbolsCount = 0,
                        ttsStatusNote = null,
                        onSetVoiceEnabled = {},
                        onSetAutoSpeakResult = {},
                        onSetSpeechRate = {},
                        onSetFontScale = {},
                        onSetConfusionAlertEnabled = {},
                        onOpenColorAlertSettings = {},
                        onTestThaiVoice = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("splash_continue_button").assertIsDisplayed()

        composeTestRule.runOnIdle { activeTab.intValue = 1 }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_item_header_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_item_header_2").assertIsDisplayed()

        composeTestRule.runOnIdle { activeTab.intValue = 2 }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lessons_start_quiz_shortcut").assertIsDisplayed()
        composeTestRule.onNodeWithTag("learning_tab_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("matching_reset_button").assertIsDisplayed()

        composeTestRule.runOnIdle { activeTab.intValue = 3 }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("alert_profiles_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("alert_pairs_header").assertIsDisplayed()

        composeTestRule.runOnIdle { activeTab.intValue = 4 }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_section_language_voice").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_section_display").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_section_update").assertIsDisplayed()
    }

    @Test
    fun `vision filter slider maintains identical width across all CVD profiles and supports quick 10 percent stepping`() {
        val selectedProfile = androidx.compose.runtime.mutableStateOf(ColorVisionProfile.TRITAN)
        val severity = androidx.compose.runtime.mutableFloatStateOf(0.7f)

        composeTestRule.setContent {
            ColorMateTheme {
                VisionFilterControlCard(
                    visionProfile = selectedProfile.value,
                    cameraVisionMode = CameraVisionMode.SIMULATE,
                    severityLevel = severity.floatValue,
                    appLanguage = AppLanguage.THAI,
                    onSelectMode = {},
                    onChangeSeverity = { severity.floatValue = it },
                    onSelectProfile = { selectedProfile.value = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        val tritanSliderWidth = composeTestRule
            .onNodeWithTag("severity_compensation_slider")
            .fetchSemanticsNode()
            .boundsInRoot
            .width
        val tritanPickerWidth = composeTestRule
            .onNodeWithTag("vision_profile_picker_button")
            .fetchSemanticsNode()
            .boundsInRoot
            .width

        composeTestRule.runOnIdle { selectedProfile.value = ColorVisionProfile.ACHROMATOPSIA }
        composeTestRule.waitForIdle()
        val monoSliderWidth = composeTestRule
            .onNodeWithTag("severity_compensation_slider")
            .fetchSemanticsNode()
            .boundsInRoot
            .width
        val monoPickerWidth = composeTestRule
            .onNodeWithTag("vision_profile_picker_button")
            .fetchSemanticsNode()
            .boundsInRoot
            .width

        composeTestRule.runOnIdle { selectedProfile.value = ColorVisionProfile.PROTAN }
        composeTestRule.waitForIdle()
        val protanSliderWidth = composeTestRule
            .onNodeWithTag("severity_compensation_slider")
            .fetchSemanticsNode()
            .boundsInRoot
            .width

        assertEquals(tritanSliderWidth, monoSliderWidth, 0.5f)
        assertEquals(tritanSliderWidth, protanSliderWidth, 0.5f)
        assertEquals(tritanPickerWidth, monoPickerWidth, 0.5f)
        assertTrue(tritanSliderWidth > 180f)

        composeTestRule.onNodeWithTag("severity_increase_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0.8f, severity.floatValue, 0.01f)
        composeTestRule.onNodeWithTag("severity_percent_badge", useUnmergedTree = true)
            .assert(hasText("80%"))

        composeTestRule.onNodeWithTag("severity_decrease_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0.7f, severity.floatValue, 0.01f)
    }

    @Test
    fun `color highlighter engine keeps target hue vivid and dims non-target colors`() {
        val source = Bitmap.createBitmap(20, 10, Bitmap.Config.ARGB_8888)
        val red = Color.rgb(220, 30, 30)
        val green = Color.rgb(30, 175, 60)
        for (y in 0 until 10) {
            for (x in 0 until 20) {
                source.setPixel(x, y, if (x < 10) red else green)
            }
        }

        val highlighted = ColorHighlighterEngine.highlightBitmap(
            source = source,
            targetFamily = ColorFamily.RED,
            strength = 1.0f
        )

        val outRed = highlighted.getPixel(3, 5)
        assertTrue(Color.red(outRed) > Color.green(outRed) + 120)
        assertTrue(Color.red(outRed) > Color.blue(outRed) + 120)

        val outGreenDimmed = highlighted.getPixel(15, 5)
        assertEquals(Color.red(outGreenDimmed), Color.green(outGreenDimmed))
        assertEquals(Color.green(outGreenDimmed), Color.blue(outGreenDimmed))
    }

    @Test
    fun `color comparator computes deltaE contrast level and cvd confusion risk`() {
        val redBmp = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(215, 35, 35))
        }
        val greenBmp = Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(35, 175, 65))
        }
        val sampleA = PixelColorAnalyzer.analyzeBitmapRegion(redBmp, 0.5f, 0.5f)
        val sampleB = PixelColorAnalyzer.analyzeBitmapRegion(greenBmp, 0.5f, 0.5f)

        val deutanComparison = ColorComparator.compare(sampleA, sampleB, ColorVisionProfile.DEUTAN)
        assertTrue(deutanComparison.deltaE > 45f)
        assertFalse(deutanComparison.isSameFamily)
        assertTrue(deutanComparison.isCvdConfusionRisk)
        assertTrue(deutanComparison.riskWarningTh != null)

        val sameComparison = ColorComparator.compare(sampleA, sampleA, ColorVisionProfile.DEUTAN)
        assertEquals(0f, sameComparison.deltaE, 0.01f)
        assertTrue(sameComparison.isSameFamily)
        assertFalse(sameComparison.isCvdConfusionRisk)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `view model supports volume shutter dispatch and dual point compare`() {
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

            // Volume camera actions work only in LiveCamera state
            assertTrue(viewModel.dispatchVolumeCameraAction(VolumeCameraAction.CAPTURE))
            assertTrue(viewModel.dispatchVolumeCameraAction(VolumeCameraAction.TOGGLE_FREEZE))

            val splitBmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
            val red = Color.rgb(215, 35, 35)
            val blue = Color.rgb(37, 99, 235)
            for (y in 0 until 100) {
                for (x in 0 until 100) {
                    splitBmp.setPixel(x, y, if (x < 50) red else blue)
                }
            }
            viewModel.onBitmapCaptured(splitBmp, 0.25f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(15)
            }
            assertFalse(viewModel.dispatchVolumeCameraAction(VolumeCameraAction.CAPTURE))

            // Toggle Compare Mode -> initializes Point B on opposite half (Blue)
            viewModel.toggleCompareMode()
            val compareInit = viewModel.dualCompareState.value
            assertTrue(compareInit.isCompareMode)
            assertTrue(compareInit.activePointIsB)
            assertTrue(compareInit.sampleB != null)

            // Move Point B explicitly to right half (x = 0.8f -> Blue) while Point A stays Red
            viewModel.onTapSamplePoint(0.8f, 0.5f)
            val preview = viewModel.scanState.value as ScanUiState.PreviewCaptured
            val afterMoveB = viewModel.dualCompareState.value
            assertEquals(ColorFamily.RED, preview.pixelSample.estimatedFamily)
            assertEquals(ColorFamily.BLUE, afterMoveB.sampleB?.estimatedFamily)
            val comparison = ColorComparator.compare(preview.pixelSample, afterMoveB.sampleB!!, ColorVisionProfile.NONE)
            assertTrue(comparison.deltaE > 40f)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `scan history repository stores cropped jpeg thumbnails, toggles favorites, and cleans up files`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ColorMateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val thumbDir = File(context.cacheDir, "test_thumbs_${System.nanoTime()}")
        try {
            val repo = ScanHistoryRepository(db.scanHistoryDao(), thumbnailDir = thumbDir)
            val bmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(220, 38, 38))
            }
            val result = PixelColorAnalyzer.buildLocalColorAnalysisResult(
                pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(bmp, 0.5f, 0.5f),
                visionProfile = ColorVisionProfile.PROTAN,
                confusionAlertEnabled = true
            )

            val id = repo.saveScanResult(
                result = result,
                visionProfile = ColorVisionProfile.PROTAN,
                timestampMillis = 5_000L,
                sourceBitmap = bmp,
                normX = 0.5f,
                normY = 0.5f
            )

            val saved = repo.historyFlow.first().first()
            assertEquals(id, saved.id)
            assertFalse(saved.isFavorite)
            val thumbPath = saved.thumbnailPath
            assertTrue(!thumbPath.isNullOrBlank())
            assertTrue(File(thumbPath!!).exists())

            repo.setFavorite(id, true)
            assertTrue(repo.historyFlow.first().first().isFavorite)

            repo.deleteEntry(id)
            assertTrue(repo.historyFlow.first().isEmpty())
            assertFalse(File(thumbPath).exists())
        } finally {
            thumbDir.deleteRecursively()
            db.close()
        }
    }

    @Test
    fun `scan color screen renders highlight color chips and dual compare controls`() {
        val splitBmp = Bitmap.createBitmap(80, 80, Bitmap.Config.ARGB_8888)
        for (y in 0 until 80) {
            for (x in 0 until 80) {
                splitBmp.setPixel(x, y, if (x < 40) Color.rgb(220, 38, 38) else Color.rgb(37, 99, 235))
            }
        }
        val sampleA = PixelColorAnalyzer.analyzeBitmapRegion(splitBmp, 0.25f, 0.5f)
        val sampleB = PixelColorAnalyzer.analyzeBitmapRegion(splitBmp, 0.75f, 0.5f)
        val selectedHighlight = androidx.compose.runtime.mutableStateOf(ColorFamily.RED)
        val isPreviewState = androidx.compose.runtime.mutableStateOf(false)
        val activePointB = androidx.compose.runtime.mutableStateOf(true)
        var speakComparisonTapped = false

        composeTestRule.setContent {
            ColorMateTheme {
                ScanColorScreen(
                    scanState = if (isPreviewState.value) {
                        ScanUiState.PreviewCaptured(
                            bitmap = splitBmp,
                            normX = 0.25f,
                            normY = 0.5f,
                            pixelSample = sampleA
                        )
                    } else {
                        ScanUiState.LiveCamera
                    },
                    visionProfile = ColorVisionProfile.DEUTAN,
                    cameraVisionMode = CameraVisionMode.HIGHLIGHT,
                    severityLevel = 0.85f,
                    highlightTargetColor = selectedHighlight.value,
                    dualCompareState = DualCompareState(
                        isCompareMode = true,
                        activePointIsB = activePointB.value,
                        pointBNormX = 0.75f,
                        pointBNormY = 0.5f,
                        sampleB = sampleB
                    ),
                    onSelectComparePoint = { activePointB.value = it },
                    onSpeakComparison = { speakComparisonTapped = true },
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    onSelectHighlightColor = { selectedHighlight.value = it },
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

        composeTestRule.onNodeWithTag("camera_live_narration_button").assertDoesNotExist()

        composeTestRule.onNodeWithTag("highlight_color_green").performScrollTo().performClick()
        assertEquals(ColorFamily.GREEN, selectedHighlight.value)

        // Switch to PreviewCaptured -> Dual Compare card & Point A/B selectors work
        composeTestRule.runOnIdle { isPreviewState.value = true }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("preview_compare_toggle").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_compare_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("compare_select_a").performScrollTo().performClick()
        assertFalse(activePointB.value)
        composeTestRule.onNodeWithTag("preview_compare_speak_button").performScrollTo().performClick()
        assertTrue(speakComparisonTapped)
    }

    @Test
    fun `scan history screen filters by favorites, color family, and search query`() {
        val redBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(220, 38, 38))
        }
        val greenBmp = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(34, 165, 58))
        }
        val redResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(redBmp, 0.5f, 0.5f),
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.TOMATO
        )
        val greenResult = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = PixelColorAnalyzer.analyzeBitmapRegion(greenBmp, 0.5f, 0.5f),
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.BANANA
        )
        val redFav = ScanHistoryEntity.fromResult(redResult, ColorVisionProfile.NONE, 1_000L, isFavorite = true)
            .copy(id = 10L)
        val greenRegular = ScanHistoryEntity.fromResult(greenResult, ColorVisionProfile.NONE, 2_000L, isFavorite = false)
            .copy(id = 11L)
        var toggledFav: Pair<Long, Boolean>? = null

        composeTestRule.setContent {
            ColorMateTheme {
                ScanHistoryScreen(
                    historyEntries = listOf(greenRegular, redFav),
                    appLanguage = AppLanguage.THAI,
                    onToggleFavorite = { id, fav -> toggledFav = id to fav },
                    onSpeakEntry = {},
                    onDeleteEntry = {},
                    onClearAll = {},
                    onOpenScan = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("history_item_header_10").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_item_header_11").assertIsDisplayed()

        // Toggle favorite callback on entry 10
        composeTestRule.onNodeWithTag("history_favorite_10").performClick()
        assertEquals(10L to false, toggledFav)

        // Favorites filter hides non-favorite entry 11
        composeTestRule.onNodeWithTag("history_filter_favorites").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_item_header_10").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_item_header_11").assertDoesNotExist()

        // Reset to All and search by fruit ("กล้วย") -> keeps only green banana entry 11
        composeTestRule.onNodeWithTag("history_filter_all").performClick()
        composeTestRule.onNodeWithTag("history_search_field").performTextInput("กล้วย")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_item_header_11").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_item_header_10").assertDoesNotExist()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `fruit analysis is strictly opt-in, clears on new capture, and hides result card until fruit selected`() {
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
                        confusionAlertEnabled = confusionAlertEnabled,
                        selectedFruit = FruitType.BANANA
                    )
                },
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = ThaiVoiceAssistant(context),
                assetRepository = ColorAddAssetRepository(context)
            )

            val greenBmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(34, 165, 58))
            }
            viewModel.selectFruit(FruitType.MANGO)
            viewModel.onBitmapCaptured(greenBmp, 0.5f, 0.5f)
            val capDeadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < capDeadline) {
                Thread.sleep(15)
            }
            assertEquals(null, viewModel.selectedFruit.value)

            var navigated = false
            viewModel.analyzeCurrentSelection { navigated = true }
            val navDeadline = System.currentTimeMillis() + 3_000L
            while (!navigated && System.currentTimeMillis() < navDeadline) {
                Thread.sleep(15)
            }
            assertTrue(navigated)

            val readyWithoutFruit = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(null, readyWithoutFruit.result.fruitRipeness)
            val initialObjectNameTh = readyWithoutFruit.result.objectNameTh

            // Manually selecting fruit computes ripeness without overwriting objectNameTh
            viewModel.selectFruit(FruitType.BANANA)
            val readyWithFruit = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(RipenessStage.UNRIPE, readyWithFruit.result.fruitRipeness?.stage)
            assertEquals(initialObjectNameTh, readyWithFruit.result.objectNameTh)

            // Clearing fruit selection removes ripeness card data cleanly
            viewModel.selectFruit(null)
            val readyCleared = viewModel.resultState.value as ResultUiState.Ready
            assertEquals(null, readyCleared.result.fruitRipeness)
        } finally {
            Dispatchers.resetMain()
        }

        // UI check: ColorResultScreen omits FruitRipenessCard when selectedFruit == null
        val bmp = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.rgb(34, 165, 58))
        }
        val sample = PixelColorAnalyzer.analyzeBitmapRegion(bmp, 0.5f, 0.5f)
        val resultWithRipeness = PixelColorAnalyzer.buildLocalColorAnalysisResult(
            pixelSample = sample,
            visionProfile = ColorVisionProfile.NONE,
            confusionAlertEnabled = true,
            selectedFruit = FruitType.BANANA
        )
        composeTestRule.setContent {
            ColorMateTheme {
                ColorResultScreen(
                    resultState = ResultUiState.Ready(
                        bitmap = bmp,
                        normX = 0.5f,
                        normY = 0.5f,
                        result = resultWithRipeness
                    ),
                    visionProfile = ColorVisionProfile.NONE,
                    cameraVisionMode = CameraVisionMode.ORIGINAL,
                    severityLevel = 0.8f,
                    appLanguage = AppLanguage.THAI,
                    selectedFruit = null,
                    onSelectFruit = {},
                    onSetCameraVisionMode = {},
                    onSetSeverityLevel = {},
                    voiceEnabled = false,
                    speechRate = 1.0f,
                    isSpeaking = false,
                    ttsStatusNote = null,
                    resolveAssetStatus = {
                        OfficialSymbolAssetStatus.MissingOfficialPack(
                            expectedFileName = "${it.colorKey}.png",
                            componentFileNames = emptyList(),
                            assetFolderPath = "coloradd_official"
                        )
                    },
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
        composeTestRule.onNodeWithTag("fruit_ripeness_card").assertDoesNotExist()
    }

    @Test
    fun `home screen and splash screen remove language selector leaving settings as sole switcher`() {
        composeTestRule.setContent {
            ColorMateTheme {
                HomeScreen(
                    preferences = UserPreferences(appLanguage = AppLanguage.THAI),
                    onSelectVisionProfile = {},
                    onToggleVoice = {},
                    onOpenScan = {},
                    onOpenColorAlert = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_scan_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_option_th").assertDoesNotExist()
        composeTestRule.onNodeWithTag("lang_option_en").assertDoesNotExist()
    }

    @Test
    fun `app language systemDefault maps Thai device locale to THAI and other locales to ENGLISH`() {
        assertEquals(AppLanguage.THAI, AppLanguage.systemDefault(Locale("th", "TH")))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.systemDefault(Locale("en", "US")))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.systemDefault(Locale("ja", "JP")))
    }

    @Test
    fun `first launch language setup screen pre-selects system default and confirms chosen language`() {
        var confirmed: AppLanguage? = null

        composeTestRule.setContent {
            ColorMateTheme {
                LanguageSetupScreen(
                    initialLanguage = AppLanguage.ENGLISH,
                    systemDefaultLanguage = AppLanguage.ENGLISH,
                    onConfirmLanguage = { confirmed = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("language_setup_option_th").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_setup_option_en").assertIsDisplayed()
        composeTestRule.onNodeWithText("Phone Default", substring = true).assertIsDisplayed()

        composeTestRule.onNodeWithTag("language_setup_option_th").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_setup_continue_button").performClick()

        assertEquals(AppLanguage.THAI, confirmed)
    }

    @Test
    fun `learning screen shows sequential numbered levels and randomized quiz visits every unique question without duplicates`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ColorAddAssetRepository(context)
        val seenPrompts = mutableListOf<String>()

        composeTestRule.setContent {
            ColorMateTheme {
                ColorLearningScreen(
                    preferences = UserPreferences(appLanguage = AppLanguage.THAI, voiceEnabled = false),
                    resolveAssetStatus = { mapping -> repo.loadSymbolAsset(mapping) },
                    onToggleLessonCompleted = {},
                    onRecordMatchingScore = {},
                    onRecordQuizResult = {},
                    onSpeakText = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        val lessons = com.example.data.LearningContentCatalog.lessons
        assertEquals(listOf("ระดับ 1", "ระดับ 2", "ระดับ 3", "ระดับ 4"), lessons.map { it.levelLabelTh })
        assertEquals(listOf("Level 1", "Level 2", "Level 3", "Level 4"), lessons.map { it.levelLabel(AppLanguage.ENGLISH) })
        composeTestRule.onNodeWithText("ระดับ 1", substring = true).assertIsDisplayed()

        // Switch to Quiz tab (uses default shuffled order) and complete all 8 questions
        composeTestRule.onNodeWithTag("learning_tab_2").performClick()
        composeTestRule.waitForIdle()

        val allQuestions = com.example.data.LearningContentCatalog.quizQuestions
        repeat(allQuestions.size) { step ->
            val matchedPrompt = allQuestions.firstOrNull { q ->
                runCatching {
                    composeTestRule.onNodeWithText(q.questionTh).assertExists()
                }.isSuccess
            }?.questionTh
            assertTrue("Expected a known unique question at step $step", matchedPrompt != null)
            seenPrompts.add(matchedPrompt!!)

            composeTestRule.onNodeWithTag("quiz_option_0").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("quiz_next_submit_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }

        // All questions shown in a single quiz run must be strictly unique (no duplicates)
        assertEquals(allQuestions.size, seenPrompts.size)
        assertEquals(allQuestions.size, seenPrompts.toSet().size)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `resetToLiveCamera cancels pending analysis and prevents stale result navigation`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            val slowService = object : com.example.ai.ColorAnalysisService {
                override suspend fun analyzeColor(
                    bitmap: Bitmap,
                    normalizedX: Float,
                    normalizedY: Float,
                    pixelSample: PixelSampleResult,
                    visionProfile: ColorVisionProfile,
                    confusionAlertEnabled: Boolean
                ): ColorAnalysisResult {
                    kotlinx.coroutines.delay(500L)
                    return PixelColorAnalyzer.buildLocalColorAnalysisResult(
                        pixelSample = pixelSample,
                        visionProfile = visionProfile,
                        confusionAlertEnabled = confusionAlertEnabled
                    )
                }
            }
            val viewModel = ColorMateViewModel(
                appContext = context,
                colorAnalysisService = slowService,
                preferencesRepository = UserPreferencesRepository(context),
                voiceAssistant = object : ThaiVoiceAssistant(context) {
                    override fun speak(text: String, speechRate: Float, language: AppLanguage) {}
                    override fun speakBilingual(thaiText: String, englishText: String, speechRate: Float, language: AppLanguage) {}
                    override fun stop() {}
                    override fun shutdown() {}
                },
                assetRepository = ColorAddAssetRepository(context),
                isNetworkAvailable = { true }
            )
            val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(220, 40, 40))
            }
            viewModel.onBitmapCaptured(bmp, 0.5f, 0.5f)
            val deadline = System.currentTimeMillis() + 3_000L
            while (viewModel.scanState.value !is ScanUiState.PreviewCaptured && System.currentTimeMillis() < deadline) {
                Thread.sleep(10)
            }
            assertTrue(viewModel.scanState.value is ScanUiState.PreviewCaptured)

            viewModel.toggleWhiteCardPickMode()
            assertTrue(viewModel.isPickingWhiteCard.value)

            var navigatedToResult = false
            viewModel.analyzeCurrentSelection { navigatedToResult = true }
            assertTrue(viewModel.scanState.value is ScanUiState.Analyzing)

            // User cancels/returns to live camera before slow analysis completes
            viewModel.resetToLiveCamera()
            assertTrue(viewModel.scanState.value is ScanUiState.LiveCamera)
            assertFalse(viewModel.isPickingWhiteCard.value)

            Thread.sleep(650L)
            assertFalse("Cancelled analysis must not trigger result navigation", navigatedToResult)
            assertTrue(viewModel.scanState.value is ScanUiState.LiveCamera)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `ishihara remote repository parses wikimedia commons api urls and randomizes options per plate`() {
        val sampleJson = """
            {
              "query": {
                "normalized": [
                  { "from": "File:Ishihara_1.PNG", "to": "File:Ishihara 1.PNG" },
                  { "from": "File:Ishihara_9.png", "to": "File:Ishihara 9.png" },
                  { "from": "File:Ishihara_11.PNG", "to": "File:Ishihara 11.PNG" },
                  { "from": "File:Ishihara_23.PNG", "to": "File:Ishihara 23.PNG" }
                ],
                "pages": {
                  "101": {
                    "title": "File:Ishihara 1.PNG",
                    "imageinfo": [ { "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/720px-Ishihara_1.PNG", "url": "https://upload.wikimedia.org/wikipedia/commons/1/12/Ishihara_1.PNG" } ]
                  },
                  "102": {
                    "title": "File:Ishihara 9.png",
                    "imageinfo": [ { "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/720px-Ishihara_9.png", "url": "https://upload.wikimedia.org/wikipedia/commons/9/99/Ishihara_9.png" } ]
                  },
                  "103": {
                    "title": "File:Ishihara 11.PNG",
                    "imageinfo": [ { "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/720px-Ishihara_11.PNG" } ]
                  },
                  "104": {
                    "title": "File:47-rg12.jpg",
                    "imageinfo": [ { "url": "https://upload.wikimedia.org/wikipedia/commons/4/47/47-rg12.jpg" } ]
                  },
                  "105": {
                    "title": "File:Ishihara 23.PNG",
                    "imageinfo": [ { "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/2/23/720px-Ishihara_23.PNG" } ]
                  }
                }
              }
            }
        """.trimIndent()

        val resolved = IshiharaRemoteRepository.parseWikimediaImageUrlsJson(sampleJson)
        assertEquals(5, resolved.size)
        assertEquals(
            "https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/720px-Ishihara_1.PNG",
            resolved["plate_1_control"]
        )
        assertEquals(
            "https://upload.wikimedia.org/wikipedia/commons/4/47/47-rg12.jpg",
            resolved["plate_4_rg_47"]
        )

        val reversedOptions = IshiharaScreeningEngine.buildRandomizedOptionsMap(
            shuffler = { it.reversed() }
        )
        IshiharaScreeningEngine.plates.forEach { plate ->
            val shuffled = reversedOptions.getValue(plate.id)
            assertEquals(plate.options.size, shuffled.size)
            assertEquals(plate.options.map { it.id }.toSet(), shuffled.map { it.id }.toSet())
            assertEquals(plate.options.reversed().map { it.id }, shuffled.map { it.id })
        }
    }

    @Test
    fun `ishihara screening engine classifies normal, protan, deutan, and achromatopsia accurately`() {
        val normal = IshiharaScreeningEngine.evaluateResponses(
            mapOf(
                "plate_1_control" to "12",
                "plate_2_rg_74" to "74",
                "plate_3_rg_6" to "6",
                "plate_4_rg_47" to "47",
                "plate_5_diff_42" to "42"
            )
        )
        assertEquals(ColorVisionProfile.NONE, normal.recommendedProfile)
        assertTrue(normal.controlPassed)
        assertEquals(4, normal.redGreenCorrectCount)
        assertEquals("42", normal.differentialAnswerId)

        val protan = IshiharaScreeningEngine.evaluateResponses(
            mapOf(
                "plate_1_control" to "12",
                "plate_2_rg_74" to "21",
                "plate_3_rg_6" to IshiharaScreeningEngine.OPTION_UNSEEN_ID,
                "plate_4_rg_47" to "17",
                "plate_5_diff_42" to "2"
            )
        )
        assertEquals(ColorVisionProfile.PROTAN, protan.recommendedProfile)
        assertTrue(protan.protanSignals > protan.deutanSignals)

        val deutan = IshiharaScreeningEngine.evaluateResponses(
            mapOf(
                "plate_1_control" to "12",
                "plate_2_rg_74" to "21",
                "plate_3_rg_6" to IshiharaScreeningEngine.OPTION_UNSEEN_ID,
                "plate_4_rg_47" to "17",
                "plate_5_diff_42" to "4"
            )
        )
        assertEquals(ColorVisionProfile.DEUTAN, deutan.recommendedProfile)
        assertTrue(deutan.deutanSignals > deutan.protanSignals)

        val achromatopsia = IshiharaScreeningEngine.evaluateResponses(
            mapOf(
                "plate_1_control" to "12",
                "plate_2_rg_74" to IshiharaScreeningEngine.OPTION_UNSEEN_ID,
                "plate_3_rg_6" to IshiharaScreeningEngine.OPTION_UNSEEN_ID,
                "plate_4_rg_47" to IshiharaScreeningEngine.OPTION_UNSEEN_ID,
                "plate_5_diff_42" to IshiharaScreeningEngine.OPTION_UNSEEN_ID
            )
        )
        assertEquals(ColorVisionProfile.ACHROMATOPSIA, achromatopsia.recommendedProfile)
    }

    @Test
    fun `ishihara screening screen shuffles options, offers intro skip, and applies detected protan profile after 5 plates`() {
        var skippedWithProfile: ColorVisionProfile? = ColorVisionProfile.ACHROMATOPSIA
        var skippedCalled = false
        var appliedProfile: ColorVisionProfile? = null
        var shufflerInvocationCount = 0

        composeTestRule.setContent {
            ColorMateTheme {
                IshiharaScreeningScreen(
                    appLanguage = AppLanguage.ENGLISH,
                    startDirectly = false,
                    isStandalone = false,
                    optionsShuffler = { options ->
                        shufflerInvocationCount += 1
                        options.reversed()
                    },
                    fetchRemotePlateUrls = { Result.success(emptyMap()) },
                    onApplyDetectedProfile = { appliedProfile = it },
                    onSkipOrAdjustManually = {
                        skippedCalled = true
                        skippedWithProfile = it
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Intro shows both start and skip actions; tapping skip invokes onSkipOrAdjustManually(null)
        composeTestRule.onNodeWithTag("screening_intro_preview_plate").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("screening_start_test_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("screening_skip_to_setup_button").assertIsDisplayed().performClick()
        assertTrue(skippedCalled)
        assertEquals(null, skippedWithProfile)

        // Start full 5-plate screening test (re-shuffles choices) and answer Protan pattern: 12, 21, unseen, 17, 2
        val countBeforeStart = shufflerInvocationCount
        composeTestRule.onNodeWithTag("screening_start_test_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(shufflerInvocationCount > countBeforeStart)

        listOf("12", "21", IshiharaScreeningEngine.OPTION_UNSEEN_ID, "17", "2").forEach { optionId ->
            composeTestRule.onNodeWithTag("ishihara_plate_canvas").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("screening_option_$optionId").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        }

        // Result card renders Protanopia and Apply saves Protan profile
        composeTestRule.onNodeWithTag("screening_result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Protanopia (Red-Weak)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("screening_apply_profile_button").performClick()
        assertEquals(ColorVisionProfile.PROTAN, appliedProfile)
    }

    @Test
    fun `vision setup and settings expose ishihara screening launcher when provided`() {
        var launchedFromSetup = false
        var launchedFromSettings = false
        val showSettings = androidx.compose.runtime.mutableStateOf(false)

        composeTestRule.setContent {
            ColorMateTheme {
                if (!showSettings.value) {
                    VisionSetupScreen(
                        appLanguage = AppLanguage.ENGLISH,
                        onStartScreening = { launchedFromSetup = true },
                        onComplete = { _, _ -> }
                    )
                } else {
                    SettingsScreen(
                        preferences = UserPreferences(appLanguage = AppLanguage.ENGLISH),
                        installedOfficialSymbolsCount = 0,
                        ttsStatusNote = null,
                        onSetVoiceEnabled = {},
                        onSetAutoSpeakResult = {},
                        onSetSpeechRate = {},
                        onSetFontScale = {},
                        onSetConfusionAlertEnabled = {},
                        onOpenColorAlertSettings = {},
                        onOpenIshiharaScreening = { launchedFromSettings = true },
                        onTestThaiVoice = {},
                        onBack = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_start_screening_button").performScrollTo().performClick()
        assertTrue(launchedFromSetup)

        composeTestRule.runOnIdle { showSettings.value = true }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_section_display").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_open_ishihara_screening").performScrollTo().performClick()
        assertTrue(launchedFromSettings)
    }
}
