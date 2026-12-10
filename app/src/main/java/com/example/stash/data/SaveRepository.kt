package com.example.stash.data

import com.example.stash.net.AiCategorizer
import com.example.stash.net.OEmbed
import kotlinx.coroutines.flow.Flow

private val URL_IN_TEXT = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)

// Share sheets add their own text, e.g. "someone on Instagram:" or "TikTok:".
private val SHARE_PREFIX = Regex(
    """^.{0,60}\s(?:on|from)\s(?:Instagram|Threads|YouTube|TikTok|X|Twitter|Reddit|Pinterest|Facebook|Vimeo):\s*""",
    RegexOption.IGNORE_CASE
)
private val APP_LABEL = Regex(
    """^(?:Instagram|Threads|YouTube|TikTok|X|Twitter|Reddit|Pinterest|Facebook|Vimeo)\s*[:\-–]\s*""",
    RegexOption.IGNORE_CASE
)
private val WHITESPACE = Regex("""\s+""")

class SaveRepository(
    private val dao: SaveDao,
    private val settings: Settings
) {

    fun saves(): Flow<List<Save>> = dao.observeAll()

    fun resurface(limit: Int = 3): Flow<List<Save>> = dao.observeResurface(limit)

    /**
     * Stores the link first so nothing is ever lost, then tries to add the
     * caption, thumbnail and category from the network. Duplicate links are
     * ignored and return false.
     */
    suspend fun saveShared(url: String, sharedText: String, subject: String): Boolean {
        if (dao.findByUrl(url) != null) return false

        val sharedCaption = cleanCaption(sharedText, url).ifBlank { subject.trim() }
        val keywordCategory = categorize(sharedCaption, url)
        val id = dao.insert(
            Save(url = url, caption = sharedCaption, category = keywordCategory)
        )

        val meta = OEmbed.fetch(url)
        val caption = meta?.caption?.takeIf { it.isNotBlank() } ?: sharedCaption
        var category = keywordCategory

        if (settings.useAi && settings.workerUrl.isNotBlank()) {
            AiCategorizer.categorize(settings.workerUrl, caption, url)?.let { category = it }
        }

        if (meta != null || category != keywordCategory) {
            dao.updateDetails(id, caption, meta?.thumbnailUrl, category)
        }
        return true
    }

    suspend fun setStatus(id: Long, status: Status) = dao.setStatus(id, status)

    suspend fun setCategory(id: Long, category: String) = dao.setCategory(id, category)

    suspend fun delete(id: Long) = dao.delete(id)

    /** Removes links, quotes and the "someone on Instagram:" style prefix. */
    private fun cleanCaption(text: String, url: String): String {
        var value = text.replace(url, " ")
        value = URL_IN_TEXT.replace(value, " ")
        value = SHARE_PREFIX.replace(value, " ")
        value = APP_LABEL.replace(value, " ")
        value = value.replace(WHITESPACE, " ").trim()
        return value.trim('"', '\'', ' ', '.', ':', '-').take(220).trim()
    }
}
