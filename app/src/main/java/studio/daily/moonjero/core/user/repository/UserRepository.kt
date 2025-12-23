package studio.daily.moonjero.core.user.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import studio.daily.moonjero.core.user.model.ActiveSubscription
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp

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

                val credit = snapshot?.getLong("credits")?.toInt() ?: 0
                val subscriptionCredits = snapshot?.getLong("subscriptionCredits")?.toInt() ?: 0
                val totalCredits = credit + subscriptionCredits
                trySend(totalCredits)
            }

        awaitClose { listener.remove() }
    }

    suspend fun decreaseTotalCredit(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
            if(uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val userDoc = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val subscriptionCredits = userDoc.getLong("subscriptionCredits") ?: 0L
            val credits = userDoc.getLong("credits") ?: 0L

            if(subscriptionCredits > 0) {
                firestore.collection("users")
                    .document(uid)
                    .update("subscriptionCredits", FieldValue.increment(-1))
                    .await()
            }

            else if (credits > 0) {
                firestore.collection("users")
                    .document(uid)
                    .update("credits", FieldValue.increment(-1))
                    .await()
            }
            else {
                return Result.failure(Exception("크레딧이 없습니다."))
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error decreasing credit: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun decreaseCredit(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }
            firestore.collection("users")
                .document(uid)
                .update("credits", FieldValue.increment(-1))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error  decreasing credit: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun increaseCredit(amount: Int): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인 되어 있지 않습니다."))
            }

            firestore.collection("users")
                .document(uid)
                .update("credits", FieldValue.increment(amount.toLong()))
                .await()

            Log.d("UserRepository", "Credit increased by $amount")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error increasing credit : ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun isPurchaseTokenProcessed(purchaseToken: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false

            val result = firestore.collection("credit_purchases")
                .whereEqualTo("userId", uid)
                .whereEqualTo("purchaseToken", purchaseToken)
                .get()
                .await()

            !result.isEmpty
        } catch (e: Exception) {
            Log.e("UserRepository", "Error checking purchase token: ${e.message}")
            false
        }
    }

    suspend fun saveCreditPurchaseHistory(
        productId: String,
        purchaseToken: String,
        creditAmount: Int
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser

            if (currentUser == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val purchaseData = hashMapOf(
                "userId" to currentUser.uid,
                "email" to currentUser.email,
                "productId" to productId,
                "purchaseToken" to purchaseToken,
                "creditAmount" to creditAmount,
                "timestamp" to FieldValue.serverTimestamp()
            )

            firestore.collection("credit_purchases")
                .add(purchaseData)
                .await()

            Log.d("UserRepository", "Purchase history saved")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error saving purchase history: ${e.message}")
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

    fun getSubscriptionCredits(): Flow<Int> = callbackFlow {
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
                    Log.e("UserRepository", "Error getting subscription credits: ${error.message}")
                    trySend(0)
                    return@addSnapshotListener
                }

                val subscriptionCredits = snapshot?.getLong("subscriptionCredits")?.toInt() ?: 0
                trySend(subscriptionCredits)
            }
        awaitClose { listener.remove() }
    }

    suspend fun decreaseSubscriptionCredit(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            firestore.collection("users")
                .document(uid)
                .update("subscriptionCredits", FieldValue.increment(-1))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error decreasing subscription credit: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getActiveSubscription(): ActiveSubscription?  {
        return withContext(Dispatchers.IO) {
            try {
                val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext null
                val snapshot = firestore.collection("users")
                    .document(userId)
                    .get()
                    .await()

                val membership = snapshot.getString("membership") ?: "free"
                val activeSubscription = snapshot.getString("activeSubscription")
                val expiryDate = snapshot.getTimestamp("subscriptionExpiryDate")

                if(membership == "free" || activeSubscription == null) {
                    null
                } else {
                    ActiveSubscription(
                        tier = membership,
                        productId = activeSubscription,
                        expiryDate = expiryDate
                    )
                }
            }catch (e: Exception) {
                Log.e("UserRepository", "Failed to get active subscription", e)
                null
            }
        }
    }

    suspend fun checkSubscriptionExpiry(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if(uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val snapshot = firestore.collection("users")
                .document(uid)
                .get().await()

            val expiryDate = snapshot.getTimestamp("subscriptionExpiryDate")
            val activeSubscription = snapshot.getString("activeSubscription")

            if (activeSubscription != null && expiryDate != null) {
                val now = Timestamp.Companion.now()
                if(expiryDate.seconds < now.seconds) {
                    Log.d("UserRepository", "Subscription expired at ${expiryDate.toDate()}")
                    firestore.collection("users")
                        .document(uid)
                        .update(
                            mapOf(
                                "membership" to "free",
                                "activeSubscription" to null,
                                "subscriptionCredits" to 0,
                                "subscriptionExpiryDate" to null
                            )
                        ).await()
                    Log.d("UserRepository", "User downgraded to free tier")

                } else {
                    Log.d("UserRepository", "Subscription still active until ${expiryDate.toDate()}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error checking subscription expiry: ${e.message}")
            Result.failure(e)
        }
    }
}