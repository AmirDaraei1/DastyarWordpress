package ir.wordpressdashboard.model

/** نتیجه‌ی هوش قیمت ترب برای یک محصول. */
data class TorobPriceInfo(
    val found: Boolean,
    val matchedName: String? = null,   // نام محصول منطبق در ترب (برای اطمینان از درستی تطبیق)
    val lowestPrice: Long? = null,     // کمترین قیمت بازار (تومان)
    val lowestPriceText: String? = null,
    val shopText: String? = null,      // مثل «۱۲ فروشگاه»
    val torobUrl: String? = null,
    val imageUrl: String? = null,
    val confident: Boolean = true      // آیا تطبیق مطمئن است؟ (اگر نه، در UI هشدار داده می‌شود)
)
