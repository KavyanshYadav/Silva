package com.example.silva

import android.app.ActivityManager
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.util.Log
import coil3.ImageLoader
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class App : Application(), SingletonImageLoader.Factory, ComponentCallbacks2 {

    companion object {
        private const val TAG = "App"
    }

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun onCreate() {
        super.onCreate()
        registerComponentCallbacks(this)
        Log.d(TAG, "App started | available RAM: ${availableMemoryMb()}MB")
    }

    // ── Coil singleton factory ────────────────────────────────────
    override fun newImageLoader(context: Context): ImageLoader = imageLoader

    // ── Memory pressure handling ──────────────────────────────────
    override fun onTrimMemory(level: Int) {
        super<Application>.onTrimMemory(level)
        val cache = imageLoader.memoryCache ?: return
        when (level) {
            TRIM_MEMORY_UI_HIDDEN -> {
                Log.d(TAG, "UI hidden — clearing image memory cache")
                cache.clear()
            }
            TRIM_MEMORY_RUNNING_CRITICAL,
            TRIM_MEMORY_RUNNING_LOW -> {
                Log.w(TAG, "Memory LOW — trimming image cache 50%")
                cache.trimToSize((cache.maxSize * 0.5).toLong())
            }
            TRIM_MEMORY_MODERATE,
            TRIM_MEMORY_RUNNING_MODERATE -> {
                Log.d(TAG, "Memory moderate — trimming image cache 25%")
                cache.trimToSize((cache.maxSize * 0.75).toLong())
            }
        }
    }

    override fun onLowMemory() {
        super<Application>.onLowMemory()
        Log.e(TAG, "onLowMemory — clearing ALL caches")
        imageLoader.memoryCache?.clear()
        imageLoader.diskCache?.clear()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super<Application>.onConfigurationChanged(newConfig)
    }

    override fun onTerminate() {
        super.onTerminate()
        unregisterComponentCallbacks(this)
    }

    private fun availableMemoryMb(): Int {
        val mi = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
        return (mi.availMem / 1024 / 1024).toInt()
    }
}
