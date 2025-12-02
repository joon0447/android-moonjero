package studio.daily.moonjero

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import studio.daily.moonjero.feature.email.model.EmailAuthState
import studio.daily.moonjero.ui.navigation.AppNavHost
import studio.daily.moonjero.ui.theme.MoonjeroTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoonjeroTheme {
                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    handleDeepLink(intent, navController)
                }
                AppNavHost(navController = navController)
            }
        }
    }

    //딥링크
    //앱이 이미 실행중일 때 Intent를 받는 경우
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        // Navigation Controller를 가져와서 딥링크 처리
        // (Compose에서는 약간 복잡하므로, 임시로 재시작)
        recreate()
    }

    private fun handleDeepLink(intent: Intent?, navController: NavHostController) {
        intent?.data?.let { uri ->
            Log.d("MainActivity", "Deep link received: $uri")

            // Firebase 이메일 링크인지 확인
            if (FirebaseAuth.getInstance().isSignInWithEmailLink(uri.toString())) {
                Log.d("MainActivity", "Valid Firebase email link detected")

                // EmailAuthState에서 저장된 정보 가져오기
                val authData = EmailAuthState.getPendingAuth()

                if (authData != null) {
                    val (email, isNewUser) = authData
                    val emailLink = uri.toString()

                    Log.d("MainActivity", "Retrieved from EmailAuthState - Email: $email, isNewUser: $isNewUser")

                    // 이메일 링크 검증 화면으로 이동
                    navController.navigate("email_link_verify/$email/$isNewUser?link=${Uri.encode(emailLink)}")

                    // 사용 후 클리어
                    EmailAuthState.clear()
                } else {
                    Log.e("MainActivity", "No pending auth data found in EmailAuthState")
                    // 에러 처리: 이메일 화면으로 돌아가기
                    navController.navigate("email") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }
}