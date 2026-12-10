package com.example.stash.net

import com.example.stash.util.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Public oEmbed endpoints for the sites that have one. No token, no login.
 * The endpoints are free to change or rate limit, and X and Facebook do not
 * offer one at all. Every failure returns null, so a save is never lost.
 */
object OEmbed {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // Instagram and Reddit answer plain clients with a login page or a block,
    // so ask like a browser.
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; Pixel 6) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    data class Meta(val caption: String?, val thumbnailUrl: String?)

    /** Endpoint for a site, or null when the site has no public oEmbed. */
    private fun endpoint(platform: Platform): String? = when (platform) {
        Platform.INSTAGRAM -> "https://www.instagram.com/api/v1/oembed/" // unofficial
        Platform.YOUTUBE -> "https://www.youtube.com/oembed"
        Platform.TIKTOK -> "https://www.tiktok.com/oembed"
        Platform.REDDIT -> "https://www.reddit.com/oembed"
        Platform.PINTEREST -> "https://www.pinterest.com/oembed.json"
        Platform.VIMEO -> "https://vimeo.com/api/oembed.json"
        else -> null // X, Threads, Facebook, unknown sites
    }

    suspend fun fetch(url: String): Meta? = withContext(Dispatchers.IO) {
        val platform = Platform.of(url)
        val base = endpoint(platform) ?: return@withContext null

        try {
            val endpoint = base.toHttpUrl().newBuilder()
                .addQueryParameter("url", url)
                .apply {
                    // YouTube wants this; the others answer JSON anyway.
                    if (platform == Platform.YOUTUBE) addQueryParameter("format", "json")
                }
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
                val caption = json.optString("title").takeIf { it.isNotBlank() }
                val thumbnail = json.optString("thumbnail_url").takeIf { it.isNotBlank() }
                if (caption == null && thumbnail == null) null else Meta(caption, thumbnail)
            }
        } catch (e: Exception) {
            null
        }
    }
}
