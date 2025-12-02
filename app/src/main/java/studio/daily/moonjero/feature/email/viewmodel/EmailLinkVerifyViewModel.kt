package studio.daily.moonjero.feature.email.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.email.model.EmailLinkVerifyUiState
import javax.inject.Inject

@HiltViewModel
class EmailLinkVerifyViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val email: String = savedStateHandle.get<String>("email") ?: ""
    private val isNewUser: Boolean = savedStateHandle.get<Boolean>("isNewUser") ?: false
    private val emailLink: String = savedStateHandle.get<String>("link") ?: ""

    private val _uiState = MutableStateFlow(EmailLinkVerifyUiState())
    val uiState: StateFlow<EmailLinkVerifyUiState> = _uiState.asStateFlow()

    init {
        verifyAndSignIn()
    }

    private fun verifyAndSignIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            if (!authRepository.isSignInWithEmailLink(emailLink)) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "유효하지 않은 로그인 링크입니다."
                    )
                }
                return@launch
            }

            authRepository.signInWithEmailLink(email, emailLink)
                .onSuccess { authToken ->
                    if (isNewUser) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                shouldNavigateToTerms = true,
                                uid = authToken.uid
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                shouldNavigateToHome = true
                            )
                        }
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "로그인에 실패했습니다."
                        )
                    }
                }
        }
    }

    fun onNavigationHandled() {
        _uiState.update {
            it.copy(
                shouldNavigateToHome = false,
                shouldNavigateToTerms = false
            )
        }
    }

}