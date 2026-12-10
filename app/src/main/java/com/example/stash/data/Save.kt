package com.example.stash.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

/** NEW = never opened. SEEN = opened once. DONE = dealt with. */
enum class Status { NEW, SEEN, DONE }

@Entity(tableName = "saves")
data class Save(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val caption: String = "",
    val thumbnailUrl: String? = null,
    val category: String = Categories.OTHER,
    val status: Status = Status.NEW,
    val createdAt: Long = System.currentTimeMillis(),
    val lastRemindedAt: Long? = null
)

/** Room cannot store an enum directly, so it goes in as its name. */
class Converters {
    @TypeConverter
    fun statusToString(status: Status): String = status.name

    @TypeConverter
    fun stringToStatus(value: String): Status =
        runCatching { Status.valueOf(value) }.getOrDefault(Status.NEW)
}
