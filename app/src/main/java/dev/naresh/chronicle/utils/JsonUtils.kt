package dev.naresh.chronicle.utils

import dev.naresh.chronicle.data.CheckItem
import dev.naresh.chronicle.data.Entry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

@Serializable
data class SerializableCheckItem(
    val id: String,
    val label: String,
    val isDone: Boolean
)

fun Entry.deserializedCheckItems(): List<CheckItem> {
    if (checkItems.isEmpty()) return emptyList()
    return try {
        val list = Json.decodeFromString<List<SerializableCheckItem>>(checkItems)
        list.map { CheckItem(id = it.id, label = it.label, isDone = it.isDone) }
    } catch (e: Exception) {
        emptyList()
    }
}

fun List<CheckItem>.toJson(): String {
    val list = this.map { SerializableCheckItem(id = it.id, label = it.label, isDone = it.isDone) }
    return Json.encodeToString(list)
}
