package studio.daily.moonjero.feature.onboarding.client

import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.lang.Exception

class GoogleSignInClient(
    private val credentialManager: CredentialManager,
    private val googleIdRequest: GetCredentialRequest
) {
    suspend fun getGoogleIdToken(activity: Activity): String? {
        return try{
            val result = credentialManager.getCredential(
                context = activity,
                request = googleIdRequest
            )

            val credential = result.credential
            if(credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleIdCredential.idToken

                Log.d("GoogleLogin", "Google ID Token : $googleIdToken")
                googleIdToken
            } else {
                Log.e("GoogleLogin", "Unexpected credential type: ${credential::class.java}")
                null
            }
        }catch(e: Exception) {
            Log.e("GoogleLogin", "GetCredentialException: ${e.message}", e)
            null
        }
    }
}