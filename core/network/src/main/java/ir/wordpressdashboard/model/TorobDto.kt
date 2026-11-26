@file:OptIn(kotlinx.serialization.InternalSerializationApi::class)
package ir.wordpressdashboard.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * پاسخ endpoint جستجوی ترب:
 *   GET https://api.torob.com/v4/base-product/search/?q=<name>&page=0
 *
 * چون این API عمومی و «مستندنشده» است، همه‌ی فیلدها nullable/پیش‌فرض هستند تا
 * نبودن یا تغییر یک فیلد باعث خطای دیسریالایز نشود (ignoreUnknownKeys هم روشن است).
 */
@Serializable
data class TorobSearchResponseDto(
    val results: List<TorobResultDto> = emptyList(),
    val count: Int = 0
)

@Serializable
data class TorobResultDto(
    @SerialName("random_key") val randomKey: String? = null,
    @SerialName("name1") val name1: String? = null,
    @SerialName("name2") val name2: String? = null,
    // کمترین قیمت بازار برای این محصول (تومان)
    @SerialName("price") val price: Long? = null,
    @SerialName("price_text") val priceText: String? = null,
    // مثل «۱۲ فروشگاه»
    @SerialName("shop_text") val shopText: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    // لینک (اغلب نسبی) صفحه‌ی محصول در ترب
    @SerialName("web_client_absolute_url") val webClientAbsoluteUrl: String? = null,
    @SerialName("more_info_url") val moreInfoUrl: String? = null
)
