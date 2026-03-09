package dev.naresh.chronicle.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class EntryType {
    TEXT, PHOTO, AUDIO, CHECKLIST
}

@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: EntryType,
    val content: String = "",           // text content or caption
    val mediaPath: String? = null,      // file path for photo or audio
    val tag: String? = null,            // optional tag e.g. "idea", "todo", "voice"
    val isHighlighted: Boolean = false, // pinned/starred entry
    val createdAt: Long = System.currentTimeMillis(),
    val checkItems: String = ""         // JSON serialized list of CheckItem
)

data class CheckItem(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val isDone: Boolean = false,
    val isCheckbox: Boolean = true
)
