package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.utils.toTimeLabel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoEntryCard(entry: Entry, onLongPress: () -> Unit) {
    var showExpanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onLongPress)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2
                drawLine(
                    color = ChronicleColors.BorderSoft,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
            .padding(vertical = 14.dp, horizontal = 24.dp)
    ) {
        Column {
            EntryMetaRow(
                dotColor = ChronicleColors.Blue,
                timestampLabel = entry.createdAt.toTimeLabel(),
                tag = entry.tag
            )
            
            SubcomposeAsyncImage(
                model = entry.mediaPath,
                contentDescription = entry.content,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, ChronicleColors.Border, RoundedCornerShape(12.dp))
                    .clickable { showExpanded = true },
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ChronicleColors.Surface2),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = ChronicleColors.Blue.copy(alpha = 0.35f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            )
            
            if (entry.content.isNotEmpty()) {
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = entry.content,
                    style = ChronicleTypography.bodyLarge,
                    color = ChronicleColors.TextPrimary
                )
            }
        }
    }

    if (showExpanded) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showExpanded = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Black)
                    .clickable { showExpanded = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = entry.mediaPath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
