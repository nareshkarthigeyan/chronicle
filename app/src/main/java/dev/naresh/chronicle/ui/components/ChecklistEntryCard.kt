package dev.naresh.chronicle.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.utils.deserializedCheckItems
import dev.naresh.chronicle.utils.toTimeLabel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChecklistEntryCard(
    entry: Entry,
    onToggleCheck: (String) -> Unit,
    onLongPress: () -> Unit
) {
    val items = entry.deserializedCheckItems()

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
                dotColor = ChronicleColors.Green,
                timestampLabel = entry.createdAt.toTimeLabel(),
                tag = entry.tag
            )
            
            if (entry.content.isNotEmpty()) {
                Text(
                    text = entry.content.uppercase(),
                    style = ChronicleTypography.bodySmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = ChronicleColors.TextMuted,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { item ->
                    if (item.isCheckbox) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onToggleCheck(item.id) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bgColor by animateColorAsState(
                                targetValue = if (item.isDone) ChronicleColors.Green else ChronicleColors.Surface,
                                animationSpec = tween(200)
                            )
                            val borderColor by animateColorAsState(
                                targetValue = if (item.isDone) ChronicleColors.Green else ChronicleColors.Border,
                                animationSpec = tween(200)
                            )
                            
                            Box(
                                modifier = Modifier
                                    .size(17.dp)
                                    .background(bgColor, RoundedCornerShape(5.dp))
                                    .border(1.5.dp, borderColor, RoundedCornerShape(5.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.isDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.width(10.dp))
                            
                            Text(
                                text = item.label,
                                style = ChronicleTypography.bodyLarge,
                                fontSize = 14.sp,
                                color = if (item.isDone) ChronicleColors.TextMuted else ChronicleColors.TextPrimary,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    } else {
                        Text(
                            text = item.label,
                            style = ChronicleTypography.bodyLarge,
                            fontSize = 14.sp,
                            color = ChronicleColors.TextPrimary,
                            modifier = Modifier.padding(start = 28.dp, bottom = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
