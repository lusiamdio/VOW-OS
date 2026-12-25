package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.UserRole
import com.example.system.configureAppCheck
import com.example.ui.VowViewModel
import com.example.ui.corporate.CorporateDashboardScreen
import com.example.ui.entry.AuthScreen
import com.example.ui.entry.BiometricCaptureScreen
import com.example.ui.entry.CorporatePricingScreen
import com.example.ui.entry.OnboardingWizardScreen
import com.example.ui.entry.RoleSelectionScreen
import com.example.ui.entry.WelcomeScreen
import com.example.ui.personal.PersonalDashboardScreen
import com.example.ui.theme.VowOsTheme
import com.example.ui.wear.SmartwatchModeScreen
import kotlinx.coroutines.launch

private object Routes {
    const val WELCOME = "welcome"
    const val ROLE = "role"
    const val CORP_PRICING = "corp_pricing"
    const val PERSONAL_LOGIN = "personal_login"
    const val PERSONAL_SIGNUP = "personal_signup"
    const val CORP_LOGIN = "corp_login"
    const val CORP_SIGNUP = "corp_signup"
    const val ONBOARDING = "onboarding"
    const val CALIBRATION = "calibration"
    const val BARCODE_SCANNER = "barcode_scanner"
    const val PERSONAL_HOME = "personal_home"
    const val CORPORATE_HOME = "corporate_home"
    const val SMARTWATCH = "smartwatch"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val container = (application as VowOsApplication).container

        setContent {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val viewModel: VowViewModel = viewModel(
                factory = VowViewModel.Factory(
                    repository = container.repository,
                    ttsManager = container.ttsManager,
                    onWidgetDataChanged = {
                        scope.launch {
                            com.example.widget.DwiWidgetUpdater.refreshAll(applicationContext)
                        }
                    }
                )
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val navController = rememberNavController()

            LaunchedEffect(Unit) {
                val existingUser = com.example.system.GoogleAuthHelper.attemptAutoSignIn(this@MainActivity)
                if (existingUser != null) {
                    viewModel.onGoogleSignedIn(existingUser.uid, existingUser.email, existingUser.displayName)
                }
            }

            LaunchedEffect(state.toastMessage) {
                state.toastMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }
            }

            VowOsTheme(themeMode = state.preferences.themeMode) {
                Box(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.WELCOME
                    ) {
                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                onGetStarted = { navController.navigate(Routes.ROLE) },
                                onQuickPersonalDemo = {
                                    viewModel.selectRole(UserRole.PERSONAL)
                                    navController.navigate(Routes.PERSONAL_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                },
                                onQuickCorporateDemo = {
                                    viewModel.selectRole(UserRole.CORPORATE)
                                    navController.navigate(Routes.CORPORATE_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.ROLE) {
                            RoleSelectionScreen(
                                onBack = { navController.popBackStack() },
                                onSelectPersonal = { navController.navigate(Routes.PERSONAL_LOGIN) },
                                onSelectCorporate = { navController.navigate(Routes.CORP_PRICING) }
                            )
                        }

                        composable(Routes.CORP_PRICING) {
                            CorporatePricingScreen(
                                onBack = { navController.popBackStack() },
                                onSelectPlan = { plan ->
                                    viewModel.setCorporatePlan(plan)
                                    navController.navigate(Routes.CORP_SIGNUP)
                                },
                                onSignInCorporate = { navController.navigate(Routes.CORP_LOGIN) }
                            )
                        }

                        composable(Routes.PERSONAL_LOGIN) {
                            AuthScreen(
                                isCorporate = false,
                                isSignUp = false,
                                onBack = { navController.popBackStack() },
                                onToggleMode = { navController.navigate(Routes.PERSONAL_SIGNUP) },
                                onGoogleSignedIn = viewModel::onGoogleSignedIn,
                                onSubmit = {
                                    viewModel.selectRole(UserRole.PERSONAL)
                                    navController.navigate(Routes.PERSONAL_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.PERSONAL_SIGNUP) {
                            AuthScreen(
                                isCorporate = false,
                                isSignUp = true,
                                onBack = { navController.popBackStack() },
                                onToggleMode = { navController.popBackStack() },
                                onGoogleSignedIn = viewModel::onGoogleSignedIn,
                                onSubmit = { name ->
                                    viewModel.updateProfile(state.preferences.userProfile.copy(name = name))
                                    navController.navigate(Routes.ONBOARDING)
                                }
                            )
                        }

                        composable(Routes.CORP_LOGIN) {
                            AuthScreen(
                                isCorporate = true,
                                isSignUp = false,
                                onBack = { navController.popBackStack() },
                                onToggleMode = { navController.navigate(Routes.CORP_SIGNUP) },
                                onGoogleSignedIn = viewModel::onGoogleSignedIn,
                                onSubmit = {
                                    viewModel.selectRole(UserRole.CORPORATE)
                                    navController.navigate(Routes.CORPORATE_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.CORP_SIGNUP) {
                            AuthScreen(
                                isCorporate = true,
                                isSignUp = true,
                                onBack = { navController.popBackStack() },
                                onToggleMode = { navController.navigate(Routes.CORP_LOGIN) },
                                onGoogleSignedIn = viewModel::onGoogleSignedIn,
                                onSubmit = { name ->
                                    viewModel.updateProfile(state.preferences.userProfile.copy(name = name))
                                    viewModel.selectRole(UserRole.CORPORATE)
                                    navController.navigate(Routes.CORPORATE_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.ONBOARDING) {
                            OnboardingWizardScreen(
                                initialName = state.preferences.userProfile.name,
                                suggestedGoals = state.onboardingSuggestedGoals,
                                aiLoading = state.onboardingAiLoading,
                                aiError = state.onboardingAiError,
                                onGenerateAiGoals = viewModel::generateOnboardingGoals,
                                onFinish = { profile, chosenGoals ->
                                    viewModel.completeOnboarding(profile, chosenGoals)
                                    navController.navigate(Routes.PERSONAL_HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                },
                                onOpenCalibration = { navController.navigate(Routes.CALIBRATION) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.CALIBRATION) {
                            BiometricCaptureScreen(
                                sentimentResult = state.sentimentResult,
                                isLoading = state.sentimentLoading,
                                error = state.sentimentError,
                                onAnalyzeBitmap = viewModel::analyzeSentimentFrame,
                                onClearResult = viewModel::clearSentiment,
                                onClose = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.BARCODE_SCANNER) {
                            com.example.ui.personal.BarcodeScannerScreen(
                                onFoodScanned = { item ->
                                    viewModel.addFoodItem(item)
                                    navController.popBackStack()
                                },
                                onClose = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.PERSONAL_HOME) {
                            PersonalDashboardScreen(
                                state = state,
                                isSpeaking = isSpeaking,
                                onToggleTheme = viewModel::togglePersonalTheme,
                                onToggleFocusMode = viewModel::toggleFocusMode,
                                onOpenSmartwatch = { navController.navigate(Routes.SMARTWATCH) },
                                onOpenCalibration = { navController.navigate(Routes.CALIBRATION) },
                                onSyncWearable = viewModel::syncWearable,
                                onSubmitLog = viewModel::submitDailyLog,
                                onAddGoal = viewModel::addGoal,
                                onStepGoal = viewModel::stepGoal,
                                onDeleteGoal = viewModel::deleteGoal,
                                onAddFood = viewModel::addFoodItem,
                                onDeleteFood = viewModel::deleteFoodItem,
                                onRequestMealSuggestions = viewModel::requestMealSuggestions,
                                onRefreshInsights = { viewModel.refreshInsightsAndRecommendations() },
                                onGenerateWeeklyReview = viewModel::generateWeeklyReview,
                                onToggleVoicePlayback = viewModel::toggleVoiceSummaryPlayback,
                                onSendVeeMessage = viewModel::sendVeeMessage,
                                onAddSuggestedGoalFromChat = viewModel::addSuggestedGoalFromChat,
                                onUpdateProfile = viewModel::updateProfile,
                                onUpdateNotifications = { settings ->
                                    viewModel.updateNotificationSettings(settings)
                                    com.example.system.ReminderScheduler.applySettings(this@MainActivity, settings)
                                },
                                onDismissNotifBanner = viewModel::dismissNotificationBanner,
                                onSwitchToCorporate = {
                                    viewModel.selectRole(UserRole.CORPORATE)
                                    navController.navigate(Routes.CORPORATE_HOME) {
                                        popUpTo(Routes.PERSONAL_HOME) { inclusive = true }
                                    }
                                },
                                onLogout = {
                                    scope.launch {
                                        com.example.system.GoogleAuthHelper.signOut(this@MainActivity)
                                        viewModel.onGoogleSignedOut()
                                    }
                                    viewModel.logout()
                                    navController.navigate(Routes.WELCOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onOpenBarcodeScanner = { navController.navigate(Routes.BARCODE_SCANNER) },
                                onGoogleSignIn = {
                                    scope.launch {
                                        when (val res = com.example.system.GoogleAuthHelper.signInWithGoogle(this@MainActivity)) {
                                            is com.example.system.AuthResult.Success -> {
                                                viewModel.onGoogleSignedIn(res.user.uid, res.user.email, res.user.displayName)
                                            }
                                            is com.example.system.AuthResult.Error -> {
                                                snackbarHostState.showSnackbar(res.message)
                                            }
                                            is com.example.system.AuthResult.Cancelled -> Unit
                                        }
                                    }
                                },
                                onSyncCloud = viewModel::syncToCloud,
                                onHealthConnectSnapshot = viewModel::applyHealthConnectSnapshot
                            )
                        }

                        composable(Routes.CORPORATE_HOME) {
                            CorporateDashboardScreen(
                                state = state,
                                onChangePlan = viewModel::setCorporatePlan,
                                onOpenSmartwatch = { navController.navigate(Routes.SMARTWATCH) },
                                onSwitchToPersonal = {
                                    viewModel.selectRole(UserRole.PERSONAL)
                                    navController.navigate(Routes.PERSONAL_HOME) {
                                        popUpTo(Routes.CORPORATE_HOME) { inclusive = true }
                                    }
                                },
                                onLogout = {
                                    scope.launch {
                                        com.example.system.GoogleAuthHelper.signOut(this@MainActivity)
                                        viewModel.onGoogleSignedOut()
                                    }
                                    viewModel.logout()
                                    navController.navigate(Routes.WELCOME) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onRefreshInsights = viewModel::refreshCorporateInsights,
                                onGenerateSurvey = viewModel::generateSurveyQuestions,
                                onExplainTerm = viewModel::explainTerm,
                                onClearTerm = viewModel::clearTermExplanation,
                                onCreateReport = viewModel::createReport
                            )
                        }

                        composable(Routes.SMARTWATCH) {
                            SmartwatchModeScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onLogMood = viewModel::logWatchMood,
                                onUpdateBiometrics = viewModel::updateWatchBiometrics,
                                onAskWatchVee = viewModel::askWatchVee,
                                onIncrementWater = viewModel::incrementWater,
                                onSyncPhone = viewModel::syncWearable,
                                onDismissStressGuard = viewModel::dismissStressGuard
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = androidx.compose.ui.Modifier
                            .align(androidx.compose.ui.Alignment.BottomCenter)
                            .padding(bottom = 76.dp)
                    )
                }
            }
        }
    }
}
