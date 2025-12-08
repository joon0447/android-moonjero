package studio.daily.moonjero.core.network.quiz.repository

import studio.daily.moonjero.core.network.quiz.QuizApi
import studio.daily.moonjero.core.network.quiz.dto.common.QuizRequest
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import javax.inject.Inject


class QuizRepositoryImpl @Inject constructor(
    private val quizApi: QuizApi
) : QuizRepository {
    override suspend fun generateMultipleQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<MultipleQuizResponse> {
        return try {
            val request = QuizRequest(text, difficulty, maxQuestions)
            val response = quizApi.generateMultipleQuiz(request)

            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(
                    Exception(response.error?.message ?: "객관식 퀴즈 생성에 실패했습니다.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateOxQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<OxQuizResponse> {
        return try {
            val request = QuizRequest(text, difficulty, maxQuestions)
            val response = quizApi.generateOxQuiz(request)

            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(
                    Exception(response.error?.message ?: "Ox 퀴즈 생성에 실패했습니다.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateShortQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<ShortQuizResponse> {
        return try {
            val request = QuizRequest(text, difficulty, maxQuestions)
            val response = quizApi.generateShortQuiz(request)

            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(
                    Exception(response.error?.message ?: "단답식 퀴즈 생성에 실패했습니다.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateEssayQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<EssayResponse> {
        return try {
            val request = QuizRequest(text, difficulty, maxQuestions)
            val response = quizApi.generateEssayQuiz(request)

            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(
                    Exception(response.error?.message ?: "서술형 퀴즈 생성에 실패했습니다.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}