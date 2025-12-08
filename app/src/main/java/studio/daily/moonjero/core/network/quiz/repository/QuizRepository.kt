package studio.daily.moonjero.core.network.quiz.repository

import kotlinx.coroutines.delay
import studio.daily.moonjero.core.network.auth.service.ApiService
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.core.network.quiz.model.QuizResponse
import studio.daily.moonjero.feature.home.model.FileInfo
import javax.inject.Inject

interface QuizRepository {

    suspend fun generateMultipleQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<MultipleQuizResponse>

    suspend fun generateOxQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<OxQuizResponse>

    suspend fun generateShortQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<ShortQuizResponse>

    suspend fun generateEssayQuiz(
        text: String,
        difficulty: String,
        maxQuestions: Int
    ): Result<EssayResponse>
}