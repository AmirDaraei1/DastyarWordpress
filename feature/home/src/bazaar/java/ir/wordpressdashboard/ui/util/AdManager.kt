package ir.wordpressdashboard.ui.util

import android.app.Activity
import android.content.Context
import ir.tapsell.plus.AdRequestCallback
import ir.tapsell.plus.AdShowListener
import ir.tapsell.plus.TapsellPlus
import ir.tapsell.plus.TapsellPlusInitListener
import ir.tapsell.plus.model.AdNetworkError
import ir.tapsell.plus.model.AdNetworks
import ir.tapsell.plus.model.TapsellPlusAdModel
import ir.tapsell.plus.model.TapsellPlusErrorModel

/**
 * مدیریت تبلیغات تپسل (Tapsell Plus) — تبلیغ تمام‌صفحه (Interstitial).
 *
 * فقط برای نسخه‌ی کافه‌بازار مناسب است (تپسل ریالی و بدون نیاز به گوگل‌سرویس کار می‌کند).
 * وقتی گوگل‌پلی را اضافه کردی، این را با Product Flavor از نسخه‌ی پلی جدا کن.
 *
 * ⚠️ قبل از انتشار، دو مقدار زیر را از پنل تپسل (panel.tapsell.ir) بگیر و جایگزین کن.
 * تا وقتی مقدار واقعی وارد نشده، این کلاس کاملاً بی‌اثر است و هیچ کاری نمی‌کند
 * (پس اگر بدون تنظیم کلید هم build بگیری، چیزی خراب نمی‌شود).
 */
object AdManager {

    private const val TAPSELL_APP_KEY = "YOUR_TAPSELL_APP_KEY"
    private const val ZONE_INTERSTITIAL = "YOUR_INTERSTITIAL_ZONE_ID"

    private val isConfigured: Boolean
        get() = !TAPSELL_APP_KEY.startsWith("YOUR_")

    private var initialized = false
    private var interstitialResponseId: String? = null

    /** یک‌بار در MyApp.onCreate صدا زده می‌شود. */
    fun initialize(context: Context) {
        if (initialized || !isConfigured) return
        initialized = true
        TapsellPlus.initialize(
            context.applicationContext,
            TAPSELL_APP_KEY,
            object : TapsellPlusInitListener {
                override fun onInitializeSuccess(adNetworks: AdNetworks?) {}
                override fun onInitializeFailed(adNetworks: AdNetworks?, error: AdNetworkError?) {}
            }
        )
    }

    /**
     * پیش‌بارگذاری تبلیغ تمام‌صفحه — هنگام باز شدن صفحه‌ی افزودن محصول صدا زده می‌شود
     * تا هنگام ثبت محصول، تبلیغ آماده‌ی نمایش باشد.
     */
    fun preloadInterstitial(activity: Activity) {
        if (!isConfigured) return
        TapsellPlus.requestInterstitialAd(
            activity,
            ZONE_INTERSTITIAL,
            object : AdRequestCallback() {
                override fun response(tapsellPlusAdModel: TapsellPlusAdModel) {
                    super.response(tapsellPlusAdModel)
                    interstitialResponseId = tapsellPlusAdModel.responseId
                }

                override fun error(message: String?) {
                    interstitialResponseId = null
                }
            }
        )
    }

    /**
     * نمایش تبلیغ تمام‌صفحه — بعد از ثبت موفق محصول صدا زده می‌شود.
     * اگر تبلیغی آماده نباشد، بی‌سروصدا رد می‌شود (تجربه‌ی کاربر مختل نمی‌شود).
     */
    fun showInterstitial(activity: Activity, onFinished: () -> Unit = {}) {
        val id = interstitialResponseId
        if (id == null) {
            onFinished()
            return
        }
        interstitialResponseId = null
        TapsellPlus.showInterstitialAd(
            activity,
            id,
            object : AdShowListener() {
                override fun onOpened(tapsellPlusAdModel: TapsellPlusAdModel?) {
                    super.onOpened(tapsellPlusAdModel)
                }

                override fun onClosed(tapsellPlusAdModel: TapsellPlusAdModel?) {
                    super.onClosed(tapsellPlusAdModel)
                    // تبلیغ بعدی را از پیش بارگذاری کن تا دفعه‌ی بعد آماده باشد
                    preloadInterstitial(activity)
                    onFinished()
                }

                override fun onError(tapsellPlusErrorModel: TapsellPlusErrorModel?) {
                    super.onError(tapsellPlusErrorModel)
                    onFinished()
                }
            }
        )
    }
}
