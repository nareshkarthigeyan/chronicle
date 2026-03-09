package dev.naresh.chronicle.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import dev.naresh.chronicle.ui.components.*
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.viewmodel.ChronicleViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronicleScreen(
    viewModel: ChronicleViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    
    var showSearchSheet by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<dev.naresh.chronicle.data.Entry?>(null) }
    var scrollToBottom by remember { mutableStateOf(false) }

    LaunchedEffect(entries.size) {
        if (scrollToBottom && entries.isNotEmpty()) {
            val lastIndex = listState.layoutInfo.totalItemsCount - 1
            if (lastIndex >= 0) {
                listState.animateScrollToItem(lastIndex)
            }
            scrollToBottom = false
        }
    }

    Scaffold(
        containerColor = ChronicleColors.Background,
        topBar = {
            ChronicleTopBar(
                entryCount = entries.size,
                onSearchClick = { showSearchSheet = true },
                onMenuClick = { /* No-op for now */ }
            )
        },
        bottomBar = {
            InlineInputBar(
                viewModel = viewModel,
                onOpenCamera = { showCamera = true }
            )
        }
    ) { padding ->
        EntryFeed(
            entries = entries,
            listState = listState,
            onToggleCheck = { entry, id -> viewModel.toggleCheckItem(entry, id) },
            onDeleteEntry = { entry -> entryToDelete = entry },
            modifier = Modifier.padding(padding)
        )

        if (showSearchSheet) {
            SearchSheet(
                viewModel = viewModel,
                onDismiss = { showSearchSheet = false }
            )
        }

        if (entryToDelete != null) {
            AlertDialog(
                onDismissRequest = { entryToDelete = null },
                title = { 
                    Text(
                        text = "Delete Entry", 
                        style = dev.naresh.chronicle.ui.theme.ChronicleTypography.bodyLarge,
                        color = ChronicleColors.TextPrimary
                    ) 
                },
                text = { 
                    Text(
                        text = "Are you sure you want to delete this entry? This action cannot be undone.",
                        style = dev.naresh.chronicle.ui.theme.ChronicleTypography.bodySmall,
                        color = ChronicleColors.TextMuted
                    ) 
                },
                confirmButton = {
                    TextButton(onClick = {
                        val entry = entryToDelete
                        if (entry != null) {
                            viewModel.deleteEntry(entry)
                        }
                        entryToDelete = null
                    }) {
                        Text("Delete", color = ChronicleColors.Orange)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { entryToDelete = null }) {
                        Text("Cancel", color = ChronicleColors.TextPrimary)
                    }
                },
                containerColor = ChronicleColors.Surface
            )
        }
    }

    if (showCamera) {
        CameraScreen(
            onPhotoTaken = { uri ->
                showCamera = false
                viewModel.setInputState(InputBarState.AttachmentOpen(pendingPhoto = uri))
            },
            onClose = {
                showCamera = false
            }
        )
    }
}
