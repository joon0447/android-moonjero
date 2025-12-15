package studio.daily.moonjero.feature.auth.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.model.kakao.KakaoLoginRequest
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.core.network.auth.service.ApiService
import studio.daily.moonjero.feature.auth.manager.KakaoAuthManager
import studio.daily.moonjero.feature.auth.model.AuthUiState
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    private val kakaoAuthManager: KakaoAuthManager,
    private val authApiService: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onNavigatedToSignUp() {
        _uiState.update { it.copy(shouldNavigateToSignUp = false) }
    }

    fun onNavigatedToHome() {
        _uiState.update { it.copy(shouldNavigateToHome = false) }
    }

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
                        errorMessage = null,
                        uid = authToken.uid,

                    )
                }
                checkUserExist(authToken.uid)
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

    fun loginWithKakao(activity: Activity) {
        Log.d("AuthViewModel", "카카오 로그인 시작")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null)}

            try{
                val accessToken = kakaoAuthManager.loginWithKakao(activity)

                Log.d("AuthViewModel", "카카오 액세스 토큰 : $accessToken")

                val kakaoUserInfo = kakaoAuthManager.getKakaoUserInfo()
                Log.d("AuthViewModel", "카카오 ID : ${kakaoUserInfo.id}")
                Log.d("AuthViewModel", "카카오 이메일 : ${kakaoUserInfo.email}")

                val response = authApiService.loginWithKakao(
                    KakaoLoginRequest(
                        kakaoId = kakaoUserInfo.id,
                        accessToken = accessToken,
                        email = kakaoUserInfo.email
                    )
                )
                Log.d("AuthViewModel", "========================================")
                Log.d("AuthViewModel", "백엔드 응답 받음")
                Log.d("AuthViewModel", "customToken: ${response.customToken.take(20)}...")
                Log.d("AuthViewModel", "isRegistered: ${response.isRegistered}")
                Log.d("AuthViewModel", "isRegistered 타입: ${response.isRegistered::class.java.simpleName}")
                Log.d("AuthViewModel", "응답 객체: $response")
                Log.d("AuthViewModel", "========================================")

                if (response.isRegistered) {
                    Log.d("AuthViewModel", "✅ 조건 체크: 등록된 사용자")
                } else {
                    Log.d("AuthViewModel", "⚠️ 조건 체크: 미등록 사용자")
                }

                val firebaseUid = authRepository.loginWithCustomToken(response.customToken)
                Log.d("AuthViewModel", "✅ Firebase UID: $firebaseUid")


                _uiState.update {
                    it.copy(
                        isLoading = false,
                        uid = firebaseUid,
                        isRegistered = response.isRegistered,
                        errorMessage = null,
                        shouldNavigateToSignUp = !response.isRegistered,
                        shouldNavigateToHome = response.isRegistered
                    )
                }

                Log.d("AuthViewModel", "✅ 카카오 로그인 완료!")
            } catch (e: Exception) {
                Log.e("AuthViewModel", "실패", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "카카오 로그인에 실패했습니다."
                    )
                }
            }
        }
    }

    private fun checkUserExist(
        uid: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.loginWithFirebaseToken(uid)

            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegistered = response.isRegistered,
                        uid = response.uid,
                        errorMessage = null,
                        shouldNavigateToSignUp = !response.isRegistered,
                        shouldNavigateToHome = response.isRegistered
                    )
                }
                if(!response.isRegistered) {
                    _uiState.update { it.copy(shouldNavigateToSignUp = true) }
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "서버 로그인 실패"
                    )
                }
                Log.d("OnboardingViewModel", e.toString())
            }
        }
    }
}