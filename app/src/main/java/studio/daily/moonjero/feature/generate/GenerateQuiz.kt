package studio.daily.moonjero.feature.generate

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.datastore.QuizRecordDataStore
import javax.inject.Inject

class GenerateQuiz @Inject constructor(
    private val generator: QuizGenerator,
    private val records: QuizRecordDataStore
) {
    val multipleQuizData = generator.multipleQuizData
    val oxQuizData = generator.oxQuizData
    val shortQuizData = generator.shortQuizData
    val essayQuizData = generator.essayQuizData

    fun launchIn(
        scope: CoroutineScope,
        text: String,
        options: QuizOptions,
        onComplete: (error: String?) -> Unit
    ) = scope.launch {
        val record = try {
            generator.generate(text, options)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onComplete(e.message ?: "퀴즈 생성 실패")
            return@launch
        }
        onComplete(null)
        // Firestore 동기화가 끝나기 전에도 문제 풀이를 시작할 수 있다.
        launch {
            try {
                records.saveQuizRecord(record)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GenerateQuiz", "문제 기록 저장 실패", e)
            }
        }
    }
}
