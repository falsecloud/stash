package com.example.stash.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

private val URL_REGEX = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)

// Some apps share "youtu.be/abc" or "tiktok.com/@x/video/1" with no scheme.
private val BARE_LINK_REGEX = Regex(
    """(?:www\.|m\.|mobile\.)?(?:""" +
        Platform.values().flatMap { it.hosts.toList() }
            .joinToString("|") { Regex.escape(it) } +
        """)/[^\s]+""",
    RegexOption.IGNORE_CASE
)

private const val TRAILING_JUNK = ".,)]}>!?\"'"

/** Pulls the first link out of shared text. Apps usually send one. */
fun extractUrl(text: String?): String? {
    if (text.isNullOrBlank()) return null
    val match = URL_REGEX.find(text)?.value
        ?: BARE_LINK_REGEX.find(text)?.value?.let { "https://$it" }
        ?: return null
    return match.trimEnd { it in TRAILING_JUNK }
}

/** "instagram.com/p/abc" -> "instagram.com/p/abc". Used when a post has no caption. */
fun shortLink(url: String): String = url
    .removePrefix("https://")
    .removePrefix("http://")
    .removePrefix("www.")
    .trimEnd('/')

/** Tries the app for the site first, then any app that handles the link. */
fun openLink(context: Context, url: String) {
    val uri = Uri.parse(url)
    val view = Intent(Intent.ACTION_VIEW, uri)

    for (packageName in Platform.of(url).appPackages()) {
        val installed = context.packageManager.getLaunchIntentForPackage(packageName) != null
        if (!installed) continue
        try {
            context.startActivity(Intent(view).setPackage(packageName))
            return
        } catch (e: ActivityNotFoundException) {
            // Try the next app, then the browser.
        }
    }

    try {
        context.startActivity(view)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app can open this link", Toast.LENGTH_SHORT).show()
    }
}
