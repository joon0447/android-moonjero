package studio.daily.moonjero.core.auth.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import studio.daily.moonjero.core.auth.model.AuthToken
import studio.daily.moonjero.core.network.ApiService
import studio.daily.moonjero.core.network.login.LoginRequest
import studio.daily.moonjero.core.network.login.LoginResponse
import studio.daily.moonjero.core.network.model.AuthProvider
import studio.daily.moonjero.core.network.signup.SignUpRequest
import studio.daily.moonjero.core.network.signup.SignUpResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val apiService: ApiService
) {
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
}