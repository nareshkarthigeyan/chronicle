package dev.naresh.chronicle.ui.components

import android.net.Uri

enum class FormatType { CHECKLIST, LIST }

sealed class InputBarState {
    object Default : InputBarState()
    data class Typing(val isMultiline: Boolean, val activeFormat: FormatType?) : InputBarState()
    data class Recording(val isHandsFree: Boolean, val durationMs: Long) : InputBarState()
    data class AttachmentOpen(val pendingPhoto: Uri? = null) : InputBarState()
}
