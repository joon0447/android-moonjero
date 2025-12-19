package studio.daily.moonjero.core.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.core.datastore.repository.ExtractionRecordRepository
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.feature.shop.model.MembershipTier
import javax.inject.Inject
import javax.inject.Singleton


private val Context.extractionRecordDataStore by preferencesDataStore(
    name = "extraction_records"
)

@Singleton
class ExtractionRecordDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val extractionRecordRepository: ExtractionRecordRepository,
    private val userRepository: UserRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private val RECORDS_KEY = stringPreferencesKey("extraction_records")
    }

    // 로컬 데이터 불러오기
    val localExtractionRecords: Flow<List<ExtractionRecord>> =
        context.extractionRecordDataStore.data.map { preferences ->
            val recordsJson = preferences[RECORDS_KEY] ?: "[]"
            try {
                json.decodeFromString<List<ExtractionRecord>>(recordsJson)
            } catch (e: Exception) {
                emptyList()
            }
        }

    // Firestore 데이터 불러오기
    val extractionRecords: Flow<List<ExtractionRecord>> = localExtractionRecords
        .combine(userRepository.getUserMembership()) { local, membership ->
            val userId = FirebaseAuth.getInstance().currentUser?.uid

            // FREE 티어이거나 로그인 안 되어있으면 로컬만 반환
            if (userId == null || membership == "free") {
                return@combine local
            }

            // PLUS, PRO 티어만 Firestore 동기화
            if (membership == "plus" || membership == "pro") {
                try {
                    extractionRecordRepository.getAllExtractionRecords(userId)
                        .onSuccess { firestoreRecords ->
                            val mergedRecords = mergeRecords(local, firestoreRecords)
                            syncToLocal(mergedRecords)
                            return@combine mergedRecords
                        }
                        .onFailure { e ->
                            Log.e("ExtractionRecordDataStore", "Firestore 데이터 가져오기 실패, 로컬 데이터만 사용", e)
                            return@combine local
                        }
                } catch (e: Exception) {
                    Log.e("ExtractionRecordDataStore", "Firestore 동기화 중 오류", e)
                    return@combine local
                }
            }

            local
        }

    // 로컬 + 파이어스토어 합치기
    private fun mergeRecords(
        local: List<ExtractionRecord>,
        firestore: List<ExtractionRecord>
    ): List<ExtractionRecord> {
        val allRecords=  local + firestore

        return allRecords
            .groupBy { it.id }
            .map {(_, records) ->
                records.maxByOrNull { it.extractedAt }!!
            }
            .sortedByDescending { it.extractedAt }
    }

    private suspend fun syncToLocal(records: List<ExtractionRecord>) {
        context.extractionRecordDataStore.edit { preferences ->
            preferences[RECORDS_KEY] = json.encodeToString(records)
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
        Log.d("ExtractionRecordDataStore", "로컬 저장 완료")

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if(userId != null) {
            try {
                val membership = userRepository.getUserMembership().first()

                if(membership == "plus" || membership == "pro"){
                    FirebaseAuth.getInstance().currentUser.let { user ->
                        extractionRecordRepository.saveExtractionRecord(user!!.uid, record)
                            .onSuccess {
                                Log.d("ExtractionRecordDataStore", "Firestore 저장 성공 (${membership}): ${record.id}")
                            }
                            .onFailure { e ->
                                Log.e("ExtractionRecordDataStore", "파이어스토어 텍스트 저장에 실패했습니다.", e)
                            }
                    }
                }else {
                    Log.e("ExtractionRecordDataStore", "FREE 티어")
                }
            } catch (e: Exception) {
                Log.e("ExtractionRecordDataStore", "오류", e)
            }
        }
    }

    suspend fun getRecordById(id: String): ExtractionRecord? {
        return localExtractionRecords.first().find { it.id == id }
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

        FirebaseAuth.getInstance().currentUser?.let { user ->
            extractionRecordRepository.deleteExtractionRecord(user.uid, id)
                .onSuccess {
                    Log.d("ExtractionRecordDataStore", "파이어스토어 삭제 성공")
                }
                .onFailure { e ->
                    Log.e("ExtractionRecordDataStore", "파이어스토어 삭제 실패", e)
                }
        }
    }

    suspend fun clearAllRecords() {
        context.extractionRecordDataStore.edit { preferences ->
            preferences[RECORDS_KEY] = "[]"
        }
    }

    suspend fun getRecentRecords(limit: Int = 10): List<ExtractionRecord> {
        return localExtractionRecords.first()
            .sortedByDescending { it.extractedAt }
            .take(limit)
    }
}