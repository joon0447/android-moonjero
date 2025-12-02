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
import studio.daily.moonjero.feature.email.model.EmailAuthState
import studio.daily.moonjero.feature.email.model.EmailLinkSendUiState
import javax.inject.Inject

@HiltViewModel
class EmailLinkSendViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val email: String = savedStateHandle.get<String>("email") ?: ""
    private val isNewUser: Boolean = savedStateHandle.get<Boolean>("isNewUser") ?: false

    private val _uiState = MutableStateFlow(EmailLinkSendUiState())
    val uiState: StateFlow<EmailLinkSendUiState> = _uiState.asStateFlow()

    init {
        sendEmailLink()
    }

    private fun sendEmailLink() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            EmailAuthState.setPendingAuth(email, isNewUser)

            authRepository.sendSignInLinkToEmail(email, isNewUser)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            email = email,
                            emailSent = true
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "이메일 전송에 실패했습니다."
                        )
                    }
                }
        }
    }

    fun resendEmail() {
        sendEmailLink()
    }
}