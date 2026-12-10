package com.example.stash.util

import android.net.Uri

/**
 * Sites Stash knows about.
 *
 * `hosts` feeds link extraction and lookup. `apps` feeds "open in the app".
 * Anything unknown lands in OTHER and opens in the browser.
 */
enum class Platform(
    val label: String,
    private val apps: List<String>,
    vararg val hosts: String
) {
    INSTAGRAM("Instagram", listOf("com.instagram.android"), "instagram.com"),
    THREADS("Threads", listOf("com.instagram.barcelona"), "threads.net", "threads.com"),
    YOUTUBE("YouTube", listOf("com.google.android.youtube"), "youtube.com", "youtu.be"),
    TIKTOK(
        "TikTok",
        listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
        "tiktok.com"
    ),
    X("X", listOf("com.twitter.android"), "x.com", "twitter.com"),
    REDDIT("Reddit", listOf("com.reddit.frontpage"), "reddit.com", "redd.it"),
    PINTEREST("Pinterest", listOf("com.pinterest"), "pinterest.com", "pin.it"),
    FACEBOOK("Facebook", listOf("com.facebook.katana"), "facebook.com", "fb.watch"),
    VIMEO("Vimeo", listOf("com.vimeo.android.videoapp"), "vimeo.com"),
    OTHER("Link", emptyList());

    /** App packages to try, in order. Empty for unknown sites. */
    fun appPackages(): List<String> = apps

    companion object {
        /** "https://vm.tiktok.com/abc" -> TIKTOK. Broken or unknown -> OTHER. */
        fun of(url: String): Platform {
            val host = runCatching { Uri.parse(url).host }
                .getOrNull()
                ?.lowercase()
                ?: return OTHER

            return values().firstOrNull { platform ->
                platform.hosts.any { host == it || host.endsWith(".$it") }
            } ?: OTHER
        }
    }
}
