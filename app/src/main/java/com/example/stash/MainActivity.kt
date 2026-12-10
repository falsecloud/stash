package com.example.stash

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.stash.ui.StashRoot
import com.example.stash.ui.theme.StashTheme
import com.example.stash.util.extractUrl
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val focusResurface = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        focusResurface.value = intent?.getBooleanExtra(EXTRA_RESURFACE, false) == true

        // A shared link closes this screen again right away. No UI needed.
        if (handleShare(intent)) return

        setContent {
            StashTheme {
                StashRoot(scrollToResurface = focusResurface.value)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (intent.getBooleanExtra(EXTRA_RESURFACE, false)) {
            focusResurface.value = true
        }
        handleShare(intent)
    }

    /**
     * Returns true when the intent was a share and has been handled.
     * Saves the link, shows a short toast, then finishes so the user lands
     * back in Instagram.
     */
    private fun handleShare(intent: Intent?): Boolean {
        if (intent == null || intent.action != Intent.ACTION_SEND) return false
        if (intent.type?.startsWith("text/") != true) return false

        val text = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
        val url = extractUrl(text) ?: extractUrl(subject)

        if (url == null) {
            Toast.makeText(this, "No link in that share", Toast.LENGTH_SHORT).show()
            finish()
            return true
        }

        Toast.makeText(this, "Saved to Stash", Toast.LENGTH_SHORT).show()

        // The app scope keeps working after finish(), so the oEmbed call can
        // finish filling in the caption and thumbnail.
        val stash = application as StashApp
        stash.appScope.launch {
            stash.repository.saveShared(url, text, subject)
        }

        finish()
        return true
    }

    companion object {
        /** Set by a reminder notification to open on the Resurface cards. */
        const val EXTRA_RESURFACE = "resurface"
    }
}
