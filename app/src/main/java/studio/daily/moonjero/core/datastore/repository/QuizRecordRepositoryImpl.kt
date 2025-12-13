package studio.daily.moonjero.core.datastore.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import studio.daily.moonjero.core.datastore.model.QuizRecord
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class QuizRecordRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
): QuizRecordRepository {

    companion object {
        private const val COLLECTION_QUIZ = "quiz"
        private const val SUBCOLLECTION_RECORDS = "records"
    }

    override suspend fun saveQuizRecord(
        userId: String,
        record: QuizRecord
    ): Result<Unit> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_QUIZ)
            .document(userId)
            .collection(SUBCOLLECTION_RECORDS)
            .document(record.id)
            .set(record.toMap())
            .addOnSuccessListener {
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun getQuizRecord(
        userId: String,
        recordId: String
    ): Result<QuizRecord?> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_QUIZ)
            .document(userId)
            .collection(SUBCOLLECTION_RECORDS)
            .document(recordId)
            .get()
            .addOnSuccessListener { snapshot ->
                val record = if (snapshot.exists()) {
                    snapshot.data?.let { QuizRecord.fromMap(it) }
                } else {
                    null
                }
                continuation.resume(Result.success(record))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun getAllQuizRecords(
        userId: String
    ): Result<List<QuizRecord>> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_QUIZ)
            .document(userId)
            .collection(SUBCOLLECTION_RECORDS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val records = querySnapshot.documents.mapNotNull { doc ->
                    doc.data?.let { QuizRecord.fromMap(it) }
                }
                continuation.resume(Result.success(records))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }

    override suspend fun deleteQuizRecord(
        userId: String,
        recordId: String
    ): Result<Unit> = suspendCoroutine { continuation ->
        firestore.collection(COLLECTION_QUIZ)
            .document(userId)
            .collection(SUBCOLLECTION_RECORDS)
            .document(recordId)
            .delete()
            .addOnSuccessListener {
                continuation.resume(Result.success(Unit))
            }
            .addOnFailureListener { e ->
                continuation.resume(Result.failure(e))
            }
    }
}