package studio.daily.moonjero.feature.signup.sns.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.core.network.auth.model.AuthProvider
import studio.daily.moonjero.feature.signup.sns.model.SnsSIgnUpState
import javax.inject.Inject

@HiltViewModel
class SnsSignUpViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SnsSIgnUpState())
    val uiState: StateFlow<SnsSIgnUpState> = _uiState.asStateFlow()

    fun onAllAgreementChanged(isChecked: Boolean) {
        _uiState.update {
            it.copy(
                allAgreed = isChecked,
                termsAgreed = isChecked,
                policyAgreed = isChecked
            )
        }
    }

    fun onTermsAgreementChanged(isChecked: Boolean) {
        _uiState.update { state ->
            val newTermsAgreed = isChecked
            val newAllAgreed = newTermsAgreed && state.policyAgreed
            state.copy(
                termsAgreed = newTermsAgreed,
                allAgreed = newAllAgreed
            )
        }
    }

    fun onPolicyAgreementChanged(isChecked: Boolean) {
        _uiState.update { state ->
            val newPolicyAgreed = isChecked
            val newAllAgreed = state.termsAgreed && newPolicyAgreed
            state.copy(
                policyAgreed = newPolicyAgreed,
                allAgreed = newAllAgreed
            )
        }
    }

    fun signUp(
        uid: String,
        termsAgreed: Boolean,
        privacyPolicyAgreed: Boolean,
        provider: AuthProvider
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            authRepository.signUp(
                uid = uid,
                termsAgreed = termsAgreed,
                privacyPolicyAgreed = privacyPolicyAgreed,
                provider = provider
            ).fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSignUpSuccess = true,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    val errorMessage = when {
                        exception.message?.contains("400") == true ->
                            "약관에 동의해주세요."

                        exception.message?.contains("409") == true ->
                            "이미 가입된 사용자입니다."

                        exception.message?.contains("500") == true ->
                            "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."

                        else ->
                            exception.message ?: "회원가입 중 오류가 발생했습니다."
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = errorMessage
                        )
                    }
                }
            )
        }
    }

    fun resetSignUpSuccess() {
        _uiState.update { it.copy(isSignUpSuccess = false) }
    }
}