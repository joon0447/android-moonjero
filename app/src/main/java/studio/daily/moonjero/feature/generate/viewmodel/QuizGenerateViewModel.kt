package studio.daily.moonjero.feature.generate.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.feature.generate.GenerateQuiz
import studio.daily.moonjero.feature.generate.QuizOptions
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.feature.generate.model.QuizGenerateUiState
import studio.daily.moonjero.feature.home.model.FileInfo
import javax.inject.Inject

@HiltViewModel
class QuizGenerateViewModel @Inject constructor(
    private val generate: GenerateQuiz,
    private val userRepository: UserRepository,
    private val adManager: AdManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizGenerateUiState())
    val uiState: StateFlow<QuizGenerateUiState> = _uiState.asStateFlow()

    val multipleQuizData = generate.multipleQuizData
    val oxQuizData = generate.oxQuizData
    val shortQuizData = generate.shortQuizData
    val essayQuizData = generate.essayQuizData

    init {
        adManager.loadRewardedAd()
    }

    val userMembership: StateFlow<String> = userRepository.getUserMembership()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "free"
        )

    fun setFileInfo(fileInfo: FileInfo?) {
        _uiState.update {
            it.copy(fileInfo = fileInfo)
        }
    }

    fun nextPage() {
        _uiState.update {
            if (it.currentPage < 2) {
                it.copy(currentPage = it.currentPage + 1)
            } else {
                it
            }
        }
    }

    fun previousPage() {
        _uiState.update {
            if (it.currentPage > 0) {
                it.copy(currentPage = it.currentPage - 1)
            } else {
                it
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

    fun setMaxQuestionToBoost() {
        _uiState.update {
            it.copy(isAdBoostUsed = true)
        }
    }

    fun showGenerateGuide() {
        _uiState.update {
            it.copy(generateGuide = true)
        }
    }

    fun hideGenerateGuide() {
        _uiState.update {
            it.copy(generateGuide = false)
        }
    }

    fun decreaseCredit() {
        viewModelScope.launch {
            userRepository.decreaseTotalCredit()
                .onSuccess {
                    Log.d("QuizGenerateViewModel", "크레딧 차감 완료")
                }
                .onFailure { error ->
                    Log.e("QuizGenerateViewModel", "크레딧 차감 실패: ${error.message}")
                }
        }
    }

    fun startGenerating(extractedText: String) {
        if(!_uiState.value.isGenerating) {
            generateQuiz(extractedText)
        }
    }

    private fun generateQuiz(extractedText: String) {
        val state = uiState.value
        val options = QuizOptions(
            type = state.questionType,
            difficulty = state.difficulty,
            limit = state.maxQuestion,
            fileName = state.fileInfo?.name,
            pageCount = state.fileInfo?.pageCount
        )
        _uiState.update { it.copy(isGenerating = true, isSuccess = false, error = null) }
        generate.launchIn(viewModelScope, extractedText, options) { error ->
            _uiState.update { it.copy(isGenerating = false, isSuccess = error == null, error = error) }
        }
    }

    val isAdReady: StateFlow<Boolean> = flow {
        while(true) {
            emit(adManager.isAdReady())
            delay(1000)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        false
    )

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
            onUserEarnedReward = {
                Log.d("QuizGenerateViewModel", "광고 시청 완료, 최대 문제 수가 30문제로 설정됩니다.")
                setMaxQuestions(30)
                setMaxQuestionToBoost()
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

    //오늘의 광고 시청 횟수 기록
    fun recordAdWatch(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val canWatchResult = userRepository.canWatchAd()
            if(canWatchResult.isFailure) {
                onFailure(canWatchResult.exceptionOrNull()?.message ?: "알 수 없는 오류")
                return@launch
            }

            val (canWatch, message) = canWatchResult.getOrNull() ?: Pair(false, "확인 실패")

            if(!canWatch) {
                onFailure(message)
                return@launch
            }

            val result = userRepository.recordAd()
            if(result.isSuccess) {
                onSuccess()
            } else {
                onFailure(result.exceptionOrNull()?.message ?: "알 수 없는 오류")
            }
        }
    }
}
