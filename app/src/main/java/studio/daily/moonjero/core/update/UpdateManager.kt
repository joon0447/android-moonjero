package studio.daily.moonjero.core.update

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateManager @Inject constructor() {
    private var activity: Activity? = null

    fun checkForUpdate(
        activity: Activity,
        onUpdateAvailable: () -> Unit,
        onNoUpdate: () -> Unit = {}
    ) {
        this.activity = activity
        val appUpdateManager = AppUpdateManagerFactory.create(activity)
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                onUpdateAvailable()
                Log.d("UpdateManager", "업데이트 필요")
            } else {
                Log.d("UpdateManager", "최신 버전업니다.")
                onNoUpdate()
            }
        }.addOnFailureListener { exception ->
            Log.e("UpdateManager", "업데이트 확인 실패: ${exception.message}")
        }
    }

    fun openPlayStore() {
        val act = activity ?: return

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("market://details?id=${act.packageName}")
                setPackage("com.android.vending")
            }
            act.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://play.google.com/store/apps/details?id=${act.packageName}")
                }
                act.startActivity(intent)
            }catch (e : Exception) {
                Log.e("UpdateManager", "PlayStore를 열 수 없습니다: ${e.message}")
            }
        }
    }
}