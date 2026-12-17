package studio.daily.moonjero.feature.generate

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuestion
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository

class QuizGeneratorTest {
    private val fake = FakeRepository()
    private val generator = QuizGenerator(fake)
    private val options = QuizOptions("OX", "어려움", 5, "자료.pdf", 12)

    @Test fun oxPreservesSourceAndAnswer() = runBlocking {
        val record = generator.generate("원문", options)
        assertEquals("자료.pdf", record.fileName)
        assertEquals(12, record.pageCount)
        assertEquals("OX", record.questionType)
        assertEquals("어려움", record.difficulty)
        assertEquals(1, record.questionCount)
        assertEquals(Triple("원문", "복합적 사고와 심화 분석이 필요한 문제", 5), fake.request)
        assertEquals(fake.ox, generator.oxQuizData.value)
        assertEquals(fake.ox, Gson().fromJson(record.quizDataJson, OxQuizResponse::class.java))
    }

    @Test fun multipleChoiceUsesMultipleEndpoint() = runBlocking {
        generator.generate("본문", options.copy(type = "객관식"))
        assertEquals(fake.multiple, generator.multipleQuizData.value)
    }

    @Test fun shortAnswerUsesShortEndpoint() = runBlocking {
        generator.generate("본문", options.copy(type = "단답식"))
        assertEquals(fake.short, generator.shortQuizData.value)
    }

    @Test fun essayUsesEssayEndpoint() = runBlocking {
        generator.generate("본문", options.copy(type = "서술형"))
        assertEquals(fake.essay, generator.essayQuizData.value)
    }

    @Test fun unknownDifficultyFallsBackToNormal() = runBlocking {
        generator.generate("본문", options.copy(difficulty = "기타"))
        assertEquals("응용 문제와 중간 수준의 사고력 요구", fake.request?.second)
    }

    @Test fun unsupportedTypeIsRejected() = runBlocking {
        val result = runCatching { generator.generate("본문", options.copy(type = "?")) }
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertNull(fake.request)
    }

    @Test fun failureDoesNotPublishAQuizAndRetryWorks() = runBlocking {
        fake.failure = IllegalStateException("서버 오류")
        val result = runCatching { generator.generate("본문", options) }
        assertSame(fake.failure, result.exceptionOrNull())
        assertNull(generator.oxQuizData.value)
        fake.failure = null
        generator.generate("본문", options)
        assertEquals(fake.ox, generator.oxQuizData.value)
    }

    private class FakeRepository : QuizRepository {
        val multiple = MultipleQuizResponse(emptyList(), "a", 0)
        val short = ShortQuizResponse(emptyList(), "b", 0)
        val essay = EssayResponse(emptyList(), "c", 0)
        val ox = OxQuizResponse(listOf(OxQuestion("1 + 1 = 2", true, "덧셈")), "d", 1)
        var request: Triple<String, String, Int>? = null
        var failure: Throwable? = null

        override suspend fun generateOxQuiz(text: String, difficulty: String, maxQuestions: Int): Result<OxQuizResponse> {
            request = Triple(text, difficulty, maxQuestions)
            failure?.let { return Result.failure(it) }
            return Result.success(ox)
        }

        override suspend fun generateMultipleQuiz(text: String, difficulty: String, maxQuestions: Int) =
            Result.success(multiple)

        override suspend fun generateShortQuiz(text: String, difficulty: String, maxQuestions: Int) =
            Result.success(short)

        override suspend fun generateEssayQuiz(text: String, difficulty: String, maxQuestions: Int) =
            Result.success(essay)
    }
}
