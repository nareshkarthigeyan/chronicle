package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography

@Composable
fun EntryMetaRow(
    dotColor: Color,
    timestampLabel: String,
    tag: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = timestampLabel,
            style = ChronicleTypography.labelSmall,
            fontFamily = dev.naresh.chronicle.ui.theme.DmMonoFontFamily,
            color = ChronicleColors.TextDim,
            letterSpacing = 0.3.sp
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        if (!tag.isNullOrEmpty()) {
            Text(
                text = tag.uppercase(),
                color = ChronicleColors.Orange,
                fontSize = 10.sp,
                fontFamily = dev.naresh.chronicle.ui.theme.DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(ChronicleColors.OrangeSoft, RoundedCornerShape(20.dp))
                    .border(1.dp, ChronicleColors.OrangeMid, RoundedCornerShape(20.dp))
                    .padding(vertical = 2.dp, horizontal = 8.dp)
            )
        }
    }
}
