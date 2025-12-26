package studio.daily.moonjero.feature.splash.view

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.play.integrity.internal.ac
import studio.daily.moonjero.R
import studio.daily.moonjero.core.update.UpdateDialog
import studio.daily.moonjero.feature.splash.view.component.SplashHeader
import studio.daily.moonjero.feature.splash.viewmodel.SplashViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary


@Composable
fun SplashScreen(
    navController: NavHostController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val isLoggedIn = viewModel.isLoggedIn
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(Unit) {
        activity?.let {
            viewModel.checkUpdate(activity)
        }
    }
    LaunchedEffect(isLoggedIn, viewModel.showUpdateDialog) {
        if(viewModel.showUpdateDialog) return@LaunchedEffect
        when (isLoggedIn) {
            true -> {
                Log.d("SplashScreen", "로그인 됨")
                navController.navigate("home") {
                    popUpTo(0) { inclusive = true }
                }
            }

            false -> {
                Log.d("SplashScreen", "로그인 안됨")
                navController.navigate("auth") {
                    popUpTo(0) { inclusive = true }
                }
            }

            null -> {}
        }
    }

    if(viewModel.showUpdateDialog) {
        UpdateDialog(
            onUpdateClick = { viewModel.onUpdateClick() },
            onDismiss = { viewModel.onUpdateDismiss() }
        )
    }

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
    }
}