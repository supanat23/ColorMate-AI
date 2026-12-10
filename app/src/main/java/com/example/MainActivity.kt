package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.firebase.configureAppCheck
import com.example.haptic.ScanHapticPattern
import com.example.model.AppLanguage
import com.example.model.ColorVisionProfile
import com.example.ui.components.ColorMateBottomNavigationBar
import com.example.ui.components.ColorMateNavigationRail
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
import com.example.ui.screens.VisionSetupScreen
import com.example.ui.theme.ColorMateTheme
import com.example.ui.theme.LocalAdaptiveWindowLayout
import com.example.viewmodel.ColorMateViewModel
import com.example.viewmodel.VolumeCameraAction

object AppRoutes {
    const val SPLASH = "splash"
    const val LANGUAGE_SETUP = "language_setup"
    const val ISHIHARA_SCREENING = "ishihara_screening"
    const val ISHIHARA_SCREENING_DIRECT = "ishihara_screening_direct"
    const val ONBOARDING = "vision_setup"
    const val HOME = "home"
    const val SCAN = "scan_color"
    const val RESULT = "color_result"
    const val HISTORY = "scan_history"
    const val LEARNING = "color_learning"
    const val COLOR_ALERT = "color_alert"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: ColorMateViewModel by viewModels {
        ColorMateViewModel.Factory(application)
    }

    @Volatile
    private var currentNavRoute: String? = null

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (currentNavRoute == AppRoutes.SCAN) {
            when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    if (viewModel.dispatchVolumeCameraAction(VolumeCameraAction.CAPTURE)) {
                        viewModel.playHaptic(ScanHapticPattern.SHUTTER_PRESS)
                        return true
                    }
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    if (viewModel.dispatchVolumeCameraAction(VolumeCameraAction.TOGGLE_FREEZE)) {
                        return true
                    }
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any Compose UI or Firebase AI calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val scanState by viewModel.scanState.collectAsStateWithLifecycle()
            val resultState by viewModel.resultState.collectAsStateWithLifecycle()
            val updateState by viewModel.updateState.collectAsStateWithLifecycle()
            val selectedFruit by viewModel.selectedFruit.collectAsStateWithLifecycle()
            val highlightTargetColor by viewModel.highlightTargetColor.collectAsStateWithLifecycle()
            val dualCompareState by viewModel.dualCompareState.collectAsStateWithLifecycle()
            val scanHistory by viewModel.scanHistory.collectAsStateWithLifecycle()
            val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
            val ttsStatusNote by viewModel.ttsStatusNote.collectAsStateWithLifecycle()
            val whiteBalanceMode by viewModel.whiteBalanceMode.collectAsStateWithLifecycle()
            val whiteCardProfile by viewModel.whiteCardProfile.collectAsStateWithLifecycle()
            val isPickingWhiteCard by viewModel.isPickingWhiteCard.collectAsStateWithLifecycle()

            ColorMateTheme(
                visionProfile = preferences.effectiveThemeProfile,
                userFontScale = preferences.fontScale
            ) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                LaunchedEffect(currentRoute) {
                    currentNavRoute = currentRoute
                }

                ColorMateAdaptiveShell(
                    currentRoute = currentRoute,
                    appLanguage = preferences.appLanguage,
                    historyCount = scanHistory.size,
                    onNavigateRail = { targetRoute ->
                        viewModel.stopSpeaking()
                        if (targetRoute == AppRoutes.SCAN) {
                            viewModel.resetToLiveCamera()
                        }
                        if (targetRoute == AppRoutes.HOME) {
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(AppRoutes.HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        } else if (currentRoute != targetRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(AppRoutes.HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                ) {
                    ColorMateNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        preferences = preferences,
                        scanState = scanState,
                        resultState = resultState,
                        updateState = updateState,
                        selectedFruit = selectedFruit,
                        highlightTargetColor = highlightTargetColor,
                        dualCompareState = dualCompareState,
                        scanHistory = scanHistory,
                        isSpeaking = isSpeaking,
                        ttsStatusNote = ttsStatusNote,
                        whiteBalanceMode = whiteBalanceMode,
                        whiteCardProfile = whiteCardProfile,
                        isPickingWhiteCard = isPickingWhiteCard
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorMateAdaptiveShell(
    currentRoute: String?,
    appLanguage: AppLanguage,
    historyCount: Int,
    onNavigateRail: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val adaptiveWindow = LocalAdaptiveWindowLayout.current
    val showRail = adaptiveWindow.shouldUseNavigationRail &&
        currentRoute != AppRoutes.SPLASH &&
        currentRoute != AppRoutes.LANGUAGE_SETUP &&
        currentRoute != AppRoutes.ISHIHARA_SCREENING &&
        currentRoute != AppRoutes.ISHIHARA_SCREENING_DIRECT &&
        currentRoute != AppRoutes.ONBOARDING

    val showBottomBar = !showRail && currentRoute in setOf(
        AppRoutes.HOME,
        AppRoutes.HISTORY,
        AppRoutes.LEARNING,
        AppRoutes.SETTINGS,
        AppRoutes.COLOR_ALERT
    )

    if (showRail) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ColorMateNavigationRail(
                currentRoute = currentRoute,
                appLanguage = appLanguage,
                historyCount = historyCount,
                onNavigate = onNavigateRail
            )
            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
            ) {
                content()
            }
        }
    } else if (showBottomBar) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .consumeWindowInsets(WindowInsets.navigationBars)
            ) {
                content()
            }
            ColorMateBottomNavigationBar(
                currentRoute = currentRoute,
                appLanguage = appLanguage,
                historyCount = historyCount,
                onNavigate = onNavigateRail
            )
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            content()
        }
    }
}

@Composable
private fun ColorMateNavHost(
    navController: NavHostController,
    viewModel: ColorMateViewModel,
    preferences: com.example.data.UserPreferences,
    scanState: com.example.viewmodel.ScanUiState,
    resultState: com.example.viewmodel.ResultUiState,
    updateState: com.example.viewmodel.UpdateCheckUiState,
    selectedFruit: com.example.model.FruitType?,
    highlightTargetColor: com.example.model.ColorFamily,
    dualCompareState: com.example.viewmodel.DualCompareState,
    scanHistory: List<com.example.data.history.ScanHistoryEntity>,
    isSpeaking: Boolean,
    ttsStatusNote: String?,
    whiteBalanceMode: com.example.model.WhiteBalanceMode,
    whiteCardProfile: com.example.model.WhiteCalibrationProfile?,
    isPickingWhiteCard: Boolean
) {
    var prefilledOnboardingProfile by remember { mutableStateOf<ColorVisionProfile?>(null) }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {
        composable(AppRoutes.SPLASH) {
                        SplashScreen(
                            appLanguage = preferences.appLanguage,
                            onNavigateToHome = {
                                val nextRoute = when {
                                    !preferences.hasCompletedLanguageSetup -> AppRoutes.LANGUAGE_SETUP
                                    !preferences.hasCompletedOnboarding -> AppRoutes.ISHIHARA_SCREENING
                                    else -> AppRoutes.HOME
                                }
                                navController.navigate(nextRoute) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.LANGUAGE_SETUP) {
                        LanguageSetupScreen(
                            initialLanguage = preferences.appLanguage,
                            systemDefaultLanguage = AppLanguage.systemDefault(),
                            onConfirmLanguage = { chosenLanguage ->
                                viewModel.completeLanguageSetup(chosenLanguage)
                                prefilledOnboardingProfile = null
                                val nextRoute = if (preferences.hasCompletedOnboarding) {
                                    AppRoutes.HOME
                                } else {
                                    AppRoutes.ISHIHARA_SCREENING
                                }
                                navController.navigate(nextRoute) {
                                    popUpTo(AppRoutes.LANGUAGE_SETUP) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.ISHIHARA_SCREENING) {
                        IshiharaScreeningScreen(
                            appLanguage = preferences.appLanguage,
                            startDirectly = false,
                            isStandalone = false,
                            onApplyDetectedProfile = { detectedProfile ->
                                prefilledOnboardingProfile = null
                                val override = if (detectedProfile == ColorVisionProfile.NONE) {
                                    ColorVisionProfile.NONE
                                } else {
                                    null
                                }
                                viewModel.completeOnboarding(detectedProfile, override)
                                navController.navigate(AppRoutes.HOME) {
                                    popUpTo(AppRoutes.ISHIHARA_SCREENING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onSkipOrAdjustManually = { detectedProfile ->
                                prefilledOnboardingProfile = detectedProfile
                                navController.navigate(AppRoutes.ONBOARDING) {
                                    popUpTo(AppRoutes.ISHIHARA_SCREENING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.ISHIHARA_SCREENING_DIRECT) {
                        IshiharaScreeningScreen(
                            appLanguage = preferences.appLanguage,
                            startDirectly = true,
                            isStandalone = true,
                            onApplyDetectedProfile = { detectedProfile ->
                                prefilledOnboardingProfile = detectedProfile
                                viewModel.setVisionProfile(detectedProfile)
                                navController.popBackStack()
                            },
                            onSkipOrAdjustManually = { detectedProfile ->
                                prefilledOnboardingProfile = detectedProfile
                                navController.navigate(AppRoutes.ONBOARDING) {
                                    popUpTo(AppRoutes.ISHIHARA_SCREENING_DIRECT) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppRoutes.ONBOARDING) {
                        VisionSetupScreen(
                            initialProfile = prefilledOnboardingProfile ?: preferences.visionProfile,
                            initialThemeOverride = preferences.themeProfileOverride,
                            appLanguage = preferences.appLanguage,
                            onStartScreening = {
                                navController.navigate(AppRoutes.ISHIHARA_SCREENING_DIRECT)
                            },
                            onComplete = { selectedProfile, themeOverride ->
                                prefilledOnboardingProfile = null
                                viewModel.completeOnboarding(selectedProfile, themeOverride)
                                navController.navigate(AppRoutes.HOME) {
                                    popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            preferences = preferences,
                            historyCount = scanHistory.size,
                            onSelectVisionProfile = viewModel::setVisionProfile,
                            onSelectThemeOverride = viewModel::setThemeProfileOverride,
                            onSelectLanguage = viewModel::setAppLanguage,
                            onToggleVoice = {
                                viewModel.setVoiceEnabled(!preferences.voiceEnabled)
                            },
                            onOpenScan = {
                                viewModel.resetToLiveCamera()
                                navController.navigate(AppRoutes.SCAN)
                            },
                            onOpenHistory = {
                                navController.navigate(AppRoutes.HISTORY)
                            },
                            onOpenLearning = {
                                navController.navigate(AppRoutes.LEARNING)
                            },
                            onOpenColorAlert = {
                                navController.navigate(AppRoutes.COLOR_ALERT)
                            },
                            onOpenSettings = {
                                navController.navigate(AppRoutes.SETTINGS)
                            }
                        )
                    }

                    composable(AppRoutes.HISTORY) {
                        ScanHistoryScreen(
                            historyEntries = scanHistory,
                            appLanguage = preferences.appLanguage,
                            onToggleFavorite = viewModel::toggleHistoryFavorite,
                            onSpeakEntry = viewModel::speakHistoryEntry,
                            onDeleteEntry = viewModel::deleteHistoryEntry,
                            onClearAll = viewModel::clearScanHistory,
                            onOpenScan = {
                                viewModel.resetToLiveCamera()
                                navController.navigate(AppRoutes.SCAN)
                            },
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppRoutes.SCAN) {
                        ScanColorScreen(
                            scanState = scanState,
                            visionProfile = preferences.visionProfile,
                            cameraVisionMode = preferences.cameraVisionMode,
                            severityLevel = preferences.severityLevel,
                            highlightTargetColor = highlightTargetColor,
                            appLanguage = preferences.appLanguage,
                            selectedFruit = selectedFruit,
                            onSelectFruit = viewModel::selectFruit,
                            dualCompareState = dualCompareState,
                            onToggleCompareMode = viewModel::toggleCompareMode,
                            onSelectComparePoint = viewModel::setCompareActivePoint,
                            onSpeakComparison = viewModel::speakDualComparison,
                            volumeCameraEvents = viewModel.volumeCameraEvents,
                            hapticEnabled = preferences.hapticEnabled,
                            onPlayHaptic = viewModel::playHaptic,
                            onSetCameraVisionMode = viewModel::setCameraVisionMode,
                            onSetSeverityLevel = viewModel::setSeverityLevel,
                            onSelectHighlightColor = viewModel::setHighlightTargetColor,
                            onSetVisionProfile = viewModel::setVisionProfile,
                            onBitmapCaptured = { bitmap, nx, ny ->
                                viewModel.onBitmapCaptured(bitmap, nx, ny)
                            },
                            onImagePicked = viewModel::onImagePicked,
                            onTapSamplePoint = viewModel::onTapSamplePoint,
                            onAnalyzeClicked = {
                                viewModel.analyzeCurrentSelection {
                                    navController.navigate(AppRoutes.RESULT)
                                }
                            },
                            onResetToCamera = viewModel::resetToLiveCamera,
                            whiteBalanceMode = whiteBalanceMode,
                            whiteCardProfile = whiteCardProfile,
                            isPickingWhiteCard = isPickingWhiteCard,
                            onToggleAutoWhiteBalance = viewModel::toggleAutoWhiteBalance,
                            onToggleWhiteCardPickMode = viewModel::toggleWhiteCardPickMode,
                            onCalibrateWhiteCardRgb = { r, g, b ->
                                viewModel.calibrateWhiteCardFromRgb(r, g, b)
                            },
                            onClearWhiteCardCalibration = viewModel::clearWhiteCardCalibration,
                            onAmbientLuxChanged = viewModel::updateAmbientLux,
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppRoutes.RESULT) {
                        ColorResultScreen(
                            resultState = resultState,
                            visionProfile = preferences.visionProfile,
                            cameraVisionMode = preferences.cameraVisionMode,
                            severityLevel = preferences.severityLevel,
                            highlightTargetColor = highlightTargetColor,
                            appLanguage = preferences.appLanguage,
                            selectedFruit = selectedFruit,
                            onSelectFruit = viewModel::selectFruit,
                            onSelectHighlightColor = viewModel::setHighlightTargetColor,
                            onSetCameraVisionMode = viewModel::setCameraVisionMode,
                            onSetSeverityLevel = viewModel::setSeverityLevel,
                            voiceEnabled = preferences.voiceEnabled,
                            speechRate = preferences.speechRate,
                            isSpeaking = isSpeaking,
                            ttsStatusNote = ttsStatusNote,
                            resolveAssetStatus = viewModel::getOfficialSymbolStatus,
                            onSpeakResult = { viewModel.speakAnalysisResult() },
                            onSpeakRipeness = { viewModel.speakFruitRipeness() },
                            onStopSpeaking = viewModel::stopSpeaking,
                            onToggleVoiceEnabled = {
                                viewModel.setVoiceEnabled(!preferences.voiceEnabled)
                            },
                            onSpeakConfusionWarning = viewModel::speakConfusionWarningOnly,
                            onScanAgain = {
                                viewModel.resetToLiveCamera()
                                navController.popBackStack()
                            },
                            onBackHome = {
                                viewModel.stopSpeaking()
                                navController.popBackStack(AppRoutes.HOME, inclusive = false)
                            },
                            onResamplePoint = viewModel::updateResultSamplePoint
                        )
                    }

                    composable(AppRoutes.LEARNING) {
                        ColorLearningScreen(
                            preferences = preferences,
                            resolveAssetStatus = viewModel::getOfficialSymbolStatus,
                            onToggleLessonCompleted = viewModel::toggleLessonCompleted,
                            onRecordMatchingScore = viewModel::recordMatchingScore,
                            onRecordQuizResult = viewModel::recordQuizResult,
                            onSpeakText = viewModel::speakText,
                            onSpeakBilingual = viewModel::speakBilingualText,
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppRoutes.COLOR_ALERT) {
                        ColorAlertScreen(
                            preferences = preferences,
                            onSetConfusionAlertEnabled = viewModel::setConfusionAlertEnabled,
                            onSetVisionProfile = viewModel::setVisionProfile,
                            onSetThemeOverride = viewModel::setThemeProfileOverride,
                            onSetSeverityLevel = viewModel::setSeverityLevel,
                            onSpeakText = viewModel::speakText,
                            onSpeakBilingual = viewModel::speakBilingualText,
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            installedOfficialSymbolsCount = viewModel.installedOfficialSymbolsCount,
                            ttsStatusNote = ttsStatusNote,
                            onSetVoiceEnabled = viewModel::setVoiceEnabled,
                            onSetAutoSpeakResult = viewModel::setAutoSpeakResult,
                            onSetSpeechRate = viewModel::setSpeechRate,
                            onSetFontScale = viewModel::setFontScale,
                            onSelectAppLanguage = viewModel::setAppLanguage,
                            onSetConfusionAlertEnabled = viewModel::setConfusionAlertEnabled,
                            onSetHapticEnabled = viewModel::setHapticEnabled,
                            updateState = updateState,
                            onCheckLatestUpdate = { repo -> viewModel.checkLatestAppUpdate(repo) },
                            onSaveGithubRepo = viewModel::setGithubRepo,
                            onDismissUpdateDialog = viewModel::dismissUpdatePromptDialog,
                            onOpenColorAlertSettings = {
                                navController.navigate(AppRoutes.COLOR_ALERT)
                            },
                            onOpenIshiharaScreening = {
                                navController.navigate(AppRoutes.ISHIHARA_SCREENING_DIRECT)
                            },
                            onReopenVisionSetup = {
                                prefilledOnboardingProfile = null
                                navController.navigate(AppRoutes.ONBOARDING)
                            },
                            onTestThaiVoice = {
                                viewModel.speakBilingualText(
                                    "สวัสดีครับ นี่คือเสียงทดสอบภาษาไทยจากแอป ColorSense AI",
                                    "Hello, this is a voice test from ColorSense AI."
                                )
                            },
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }
    }
}
