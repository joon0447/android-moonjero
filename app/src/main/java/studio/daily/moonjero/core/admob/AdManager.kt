package studio.daily.moonjero.core.admob

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    companion object {
        //테스트 광고 코드
        private const val REWARDED_AD_UNIT_AD = "ca-app-pub-3940256099942544/5224354917"

        //보상형 광고 코드
        // ca-app-pub-3271836049618680/9119994810
//        private const val REWARDED_AD_UNIT_AD = "ca-app-pub-3271836049618680/9119994810"
    }

    fun loadRewardedAd(
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (String) -> Unit = {}
    ) {
       if(isLoading) {
           Log.d("AdManager", "Ad is already loading")
           return
       }

        if(rewardedAd != null) {
            Log.d("AdManager", "Ad already loaded")
            onAdLoaded()
            return
        }

        isLoading = true
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            REWARDED_AD_UNIT_AD,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d("AdManager", "RewardedAd")
                    rewardedAd = ad
                    isLoading = false
                    onAdLoaded()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e("AdManager", "Rewarded ad failed to load: ${error.message}")
                    rewardedAd = null
                    isLoading = false
                    onAdFailedToLoad(error.message)
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: (Int) -> Unit,
        onAdDismissed: () -> Unit = {},
        onAdNotReady: () -> Unit = {}
    ) {
        val ad = rewardedAd

        if (ad != null) {
            ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d("AdManager", "Ad dismissed")
                    rewardedAd = null
                    onAdDismissed()
                    // 다음 광고 미리 로드
                    loadRewardedAd()
                }

                override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                    Log.e("AdManager", "Ad failed to show: ${error.message}")
                    rewardedAd = null
                    onAdDismissed()
                    // 재시도를 위해 다시 로드
                    loadRewardedAd()
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d("AdManager", "Ad showed fullscreen content")
                    rewardedAd = null // 광고 표시 시작 시 null로 설정
                }
            }

            ad.show(activity) { rewardItem ->
                Log.d("AdManager", "User earned reward: ${rewardItem.amount}")
                onUserEarnedReward(rewardItem.amount)
            }
        } else {
            Log.w("AdManager", "Rewarded ad is not ready yet")
            onAdNotReady()
            // 광고가 준비되지 않았으면 로드 시도
            if (!isLoading) {
                loadRewardedAd()
            }
        }
    }

    fun isAdReady(): Boolean = rewardedAd != null && !isLoading
}