package studio.daily.moonjero.core.datastore.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

interface ExtractionRecordRepository {
    suspend fun saveExtractionRecord(userId: String, record: ExtractionRecord): Result<Unit>
    suspend fun getExtractionRecord(userId: String, recordId: String): Result<ExtractionRecord?>
    suspend fun getAllExtractionRecords(userId: String): Result<List<ExtractionRecord>>
    suspend fun deleteExtractionRecord(userId: String, recordId: String): Result<Unit>
    suspend fun updateExtractionRecord(userId: String, record: ExtractionRecord): Result<Unit>
}