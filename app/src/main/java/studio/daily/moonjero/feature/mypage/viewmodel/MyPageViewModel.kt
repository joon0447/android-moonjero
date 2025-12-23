package studio.daily.moonjero.feature.mypage.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.mypage.model.MyPageUiState
import javax.inject.Inject

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyPageUiState())
    val uiState: StateFlow<MyPageUiState> = _uiState.asStateFlow()

    init {
        loadUserEmail()
        observeUserCredit()
    }

    val userMembership: StateFlow<String> = userRepository.getUserMembership()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "free"
        )

    private fun loadUserEmail() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            _uiState.update {
                it.copy(userEmail = user?.email ?: "")
            }
        }
    }

    private fun observeUserCredit() {
        viewModelScope.launch {
            userRepository.getUserCredit()
                .collect { credit ->
                    _uiState.update {
                        it.copy(credit = credit)
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
                _uiState.update {
                    it.copy(isLoggedOut = true)
                }
            } catch (e: Exception) {
                Log.e("PageViewModel", "Logout failed", e)
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = authRepository.deleteAccount()

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isAccountDeleted = true
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
                Log.e("MyPageViewModel", "error : ${error.message}", error)
            }
        }
    }
}