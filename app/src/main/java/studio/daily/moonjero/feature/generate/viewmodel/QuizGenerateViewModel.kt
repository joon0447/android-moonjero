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
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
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
    private val adManager: AdManager,
    private val extractionRecordDataStore: ExtractionRecordDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizGenerateUiState())
    val uiState: StateFlow<QuizGenerateUiState> = _uiState.asStateFlow()

    private val _recordInfo = MutableStateFlow<ExtractionRecord?>(null)
    val recordInfo: StateFlow<ExtractionRecord?> = _recordInfo.asStateFlow()

    // 생성된 퀴즈 데이터 저장
    private val _multipleQuizData = MutableStateFlow<MultipleQuizResponse?>(null)
    val multipleQuizData: StateFlow<MultipleQuizResponse?> = _multipleQuizData.asStateFlow()

    private val _oxQuizData = MutableStateFlow<OxQuizResponse?>(null)
    val oxQuizData: StateFlow<OxQuizResponse?> = _oxQuizData.asStateFlow()

    private val _shortQuizData = MutableStateFlow<ShortQuizResponse?>(null)
    val shortQuizData: StateFlow<ShortQuizResponse?> = _shortQuizData.asStateFlow()

    private val _essayQuizData = MutableStateFlow<EssayResponse?>(null)
    val essayQuizData: StateFlow<EssayResponse?> = _essayQuizData.asStateFlow()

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

    fun decreaseCredit() {
        viewModelScope.launch {
            userRepository.decreaseCredit()
                .onSuccess {
                    Log.d("QuizGenerateViewModel", "크레딧 차감 완료")
                }
                .onFailure { error ->
                    Log.e("QuizGenerateViewModel", "크레딧 차감 실패: ${error.message}}")
                }
        }
    }

    fun startGenerating(extractedText: String) {
        if(!_uiState.value.isGenerating) {
            generateQuiz(extractedText)
        }
    }

    fun generateQuiz(extractedText: String) {
        Log.d("QuizGenerateViewModel", "생성 시작")
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }

            try {
                val difficultyPrompt = Constants.QuizConstants.DIFFICULTY_DESCRIPTIONS[uiState.value.difficulty]
                    ?: "응용 문제와 중간 수준의 사고력 요구"
                val result = when (uiState.value.questionType) {
                    "객관식" -> {
                        val result = quizRepository.generateMultipleQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess { _multipleQuizData.value = it }
                        result
                    }
                    "OX" ->{
                        val result = quizRepository.generateOxQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess { _oxQuizData.value = it }
                        result
                    }
                    "단답식" -> {
                        val result = quizRepository.generateShortQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess { _shortQuizData.value = it }
                        result
                    }
                    "서술형" -> {
                        val result = quizRepository.generateEssayQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess { _essayQuizData.value = it }
                        result
                    }
                    else -> {
                        _uiState.update {
                            it.copy(
                                isGenerating = false,
                                error = "지원하지 않는 문제 유형입니다."
                            )
                        }

                        return@launch
                    }
                }

                result.onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            isSuccess = true
                        )
                    }
                    Log.d("QuizGenerateViewModel", "Quiz generated successfully")
                    Log.d("QuizGenerateViewModel", result.toString())
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            error = exception.message ?: "퀴즈 생성 실패"
                        )
                    }
                    Log.e("QuizGenerateViewModel", "Quiz generation failed", exception)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = e.message ?: "퀴즈 생성 실패"
                    )
                }
                Log.e("QuizGenerateViewModel", "Quiz generation failed", e)
            }
        }
    }

    fun loadRecordInfo(recordId: String) {
        viewModelScope.launch {
            try{
                val record = extractionRecordDataStore.getRecordById(recordId)
                _recordInfo.value = record
            } catch (e: Exception) {
                Log.e("QuizGenerateViewModel", "Failed to load record info", e)
            }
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