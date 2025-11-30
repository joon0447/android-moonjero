package studio.daily.moonjero.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import studio.daily.moonjero.feature.auth.view.AuthScreen
import studio.daily.moonjero.feature.home.view.HomeScreen
import studio.daily.moonjero.feature.signup.sns.view.SnsSignUpScreen
import studio.daily.moonjero.feature.splash.view.SplashScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("onboarding") { AuthScreen(navController) }
        composable("signup_sns") {
            SnsSignUpScreen(
                onBackClick = {navController.popBackStack()},
                onSignUpSuccess = {
                    navController.navigate("home") {
                        popUpTo(0) {inclusive = true}
                    }
                }
            ) }
        composable("home") { HomeScreen() }
    }
}