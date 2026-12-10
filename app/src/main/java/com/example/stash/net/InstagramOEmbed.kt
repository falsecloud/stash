package com.example.stash.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Instagram's public oEmbed endpoint. No token, no login.
 * It is unofficial and can rate limit or change. Every failure returns null,
 * so a save is never lost because of it.
 */
object InstagramOEmbed {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // Instagram answers plain clients with a login page, so ask like a browser.
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; Pixel 6) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    data class Meta(val caption: String?, val thumbnailUrl: String?)

    suspend fun fetch(url: String): Meta? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "https://www.instagram.com/api/v1/oembed/".toHttpUrl()
                .newBuilder()
                .addQueryParameter("url", url)
                .build()

            val request = Request.Builder()
                .url(endpoint)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                Meta(
                    caption = json.optString("title").takeIf { it.isNotBlank() },
                    thumbnailUrl = json.optString("thumbnail_url").takeIf { it.isNotBlank() }
                )
            }
        } catch (e: Exception) {
            null
        }
    }
}
