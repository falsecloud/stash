package com.example.stash

import android.app.Application
import com.example.stash.data.SaveRepository
import com.example.stash.data.Settings
import com.example.stash.data.StashDatabase
import com.example.stash.reminder.Reminders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class StashApp : Application() {

    val database: StashDatabase by lazy { StashDatabase.get(this) }
    val settings: Settings by lazy { Settings(this) }
    val repository: SaveRepository by lazy { SaveRepository(database.saves(), settings) }

    /** Outlives the activity, so a shared link still gets saved after we finish(). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        Reminders.createChannel(this)
        Reminders.schedule(this, settings)
    }
}
