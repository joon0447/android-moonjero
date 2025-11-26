package studio.daily.moonjero.feature.onboarding.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.onboarding.model.OnboardingState
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingState())
    val uiState: StateFlow<OnboardingState> = _uiState.asStateFlow()

    fun onGoogleLoginResult(googleIdToken: String?) {
        if (googleIdToken.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "구글 아이디 토큰이 없습니다."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.signInWithGoogleIdToken(googleIdToken)

            result.onSuccess { authToken ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        firebaseIdToken = authToken.firebaseIdToken,
                        errorMessage = null
                    )
                }
                Log.d("OnboadingViewModel", authToken.toString())
                // TODO : 서버 로그인 호출
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        firebaseIdToken = null,
                        errorMessage = throwable.message ?: "구글 로그인 실패"
                    )
                }
            }
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}