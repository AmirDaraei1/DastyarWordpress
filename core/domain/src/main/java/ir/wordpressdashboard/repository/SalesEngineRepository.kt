package ir.wordpressdashboard.repository

import ir.wordpressdashboard.model.TorobPriceInfo

/** دسترسی به داده‌ی موتورهای فروش (فعلاً ترب). */
interface SalesEngineRepository {
    /** نام محصول را در ترب جستجو می‌کند و کمترین قیمت بازار را برمی‌گرداند. */
    suspend fun getTorobPrice(productName: String): TorobPriceInfo
}
