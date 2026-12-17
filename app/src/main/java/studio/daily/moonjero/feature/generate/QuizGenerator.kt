package studio.daily.moonjero.feature.generate

import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import studio.daily.moonjero.core.constants.Constants.QuizConstants
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository
import java.util.UUID
import javax.inject.Inject

data class QuizOptions(
    val type: String,
    val difficulty: String,
    val limit: Int,
    val fileName: String?,
    val pageCount: Int?
)

// 각 ViewModel이 독립적인 결과를 갖도록 인스턴스를 공유하지 않는다.
class QuizGenerator @Inject constructor(private val repository: QuizRepository) {
    private val gson = Gson()
    private val multiple = MutableStateFlow<MultipleQuizResponse?>(null)
    private val ox = MutableStateFlow<OxQuizResponse?>(null)
    private val short = MutableStateFlow<ShortQuizResponse?>(null)
    private val essay = MutableStateFlow<EssayResponse?>(null)

    val multipleQuizData = multiple.asStateFlow()
    val oxQuizData = ox.asStateFlow()
    val shortQuizData = short.asStateFlow()
    val essayQuizData = essay.asStateFlow()

    suspend fun generate(text: String, options: QuizOptions): QuizRecord {
        val descriptions = QuizConstants.DIFFICULTY_DESCRIPTIONS
        val prompt = descriptions[options.difficulty] ?: descriptions.getValue("보통")
        val limit = options.limit
        val (response, count) = when (options.type) {
            "객관식" -> repository.generateMultipleQuiz(text, prompt, limit).getOrThrow()
                .also { multiple.value = it }.let { it to it.questions.size }
            "OX" -> repository.generateOxQuiz(text, prompt, limit).getOrThrow()
                .also { ox.value = it }.let { it to it.questions.size }
            "단답식" -> repository.generateShortQuiz(text, prompt, limit).getOrThrow()
                .also { short.value = it }.let { it to it.questions.size }
            "서술형" -> repository.generateEssayQuiz(text, prompt, limit).getOrThrow()
                .also { essay.value = it }.let { it to it.questions.size }
            else -> throw IllegalArgumentException("지원하지 않는 문제 유형입니다.")
        }
        return QuizRecord(
            id = UUID.randomUUID().toString(),
            questionType = options.type,
            difficulty = options.difficulty,
            questionCount = count,
            quizDataJson = gson.toJson(response),
            createdAt = System.currentTimeMillis(),
            fileName = options.fileName,
            pageCount = options.pageCount
        )
    }
}
