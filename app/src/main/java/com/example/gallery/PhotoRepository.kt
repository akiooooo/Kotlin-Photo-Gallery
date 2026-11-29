package com.example.gallery

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class Photo(val id: String, val imageUrl: String, val aspectRatio: Float)

class PhotoRepository(context: Context) {
    private val cache = context.getSharedPreferences("photo_pages", Context.MODE_PRIVATE)
    private val baseUrl = context.getString(R.string.api_base_url)
    private val thumbnailWidth = context.resources.getInteger(R.integer.thumbnail_width)
    val pageSize = context.resources.getInteger(R.integer.page_size)

    suspend fun getPage(page: Int): List<Photo> = withContext(Dispatchers.IO) {
        val key = "page_${page}_$pageSize"
        // сначала ищем страницу в кэше
        val cached = cache.getString(key, null)
        if (cached != null) return@withContext parsePhotos(cached)

        val connection = URL("$baseUrl/v2/list?page=$page&limit=$pageSize")
            .openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            val photos = parsePhotos(json)
            if (photos.isNotEmpty()) cache.edit { putString(key, json) }
            photos
        } finally {
            connection.disconnect()
        }
    }

    private fun parsePhotos(json: String): List<Photo> {
        val items = JSONArray(json)
        return List(items.length()) { index ->
            val item = items.getJSONObject(index)
            val id = item.getString("id")
            val ratio = item.getInt("width").toFloat() / item.getInt("height")
            // считаем высоту по пропорциям исходного фото
            val height = (thumbnailWidth / ratio).roundToInt().coerceAtLeast(1)
            Photo(id, "$baseUrl/id/$id/$thumbnailWidth/$height", ratio)
        }
    }
}

private const val TIMEOUT_MS = 10_000
