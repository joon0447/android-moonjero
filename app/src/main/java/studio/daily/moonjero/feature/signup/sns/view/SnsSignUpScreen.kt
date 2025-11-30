package studio.daily.moonjero.feature.signup.sns.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import studio.daily.moonjero.R
import studio.daily.moonjero.feature.signup.sns.view.component.AgreementBottomBar
import studio.daily.moonjero.feature.signup.sns.view.component.AgreementCheckBox
import studio.daily.moonjero.feature.signup.sns.view.component.AllAgreementCheckBox
import studio.daily.moonjero.feature.signup.sns.view.component.SnsSignUpTobBar
import studio.daily.moonjero.feature.signup.sns.viewmodel.SnsSignUpViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard

@Preview
@Composable
fun SnsSignUpScreen(
    viewModel: SnsSignUpViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            SnsSignUpTobBar(onBackClick = onBackClick)
        },
        bottomBar = {
            AgreementBottomBar(
                enabled = uiState.allAgreed,
                onClick = {
                    if(uiState.allAgreed) {
                        onNextClick()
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
                title = stringResource(R.string.signup_agree_terms_title))
            AgreementCheckBox(
                isChecked = uiState.policyAgreed,
                onCheckedChange = viewModel::onPolicyAgreementChanged,
                title = stringResource(R.string.signup_agree_policy_title))
        }
    }
}