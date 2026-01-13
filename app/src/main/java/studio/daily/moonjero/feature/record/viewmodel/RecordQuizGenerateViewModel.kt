package studio.daily.moonjero.feature.record.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.kakao.sdk.common.util.KakaoJson.json
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.datastore.QuizRecordDataStore
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.feature.record.model.RecordQuizGenerateUiState
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class RecordQuizGenerateViewModel @Inject constructor(
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
    private val adManager: AdManager,
    private val extractionRecordDataStore: ExtractionRecordDataStore,
    private val quizRecordDataStore: QuizRecordDataStore
): ViewModel() {

    private val _uiState = MutableStateFlow(RecordQuizGenerateUiState())
    val uiState: StateFlow<RecordQuizGenerateUiState> = _uiState.asStateFlow()

    // 생성된 퀴즈 데이터 저장
    private val _multipleQuizData = MutableStateFlow<MultipleQuizResponse?>(null)
    val multipleQuizData: StateFlow<MultipleQuizResponse?> = _multipleQuizData.asStateFlow()

    private val _oxQuizData = MutableStateFlow<OxQuizResponse?>(null)
    val oxQuizData: StateFlow<OxQuizResponse?> = _oxQuizData.asStateFlow()

    private val _shortQuizData = MutableStateFlow<ShortQuizResponse?>(null)
    val shortQuizData: StateFlow<ShortQuizResponse?> = _shortQuizData.asStateFlow()

    private val _essayQuizData = MutableStateFlow<EssayResponse?>(null)
    val essayQuizData: StateFlow<EssayResponse?> = _essayQuizData.asStateFlow()

    private val gson = Gson()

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

    val todayAdCount: StateFlow<Int> = userRepository.getTodayAdCountFlow()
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
            userRepository.decreaseTotalCredit()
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

    fun setMaxQuestionToBoost() {
        _uiState.update {
            it.copy(isAdBoostUsed = true)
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
            val canWatchResult = userRepository.canWatchAdForCredit()
            if(canWatchResult.isFailure) {
                onFailure(canWatchResult.exceptionOrNull()?.message ?: "알 수 없는 오류")
                return@launch
            }

            val (canWatch, message) = canWatchResult.getOrNull() ?: Pair(false, "확인 실패")

            if(!canWatch) {
                onFailure(message)
                return@launch
            }

            val result = userRepository.recordAdCreditEarned()
            if(result.isSuccess) {
                onSuccess()
            } else {
                onFailure(result.exceptionOrNull()?.message ?: "알 수 없는 오류")
            }
        }
    }

    fun startGenerating() {
        if(_uiState.value.record != null) {
            val text = _uiState.value.record!!.extractedText
            generateQuiz(text)
        }
    }

    fun showGenerateGuide() {
        _uiState.update {
            it.copy(showGenerateGuide =  true)
        }
    }

    fun hideGenerateGuide() {
        _uiState.update {
            it.copy(showGenerateGuide = false)
        }
    }

    private fun generateQuiz(extractedText: String) {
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
                        result.onSuccess {
                            _multipleQuizData.value = it
                            saveMultipleQuizRecord(it)
                        }
                        result
                    }
                    "OX" ->{
                        val result = quizRepository.generateOxQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess {
                            _oxQuizData.value = it
                            saveOxQuizRecord(it)
                        }
                        result
                    }
                    "단답식" -> {
                        val result = quizRepository.generateShortQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess {
                            _shortQuizData.value = it
                            saveShortQuizRecord(it)

                        }
                        result
                    }
                    "서술형" -> {
                        val result = quizRepository.generateEssayQuiz(
                            text = extractedText,
                            difficulty = difficultyPrompt,
                            maxQuestions = uiState.value.maxQuestion
                        )
                        result.onSuccess {
                            _essayQuizData.value = it
                            saveEssayQuizRecord(it)
                        }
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

    // 각 타입별 저장 함수
    private suspend fun saveMultipleQuizRecord(quizData: MultipleQuizResponse) {
        try {
            val quizDataJson = gson.toJson(quizData)

            val quizRecord = QuizRecord(
                id = UUID.randomUUID().toString(),
                questionType = "객관식",
                difficulty = uiState.value.difficulty,
                questionCount = uiState.value.maxQuestion,
                quizDataJson = quizDataJson,
                createdAt = System.currentTimeMillis(),
                fileName = uiState.value.record?.fileName,
                pageCount = uiState.value.record?.pageCount
            )

            quizRecordDataStore.saveQuizRecord(quizRecord)
            Log.d("QuizGenerateViewModel", "Multiple quiz record saved: ${quizRecord.id}")
        } catch (e: Exception) {
            Log.e("QuizGenerateViewModel", "Failed to save multiple quiz record", e)
        }
    }

    private suspend fun saveOxQuizRecord(quizData: OxQuizResponse) {
        try {
            val quizDataJson = gson.toJson(quizData)

            val quizRecord = QuizRecord(
                id = UUID.randomUUID().toString(),
                questionType = "OX",
                difficulty = uiState.value.difficulty,
                questionCount = uiState.value.maxQuestion,
                quizDataJson = quizDataJson,
                createdAt = System.currentTimeMillis(),
                fileName = uiState.value.record?.fileName,
                pageCount = uiState.value.record?.pageCount
            )

            quizRecordDataStore.saveQuizRecord(quizRecord)
            Log.d("QuizGenerateViewModel", "OX quiz record saved: ${quizRecord.id}")
        } catch (e: Exception) {
            Log.e("QuizGenerateViewModel", "Failed to save OX quiz record", e)
        }
    }

    private suspend fun saveShortQuizRecord(quizData: ShortQuizResponse) {
        try {
            val quizDataJson = gson.toJson(quizData)

            val quizRecord = QuizRecord(
                id = UUID.randomUUID().toString(),
                questionType = "단답식",
                difficulty = uiState.value.difficulty,
                questionCount = uiState.value.maxQuestion,
                quizDataJson = quizDataJson,
                createdAt = System.currentTimeMillis(),
                fileName = uiState.value.record?.fileName,
                pageCount = uiState.value.record?.pageCount
            )

            quizRecordDataStore.saveQuizRecord(quizRecord)
            Log.d("QuizGenerateViewModel", "Short quiz record saved: ${quizRecord.id}")
        } catch (e: Exception) {
            Log.e("QuizGenerateViewModel", "Failed to save short quiz record", e)
        }
    }

    private suspend fun saveEssayQuizRecord(quizData: EssayResponse) {
        try {
            val quizDataJson = gson.toJson(quizData)

            val quizRecord = QuizRecord(
                id = UUID.randomUUID().toString(),
                questionType = "서술형",
                difficulty = uiState.value.difficulty,
                questionCount = uiState.value.maxQuestion,
                quizDataJson = quizDataJson,
                createdAt = System.currentTimeMillis(),
                fileName = uiState.value.record?.fileName,
                pageCount = uiState.value.record?.pageCount
            )

            quizRecordDataStore.saveQuizRecord(quizRecord)
            Log.d("QuizGenerateViewModel", "Essay quiz record saved: ${quizRecord.id}")
        } catch (e: Exception) {
            Log.e("QuizGenerateViewModel", "Failed to save essay quiz record", e)
        }
    }
}