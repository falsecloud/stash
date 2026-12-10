package com.example.stash.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

private val URL_REGEX = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
private val BARE_INSTAGRAM_REGEX = Regex("""(?:www\.)?instagram\.com/[^\s]+""", RegexOption.IGNORE_CASE)
private const val TRAILING_JUNK = ".,)]}>!?\"'"

/** Pulls the first link out of shared text. Instagram usually sends one. */
fun extractUrl(text: String?): String? {
    if (text.isNullOrBlank()) return null
    val match = URL_REGEX.find(text)?.value
        ?: BARE_INSTAGRAM_REGEX.find(text)?.value?.let { "https://$it" }
        ?: return null
    return match.trimEnd { it in TRAILING_JUNK }
}

/** "instagram.com/p/abc" -> "instagram.com/p/abc". Used when a post has no caption. */
fun shortLink(url: String): String = url
    .removePrefix("https://")
    .removePrefix("http://")
    .removePrefix("www.")
    .trimEnd('/')

/** Tries the Instagram app first, then any browser. */
fun openLink(context: Context, url: String) {
    val uri = Uri.parse(url)
    val view = Intent(Intent.ACTION_VIEW, uri)
    val instagramInstalled =
        context.packageManager.getLaunchIntentForPackage("com.instagram.android") != null

    try {
        if (instagramInstalled) {
            context.startActivity(Intent(view).setPackage("com.instagram.android"))
        } else {
            context.startActivity(view)
        }
    } catch (e: ActivityNotFoundException) {
        try {
            context.startActivity(view)
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(context, "No app can open this link", Toast.LENGTH_SHORT).show()
        }
    }
}
