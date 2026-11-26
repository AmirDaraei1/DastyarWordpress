package ir.wordpressdashboard.repository

import ir.wordpressdashboard.datasource.SalesEngineRemoteDataSource
import ir.wordpressdashboard.model.TorobPriceInfo
import javax.inject.Inject

class SalesEngineRepositoryImpl @Inject constructor(
    private val remote: SalesEngineRemoteDataSource
) : SalesEngineRepository {

    override suspend fun getTorobPrice(productName: String): TorobPriceInfo {
        val response = remote.searchTorob(productName.trim())
        val candidates = response.results
        if (candidates.isEmpty()) return TorobPriceInfo(found = false)

        val qTokens = tokenize(normalize(productName))
        if (qTokens.isEmpty()) return TorobPriceInfo(found = false)

        // به‌جای «اولین نتیجه»، بین چند نتیجه‌ی بالای ترب بهترین تطبیق را بر اساس
        // امتیازِ شباهتِ نام انتخاب می‌کنیم تا محصول به اشتباه با کالای دیگری تطبیق نخورد.
        var best = candidates.first()
        var bestScore = -1.0
        for (c in candidates) {
            val candName = listOfNotNull(c.name1, c.name2).joinToString(" ")
            val score = matchScore(qTokens, tokenize(normalize(candName)))
            if (score > bestScore) {
                bestScore = score
                best = c
            }
        }

        // اگر بهترین تطبیق هم خیلی ضعیف بود، «پیدا نشد» تا قیمتِ اشتباه نشان داده نشود.
        if (bestScore < MIN_MATCH) return TorobPriceInfo(found = false)

        val priceFromText = best.priceText
            ?.filter { it.isDigit() }
            ?.takeIf { it.isNotEmpty() }
            ?.toLongOrNull()
        val lowest = best.price?.takeIf { it > 0 } ?: priceFromText

        val url = best.webClientAbsoluteUrl?.let {
            if (it.startsWith("http")) it else "https://torob.com$it"
        }

        return TorobPriceInfo(
            found = true,
            matchedName = best.name1 ?: best.name2,
            lowestPrice = lowest,
            lowestPriceText = best.priceText,
            shopText = best.shopText,
            torobUrl = url,
            imageUrl = best.imageUrl,
            confident = bestScore >= CONFIDENT_MATCH
        )
    }

    // ── تطبیقِ نامِ محصول ────────────────────────────────────────────────────

    /** امتیازِ شباهت بین توکن‌های پرس‌وجو و کاندید (۰ تا ۱). */
    private fun matchScore(q: Set<String>, c: Set<String>): Double {
        if (q.isEmpty() || c.isEmpty()) return 0.0
        val common = q.count { it in c }
        if (common == 0) return 0.0
        var score = common.toDouble() / minOf(q.size, c.size)
        // مدل/عدد قوی‌ترین نشانه‌ی هویتِ محصول است؛ اگر پرس‌وجو عدد/مدل دارد ولی
        // در کاندید نیست، احتمالاً کالای دیگری است → جریمه‌ی سنگین.
        val qNums = q.filter { t -> t.any { ch -> ch.isDigit() } }
        if (qNums.isNotEmpty() && qNums.none { it in c }) score *= 0.35
        return score.coerceIn(0.0, 1.0)
    }

    private fun tokenize(normalized: String): Set<String> =
        normalized.split(' ')
            .filter { it.isNotBlank() && it !in STOPWORDS && (it.length >= 2 || it.any { ch -> ch.isDigit() }) }
            .toSet()

    /** نرمال‌سازی: حروف عربی→فارسی، ارقام فارسی/عربی→لاتین، نیم‌فاصله و نشانه‌ها حذف. */
    private fun normalize(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s.lowercase()) {
            sb.append(
                when (ch) {
                    'ي' -> 'ی'
                    'ك' -> 'ک'
                    'ۀ', 'ة' -> 'ه'
                    'أ', 'إ', 'آ' -> 'ا'
                    in '۰'..'۹' -> '0' + (ch - '۰')   // ارقام فارسی → لاتین
                    in '٠'..'٩' -> '0' + (ch - '٠')   // ارقام عربی → لاتین
                    else -> ch
                }
            )
        }
        return sb.toString()
            .replace(Regex("[^\\p{L}\\p{Nd}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    companion object {
        // زیر MIN_MATCH یعنی «پیدا نشد»؛ زیر CONFIDENT_MATCH یعنی «تطبیق نامطمئن».
        private const val MIN_MATCH = 0.34
        private const val CONFIDENT_MATCH = 0.60

        // کلماتِ پرتکرار و کم‌ارزش که نباید مبنای تطبیق باشند.
        private val STOPWORDS = setOf(
            "گوشی", "موبایل", "اصلی", "اورجینال", "مدل", "رنگ", "کالا", "کالای",
            "ست", "بسته", "عدد", "با", "و", "در", "the", "for", "new", "original", "phone"
        )
    }
}
