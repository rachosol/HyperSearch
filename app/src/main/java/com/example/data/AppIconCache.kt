package com.example.data

import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppIconCache {

    private val cache = object : LruCache<String, ImageBitmap>(96) {}

    fun getCached(packageName: String): ImageBitmap? = cache.get(packageName)

    fun evict(packageName: String) {
        cache.remove(packageName)
    }

    suspend fun loadIcon(context: Context, packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        return withContext(Dispatchers.IO) {
            cache.get(packageName)?.let { return@withContext it }
            val loaded = runCatching {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                drawable.toBitmap(width = 128, height = 128).asImageBitmap()
            }.getOrNull()
            if (loaded != null) {
                cache.put(packageName, loaded)
            }
            loaded
        }
    }
}
