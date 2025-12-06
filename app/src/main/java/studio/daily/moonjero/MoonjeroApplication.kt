package studio.daily.moonjero

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.kakao.sdk.common.KakaoSdk
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MoonjeroApplication : Application() {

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

    }
}