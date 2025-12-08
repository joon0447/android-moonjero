package studio.daily.moonjero.core.network.quiz

import retrofit2.http.Body
import retrofit2.http.POST
import studio.daily.moonjero.core.network.quiz.dto.common.QuizApiResponse
import studio.daily.moonjero.core.network.quiz.dto.common.QuizRequest
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse

interface QuizApi {

    @POST("api/quiz/multiple")
    suspend fun generateMultipleQuiz(
        @Body request: QuizRequest
    ): QuizApiResponse<MultipleQuizResponse>

    @POST("api/quiz/ox")
    suspend fun generateOxQuiz(
        @Body request: QuizRequest
    ): QuizApiResponse<OxQuizResponse>

    @POST("api/quiz/short")
    suspend fun generateShortQuiz(
        @Body request: QuizRequest
    ): QuizApiResponse<ShortQuizResponse>

    @POST("api/quiz/essay")
    suspend fun generateEssayQuiz(
        @Body request: QuizRequest
    ): QuizApiResponse<EssayResponse>
}