package studio.daily.moonjero.feature.splash.viewmodel

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.play.integrity.internal.ac
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.core.update.UpdateManager
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    val updateManager: UpdateManager
) : ViewModel() {
    var isLoggedIn by mutableStateOf<Boolean?>(null)
        private set

    var showUpdateDialog by mutableStateOf(false)
        private set

    init {
        checkLoginStatus()
    }

    fun checkUpdate(activity: Activity) {
        updateManager.checkForUpdate(
            activity = activity,
            onUpdateAvailable = {
                showUpdateDialog = true
            },
            onNoUpdate = {}
        )
    }

    fun onUpdateClick() {
        updateManager.openPlayStore()
        showUpdateDialog = false
    }

    fun onUpdateDismiss() {
        showUpdateDialog = false
    }
    private fun checkLoginStatus() {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()

            if(currentUser == null) {
                isLoggedIn = false
                return@launch
            }

            authRepository.checkUserExists(currentUser.uid)
                .onSuccess { response ->
                    isLoggedIn = response.isRegistered
                }
                .onFailure {
                    isLoggedIn = false
                }
        }
    }
}