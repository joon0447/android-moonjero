package studio.daily.moonjero.feature.auth.manager

import android.app.Activity
import android.content.Context
import android.util.Log
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class KakaoUserInfo(
    val id: Long,
    val email: String?
)

@Singleton
class KakaoAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
){
    suspend fun loginWithKakao(): String = suspendCancellableCoroutine { continuation ->
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            when {
                error != null -> {
                    continuation.resumeWithException(error)
                }
                token != null -> {
                    continuation.resume(token.accessToken)
                }
                else -> {
                    continuation.resumeWithException(Exception("Unknown error"))
                }
            }
        }

        if(UserApiClient.instance.isKakaoTalkLoginAvailable(context)) {
            UserApiClient.instance.loginWithKakaoTalk(context) {token, error ->
                if(error != null) {
                    if(error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                        continuation.resumeWithException(error)
                        return@loginWithKakaoTalk
                    }
                } else if(token != null) {
                    continuation.resume(token.accessToken)
                }
            }
        } else {
            UserApiClient.instance.loginWithKakaoAccount(context, callback = callback)
        }
    }

    suspend fun getKakaoUserInfo(): KakaoUserInfo = suspendCancellableCoroutine { continuation ->
        UserApiClient.instance.me { user, error ->
            when {
                error != null -> {
                    continuation.resumeWithException(error)
                }
                user != null -> {
                    val userInfo = KakaoUserInfo(
                        id = user.id ?: throw Exception("카카오 사용자 ID를 가져올 수 없습니다."),
                        email = user.kakaoAccount?.email
                    )
                    continuation.resume(userInfo)
                }
                else -> {
                    continuation.resumeWithException(Exception("사용자 정보를 가져올 수 없습니다."))
                }
            }
        }
    }
}