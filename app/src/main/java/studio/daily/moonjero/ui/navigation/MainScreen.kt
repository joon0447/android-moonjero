package studio.daily.moonjero.ui.navigation

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import studio.daily.moonjero.feature.email.model.EmailAuthState

@Composable
fun MainScreen(
    intent: Intent? = null,
    startDestination: String = "splash"
) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(intent) {
        intent?.data?.let { uri ->
            Log.d("MainScreen", "Deep link received: $uri")

            if (FirebaseAuth.getInstance().isSignInWithEmailLink(uri.toString())) {
                Log.d("MainScreen", "Valid Firebase email link detected")

                val authData = EmailAuthState.getPendingAuth()

                if (authData != null) {
                    val (email, isNewUser) = authData
                    val emailLink = uri.toString()

                    Log.d("MainScreen", "Retrieved from EmailAuthState - Email: $email, isNewUser: $isNewUser")

                    // NavGraph가 준비될 때까지 약간 대기
                    kotlinx.coroutines.delay(100)

                    navController.navigate("email_link_verify/$email/$isNewUser?link=${Uri.encode(emailLink)}")
                    EmailAuthState.clear()
                } else {
                    Log.e("MainScreen", "No pending auth data found in EmailAuthState")
                    // 이메일 화면으로 돌아가기
                    kotlinx.coroutines.delay(100)
                    navController.navigate("email") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if(shouldShowBottomBar(currentRoute)) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("home") {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        AppNavHost(
            navController = navController
        )
    }
}