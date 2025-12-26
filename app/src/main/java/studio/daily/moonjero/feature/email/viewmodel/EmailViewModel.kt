package studio.daily.moonjero.feature.email.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.email.model.EmailUiState
import javax.inject.Inject

@HiltViewModel
class EmailViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmailUiState())
    val uiState: StateFlow<EmailUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = newEmail,
                errorMessage = null,
                isEmailValid =  validateEmail(newEmail)
            )
        }
    }

    private fun validateEmail(email: String): Boolean {
        if (email.isEmpty()) return false
        val emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+"
        return email.matches(emailPattern.toRegex())
    }

    fun onNextButtonClick() {
        val email = _uiState.value.email
        if(!validateEmail(email)){
            _uiState.update { it.copy(errorMessage = "올바른 이메일 형식이 아닙니다.") }
            return
        }
        checkEmail(email)
    }

    private fun checkEmail(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            authRepository.checkEmailExists(email)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            shouldNavigateToSignUp = !response.isRegistered,
                            shouldNavigateToHome = response.isRegistered
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "오류가 발생했습니다."
                        )
                    }
                }
        }
    }

    fun onNavigationHandled() {
        _uiState.update {
            it.copy(
                shouldNavigateToHome = false,
                shouldNavigateToSignUp = false
            )
        }
    }

    fun setLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading)}
    }

    fun setError(message: String?) {
        _uiState.update { it.copy(errorMessage = message)}
    }
}