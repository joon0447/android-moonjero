package studio.daily.moonjero

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import studio.daily.moonjero.core.billing.repository.BillingRepository
import studio.daily.moonjero.core.user.repository.UserRepository
import javax.inject.Inject

@HiltAndroidApp
class MoonjeroApplication : Application() {

    @Inject
    lateinit var billingRepository: BillingRepository

    @Inject
    lateinit var userRepository: UserRepository

    private  val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        //파이어베이스 초기화
        FirebaseApp.initializeApp(this)

        // 카카오 SDK
        try{
            KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)
            Log.d("KakaoSDK", "key: ${BuildConfig.KAKAO_NATIVE_APP_KEY}")
        } catch(e: Exception){
            Log.e("KakaoSDK", "failed", e)
        }

        // 애드몹 초기화
        MobileAds.initialize(this) { initializationStatus ->
            Log.d("AdMob", "AdMob initialized: ${initializationStatus.adapterStatusMap}")
        }

        //미처리 구매 확인
        checkUnprocessedPurchases()

        //구독 만료 체크
        checkSubscriptionExpiry()

        //무료 크레딧 지급
        checkAndGrantFreeCredits()
    }

    private fun checkUnprocessedPurchases() {
        applicationScope.launch {
            Log.d(TAG, "Starting unprocessed purchases check...")

            var retryCount = 0
            var success = false

            while (retryCount < MAX_RETRY_COUNT && !success) {
                try {
                    // 첫 시도는 3초 대기, 재시도는 2초씩 추가 대기
                    val delayTime = INITIAL_DELAY + (retryCount * 2000L)
                    delay(delayTime)

                    Log.d(TAG, "Querying purchases (attempt ${retryCount + 1}/$MAX_RETRY_COUNT)...")
                    billingRepository.queryPurchases()

                    Log.d(TAG, "Successfully queried purchases")
                    success = true

                } catch (e: Exception) {
                    retryCount++
                    Log.e(TAG, "Error checking purchases (attempt $retryCount): ${e.message}", e)

                    if (retryCount >= MAX_RETRY_COUNT) {
                        Log.e(TAG, "Max retry count reached for purchase check")
                    }
                }
            }
        }
    }

    private fun checkSubscriptionExpiry() {
        applicationScope.launch {
            Log.d(TAG, "Starting subscription expiry check..")

            try {
                delay(1000L)
                val result = userRepository.checkSubscriptionExpiry()
                if(result.isSuccess) {
                    Log.d(TAG, "Subscription expiry check completed successfully")
                } else {
                    Log.e(TAG, "Subscription expiry check failed: ${result.exceptionOrNull()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during subscription expiry check", e)
            }
        }
    }

    private fun checkAndGrantFreeCredits() {
        applicationScope.launch {
            try {
                delay(1000L)
                val result = userRepository.checkAndGrantFreeCredits()
                if(result.isSuccess) {
                    Log.d(TAG, "무료 크레딧 지급 완료")
                } else {
                    Log.e(TAG, "무료 크레딧 지급 중 오류 발생 : ${result.exceptionOrNull()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "무료 크레딧 지급 중 오류 발생", e)
            }
        }
    }

    companion object {
        private const val TAG = "MoonjeroApp"
        private const val MAX_RETRY_COUNT = 3
        private const val INITIAL_DELAY = 3000L // 3초
    }
}