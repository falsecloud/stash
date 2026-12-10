package com.example.stash.data

import android.content.Context

/** Tiny wrapper over SharedPreferences. No secret keys ever live here. */
class Settings(context: Context) {

    private val prefs = context.getSharedPreferences("stash_settings", Context.MODE_PRIVATE)

    /** Base URL of your Cloudflare Worker. Empty means AI is off. */
    var workerUrl: String
        get() = prefs.getString(KEY_WORKER, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_WORKER, value.trim()).apply()
        }

    var useAi: Boolean
        get() = prefs.getBoolean(KEY_AI, false)
        set(value) {
            prefs.edit().putBoolean(KEY_AI, value).apply()
        }

    /** 0 = reminders off. Otherwise, days between reminders. */
    var reminderDays: Int
        get() = prefs.getInt(KEY_DAYS, 1)
        set(value) {
            prefs.edit().putInt(KEY_DAYS, value).apply()
        }

    var reminderHour: Int
        get() = prefs.getInt(KEY_HOUR, 9)
        set(value) {
            prefs.edit().putInt(KEY_HOUR, value).apply()
        }

    var reminderMinute: Int
        get() = prefs.getInt(KEY_MINUTE, 0)
        set(value) {
            prefs.edit().putInt(KEY_MINUTE, value).apply()
        }

    private companion object {
        const val KEY_WORKER = "worker_url"
        const val KEY_AI = "use_ai"
        const val KEY_DAYS = "reminder_days"
        const val KEY_HOUR = "reminder_hour"
        const val KEY_MINUTE = "reminder_minute"
    }
}
