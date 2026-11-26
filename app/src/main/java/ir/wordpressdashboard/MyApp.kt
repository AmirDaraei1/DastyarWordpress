package ir.wordpressdashboard

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import ir.wordpressdashboard.ui.util.AdManager
import okhttp3.OkHttpClient

@HiltAndroidApp
class MyApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        // مقداردهی اولیه‌ی تبلیغات تپسل (تا وقتی کلید واقعی وارد نشده، بی‌اثر است)
        AdManager.initialize(this)
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface CoilEntryPoint {
        fun okHttpClient(): OkHttpClient
    }

    override fun newImageLoader(): ImageLoader {
        val entryPoint = EntryPointAccessors.fromApplication(
            this,
            CoilEntryPoint::class.java
        )
        return ImageLoader.Builder(this)
            .okHttpClient(entryPoint.okHttpClient())
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }
}
