package com.ashish.briefly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ashish.briefly.data.preferences.UserPreferences
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthBottomSheet
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.auth.GoogleSignInHelper
import com.ashish.briefly.ui.navigation.BrieflyNavHost
import com.ashish.briefly.ui.navigation.Screen
import com.ashish.briefly.ui.screens.onboarding.InterestSelectionScreen
import com.ashish.briefly.ui.screens.onboarding.LanguageSelectionScreen
import com.ashish.briefly.ui.theme.BrieflyTheme
import com.ashish.briefly.ui.theme.Coral
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var repository: BrieflyRepository
    @Inject lateinit var userPreferences: UserPreferences
    @Inject lateinit var googleSignInHelper: GoogleSignInHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrieflyTheme {
                val authViewModel: AuthViewModel = hiltViewModel()
                val authUiState by authViewModel.uiState.collectAsState()
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
                val onboardingComplete by userPreferences.onboardingComplete.collectAsState(initial = null)
                var appReady by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    repository.initialize()
                    appReady = true
                }

                AuthBottomSheet(
                    uiState = authUiState,
                    onDismiss = authViewModel::dismissAuthSheet,
                    onGoogleSignInClick = {
                        scope.launch {
                            val webClientId = context.getString(R.string.default_web_client_id)
                            if (webClientId.startsWith("YOUR_")) {
                                authViewModel.dismissAuthSheet()
                                return@launch
                            }
                            googleSignInHelper.getGoogleIdToken(webClientId)
                                .onSuccess(authViewModel::signInWithGoogle)
                        }
                    },
                    onPhoneSubmit = authViewModel::sendPhoneOtp,
                    onOtpVerify = authViewModel::verifyPhoneOtp,
                    onContinueAsGuest = authViewModel::dismissAuthSheet,
                    onDemoSignIn = {
                        authViewModel.demoSignIn {}
                    }
                )

                when {
                    !appReady || onboardingComplete == null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Coral)
                        }
                    }
                    onboardingComplete == false -> {
                        val onboardingNavController = rememberNavController()
                        var selectedLanguage by remember { mutableStateOf("en") }
                        NavHost(
                            navController = onboardingNavController,
                            startDestination = Screen.LanguageSelection.route
                        ) {
                            composable(Screen.LanguageSelection.route) {
                                LanguageSelectionScreen(
                                    languages = repository.getLanguages(),
                                    onContinue = { language ->
                                        selectedLanguage = language
                                        onboardingNavController.navigate(Screen.InterestSelection.route)
                                    }
                                )
                            }
                            composable(Screen.InterestSelection.route) {
                                InterestSelectionScreen(
                                    interests = repository.getInterests(),
                                    onContinue = { interests ->
                                        scope.launch {
                                            userPreferences.completeOnboarding(selectedLanguage, interests)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    else -> {
                        BrieflyNavHost(
                            navController = navController,
                            repository = repository,
                            authViewModel = authViewModel,
                            startDestination = Screen.Main.route
                        )
                    }
                }
            }
        }
    }
}
