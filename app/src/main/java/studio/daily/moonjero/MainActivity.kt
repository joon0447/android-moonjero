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
import studio.daily.moonjero.ui.navigation.MainScreen
import studio.daily.moonjero.ui.theme.MoonjeroTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val startDestination = intent.getStringExtra("startDestination") ?: "splash"

        setContent {
            MoonjeroTheme {
                MainScreen(intent = intent,
                    startDestination = startDestination)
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
}