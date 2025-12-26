package studio.daily.moonjero.feature.auth.view

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import kotlinx.coroutines.launch
import studio.daily.moonjero.BuildConfig
import studio.daily.moonjero.MainActivity
import studio.daily.moonjero.R
import studio.daily.moonjero.feature.auth.client.GoogleSignInClient
import studio.daily.moonjero.feature.auth.view.component.Divider
import studio.daily.moonjero.feature.auth.view.component.EmailLogin
import studio.daily.moonjero.feature.auth.view.component.GoogleLogin
import studio.daily.moonjero.feature.auth.view.component.KakaoLogin
import studio.daily.moonjero.feature.auth.view.component.NaverLogin
import studio.daily.moonjero.feature.auth.viewmodel.AuthViewModel
import studio.daily.moonjero.feature.splash.view.component.SplashHeader


@Composable
fun AuthScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.shouldNavigateToSignUp) {
        if (uiState.shouldNavigateToSignUp) {
            navController.navigate("signup_sns")
            viewModel.onNavigatedToSignUp()
        }
    }

    LaunchedEffect(uiState.shouldNavigateToHome) {
        if (uiState.shouldNavigateToHome) {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("startDestination", "home")
            }
            context.startActivity(intent)
            (context as? Activity)?.finish()
            viewModel.onNavigatedToHome()
        }
    }



    val activity = context as Activity
    val coroutineScope = rememberCoroutineScope()

    val credentialManager = remember {
        CredentialManager.create(context)
    }


    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.FIREBASE_CLIENT_ID)
        .setAutoSelectEnabled(true)
        .build()

    val googleIdRequest: GetCredentialRequest = remember {
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    val googleSignInClient = remember {
        GoogleSignInClient(
            credentialManager = credentialManager,
            googleIdRequest = googleIdRequest
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .systemBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SplashHeader()
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .padding(horizontal = 46.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoogleLogin(
                    onClick = {
                        coroutineScope.launch {
                            val googleIdToken = googleSignInClient.getGoogleIdToken(activity)
                            viewModel.onGoogleLoginResult(googleIdToken)
                        }
                    }
                )
                KakaoLogin(
                    onClick = {
                        viewModel.loginWithKakao(activity)
                    }
                )
                Divider()
                EmailLogin(
                    onClick = {
                        navController.navigate("email")
                    }
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}