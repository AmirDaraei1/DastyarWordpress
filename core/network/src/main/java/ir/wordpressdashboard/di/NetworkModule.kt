package ir.wordpressdashboard.di

import android.util.Base64
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.wordpressdashboard.api.MediaApi
import ir.wordpressdashboard.api.PostApi
import ir.wordpressdashboard.api.ProductApi
import ir.wordpressdashboard.api.TorobApi
import ir.wordpressdashboard.provider.CredentialsManager
import ir.wordpressdashboard.repository.CredentialsRepository
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class WpRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class UploadRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TorobRetrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindCredentialsRepository(
        credentialsManager: CredentialsManager
    ): CredentialsRepository

    companion object {

        /** Basic Auth با UTF-8 — سازگار با وردپرس/WooCommerce */
        fun buildBasicAuthHeader(consumerKey: String, consumerSecret: String): String {
            val credentials = "$consumerKey:$consumerSecret"
            val encoded = Base64.encodeToString(
                credentials.toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )
            return "Basic $encoded"
        }

        @Provides
        @Singleton
        fun provideOkHttpClient(credentialsManager: CredentialsManager): OkHttpClient {
            val logging = HttpLoggingInterceptor()
            // Log body only in debug builds — never expose credentials/responses in production
            logging.level = if (credentialsManager.isDebugBuild)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE

            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val req = if (original.header("Authorization") == null) {
                    val cleanPass = credentialsManager.wpAppPassword.replace(" ", "")
                    val auth = buildBasicAuthHeader(credentialsManager.wpUsername, cleanPass)
                    original.newBuilder().addHeader("Authorization", auth).build()
                } else original
                chain.proceed(req)
            }

            return OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build()
        }

        // ── OkHttpClient مخصوص آپلود/حذف media — با WP Application Password ──
        @Provides
        @Singleton
        @UploadRetrofit
        fun provideUploadOkHttpClient(credentialsManager: CredentialsManager): OkHttpClient {
            val logging = HttpLoggingInterceptor()
            logging.level = if (credentialsManager.isDebugBuild)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE

            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val req = if (original.header("Authorization") == null) {
                    val cleanPass = credentialsManager.wpAppPassword.replace(" ", "")
                    val auth = buildBasicAuthHeader(credentialsManager.wpUsername, cleanPass)
                    original.newBuilder().addHeader("Authorization", auth).build()
                } else {
                    original
                }
                chain.proceed(req)
            }

            return OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(180, TimeUnit.SECONDS)
                .writeTimeout(180, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build()
        }

        @Provides
        @Singleton
        fun provideJson(): Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        @Provides
        @Singleton
        fun provideRetrofit(
            okHttpClient: OkHttpClient,
            credentialsManager: CredentialsManager,
            json: Json
        ): Retrofit {
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl(credentialsManager.baseUrl)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
        }

        @Provides
        @Singleton
        fun provideProductApi(retrofit: Retrofit): ProductApi =
            retrofit.create(ProductApi::class.java)

        // ── ترب: کلاینت بدون احراز هویت + Retrofit با base URL ثابت api.torob.com ──
        // نکته‌ی امنیتی: این کلاینت authInterceptor ندارد تا رمز ووکامرس هرگز به ترب ارسال نشود.
        @Provides
        @Singleton
        @TorobRetrofit
        fun provideTorobOkHttpClient(credentialsManager: CredentialsManager): OkHttpClient {
            val logging = HttpLoggingInterceptor()
            logging.level = if (credentialsManager.isDebugBuild)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE

            return OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build()
        }

        @Provides
        @Singleton
        fun provideTorobApi(
            @TorobRetrofit torobOkHttpClient: OkHttpClient,
            json: Json
        ): TorobApi {
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl("https://api.torob.com/")
                .client(torobOkHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(TorobApi::class.java)
        }

        @Provides
        @Singleton
        @WpRetrofit
        fun provideWpRetrofit(
            okHttpClient: OkHttpClient,
            credentialsManager: CredentialsManager,
            json: Json
        ): Retrofit {
            val wcBase = credentialsManager.baseUrl
            val wpBase = if (wcBase.contains("wc/v3")) {
                wcBase.substringBefore("wc/v3")
            } else {
                wcBase
            }
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl(wpBase)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
        }

        @Provides
        @Singleton
        fun providePostApi(
            @UploadRetrofit uploadOkHttpClient: OkHttpClient,
            credentialsManager: CredentialsManager,
            json: Json
        ): PostApi {
            val wcBase = credentialsManager.baseUrl
            val wpBase = if (wcBase.contains("wc/v3")) wcBase.substringBefore("wc/v3") else wcBase
            val contentType = "application/json".toMediaType()
            return Retrofit.Builder()
                .baseUrl(wpBase)
                .client(uploadOkHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(PostApi::class.java)
        }

        @Provides
        @Singleton
        fun provideMediaApi(
            @UploadRetrofit uploadOkHttpClient: OkHttpClient,
            credentialsManager: CredentialsManager,
            json: Json
        ): MediaApi {
            val wcBase = credentialsManager.baseUrl
            val wpBase = if (wcBase.contains("wc/v3")) {
                wcBase.substringBefore("wc/v3")
            } else {
                wcBase
            }
            val contentType = "application/json".toMediaType()
            val wpAuthRetrofit = Retrofit.Builder()
                .baseUrl(wpBase)
                .client(uploadOkHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
            return wpAuthRetrofit.create(MediaApi::class.java)
        }

        @Provides
        @Singleton
        fun provideUploadMediaApi(
            @UploadRetrofit uploadOkHttpClient: OkHttpClient,
            credentialsManager: CredentialsManager,
            json: Json
        ): ir.wordpressdashboard.datasource.MediaUploadDataSource {
            val wcBase = credentialsManager.baseUrl
            val wpBase = if (wcBase.contains("wc/v3")) {
                wcBase.substringBefore("wc/v3")
            } else {
                wcBase
            }
            val contentType = "application/json".toMediaType()
            val uploadRetrofit = Retrofit.Builder()
                .baseUrl(wpBase)
                .client(uploadOkHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
            val uploadApi = uploadRetrofit.create(MediaApi::class.java)
            return ir.wordpressdashboard.datasource.MediaUploadDataSource(uploadApi, credentialsManager)
        }
    }
}