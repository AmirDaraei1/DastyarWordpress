package ir.wordpressdashboard.ui.util

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * نسخه‌ی گوگل‌پلی — تبلیغ تمام‌صفحه (Interstitial) با AdMob، بعد از ثبت هر محصول.
 *
 * ⚠️ الان از «Ad Unit ID و App ID تستیِ رسمیِ گوگل» استفاده می‌شود تا بدون حساب AdMob
 * و بدون ریسک نقض سیاست، قابل تست باشد (همیشه تبلیغِ تست نشان می‌دهد).
 *
 * قبل از انتشار نهایی، این دو مقدار را با مقادیر واقعیِ حساب AdMob خودت جایگزین کن:
 *   1) Ad Unit ID → همین فایل، ثابتِ AD_UNIT_ID
 *   2) App ID     → فایل feature/home/src/play/AndroidManifest.xml
 */
object AdManager {

    // تبلیغاتِ گوگل (AdMob) فعلاً غیرفعال است — برای فعال‌سازیِ دوباره این را true کن.
    private const val ADS_ENABLED = false

    // Ad Unit ID تستیِ رسمیِ گوگل برای Interstitial (برای انتشار با مقدار واقعی جایگزین شود)
    private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    private var initialized = false
    private var interstitialAd: InterstitialAd? = null

    /** یک‌بار در MyApp.onCreate صدا زده می‌شود. */
    fun initialize(context: Context) {
        if (!ADS_ENABLED) return
        if (initialized) return
        initialized = true
        MobileAds.initialize(context.applicationContext) {}
    }

    /** پیش‌بارگذاری تبلیغ — هنگام باز شدن صفحه‌ی افزودن محصول صدا زده می‌شود. */
    fun preloadInterstitial(activity: Activity) {
        if (!ADS_ENABLED) return
        if (interstitialAd != null) return
        InterstitialAd.load(
            activity,
            AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    /**
     * نمایش تبلیغ تمام‌صفحه — بعد از ثبت موفق محصول.
     * اگر تبلیغی آماده نباشد، بی‌سروصدا رد می‌شود.
     */
    fun showInterstitial(activity: Activity, onFinished: () -> Unit = {}) {
        if (!ADS_ENABLED) {
            onFinished()
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            onFinished()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                // تبلیغ بعدی را برای دفعه‌ی بعد آماده کن
                preloadInterstitial(activity)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                onFinished()
            }
        }
        ad.show(activity)
        interstitialAd = null
    }
}
