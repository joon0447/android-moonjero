package studio.daily.moonjero.core.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.datastore.repository.QuizRecordRepository
import studio.daily.moonjero.core.user.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

private val Context.quizRecordDataStore by preferencesDataStore(name = "quiz_records")

@Singleton
class QuizRecordDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quizRecordRepository: QuizRecordRepository,
    private val userRepository: UserRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val QUIZ_RECORDS_KEY = stringPreferencesKey("quiz_records")
    private val TAG = "QuizRecordDataStore"

    val localQuizRecords: Flow<List<QuizRecord>> = context.quizRecordDataStore.data
        .map { preferences ->
            val json = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            Json.decodeFromString<List<QuizRecord>>(json)
        }

    val quizRecords: Flow<List<QuizRecord>> = combine(
        localQuizRecords,
        userRepository.getUserMembership()
    ) { local, membership ->
        getRecordsBasedOnMembership(local, membership)
    }

    private suspend fun getRecordsBasedOnMembership(
        localRecords: List<QuizRecord>,
        membership: String
    ): List<QuizRecord> {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if(userId == null || membership == "free") {
            Log.d(TAG, "FREE 티어 - 로컬 데이터만 사용")
            return localRecords
        }

        if(membership == "plus" || membership == "pro") {
            return try {
                val result = quizRecordRepository.getAllQuizRecords(userId)
                result.getOrNull()?.let { firestoreRecords ->
                    Log.d(TAG, "Firestore에서 문제 불러옴 ${membership}")
                    val mergedRecords = mergeRecords(localRecords, firestoreRecords)
                    syncToLocal(mergedRecords)
                    mergedRecords
                } ?: run {
                    Log.e(TAG, "Firestore 데이터 가져오기 실패")
                    localRecords
                }
            } catch (e: Exception) {
                Log.e(TAG, "firestore 동기화 중 오류", e)
                localRecords
            }
        }
        return localRecords
    }

    private fun mergeRecords(
        local: List<QuizRecord>,
        firestore: List<QuizRecord>
    ): List<QuizRecord> {
        val allRecords = local + firestore

        return allRecords
            .groupBy { it.id }
            .map { (_, records) ->
                records.maxByOrNull { it.createdAt }!!
            }
            .sortedByDescending { it.createdAt }
    }

    private suspend fun syncToLocal(records: List<QuizRecord>) {
        context.quizRecordDataStore.edit { preferences ->
            preferences[QUIZ_RECORDS_KEY] = json.encodeToString(records)
        }
    }

    suspend fun saveQuizRecord(record: QuizRecord) {
        context.quizRecordDataStore.edit { preferences ->
            val currentJson = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            val currentRecords = Json.decodeFromString<List<QuizRecord>>(currentJson)
            val updateRecords = listOf(record) + currentRecords
            preferences[QUIZ_RECORDS_KEY] = Json.encodeToString(updateRecords)
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            Log.d(TAG, "로그인 안됨 - Firestore 저장 건너뜀")
            return
        }

        try {
            val membership = userRepository.getUserMembership().first()

            when (membership) {
                "plus", "pro" -> {
                    quizRecordRepository.saveQuizRecord(userId, record)
                        .onSuccess {
                            Log.d(TAG, "Firestore 저장 성공 (${membership}): ${record.id}")
                        }
                        .onFailure { e ->
                            Log.e(TAG, "Firestore 저장 실패: ${record.id}", e)
                        }
                }
                "free" -> {
                    Log.d(TAG, "FREE 티어 - Firestore 저장 건너뜀: ${record.id}")
                }
                else -> {
                    Log.w(TAG, "알 수 없는 멤버십: $membership")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "멤버십 확인 중 오류", e)
        }
    }

    suspend fun getRecordById(id: String): QuizRecord? {
        return quizRecords.first().find { it.id == id }
    }

    suspend fun deleteRecordById(id: String) {
        context.quizRecordDataStore.edit { preferences ->
            val currentJson = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            val currentRecords = Json.decodeFromString<List<QuizRecord>>(currentJson)
            val updateRecord = currentRecords.filter { it.id != id }
            preferences[QUIZ_RECORDS_KEY] = Json.encodeToString(updateRecord)
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            try {
                val membership = userRepository.getUserMembership().first()

                if (membership == "plus" || membership == "pro") {
                    quizRecordRepository.deleteQuizRecord(userId, id)
                        .onSuccess {
                            Log.d(TAG, "Firestore 삭제 성공: $id")
                        }
                        .onFailure { e ->
                            Log.e(TAG, "Firestore 삭제 실패: $id", e)
                        }
                }
            } catch (e: Exception) {
                Log.e(TAG, "멤버십 확인 중 오류", e)
            }
        }
    }

    suspend fun clearAllRecords() {
        context.quizRecordDataStore.edit { preferences ->
            preferences[QUIZ_RECORDS_KEY] = "[]"
        }
    }
}