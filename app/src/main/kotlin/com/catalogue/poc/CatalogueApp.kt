package com.catalogue.poc

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

@HiltAndroidApp
class CatalogueApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient {
                // The API may wait up to 20 s for the upstream image host on a cold cache.
                OkHttpClient.Builder()
                    .readTimeout(30, TimeUnit.SECONDS)
                    .callTimeout(40, TimeUnit.SECONDS)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
