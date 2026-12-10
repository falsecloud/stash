package com.example.stash.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveDao {

    @Query("SELECT * FROM saves ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Save>>

    /** Oldest unopened saves, used by the Resurface section. */
    @Query("SELECT * FROM saves WHERE status = 'NEW' ORDER BY createdAt ASC LIMIT :limit")
    fun observeResurface(limit: Int): Flow<List<Save>>

    @Query("SELECT * FROM saves WHERE url = :url LIMIT 1")
    suspend fun findByUrl(url: String): Save?

    @Insert
    suspend fun insert(save: Save): Long

    // Older than the cutoff and still unopened. The reminder worker uses this.
    @Query("SELECT * FROM saves WHERE status = 'NEW' AND createdAt < :before ORDER BY createdAt ASC LIMIT :limit")
    suspend fun oldNew(before: Long, limit: Int): List<Save>

    @Query("UPDATE saves SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: Status)

    @Query("UPDATE saves SET category = :category WHERE id = :id")
    suspend fun setCategory(id: Long, category: String)

    @Query("UPDATE saves SET caption = :caption, thumbnailUrl = :thumbnail, category = :category WHERE id = :id")
    suspend fun updateDetails(id: Long, caption: String, thumbnail: String?, category: String)

    @Query("UPDATE saves SET lastRemindedAt = :time WHERE id IN (:ids)")
    suspend fun markReminded(ids: List<Long>, time: Long)

    @Query("DELETE FROM saves WHERE id = :id")
    suspend fun delete(id: Long)
}
