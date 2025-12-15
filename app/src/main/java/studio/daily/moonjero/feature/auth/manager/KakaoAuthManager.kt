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
    suspend fun loginWithKakao(activity: Activity): String = suspendCancellableCoroutine { continuation ->
        Log.d("KakaoAuth", "🔵 loginWithKakao 시작")
        Log.d("KakaoAuth", "Activity: ${activity.javaClass.simpleName}")

        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            when {
                error != null -> {
                    Log.e("KakaoAuth", "❌ 로그인 실패: ${error.message}", error)
                    continuation.resumeWithException(error)
                }
                token != null -> {
                    Log.d("KakaoAuth", "✅ 로그인 성공")
                    continuation.resume(token.accessToken)
                }
                else -> {
                    Log.e("KakaoAuth", "❌ 알 수 없는 오류")
                    continuation.resumeWithException(Exception("Unknown error"))
                }
            }
        }

        if(UserApiClient.instance.isKakaoTalkLoginAvailable(activity)) {
            Log.d("KakaoAuth", "🔵 카카오톡 앱으로 로그인 시도")
            UserApiClient.instance.loginWithKakaoTalk(activity) {token, error ->
                if(error != null) {
                    if(error is ClientError && error.reason == ClientErrorCause.Cancelled) {
                        Log.d("KakaoAuth", "⚠️ 사용자가 취소함")
                        continuation.resumeWithException(error)
                        return@loginWithKakaoTalk
                    } else {
                        // ✅ 카카오톡 실패 시 카카오 계정으로 재시도
                        Log.w("KakaoAuth", "⚠️ 카카오톡 로그인 실패, 카카오 계정으로 재시도")
                        UserApiClient.instance.loginWithKakaoAccount(activity, callback = callback)
                    }
                } else if(token != null) {
                    Log.d("KakaoAuth", "✅ 카카오톡으로 로그인 성공")
                    continuation.resume(token.accessToken)
                }
            }
        } else {
            Log.d("KakaoAuth", "🔵 카카오톡 미설치, 카카오 계정으로 로그인")
            UserApiClient.instance.loginWithKakaoAccount(activity, callback = callback)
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