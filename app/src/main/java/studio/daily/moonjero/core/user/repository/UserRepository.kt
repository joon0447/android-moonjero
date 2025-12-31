package studio.daily.moonjero.core.user.repository

import android.util.Log
import androidx.compose.ui.text.intl.Locale
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import studio.daily.moonjero.core.user.model.ActiveSubscription
import java.lang.reflect.Field
import java.text.SimpleDateFormat
import java.util.Date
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
                val freeCredits = snapshot?.getLong("freeCredits")?.toInt() ?: 0
                val totalCredits = credit + subscriptionCredits + freeCredits
                trySend(totalCredits)
            }

        awaitClose { listener.remove() }
    }

    /**
     * 무료 크레딧 지급
     */
    suspend fun checkAndGrantFreeCredits(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
            if(uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }
            val userDoc = firestore.collection("users").document(uid).get().await()
            val lastClaimedTimestamp = userDoc.getTimestamp("lastFreeCreditsClaimAt")
            val lastClaimedDate = lastClaimedTimestamp?.toDate()
            val now = Date()

            if (lastClaimedDate == null || hasPassedOneDay(lastClaimedDate, now)) {
                firestore.collection("users")
                    .document(uid)
                    .update(
                        mapOf(
                            "freeCredits" to 3,
                            "lastFreeCreditsClaimAt" to Timestamp.now()
                        )
                    )
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 광고 시청 후 크레딧 획득 기록
     */
    suspend fun recordAdCreditEarned(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
            if(uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val today = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(Date())

            val userRef = firestore.collection("users").document(uid)
            val document = userRef.get().await()

            val lastAdDate = document.getString("lastAdDate")
            val currentCount = if(lastAdDate == today) {
                document.getLong("dailyAdCount")?.toInt() ?: 0
            } else {
                0
            }

            val updates = hashMapOf<String, Any>(
                "lastAdDate" to today,
                "dailyAdCount" to (currentCount + 1),
                "lastAdWatchedAt" to FieldValue.serverTimestamp(),
                "credits" to FieldValue.increment(1)
            )

            userRef.update(updates).await()

            Log.d("UserRepository", "Ad credit earned. New count: ${currentCount + 1}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error recording ad credit: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 다음 광고까지 남은 시간 조회 (분 단위)
     */
    suspend fun getTimeUntilNextAd(): Result<Int> {
        return try {
            val uid = auth.currentUser?.uid
            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val document = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val lastAdWatchedAt = document.getTimestamp("lastAdWatchedAt")
            if (lastAdWatchedAt == null) {
                return Result.success(0) // 처음이면 바로 시청 가능
            }

            val now = Date()
            val lastWatchedDate = lastAdWatchedAt.toDate()
            val diffInMillis = now.time - lastWatchedDate.time
            val diffInMinutes = diffInMillis / (60 * 1000)

            val remainingMinutes = (30 - diffInMinutes).toInt()
            Result.success(if (remainingMinutes > 0) remainingMinutes else 0)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error getting time until next ad: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 광고 시청 가능 여부 확인 (하루 3개, 30분 간격)
     */
    suspend fun canWatchAdForCredit(): Result<Pair<Boolean, String>> {
        return try {
            val uid = auth.currentUser?.uid
            if(uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }
            val document = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val lastAdDate = document.getString("lastAdDate")
            val today = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(Date())
            val dailyCount = if (lastAdDate == today) {
                document.getLong("dailyAdCount")?.toInt() ?: 0
            } else {
                0
            }

            if(dailyCount >= 3) {
                return Result.success(Pair(false, "3개의 광고를 시청했습니다. 하루 최대 3개의 광고를 시청할 수 있습니다."))
            }

            val lastAdWatchedAt = document.getTimestamp("lastAdWatchedAt")
            if (lastAdWatchedAt != null) {
                val now = Date()
                val lastWatchedDate = lastAdWatchedAt.toDate()
                val diffInMills = now.time - lastWatchedDate.time
                val diffInMinutes = diffInMills / (60*1000)

                if(diffInMinutes < 30) {
                    val remainMinutes = 30 - diffInMinutes
                    return Result.success(
                        Pair(false, "${remainMinutes}분 후에 다시 시청할 수 있습니다.")
                    )
                }
            }
            Result.success(Pair(true, ""))
        } catch (e: Exception) {
            Log.e("UserRepository", "Error checking ad watch availability: ${e.message}")
            Result.failure(e)
        }
    }

    private fun hasPassedOneDay(lastDate: Date, currentDate: Date): Boolean {
        val diff = currentDate.time - lastDate.time
        val oneDayInMillis = 24 * 60 * 60 * 1000L
        return diff >= oneDayInMillis
    }

    suspend fun decreaseTotalCredit(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val userDoc = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val subscriptionCredits = userDoc.getLong("subscriptionCredits") ?: 0L
            val credits = userDoc.getLong("credits") ?: 0L
            val freeCredits = userDoc.getLong("freeCredits") ?: 0L

            if (freeCredits > 0) {
              firestore.collection("users")
                  .document(uid)
                  .update("freeCredits", FieldValue.increment(-1))
                  .await()
            } else if (subscriptionCredits > 0) {
                firestore.collection("users")
                    .document(uid)
                    .update("subscriptionCredits", FieldValue.increment(-1))
                    .await()
            } else if (credits > 0) {
                firestore.collection("users")
                    .document(uid)
                    .update("credits", FieldValue.increment(-1))
                    .await()
            } else {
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

    suspend fun getActiveSubscription(): ActiveSubscription? {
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

                if (membership == "free" || activeSubscription == null) {
                    null
                } else {
                    ActiveSubscription(
                        tier = membership,
                        productId = activeSubscription,
                        expiryDate = expiryDate
                    )
                }
            } catch (e: Exception) {
                Log.e("UserRepository", "Failed to get active subscription", e)
                null
            }
        }
    }

    suspend fun checkSubscriptionExpiry(): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid

            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val snapshot = firestore.collection("users")
                .document(uid)
                .get().await()

            val expiryDate = snapshot.getTimestamp("subscriptionExpiryDate")
            val activeSubscription = snapshot.getString("activeSubscription")

            if (activeSubscription != null && expiryDate != null) {
                val now = Timestamp.Companion.now()
                if (expiryDate.seconds < now.seconds) {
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
                    Log.d(
                        "UserRepository",
                        "Subscription still active until ${expiryDate.toDate()}"
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error checking subscription expiry: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 오늘 광고로 얻은 크레딧 개수 조회
     */
    suspend fun getTodayAdCreditCount(): Result<Int> {
        return try {
            val uid = auth.currentUser?.uid
            if (uid == null) {
                return Result.failure(Exception("사용자가 로그인되어 있지 않습니다."))
            }

            val document = firestore.collection("users")
                .document(uid)
                .get()
                .await()

            val lastAdDate = document.getString("lastAdDate")
            val today = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(Date())

            val count = if (lastAdDate == today) {
                document.getLong("dailyAdCount")?.toInt() ?: 0
            } else {
                0
            }

            Log.d("UserRepository", "Today ad credit count: $count")
            Result.success(count)
        } catch (e: Exception) {
            Log.e("UserRepository", "Error getting today ad credit count: ${e.message}")
            Result.failure(e)
        }
    }

    fun getTodayAdCountFlow(): Flow<Int> = flow {
        val uid = auth.currentUser?.uid ?: return@flow

        firestore.collection("users")
            .document(uid)
            .snapshots()
            .collect { snapshot ->
                val lastAdDate = snapshot.getString("lastAdDate")
                val today = SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(Date())

                val count = if (lastAdDate == today) {
                    snapshot.getLong("dailyAdCount")?.toInt() ?: 0
                } else {
                    0
                }

                emit(count)
            }
    }


}