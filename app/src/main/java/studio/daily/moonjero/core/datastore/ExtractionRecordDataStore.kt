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
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import javax.inject.Inject
import javax.inject.Singleton


private val Context.extractionRecordDataStore by preferencesDataStore(
    name = "extraction_records"
)

@Singleton
class ExtractionRecordDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private val RECORDS_KEY = stringPreferencesKey("extraction_records")
    }

    val extractionRecords: Flow<List<ExtractionRecord>> =
        context.extractionRecordDataStore.data.map { preferences ->
            val recordsJson = preferences[RECORDS_KEY] ?: "[]"
            try {
                json.decodeFromString<List<ExtractionRecord>>(recordsJson)
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun saveExtractionRecord(record: ExtractionRecord) {
        context.extractionRecordDataStore.edit { preferences ->
            val currentRecordsJson = preferences[RECORDS_KEY] ?: "[]"
            val currentRecords = try {
                json.decodeFromString<List<ExtractionRecord>>(currentRecordsJson)
            } catch (e: Exception) {
                emptyList()
            }

            val updateRecords = currentRecords + record
            preferences[RECORDS_KEY] = json.encodeToString(updateRecords)
        }
    }

    suspend fun getRecordById(id: String): ExtractionRecord? {
        return extractionRecords.first().find { it.id == id }
    }

    suspend fun deleteRecordById(id: String) {
        context.extractionRecordDataStore.edit { preferences ->
            val currentRecordsJson = preferences[RECORDS_KEY] ?: "[]"
            val currentRecords = try {
                json.decodeFromString<List<ExtractionRecord>>(currentRecordsJson)
            } catch (e: Exception) {
                emptyList()
            }

            val updateRecord = currentRecords.filter { it.id != id }
            preferences[RECORDS_KEY] = json.encodeToString(updateRecord)
        }
    }

    suspend fun clearAllRecords() {
        context.extractionRecordDataStore.edit { preferences ->
            preferences[RECORDS_KEY] = "[]"
        }
    }

    suspend fun getRecentRecords(limit: Int = 10): List<ExtractionRecord> {
        return extractionRecords.first()
            .sortedByDescending { it.extractedAt }
            .take(limit)
    }


}