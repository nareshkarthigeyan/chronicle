package dev.naresh.chronicle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.ui.viewmodel.ChronicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSheet(
    viewModel: ChronicleViewModel,
    onDismiss: () -> Unit
) {
    val searchResults by viewModel.searchResults.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.setSearchQuery("")
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = ChronicleColors.Background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .background(ChronicleColors.Surface, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search entries...",
                        style = ChronicleTypography.bodyLarge,
                        color = ChronicleColors.TextDim
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    textStyle = ChronicleTypography.bodyLarge.copy(color = ChronicleColors.TextPrimary),
                    cursorBrush = SolidColor(ChronicleColors.Orange),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (searchResults.isEmpty() && searchQuery.isNotEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(top = 40.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = "Nothing found. Try a different word.",
                        style = ChronicleTypography.bodyLarge,
                        color = ChronicleColors.TextMuted,
                        fontStyle = FontStyle.Italic
                    )
                }
            } else {
                EntryFeed(
                    entries = searchResults,
                    listState = rememberLazyListState(),
                    onToggleCheck = { entry, id -> viewModel.toggleCheckItem(entry, id) },
                    onDeleteEntry = { entry -> viewModel.deleteEntry(entry) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
