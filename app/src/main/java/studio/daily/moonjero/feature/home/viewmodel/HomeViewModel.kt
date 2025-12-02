package studio.daily.moonjero.feature.home.viewmodel

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.data.UserRepository
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.home.model.HomeUiState
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadUserInfo()
        observeUserCredit()
    }

    private fun loadUserInfo() {
        val currentUser = authRepository.getCurrentUser()
        _uiState.update {
            it.copy(
                userEmail = currentUser?.email ?: "로그인 정보 없음",
                isLoggedIn = currentUser != null
            )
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
}