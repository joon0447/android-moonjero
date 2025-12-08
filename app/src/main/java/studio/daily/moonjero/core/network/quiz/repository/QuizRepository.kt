package studio.daily.moonjero.core.network.quiz.repository

import kotlinx.coroutines.delay
import studio.daily.moonjero.core.network.auth.service.ApiService
import studio.daily.moonjero.core.network.quiz.model.QuizResponse
import studio.daily.moonjero.feature.home.model.FileInfo
import javax.inject.Inject

class QuizRepository @Inject constructor(
    private val apiService: ApiService
) {

}