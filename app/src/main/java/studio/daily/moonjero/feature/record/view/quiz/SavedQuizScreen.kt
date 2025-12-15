package studio.daily.moonjero.feature.record.view.quiz

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.google.gson.Gson
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.feature.record.viewmodel.SavedQuizViewModel

@Composable
fun SavedQuizScreen(
    navController: NavHostController,
    quizId: String,
    viewModel: SavedQuizViewModel = hiltViewModel()
) {
    val quizRecord by viewModel.quizRecord.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    LaunchedEffect(quizId) {
        viewModel.loadQuizRecord(quizId)
    }

    when {
        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        error != null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = error ?: "오류 발생")
            }
        }
        quizRecord != null -> {
            val record = quizRecord!!
            when (record.questionType) {
                "객관식" -> {
                    val quizData = Gson().fromJson(
                        record.quizDataJson,
                        MultipleQuizResponse::class.java
                    )
                    SavedMultipleQuizScreen(
                        navController = navController,
                        quizData = quizData,
                        quizRecord = record
                    )
                }
                "OX" -> {
                    val quizData = Gson().fromJson(
                        record.quizDataJson,
                        OxQuizResponse::class.java
                    )
                    SavedOxQuizScreen(
                        navController = navController,
                        quizData = quizData,
                        quizRecord = record
                    )
                }
                "단답식" -> {
                    val quizData = Gson().fromJson(
                        record.quizDataJson,
                        ShortQuizResponse::class.java
                    )
                    SavedShortQuizScreen(
                        navController = navController,
                        quizData = quizData,
                        quizRecord = record
                    )
                }
                "서술형" -> {
                    val quizData = Gson().fromJson(
                        record.quizDataJson,
                        EssayResponse::class.java
                    )
                    SavedEssayQuizScreen(
                        navController = navController,
                        quizData = quizData,
                        quizRecord = record
                    )
                }
            }
        }
    }
}