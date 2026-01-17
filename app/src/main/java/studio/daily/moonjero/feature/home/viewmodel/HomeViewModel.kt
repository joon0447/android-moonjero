package studio.daily.moonjero.feature.home.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.play.integrity.internal.ac
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.feature.home.model.FileInfo
import studio.daily.moonjero.feature.home.model.HomeUiState
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    private val userRepository: UserRepository,
    private val adManager: AdManager
) : ViewModel() {

    private val TAG = "HomeViewModel"
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val userMembership: StateFlow<String> = userRepository.getUserMembership()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "free"
        )

    fun getMaxPagesForMembership(membership: String): Int {
        val credit = _uiState.value.credit
        val effectiveMembership = if(membership.lowercase() in listOf("lite", "plus", "pro") && credit <= 0) {
            "free"
        } else membership

        return when(effectiveMembership.lowercase()) {
            "free" -> 30
            "lite" -> 50
            "plus" -> 80
            "pro" -> 100
            else -> 30
        }
    }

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

    fun checkAndShowRewardedAd(
        activity: Activity,
        onAdWatched: () -> Unit,
        onAdFailed: () -> Unit,
        onCantWatch: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = canWatchAd()
            result.onSuccess { (canWatch, message) ->
                if(canWatch) {
                    showRewardedAd(
                        activity = activity,
                        onAdWatched = onAdWatched,
                        onAdFailed = onAdFailed
                    )
                } else {
                    onCantWatch(message)
                }
            }.onFailure { error ->
                onCantWatch(error.message ?: "오류가 발생했습니다.")
            }
        }
    }
    fun showRewardedAd(
        activity: Activity,
        onAdWatched: () -> Unit,
        onAdFailed: () -> Unit
    ) {
        adManager.showRewardedAd(
            activity = activity,
            onUserEarnedReward = { amount ->
                Log.d("HomeViewModel", "User watched ad, reward: $amount")
                onAdWatched()
            },
            onAdDismissed = {
                Log.d("HomeViewModel", "Ad dismissed, loading next ad")
                adManager.loadRewardedAd()
            },
            onAdNotReady = {
                Log.w("HomeViewModel", "Ad not ready")
                onAdFailed()
                adManager.loadRewardedAd()
            }
        )
    }

    fun loadRewardedAd(
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (String) -> Unit = {}
    ) = adManager.loadRewardedAd(
        onAdLoaded = onAdLoaded,
        onAdFailedToLoad = onAdFailedToLoad
    )

    suspend fun canWatchAd(): Result<Pair<Boolean, String>> {
        return userRepository.canWatchAdForCredit()
    }

    fun earnAdCredit() {
        viewModelScope.launch {
            val result = userRepository.recordAdCreditEarned()
            if(result.isSuccess) {
                Log.d(TAG, "광고 크레딧이 지급되었습니다.")
            } else {
                Log.e(TAG, "광고 크레딧 지급 중 오류가 발생했습니다 : ${result.exceptionOrNull()}")
            }
        }
    }

    fun onFileSelected(fileInfo: FileInfo?) {
        _uiState.update {
            it.copy(selectedFile = fileInfo)
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    fun setError(message: String) {
        _uiState.update {
            it.copy(error = message)
        }
    }
}