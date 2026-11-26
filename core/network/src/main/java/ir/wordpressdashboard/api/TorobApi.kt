package ir.wordpressdashboard.api

import ir.wordpressdashboard.model.TorobSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API عمومی (و غیررسمیِ) ترب برای «هوش قیمت».
 * base URL ثابت: https://api.torob.com/  — بدون هدر احراز هویت ووکامرس.
 */
interface TorobApi {
    @GET("v4/base-product/search/")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 0
    ): TorobSearchResponseDto
}
