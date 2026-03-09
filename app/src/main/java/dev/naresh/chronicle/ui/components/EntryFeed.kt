package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.data.EntryType
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.utils.toDateLabel

sealed class FeedItem {
    data class DateHeader(val label: String) : FeedItem()
    data class EntryItem(val entry: Entry) : FeedItem()
}

fun List<Entry>.groupedByDate(): List<FeedItem> {
    val result = mutableListOf<FeedItem>()
    var lastDate: String? = null
    for (entry in this) {
        val date = entry.createdAt.toDateLabel()
        if (date != lastDate) {
            result.add(FeedItem.DateHeader(date))
            lastDate = date
        }
        result.add(FeedItem.EntryItem(entry))
    }
    return result
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EntryFeed(
    entries: List<Entry>,
    listState: LazyListState,
    onToggleCheck: (Entry, String) -> Unit,
    onDeleteEntry: (Entry) -> Unit,
    modifier: Modifier = Modifier
) {
    val feedItems = entries.groupedByDate()
    
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().background(ChronicleColors.Background),
        verticalArrangement = Arrangement.Top,
        contentPadding = PaddingValues(bottom = 80.dp) // Leave space for ComposeBar
    ) {
        items(feedItems, key = { item -> 
            when(item) {
                is FeedItem.DateHeader -> "header_${item.label}"
                is FeedItem.EntryItem -> "entry_${item.entry.id}"
            }
        }) { item ->
            when (item) {
                is FeedItem.DateHeader -> {
                    DateDivider(label = item.label)
                }
                is FeedItem.EntryItem -> {
                    val entry = item.entry
                    when (entry.type) {
                        EntryType.TEXT -> TextEntryCard(entry = entry, onLongPress = { onDeleteEntry(entry) })
                        EntryType.PHOTO -> PhotoEntryCard(entry = entry, onLongPress = { onDeleteEntry(entry) })
                        EntryType.AUDIO -> AudioEntryCard(entry = entry, onLongPress = { onDeleteEntry(entry) })
                        EntryType.CHECKLIST -> ChecklistEntryCard(entry = entry, onToggleCheck = { onToggleCheck(entry, it) }, onLongPress = { onDeleteEntry(entry) })
                    }
                }
            }
        }
    }
}
