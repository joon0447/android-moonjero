package studio.daily.moonjero.core.auth.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import studio.daily.moonjero.core.auth.model.AuthToken
import studio.daily.moonjero.core.network.ApiService
import studio.daily.moonjero.core.network.LoginRequest
import studio.daily.moonjero.core.network.LoginResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val apiService: ApiService
){
    /**
     * @param googleIdToken GoogleSignInAccount.idToken (UI에서 넘겨줌)
     * @return Firebase ID Token 포함한 AuthTokens
     */
    suspend fun signInWithGoogleIdToken(googleIdToken: String): Result<AuthToken> {
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(googleIdToken, null)

            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val user = authResult.user ?: throw IllegalStateException("Firebase user is null after Google login")

            val tokenResult = user.getIdToken(true).await()
            val firebaseIdToken = tokenResult.token ?: throw IllegalStateException("Firebase ID Token is null")

            AuthToken(
                firebaseIdToken = firebaseIdToken,
                uid = user.uid,
                email = user.email
            )
        }
    }

    suspend fun loginWithFirebaseToken(firebaseIdToken: String): Result<LoginResponse> {
        return runCatching {
            apiService.loginWithFirebase(LoginRequest(idToken = firebaseIdToken))
        }
    }

    fun getCurrentUserUid(): String? = firebaseAuth.currentUser?.uid
}