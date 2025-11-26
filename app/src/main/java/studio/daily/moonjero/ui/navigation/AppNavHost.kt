package studio.daily.moonjero.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import studio.daily.moonjero.feature.onboarding.view.OnboardingScreen
import studio.daily.moonjero.feature.signup.sns.view.SnsSignUpScreen
import studio.daily.moonjero.feature.splash.view.SplashScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("onboarding") { OnboardingScreen(navController) }
        composable("signup_sns") { SnsSignUpScreen(onBackClick = {navController.popBackStack()}) }
    }
}