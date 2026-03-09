package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography

@Composable
fun DateDivider(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ChronicleColors.Background)
            .padding(top = 16.dp, bottom = 6.dp, start = 24.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = ChronicleTypography.labelSmall,
            fontFamily = dev.naresh.chronicle.ui.theme.DmMonoFontFamily,
            color = ChronicleColors.TextDim,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(end = 16.dp)
        )
        Box(
            modifier = Modifier
                .height(1.dp)
                .weight(1f)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ChronicleColors.Border, Color.Transparent)
                    )
                )
        )
    }
}
