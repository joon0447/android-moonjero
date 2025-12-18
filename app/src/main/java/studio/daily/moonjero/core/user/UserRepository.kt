package studio.daily.moonjero.core.user

import android.util.Log
import androidx.compose.runtime.snapshotFlow
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.sql.Time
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

                val credit = snapshot?.getLong("credit")?.toInt() ?: 0
                val subscriptionCredits = snapshot?.getLong("subscriptionCredits")?.toInt() ?: 0
                val totalCredits =  credit + subscriptionCredits
                trySend(totalCredits)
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

    suspend fun increaseCredit(amount: Int): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인 되어 있지 않습니다."))
            }

            firestore.collection("users")
                .document(uid)
                .update("credit", FieldValue.increment(amount.toLong()))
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
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val purchaseData = hashMapOf(
                "userId" to uid,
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

    suspend fun updateSubscription(
        tier: String,
        credits: Int,
        expiryDate: Timestamp
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val updates = hashMapOf<String, Any>(
                "activeSubscription" to tier,
                "subscriptionCredits" to credits,
                "subscriptionExpiryDate" to expiryDate,
                "membership" to tier
            )

            firestore.collection("users")
                .document(uid)
                .update(updates)
                .await()

            Log.d("UserRepository", "Subscription updated: $tier with $credits credits")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error updating subscription: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun isSubscriptionTokenProcessed(purchaseToken: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false

            val result = firestore.collection("subscription_purchases")
                .whereEqualTo("userId", uid)
                .whereEqualTo("purchaseToken", purchaseToken)
                .get().await()

            !result.isEmpty
        } catch (e: Exception) {
            Log.e("UserRepository", "Error checking subscription token : ${e.message}")
            false
        }
    }

    suspend fun saveSubscriptionHistory(
        productId: String,
        purchaseToken: String,
        tier: String,
        credits: Int,
        expiryDate: Timestamp
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val subscriptionData = hashMapOf(
                "userId" to uid,
                "productId" to productId,
                "purchaseToken" to purchaseToken,
                "tier" to tier,
                "credits" to credits,
                "expiryDate" to expiryDate,
                "timestamp" to FieldValue.serverTimestamp()
            )

            firestore.collection("subscription_purchases")
                .add(subscriptionData)
                .await()
            Log.d("UserRepository", "Subscription history saved")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error saving subscription history: ${e.message}")
            Result.failure(e)
        }
    }

    fun getActiveSubscription(): Flow<Pair<String?, Timestamp?>> = callbackFlow {
        val uid = auth.currentUser?.uid

        if(uid == null){
            trySend(Pair(null, null))
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("UserRepository", "Error getting active subscription: ${error.message}")
                    trySend(Pair(null, null))
                    return@addSnapshotListener
                }

                val activeSubscription = snapshot?.getString("activeSubscription")
                val expiryDate = snapshot?.getTimestamp("subscriptionExpiryDate")
                trySend(Pair(activeSubscription, expiryDate))
            }

        awaitClose { listener.remove() }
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
                val now = Timestamp.now()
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