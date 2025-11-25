package studio.daily.moonjero.feature.onboarding.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import studio.daily.moonjero.feature.splash.view.component.Divider
import studio.daily.moonjero.feature.splash.view.component.EmailLogin
import studio.daily.moonjero.feature.splash.view.component.GoogleLogin
import studio.daily.moonjero.feature.splash.view.component.KakaoLogin
import studio.daily.moonjero.feature.splash.view.component.NaverLogin
import studio.daily.moonjero.feature.splash.view.component.SplashHeader
import java.nio.file.WatchEvent


@Preview
@Composable
fun OnboardingScreen() {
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
            GoogleLogin()
            KakaoLogin()
            NaverLogin()
            Divider()
            EmailLogin()
        }
    }
}