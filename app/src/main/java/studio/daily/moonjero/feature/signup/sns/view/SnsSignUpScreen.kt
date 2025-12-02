package studio.daily.moonjero.feature.signup.sns.view

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.firebase.auth.FirebaseAuth
import studio.daily.moonjero.R
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.core.network.auth.model.AuthProvider
import studio.daily.moonjero.feature.signup.sns.view.component.AgreementBottomBar
import studio.daily.moonjero.feature.signup.sns.view.component.AgreementCheckBox
import studio.daily.moonjero.feature.signup.sns.view.component.AllAgreementCheckBox
import studio.daily.moonjero.feature.signup.sns.view.component.SnsSignUpTobBar
import studio.daily.moonjero.feature.signup.sns.viewmodel.SnsSignUpViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun SnsSignUpScreen(
    viewModel: SnsSignUpViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(uiState.isSignUpSuccess) {
        if (uiState.isSignUpSuccess) {
            onSignUpSuccess()
            viewModel.resetSignUpSuccess()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold(
            topBar = {
                SnsSignUpTobBar(onBackClick = onBackClick)
            },
            bottomBar = {
                AgreementBottomBar(
                    enabled = uiState.allAgreed,
                    onClick = {
                        if (uiState.allAgreed && !uiState.isLoading) {
                            currentUser?.uid?.let { uid ->
                                Log.d("SignUpScreen", currentUser.providerData.toString())
                                Log.d("SignUpScreen", currentUser.uid)
                                val provider = when {
                                    currentUser.providerData.any { it.providerId == "google.com" } -> AuthProvider.GOOGLE
                                    currentUser.providerData.any { it.uid.contains("kakao") } -> AuthProvider.KAKAO
                                    currentUser.providerData.any { it.providerId.contains("naver") } -> AuthProvider.NAVER
                                    else -> AuthProvider.EMAIL
                                }

                                viewModel.signUp(
                                    uid = uid,
                                    termsAgreed = uiState.termsAgreed,
                                    privacyPolicyAgreed = uiState.policyAgreed,
                                    provider = provider
                                )
                            }
                        }
                    }
                )
            },
            containerColor = Color.White,
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp)
            ) {
                Text(
                    text = stringResource(R.string.signup_agreement_title),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    color = Gray,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(32.dp))
                AllAgreementCheckBox(
                    isChecked = uiState.allAgreed,
                    onCheckedChange = viewModel::onAllAgreementChanged
                )
                Spacer(modifier = Modifier.height(8.dp))
                AgreementCheckBox(
                    isChecked = uiState.termsAgreed,
                    onCheckedChange = viewModel::onTermsAgreementChanged,
                    onClick = {
                        val intent =
                            Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.TERMS_OF_SERVICE))
                        context.startActivity(intent)
                    },
                    title = stringResource(R.string.signup_agree_terms_title)
                )
                AgreementCheckBox(
                    isChecked = uiState.policyAgreed,
                    onCheckedChange = viewModel::onPolicyAgreementChanged,
                    onClick = {
                        val intent =
                            Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.PRIVACY_POLICY))
                        context.startActivity(intent)
                    },
                    title = stringResource(R.string.signup_agree_policy_title)
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Gray.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}