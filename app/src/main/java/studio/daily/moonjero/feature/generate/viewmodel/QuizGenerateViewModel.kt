package studio.daily.moonjero.feature.generate.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.play.integrity.internal.ac
import com.google.api.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository
import studio.daily.moonjero.core.network.text.repository.TextExtractionRepository
import studio.daily.moonjero.core.user.UserRepository
import studio.daily.moonjero.feature.generate.model.QuizGenerateUiState
import studio.daily.moonjero.feature.home.model.FileInfo
import javax.inject.Inject
import kotlin.io.path.createTempFile

@HiltViewModel
class QuizGenerateViewModel @Inject constructor(
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
    private val adManager: AdManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizGenerateUiState())
    val uiState: StateFlow<QuizGenerateUiState> = _uiState.asStateFlow()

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

    fun startGenerating() {
        if(!_uiState.value.isGenerating) {
            generateQuiz()
        }
    }

    fun generateQuiz() {
        val fileInfo = _uiState.value.fileInfo ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }

//            try {
//
//                _uiState.update {
//                    it.copy(
//                        isGenerating = false,
//                        isSuccess = true
//                    )
//                }
//            } catch (e: Exception) {
//                _uiState.update {
//                    it.copy(
//                        isGenerating = false,
//                        error = e.message ?: "퀴즈 생성 실패"
//                    )
//                }
//            }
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