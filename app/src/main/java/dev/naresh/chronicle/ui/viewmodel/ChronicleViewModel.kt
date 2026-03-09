package dev.naresh.chronicle.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.data.EntryRepository
import dev.naresh.chronicle.utils.deserializedCheckItems
import dev.naresh.chronicle.utils.toJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChronicleViewModel @Inject constructor(
    private val repository: EntryRepository
) : ViewModel() {

    val entries: StateFlow<List<Entry>> = repository.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val searchResults = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) flowOf(emptyList())
            else repository.searchEntries(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inputBarState = MutableStateFlow<dev.naresh.chronicle.ui.components.InputBarState>(dev.naresh.chronicle.ui.components.InputBarState.Default)
    val inputText = MutableStateFlow(androidx.compose.ui.text.input.TextFieldValue(""))
    var currentFormat: dev.naresh.chronicle.ui.components.FormatType? = null

    fun onInputTextChanged(textFieldValue: androidx.compose.ui.text.input.TextFieldValue, lineCount: Int) {
        var processedValue = textFieldValue
        val text = textFieldValue.text
        val oldText = inputText.value.text

        if (text.lines().any { it.trimStart().startsWith("[]") }) {
            if (currentFormat == null) currentFormat = dev.naresh.chronicle.ui.components.FormatType.CHECKLIST
        } else if (text.lines().any { it.trimStart().startsWith("-") || it.trimStart().startsWith("•") }) {
            if (currentFormat == null) currentFormat = dev.naresh.chronicle.ui.components.FormatType.LIST
        }

        if (text.length > oldText.length && text.endsWith("\n") && !oldText.endsWith("\n")) {
            val textBeforeEnter = text.substring(0, text.length - 1)
            val lastLine = textBeforeEnter.substringAfterLast("\n").trimStart()
            
            if (lastLine == "[]" || lastLine == "[] " || lastLine == "-" || lastLine == "- " || lastLine == "•" || lastLine == "• ") {
                val newTextText = textBeforeEnter.substringBeforeLast(lastLine) + "\n"
                processedValue = textFieldValue.copy(
                    text = newTextText,
                    selection = androidx.compose.ui.text.TextRange(newTextText.length)
                )
            } else {
                val autoPrefix = when {
                    lastLine.startsWith("[] ") || lastLine.startsWith("[]") -> "[] "
                    lastLine.startsWith("- ") || lastLine.startsWith("-") -> "- "
                    lastLine.startsWith("• ") || lastLine.startsWith("•") -> "• "
                    currentFormat == dev.naresh.chronicle.ui.components.FormatType.CHECKLIST -> "[] "
                    currentFormat == dev.naresh.chronicle.ui.components.FormatType.LIST -> "• "
                    else -> ""
                }
                if (autoPrefix.isNotEmpty()) {
                    val newTextText = text + autoPrefix
                    processedValue = textFieldValue.copy(
                        text = newTextText,
                        selection = androidx.compose.ui.text.TextRange(newTextText.length)
                    )
                }
            }
        }
        
        inputText.value = processedValue
        val finalStr = processedValue.text
        val isMultiline = finalStr.contains('\n') || lineCount >= 2
        inputBarState.value = when {
            finalStr.isEmpty() && inputBarState.value !is dev.naresh.chronicle.ui.components.InputBarState.AttachmentOpen -> dev.naresh.chronicle.ui.components.InputBarState.Default
            inputBarState.value is dev.naresh.chronicle.ui.components.InputBarState.AttachmentOpen -> inputBarState.value
            isMultiline -> dev.naresh.chronicle.ui.components.InputBarState.Typing(isMultiline = true, activeFormat = currentFormat)
            else -> dev.naresh.chronicle.ui.components.InputBarState.Typing(isMultiline = false, activeFormat = null)
        }
        if (!isMultiline) {
            currentFormat = null
        }
    }

    fun setFormat(format: dev.naresh.chronicle.ui.components.FormatType?) {
        val oldFormat = currentFormat
        currentFormat = format
        val current = inputBarState.value
        
        val prefix = if (format == dev.naresh.chronicle.ui.components.FormatType.CHECKLIST) "[] " else if (format == dev.naresh.chronicle.ui.components.FormatType.LIST) "• " else ""
        val newText = inputText.value.text.split("\n").joinToString("\n") { line ->
            var cl = line.trimStart()
            if (cl.startsWith("[] ")) cl = cl.substring(3).trimStart()
            else if (cl.startsWith("- ")) cl = cl.substring(2).trimStart()
            else if (cl.startsWith("• ")) cl = cl.substring(2).trimStart()
            
            if (prefix.isNotEmpty() && cl.isNotBlank()) prefix + cl 
            else if (prefix.isNotEmpty() && cl.isBlank()) prefix
            else cl
        }
        
        inputText.value = inputText.value.copy(text = newText, selection = androidx.compose.ui.text.TextRange(newText.length))

        if (current is dev.naresh.chronicle.ui.components.InputBarState.Typing) {
            inputBarState.value = current.copy(activeFormat = format)
        }
    }

    fun setInputState(state: dev.naresh.chronicle.ui.components.InputBarState) {
        inputBarState.value = state
        if (state == dev.naresh.chronicle.ui.components.InputBarState.Default) {
            inputText.value = androidx.compose.ui.text.input.TextFieldValue("")
            currentFormat = null
        }
    }

    fun addEntry(entry: Entry) = viewModelScope.launch {
        repository.insertEntry(entry)
    }

    fun updateEntry(entry: Entry) = viewModelScope.launch {
        repository.updateEntry(entry)
    }

    fun deleteEntry(entry: Entry) = viewModelScope.launch {
        repository.deleteEntry(entry)
    }

    fun toggleCheckItem(entry: Entry, itemId: String) {
        val items = entry.deserializedCheckItems().map {
            if (it.id == itemId) it.copy(isDone = !it.isDone) else it
        }
        updateEntry(entry.copy(checkItems = items.toJson()))
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
