package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.utils.AudioUtils
import dev.naresh.chronicle.utils.toTimeLabel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioEntryCard(entry: Entry, onLongPress: () -> Unit) {
    val context = LocalContext.current
    val audioUtils = remember { AudioUtils(context) }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    
    // Waveform bars based on entry ID
    val random = remember(entry.id) { Random(entry.id) }
    val bars = remember(entry.id) { List(20) { random.nextFloat() * 0.5f + 0.4f } } // 40% to 90%

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            val duration = audioUtils.getDuration(entry.mediaPath ?: "")
            val startTime = System.currentTimeMillis()
            while (isActive && isPlaying) {
                val elapsed = System.currentTimeMillis() - startTime
                if (duration > 0) {
                    progress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                }
                delay(50)
            }
        } else {
            progress = 0f
        }
    }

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
                dotColor = ChronicleColors.Orange,
                timestampLabel = entry.createdAt.toTimeLabel(),
                tag = entry.tag
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChronicleColors.Surface, RoundedCornerShape(12.dp))
                    .border(1.dp, ChronicleColors.Border, RoundedCornerShape(12.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(ChronicleColors.Orange, CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            if (isPlaying) {
                                audioUtils.stopPlaying()
                                isPlaying = false
                            } else {
                                entry.mediaPath?.let {
                                    audioUtils.startPlaying(it) {
                                        isPlaying = false
                                        progress = 0f
                                    }
                                    isPlaying = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Row(
                    modifier = Modifier.weight(1f).height(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val activeBarsCount = (progress * bars.size).toInt()
                    bars.forEachIndexed { index, heightRatio ->
                        val barColor = if (index < activeBarsCount) {
                            ChronicleColors.Orange.copy(alpha = 0.7f)
                        } else {
                            ChronicleColors.Border
                        }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(heightRatio)
                                .background(barColor, RoundedCornerShape(2.dp))
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                val durationMs = remember(entry.mediaPath) {
                    audioUtils.getDuration(entry.mediaPath ?: "")
                }
                val seconds = (durationMs / 1000) % 60
                val minutes = (durationMs / 1000) / 60
                
                Text(
                    text = String.format("%d:%02d", minutes, seconds),
                    style = ChronicleTypography.labelSmall,
                    color = ChronicleColors.TextMuted
                )
            }
        }
    }
}
