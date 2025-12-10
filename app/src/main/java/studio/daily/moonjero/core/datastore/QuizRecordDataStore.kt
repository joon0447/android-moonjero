package studio.daily.moonjero.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.daily.moonjero.core.datastore.model.QuizRecord
import javax.inject.Inject
import javax.inject.Singleton

private val Context.quizRecordDataStore by preferencesDataStore(name = "quiz_records")

@Singleton
class QuizRecordDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val QUIZ_RECORDS_KEY = stringPreferencesKey("quiz_records")

    val quizRecords: Flow<List<QuizRecord>> = context.quizRecordDataStore.data
        .map { preferences ->
            val json = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            Json.decodeFromString<List<QuizRecord>>(json)
        }

    suspend fun saveQuizRecord(record: QuizRecord) {
        context.quizRecordDataStore.edit { preferences ->
            val currentJson = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            val currentRecords = Json.decodeFromString<List<QuizRecord>>(currentJson)
            val updateRecords = listOf(record) + currentRecords
            preferences[QUIZ_RECORDS_KEY] = Json.encodeToString(updateRecords)
        }
    }

    suspend fun getRecordById(id: String): QuizRecord? {
        val json = context.quizRecordDataStore.data.map { it[QUIZ_RECORDS_KEY] ?: "[]" }
        val records = Json.decodeFromString<List<QuizRecord>>(json.first())
        return records.first { it.id == id }
    }

    suspend fun deleteRecordById(id: String) {
        context.quizRecordDataStore.edit { preferences ->
            val currentJson = preferences[QUIZ_RECORDS_KEY] ?: "[]"
            val currentRecords = Json.decodeFromString<List<QuizRecord>>(currentJson)
            val updateRecord = currentRecords.filter { it.id != id }
            preferences[QUIZ_RECORDS_KEY] = Json.encodeToString(updateRecord)
        }
    }

    suspend fun clearAllRecords() {
        context.quizRecordDataStore.edit { preferences ->
            preferences[QUIZ_RECORDS_KEY] = "[]"
        }
    }
}