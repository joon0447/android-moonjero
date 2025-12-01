package studio.daily.moonjero.feature.splash.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {
    var isLoggedIn by mutableStateOf<Boolean?>(null)
        private set

    init {
        checkLoginStatus()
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