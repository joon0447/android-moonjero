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

class ExtractionRecordRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ExtractionRecordRepository {

    companion object {
        private const val COLLECTION_TEXT = "text"
    }

    override suspend fun saveExtractionRecord(
        userId: String,
        record: ExtractionRecord
    ): Result<Unit> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_TEXT)
            .document(userId)
            .collection("records")
            .document(record.id)
            .set(record.toMap())
            .addOnSuccessListener {
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun getExtractionRecord(
        userId: String,
        recordId: String
    ): Result<ExtractionRecord?> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_TEXT)
            .document(userId)
            .collection("records")
            .document(recordId)
            .get()
            .addOnSuccessListener { snapshot ->
                val record = if (snapshot.exists()) {
                    snapshot.data?.let { ExtractionRecord.fromMap(it) }
                } else {
                    null
                }
                continuation.resume(Result.success(record))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun getAllExtractionRecords(userId: String): Result<List<ExtractionRecord>> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_TEXT)
            .document(userId)
            .collection("records")
            .orderBy("extractedAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val records = querySnapshot.documents.mapNotNull { doc ->
                    doc.data?.let { ExtractionRecord.fromMap(it) }
                }
                continuation.resume(Result.success(records))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun deleteExtractionRecord(userId: String, recordId: String): Result<Unit> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_TEXT)
            .document(userId)
            .collection("records")
            .document(recordId)
            .delete()
            .addOnSuccessListener {
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun updateExtractionRecord(
        userId: String,
        record: ExtractionRecord
    ): Result<Unit> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_TEXT)
            .document(userId)
            .collection("records")
            .document(record.id)
            .update(record.toMap())
            .addOnSuccessListener {
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

}