package com.example.stash.net

import com.example.stash.data.Categories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Calls your Cloudflare Worker, which holds the Anthropic key.
 * The app never sees a key. Any error returns null and the caller keeps
 * the keyword category.
 */
object AiCategorizer {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun categorize(workerUrl: String, caption: String, url: String): String? =
        withContext(Dispatchers.IO) {
            if (workerUrl.isBlank()) return@withContext null
            try {
                val endpoint = if (workerUrl.endsWith("/categorize")) {
                    workerUrl
                } else {
                    workerUrl.trimEnd('/') + "/categorize"
                }
                val payload = JSONObject()
                    .put("caption", caption.take(500))
                    .put("url", url)
                    .toString()

                val request = Request.Builder()
                    .url(endpoint)
                    .post(payload.toRequestBody(jsonType))
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext null
                    val body = response.body?.string() ?: return@withContext null
                    val category = JSONObject(body).optString("category").lowercase()
                    category.takeIf { it in Categories.ALL }
                }
            } catch (e: Exception) {
                null
            }
        }
}
