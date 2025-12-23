package studio.daily.moonjero.core.network.auth.repository

import android.net.Uri
import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import studio.daily.moonjero.core.network.auth.model.AuthToken
import studio.daily.moonjero.core.network.auth.service.ApiService
import studio.daily.moonjero.core.network.auth.model.login.LoginRequest
import studio.daily.moonjero.core.network.auth.model.login.LoginResponse
import studio.daily.moonjero.core.network.auth.model.AuthProvider
import studio.daily.moonjero.core.network.auth.model.email.CheckEmailRequest
import studio.daily.moonjero.core.network.auth.model.email.CheckEmailResponse
import studio.daily.moonjero.core.network.auth.model.signup.SignUpRequest
import studio.daily.moonjero.core.network.auth.model.signup.SignUpResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Keep
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
) {

    fun getCurrentUser() = firebaseAuth.currentUser

    suspend fun checkEmailExists(email: String): Result<CheckEmailResponse> = withContext(
        Dispatchers.IO
    ) {
        runCatching {
            apiService.checkEmailExists(CheckEmailRequest(email = email))
        }
    }

    suspend fun signInWithEmailPassword(email: String, password: String): Result<Unit> {
        return try {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
            Log.d("FirebaseAuthRepository", "Signed in successfully: $email")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirebaseAuthRepository", "Sign in failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun sendSignInLinkToEmail(
        email: String,
        isNewUser: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://moonjero-b7ffc.firebaseapp.com?email=${Uri.encode(email)}&isNewUser=$isNewUser")
                .setHandleCodeInApp(true)
                .setAndroidPackageName(
                    "studio.daily.moonjero",
                    true,
                    null
                )
                .build()

            firebaseAuth.sendSignInLinkToEmail(email, actionCodeSettings).await()
            Unit
        }
    }

    suspend fun signInWithEmailLink(
        email: String,
        emailLink: String
    ): Result<AuthToken> = withContext(Dispatchers.IO) {
        runCatching {
            val authResult = firebaseAuth.signInWithEmailLink(email, emailLink).await()
            val user = authResult.user
                ?: throw IllegalStateException("Firebase user is null after email link")

            val tokenResult = user.getIdToken(true).await()
            val firebaseIdToken =
                tokenResult.token ?: throw IllegalStateException("Firebase Id Token is null")

            AuthToken(
                firebaseIdToken = firebaseIdToken,
                uid = user.uid,
                email = user.email
            )
        }
    }

    fun isSignInWithEmailLink(emailLink: String): Boolean {
        return firebaseAuth.isSignInWithEmailLink(emailLink)
    }

    suspend fun checkUserExists(uid: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        runCatching {
            apiService.loginWithFirebase(LoginRequest(uid = uid))
        }
    }

    /**
     * @param googleIdToken GoogleSignInAccount.idToken (UI에서 넘겨줌)
     * @return Firebase ID Token 포함한 AuthTokens
     */
    suspend fun signInWithGoogleIdToken(googleIdToken: String): Result<AuthToken> {
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(googleIdToken, null)

            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val user = authResult.user
                ?: throw IllegalStateException("Firebase user is null after Google login")

            val tokenResult = user.getIdToken(true).await()
            val firebaseIdToken =
                tokenResult.token ?: throw IllegalStateException("Firebase ID Token is null")

            AuthToken(
                firebaseIdToken = firebaseIdToken,
                uid = user.uid,
                email = user.email
            )
        }
    }

    suspend fun loginWithFirebaseToken(uid: String): Result<LoginResponse> {
        return runCatching {
            apiService.loginWithFirebase(LoginRequest(uid = uid))
        }
    }

    suspend fun loginWithCustomToken(customToken: String): String = withContext(Dispatchers.IO) {
        val result = firebaseAuth.signInWithCustomToken(customToken).await()
        result.user?.uid ?: throw Exception("Firebase UID를 가져올 수 없습니다.")
    }

    suspend fun signUp(
        uid: String,
        termsAgreed: Boolean,
        privacyPolicyAgreed: Boolean,
        provider: AuthProvider
    ): Result<SignUpResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val request = SignUpRequest(
                uid = uid,
                termsAgreed = termsAgreed,
                privacyPolicyAgreed = privacyPolicyAgreed,
                provider = provider
            )
            val response = apiService.signUpWithFirebase(request)

            if (response.success) {
                response
            } else {
                throw IllegalStateException(response.message)
            }
        }
    }

    suspend fun logout() = suspendCoroutine { continuation ->
        firebaseAuth.signOut()
        continuation.resume(Unit)
    }

    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: return Result.failure(Exception("No User"))
            val userId = user.uid

            firestore.collection("users").document(userId).delete().await()

            user.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}