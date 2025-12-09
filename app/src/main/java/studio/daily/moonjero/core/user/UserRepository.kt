package studio.daily.moonjero.core.user

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    fun getUserCredit(): Flow<Int> = callbackFlow {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            trySend(0)
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("UserRepository", "Error getting credit: ${error.message}")
                    trySend(0)
                    return@addSnapshotListener
                }

                val credit = snapshot?.getLong("credit")?.toInt() ?: 0
                trySend(credit)
            }

        awaitClose { listener.remove() }
    }

    suspend fun decreaseCredit(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }
            firestore.collection("users")
                .document(uid)
                .update("credit", FieldValue.increment(-1))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error  decreasing credit: ${e.message}")
            Result.failure(e)
        }
    }

    fun getUserMembership(): Flow<String> = callbackFlow {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            trySend("free")
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("UserRepository", "Error getting membership: ${error.message}")
                    trySend("free")
                    return@addSnapshotListener
                }

                val membership = snapshot?.getString("membership") ?: "free"
                trySend(membership)
            }
        awaitClose { listener.remove() }
    }
}