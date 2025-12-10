package studio.daily.moonjero.feature.record.viewmodel

import android.app.Activity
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
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository
import studio.daily.moonjero.core.user.UserRepository
import studio.daily.moonjero.feature.record.model.RecordQuizGenerateUiState
import javax.inject.Inject

@HiltViewModel
class RecordQuizGenerateViewModel @Inject constructor(
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
    private val adManager: AdManager,
    private val extractionRecordDataStore: ExtractionRecordDataStore
): ViewModel() {

    private val _uiState = MutableStateFlow(RecordQuizGenerateUiState())
    val uiState: StateFlow<RecordQuizGenerateUiState> = _uiState.asStateFlow()

    init {
        adManager.loadRewardedAd()
    }

    val userMembership: StateFlow<String> = userRepository.getUserMembership()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "free"
        )

    val userCredit: StateFlow<Int> = userRepository.getUserCredit()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )
    fun loadRecordInfo(recordId: String) {
        viewModelScope.launch {
            try {
                val record = extractionRecordDataStore.getRecordById(recordId)
                if(record != null) {
                    _uiState.update { it.copy(record = record, error = null) }
                } else {
                    _uiState.update { it.copy(error = "파일을 찾을 수 없습니다.") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "파일 정보를 불러올 수 없습니다: ${e.message}") }
            }
        }
    }
    fun previousPage() {
        _uiState.update {
            if(it.currentPage > 0) {
                it.copy(currentPage = it.currentPage - 1)
            } else {
                it
            }
        }
    }

    fun nextPage() {
        _uiState.update {
            if(it.currentPage < 2) {
                it.copy(currentPage = it.currentPage + 1)
            } else {
                it
            }
        }
    }

    fun decreaseCredit() {
        viewModelScope.launch {
            userRepository.decreaseCredit()
                .onSuccess {
                    Log.d("RecordQuizGenerateViewModel", "크레딧 차감 완료")
                }
                .onFailure { error ->
                    Log.e("RecordQUizGenerateViewModel", "크레딧 차감 실패: ${error.message}")
                }
        }
    }

    fun setQuestionType(type: String) {
        _uiState.update {
            it.copy(questionType = type)
        }
    }

    fun setDifficulty(difficulty: String) {
        _uiState.update {
            it.copy(difficulty = difficulty)
        }
    }

    fun setMaxQuestions(count: Int) {
        _uiState.update {
            it.copy(maxQuestion = count)
        }
    }

    fun loadAd() {
        adManager.loadRewardedAd(
            onAdLoaded = {
                Log.d("QuizGenerateViewModel", "Ad loaded successfully")
            },
            onAdFailedToLoad = { error ->
                Log.e("QuizGenerateViewModel", "Failed to load ad : $error")
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onAdWatched: () -> Unit,
        onAdFailed: () -> Unit
    ) {
        adManager.showRewardedAd(
            activity = activity,
            onUserEarnedReward = { amount ->
                Log.d("QuizGenerateViewModel", "User watched ad, reward: $amount")
                onAdWatched()
            },
            onAdDismissed = {
                Log.d("QuizGenerateViewModel", "Ad dismissed, loading next ad")
                adManager.loadRewardedAd()
            },
            onAdNotReady = {
                Log.w("QuizGenerateViewModel", "Ad not ready")
                onAdFailed()
                adManager.loadRewardedAd()
            }
        )
    }
}