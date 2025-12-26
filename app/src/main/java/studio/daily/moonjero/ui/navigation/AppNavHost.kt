package studio.daily.moonjero.ui.navigation

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.credentials.provider.Action
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import studio.daily.moonjero.MainActivity
import studio.daily.moonjero.feature.auth.view.AuthScreen
import studio.daily.moonjero.feature.email.view.EmailLinkSendScreen
import studio.daily.moonjero.feature.email.view.EmailLinkVerifyScreen
import studio.daily.moonjero.feature.email.view.EmailScreen
import studio.daily.moonjero.feature.generate.view.QuizGenerateScreen
import studio.daily.moonjero.feature.generate.view.QuizGeneratingScreen
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.home.view.HomeScreen
import studio.daily.moonjero.feature.home.viewmodel.HomeViewModel
import studio.daily.moonjero.feature.mypage.view.MyPageScreen
import studio.daily.moonjero.feature.quiz.view.generate.EssayQuizScreen
import studio.daily.moonjero.feature.quiz.view.generate.MultipleQuizScreen
import studio.daily.moonjero.feature.quiz.view.generate.OxQuizScreen
import studio.daily.moonjero.feature.quiz.view.generate.ShortQuizScreen
import studio.daily.moonjero.feature.quiz.view.record.RecordEssayScreen
import studio.daily.moonjero.feature.quiz.view.record.RecordMultipleScreen
import studio.daily.moonjero.feature.quiz.view.record.RecordOxScreen
import studio.daily.moonjero.feature.quiz.view.record.RecordShortScreen
import studio.daily.moonjero.feature.quiz.viewmodel.EssayQuizViewModel
import studio.daily.moonjero.feature.quiz.viewmodel.MultipleQuizViewModel
import studio.daily.moonjero.feature.quiz.viewmodel.OxQuizViewModel
import studio.daily.moonjero.feature.quiz.viewmodel.ShortQuizViewModel
import studio.daily.moonjero.feature.record.view.RecordQuizGenerateScreen
import studio.daily.moonjero.feature.record.view.RecordQuizGeneratingScreen
import studio.daily.moonjero.feature.record.view.RecordScreen
import studio.daily.moonjero.feature.record.view.quiz.SavedQuizScreen
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel
import studio.daily.moonjero.feature.shop.view.ShopScreen
import studio.daily.moonjero.feature.signup.view.SnsSignUpScreen
import studio.daily.moonjero.feature.splash.view.SplashScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = "splash"
) {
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
                    val context = navController.context
                    val intent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("startDestination", "home")
                    }
                    context.startActivity(intent)
                    (context as? Activity)?.finish()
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
            val backStack = navController.currentBackStack.collectAsState()
            val hasQuizGenerate = backStack.value.any { it.destination.route == "quiz_generate" }

            val quizGenerateViewModel: QuizGenerateViewModel = if (hasQuizGenerate) {
                hiltViewModel(navController.getBackStackEntry("quiz_generate"))
            } else {
                hiltViewModel()
            }

            val multipleQuizViewModel: MultipleQuizViewModel = hiltViewModel(backStackEntry)

            MultipleQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel,
                quizViewModel = multipleQuizViewModel
            )
        }

        composable("quiz/essay") { backStackEntry ->
            val backStack = navController.currentBackStack.collectAsState()
            val hasQuizGenerate = backStack.value.any { it.destination.route == "quiz_generate" }

            val quizGenerateViewModel: QuizGenerateViewModel = if (hasQuizGenerate) {
                hiltViewModel(navController.getBackStackEntry("quiz_generate"))
            } else {
                hiltViewModel()
            }
            val essayQuizViewmodel: EssayQuizViewModel = hiltViewModel(backStackEntry)

            EssayQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel,
                quizViewModel = essayQuizViewmodel
            )
        }

        composable("quiz/ox") { backStackEntry ->
            val backStack = navController.currentBackStack.collectAsState()
            val hasQuizGenerate = backStack.value.any { it.destination.route == "quiz_generate" }

            val quizGenerateViewModel: QuizGenerateViewModel = if (hasQuizGenerate) {
                hiltViewModel(navController.getBackStackEntry("quiz_generate"))
            } else {
                hiltViewModel()
            }

            val oxQuizViewModel: OxQuizViewModel = hiltViewModel(backStackEntry)
            OxQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel,
                quizViewModel = oxQuizViewModel
            )
        }

        composable("quiz/short") { backStackEntry ->
            val backStack = navController.currentBackStack.collectAsState()
            val hasQuizGenerate = backStack.value.any { it.destination.route == "quiz_generate" }

            val quizGenerateViewModel: QuizGenerateViewModel = if (hasQuizGenerate) {
                hiltViewModel(navController.getBackStackEntry("quiz_generate"))
            } else {
                hiltViewModel()
            }

            val shortQuizViewModel: ShortQuizViewModel = hiltViewModel(backStackEntry)

            ShortQuizScreen(
                navController = navController,
                viewModel = quizGenerateViewModel,
                quizViewModel = shortQuizViewModel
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
                navArgument("recordId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId") ?: return@composable

            val recordQuizGenerateViewModel: RecordQuizGenerateViewModel = hiltViewModel()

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
            val quizGenerateViewModel: RecordQuizGenerateViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }

            RecordQuizGeneratingScreen(
                navController = navController,
                quizGenerateViewModel = quizGenerateViewModel
            )
        }

        composable("record/quiz/multiple") { backStackEntry ->
            val previousEntry = navController.previousBackStackEntry

            val recordViewModel: RecordQuizGenerateViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }

            val multipleQuizViewModel: MultipleQuizViewModel = hiltViewModel(backStackEntry)

            RecordMultipleScreen(
                navController = navController,
                viewmodel = recordViewModel,
                quizViewModel = multipleQuizViewModel
            )
        }

        composable("record/quiz/ox") { backStackEntry ->
            val previousEntry = navController.previousBackStackEntry
            val recordViewModel: RecordQuizGenerateViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }

            val oxQuizViewModel: OxQuizViewModel = hiltViewModel(backStackEntry)
            RecordOxScreen(
                navController = navController,
                viewModel = recordViewModel,
                quizViewModel = oxQuizViewModel
            )
        }
        composable("record/quiz/short") { backStackEntry ->
            val previousEntry = navController.previousBackStackEntry
            val recordViewModel: RecordQuizGenerateViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }

            RecordShortScreen(
                navController = navController,
                viewModel = recordViewModel
            )
        }

        composable("record/quiz/essay") { backStackEntry ->
            val previousEntry = navController.previousBackStackEntry
            val recordViewModel: RecordQuizGenerateViewModel = if (previousEntry != null) {
                hiltViewModel(previousEntry)
            } else {
                hiltViewModel()
            }

            RecordEssayScreen(
                navController = navController,
                viewModel = recordViewModel
            )
        }

        composable(
            route = "saved_quiz/{quizId}",
            arguments = listOf(
                navArgument("quizId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getString("quizId") ?: return@composable

            SavedQuizScreen(
                navController = navController,
                quizId = quizId
            )
        }

        composable("shop") {
            ShopScreen()
        }
    }
}