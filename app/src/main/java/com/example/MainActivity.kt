package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firebase.configureAppCheck
import com.example.ui.screens.ColorAlertScreen
import com.example.ui.screens.ColorLearningScreen
import com.example.ui.screens.ColorResultScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScanColorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VisionSetupScreen
import com.example.ui.theme.ColorMateTheme
import com.example.viewmodel.ColorMateViewModel

object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "vision_setup"
    const val HOME = "home"
    const val SCAN = "scan_color"
    const val RESULT = "color_result"
    const val LEARNING = "color_learning"
    const val COLOR_ALERT = "color_alert"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: ColorMateViewModel by viewModels {
        ColorMateViewModel.Factory(application)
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
            val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
            val ttsStatusNote by viewModel.ttsStatusNote.collectAsStateWithLifecycle()

            ColorMateTheme(
                visionProfile = preferences.effectiveThemeProfile,
                userFontScale = preferences.fontScale
            ) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.SPLASH
                ) {
                    composable(AppRoutes.SPLASH) {
                        SplashScreen(
                            onNavigateToHome = {
                                val nextRoute = if (preferences.hasCompletedOnboarding) {
                                    AppRoutes.HOME
                                } else {
                                    AppRoutes.ONBOARDING
                                }
                                navController.navigate(nextRoute) {
                                    popUpTo(AppRoutes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(AppRoutes.ONBOARDING) {
                        VisionSetupScreen(
                            initialProfile = preferences.visionProfile,
                            initialThemeOverride = preferences.themeProfileOverride,
                            onComplete = { selectedProfile, themeOverride ->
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
                            onSelectVisionProfile = viewModel::setVisionProfile,
                            onSelectThemeOverride = viewModel::setThemeProfileOverride,
                            onToggleVoice = {
                                viewModel.setVoiceEnabled(!preferences.voiceEnabled)
                            },
                            onOpenScan = {
                                viewModel.resetToLiveCamera()
                                navController.navigate(AppRoutes.SCAN)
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

                    composable(AppRoutes.SCAN) {
                        ScanColorScreen(
                            scanState = scanState,
                            visionProfile = preferences.visionProfile,
                            cameraVisionMode = preferences.cameraVisionMode,
                            severityLevel = preferences.severityLevel,
                            hapticEnabled = preferences.hapticEnabled,
                            onPlayHaptic = viewModel::playHaptic,
                            onSetCameraVisionMode = viewModel::setCameraVisionMode,
                            onSetSeverityLevel = viewModel::setSeverityLevel,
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
                            onSetCameraVisionMode = viewModel::setCameraVisionMode,
                            onSetSeverityLevel = viewModel::setSeverityLevel,
                            voiceEnabled = preferences.voiceEnabled,
                            speechRate = preferences.speechRate,
                            isSpeaking = isSpeaking,
                            ttsStatusNote = ttsStatusNote,
                            resolveAssetStatus = viewModel::getOfficialSymbolStatus,
                            onSpeakResult = { viewModel.speakAnalysisResult() },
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
                            onSetConfusionAlertEnabled = viewModel::setConfusionAlertEnabled,
                            onSetHapticEnabled = viewModel::setHapticEnabled,
                            updateState = updateState,
                            onCheckLatestUpdate = { repo -> viewModel.checkLatestAppUpdate(repo) },
                            onSaveGithubRepo = viewModel::setGithubRepo,
                            onDismissUpdateDialog = viewModel::dismissUpdatePromptDialog,
                            onOpenColorAlertSettings = {
                                navController.navigate(AppRoutes.COLOR_ALERT)
                            },
                            onReopenVisionSetup = {
                                navController.navigate(AppRoutes.ONBOARDING)
                            },
                            onTestThaiVoice = {
                                viewModel.speakText("สวัสดีครับ นี่คือเสียงทดสอบจากแอป ColorMate AI สำหรับช่วยอ่านสีภาษาไทย")
                            },
                            onBack = {
                                viewModel.stopSpeaking()
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
