package studio.daily.moonjero.core.datastore.repository

import studio.daily.moonjero.core.datastore.model.QuizRecord

interface QuizRecordRepository {
    suspend fun saveQuizRecord(userId: String, record: QuizRecord): Result<Unit>
    suspend fun getQuizRecord(userId: String, recordId: String): Result<QuizRecord?>
    suspend fun getAllQuizRecords(userId: String): Result<List<QuizRecord>>
    suspend fun deleteQuizRecord(userId: String, recordId: String): Result<Unit>
}