package studio.daily.moonjero.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import studio.daily.moonjero.feature.auth.view.AuthScreen
import studio.daily.moonjero.feature.email.view.EmailLinkSendScreen
import studio.daily.moonjero.feature.email.view.EmailLinkVerifyScreen
import studio.daily.moonjero.feature.email.view.EmailScreen
import studio.daily.moonjero.feature.generate.view.QuizGenerateScreen
import studio.daily.moonjero.feature.generate.view.QuizGeneratingScreen
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.generate.viewmodel.TextExtractionViewModel
import studio.daily.moonjero.feature.home.view.HomeScreen
import studio.daily.moonjero.feature.home.viewmodel.HomeViewModel
import studio.daily.moonjero.feature.mypage.view.MyPageScreen
import studio.daily.moonjero.feature.quiz.view.EssayQuizScreen
import studio.daily.moonjero.feature.quiz.view.MultipleQuizScreen
import studio.daily.moonjero.feature.quiz.view.OxQuizScreen
import studio.daily.moonjero.feature.quiz.view.ShortQuizScreen
import studio.daily.moonjero.feature.record.view.RecordQuizGenerateScreen
import studio.daily.moonjero.feature.record.view.RecordQuizGeneratingScreen
import studio.daily.moonjero.feature.record.view.RecordScreen
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel
import studio.daily.moonjero.feature.signup.view.SnsSignUpScreen
import studio.daily.moonjero.feature.splash.view.SplashScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController,
        startDestination = "splash",
        enterTransition = { fadeIn(animationSpec = tween(0)) },
        exitTransition = { fadeOut(animationSpec = tween(0)) }
    ) {
        composable("splash") { SplashScreen(navController) }
        composable("auth") { AuthScreen(navController) }
        composable("signup_sns") {
            SnsSignUpScreen(
                onBackClick = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("email") {
            EmailScreen(
                navController
            )
        }
        composable(
            route = "email_link_send/{email}/{isNewUser}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("isNewUser") { type = NavType.BoolType }
            )
        ) {
            EmailLinkSendScreen()
        }
        composable(
            route = "email_link_verify/{email}/{isNewUser}?link={link}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("isNewUser") { type = NavType.BoolType },
                navArgument("link") { type = NavType.StringType }
            )
        ) {
            EmailLinkVerifyScreen(navController)
        }
        composable("home") {
            HomeScreen(
                navController = navController
            )
        }
        composable("mypage") { MyPageScreen(navController) }
        composable("quiz_generate") {
            val parentEntry = remember(it) {
                navController.getBackStackEntry("home")
            }
            val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
            val fileInfo = homeViewModel.uiState.collectAsState().value.selectedFile
            QuizGenerateScreen(
                navController = navController,
                fileInfo = fileInfo
            )
        }

        composable("quiz_generating") { backStackEntry ->
            val quizGenerateEntry = remember(backStackEntry) {
                navController.getBackStackEntry("quiz_generate")
            }
            val quizGenerateViewModel: QuizGenerateViewModel = hiltViewModel(quizGenerateEntry)
            QuizGeneratingScreen(
                navController = navController,
                quizGenerateViewModel = quizGenerateViewModel
            )
        }

        composable("quiz/multiple") { backStackEntry ->
//            val quizGenerateEntry = remember(backStackEntry) {
//                navController.getBackStackEntry("quiz_generate")
//            }
            val quizGenerateViewModel: QuizGenerateViewModel = hiltViewModel()
            MultipleQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel
            )
        }

        composable("quiz/essay") { backStackEntry ->
            val quizGenerateEntry = remember(backStackEntry) {
                navController.getBackStackEntry("quiz_generate")
            }
            val quizGenerateViewModel: QuizGenerateViewModel = hiltViewModel(quizGenerateEntry)
            EssayQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel
            )
        }

        composable("quiz/ox") { backStackEntry ->
            val quizGenerateEntry = remember(backStackEntry) {
                navController.getBackStackEntry("quiz_generate")
            }
            val quizGenerateViewModel: QuizGenerateViewModel = hiltViewModel(quizGenerateEntry)

            OxQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel
            )
        }

        composable("quiz/short") { backStackEntry ->
            val quizGenerateEntry = remember(backStackEntry) {
                navController.getBackStackEntry("quiz_generate")
            }
            val quizGenerateViewModel: QuizGenerateViewModel = hiltViewModel(quizGenerateEntry)

            ShortQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel
            )
        }

        composable("record") {
            RecordScreen(
                navController = navController
            )
        }

        composable(
            route = "record_quiz_generate/{recordId}",
            arguments = listOf(
                navArgument("recordId") { type = NavType.StringType}
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId") ?: return@composable

            val recordQuizGenerateViewModel : RecordQuizGenerateViewModel = hiltViewModel()

            LaunchedEffect(recordId) {
                recordQuizGenerateViewModel.loadRecordInfo(recordId)
            }

            RecordQuizGenerateScreen(
                navController = navController,
                viewModel = recordQuizGenerateViewModel
            )
        }

        composable("record_quiz_generating") { backStackEntry ->
            val previousEntry = navController.previousBackStackEntry
            val quizGenerateViewModel : RecordQuizGenerateViewModel = if(previousEntry != null) {
                hiltViewModel(previousEntry)
            } else{
                hiltViewModel()
            }

            RecordQuizGeneratingScreen(
                navController = navController,
                quizGenerateViewModel = quizGenerateViewModel
            )
        }
    }
}