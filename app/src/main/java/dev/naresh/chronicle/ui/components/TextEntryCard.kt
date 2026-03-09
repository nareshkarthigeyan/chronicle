package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.ui.theme.LoraFontFamily
import dev.naresh.chronicle.utils.toTimeLabel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TextEntryCard(entry: Entry, onLongPress: () -> Unit) {
    val isHighlighted = entry.isHighlighted
    
    val baseModifier = Modifier
        .fillMaxWidth()
        .combinedClickable(
            onClick = {},
            onLongClick = onLongPress
        )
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
    
    val paddingModifier = if (isHighlighted) {
            Modifier.padding(
                top = 14.dp,
                bottom = 14.dp,
                end = 24.dp,
                start = 21.5.dp
            )
        } else {
            Modifier.padding(vertical = 14.dp, horizontal = 24.dp)
        }

    Box(
        modifier = if (isHighlighted) {
            baseModifier
                .background(ChronicleColors.OrangeSoft)
                .drawBehind {
                    val leftBorderWidth = 2.5.dp.toPx()
                    drawLine(
                        color = ChronicleColors.Orange,
                        start = Offset(leftBorderWidth / 2, 0f),
                        end = Offset(leftBorderWidth / 2, size.height),
                        strokeWidth = leftBorderWidth
                    )
                }
                .then(paddingModifier)
        } else {
            baseModifier.then(paddingModifier)
        }
    ) {
        Column {
            EntryMetaRow(
                dotColor = ChronicleColors.TextDim,
                timestampLabel = entry.createdAt.toTimeLabel(),
                tag = entry.tag
            )
            
            Text(
                text = parseMarkdownItalic(entry.content),
                style = ChronicleTypography.bodyLarge.copy(lineHeight = 24.75.sp),
                color = ChronicleColors.TextPrimary
            )
        }
    }
}

fun parseMarkdownItalic(text: String): androidx.compose.ui.text.AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("*")
        if (parts.size % 2 == 0) {
            // unmatched asterisk, just return plain
            append(text)
            return@buildAnnotatedString
        }
        for (i in parts.indices) {
            if (i % 2 == 1) {
                pushStyle(
                    SpanStyle(
                        fontFamily = LoraFontFamily,
                        fontSize = 16.sp,
                        fontStyle = FontStyle.Italic,
                        color = ChronicleColors.Orange
                    )
                )
                append(parts[i])
                pop()
            } else {
                append(parts[i])
            }
        }
    }
}
