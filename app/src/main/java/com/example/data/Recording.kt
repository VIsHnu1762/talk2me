package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class Recording(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Long,
    val tags: String = "", // Comma-separated tags
    val mood: String = "", // "😢", "😐", "🙂", "😊", "🤩" or empty
    val reflectionNotes: String = "", // Reflections added during playback
    val isFavorite: Boolean = false
) {
    fun getTagsList(): List<String> {
        return if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
