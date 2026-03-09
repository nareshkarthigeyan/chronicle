package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography

@Composable
fun ChronicleTopBar(
    entryCount: Int,
    onSearchClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ChronicleColors.Background)
            .statusBarsPadding()
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2
                drawLine(
                    color = ChronicleColors.Border,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Chronicle",
                style = ChronicleTypography.displayLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = ChronicleColors.TextPrimary
            )
            Text(
                text = "$entryCount entries".uppercase(),
                style = ChronicleTypography.bodySmall,
                fontFamily = dev.naresh.chronicle.ui.theme.DmSansFontFamily,
                color = ChronicleColors.TextMuted,
                letterSpacing = 0.5.sp
            )
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TopBarIconButton(icon = Icons.Default.Search, onClick = onSearchClick)
            TopBarIconButton(icon = Icons.Default.MoreHoriz, onClick = onMenuClick)
        }
    }
}

@Composable
fun TopBarIconButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(32.dp)
            .background(ChronicleColors.Surface, RoundedCornerShape(10.dp))
            .border(1.dp, ChronicleColors.Border, RoundedCornerShape(10.dp))
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ChronicleColors.TextPrimary, modifier = Modifier.size(18.dp))
    }
}
