package com.manarimjesse.diceless.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.util.DebugLogger
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient

@HiltAndroidApp
class DicelessApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request()
                            .newBuilder()
                            .addHeader(
                                "User-Agent",
                                "DiceLessApp/1.0 (Android)"
                            )
                            .addHeader(
                                "Accept",
                                "application/json,image/*"
                            )
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            }
            .logger(DebugLogger())
            .crossfade(true)
            .build()
    }
}