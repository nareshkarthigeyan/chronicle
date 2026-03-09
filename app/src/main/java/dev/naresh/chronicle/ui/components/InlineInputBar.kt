package dev.naresh.chronicle.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.naresh.chronicle.data.CheckItem
import dev.naresh.chronicle.data.Entry
import dev.naresh.chronicle.data.EntryType
import dev.naresh.chronicle.ui.theme.ChronicleColors
import dev.naresh.chronicle.ui.theme.ChronicleTypography
import dev.naresh.chronicle.ui.theme.DmMonoFontFamily
import dev.naresh.chronicle.ui.theme.DmSansFontFamily
import dev.naresh.chronicle.ui.theme.LoraFontFamily
import dev.naresh.chronicle.ui.viewmodel.ChronicleViewModel
import dev.naresh.chronicle.utils.AudioUtils
import dev.naresh.chronicle.utils.toJson
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.io.File
import java.util.UUID

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun InlineInputBar(
    viewModel: ChronicleViewModel,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inputBarState by viewModel.inputBarState.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val audioUtils = remember { AudioUtils(context) }
    
    var durationMs by remember { mutableLongStateOf(0L) }
    var amplitudeRatio by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(inputBarState) {
        if (inputBarState is InputBarState.Recording) {
            val startTime = System.currentTimeMillis()
            while (isActive && inputBarState is InputBarState.Recording) {
                durationMs = System.currentTimeMillis() - startTime
                amplitudeRatio = (audioUtils.getMaxAmplitude() / 32767f).coerceIn(0.1f, 1f)
                delay(50)
            }
        } else {
            durationMs = 0L
            amplitudeRatio = 0f
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setInputState(InputBarState.AttachmentOpen(pendingPhoto = uri))
        } else {
            viewModel.setInputState(InputBarState.Default)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ChronicleColors.Background)
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Bottom))
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = ChronicleColors.Border,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = strokeWidth
                )
            }
            .padding(top = 10.dp, start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Column {
            AnimatedVisibility(
                visible = inputBarState is InputBarState.AttachmentOpen && (inputBarState as InputBarState.AttachmentOpen).pendingPhoto == null,
                enter = slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(200, easing = EaseInOutCubic)) + fadeIn(animationSpec = tween(200)),
                exit = slideOutVertically(targetOffsetY = { 50 }, animationSpec = tween(150, easing = EaseInOutCubic)) + fadeOut(animationSpec = tween(150))
            ) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp).align(Alignment.Start),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AttachmentPill(icon = Icons.Default.CameraAlt, label = "Camera", onClick = {
                        viewModel.setInputState(InputBarState.Default)
                        onOpenCamera()
                    })
                    AttachmentPill(icon = Icons.Default.Image, label = "Gallery", onClick = {
                        photoPickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    })
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChronicleColors.Surface, RoundedCornerShape(24.dp))
                    .border(1.dp, ChronicleColors.Border, RoundedCornerShape(24.dp))
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val attachmentState = inputBarState as? InputBarState.AttachmentOpen
                val pendingPhoto = attachmentState?.pendingPhoto
                
                if (pendingPhoto != null) {
                    Box(modifier = Modifier.padding(end = 8.dp, bottom = 3.dp)) {
                        AsyncImage(
                            model = pendingPhoto,
                            contentDescription = "Thumbnail",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 8.dp, y = (-8).dp)
                                .background(ChronicleColors.Surface, CircleShape)
                                .border(1.dp, ChronicleColors.Border, CircleShape)
                                .clickable {
                                    viewModel.setInputState(InputBarState.Default)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp), tint = ChronicleColors.TextPrimary)
                        }
                    }
                } else if (inputBarState !is InputBarState.Recording) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Attach",
                        tint = ChronicleColors.TextMuted,
                        modifier = Modifier
                            .size(28.dp)
                            .clickable {
                                if (inputBarState is InputBarState.AttachmentOpen) {
                                    viewModel.setInputState(if (inputText.text.isEmpty()) InputBarState.Default else InputBarState.Typing(inputText.text.contains('\n') || inputText.text.length > 60, viewModel.currentFormat))
                                } else {
                                    viewModel.setInputState(InputBarState.AttachmentOpen())
                                }
                            }
                            .padding(4.dp)
                    )
                }

                Box(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp).padding(bottom = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputBarState is InputBarState.Recording) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "← slide to cancel",
                                style = ChronicleTypography.bodySmall,
                                fontFamily = DmSansFontFamily,
                                color = ChronicleColors.TextMuted,
                                modifier = Modifier.weight(1f)
                            )
                            
                            val seconds = (durationMs / 1000) % 60
                            val minutes = (durationMs / 1000) / 60
                            Text(
                                text = String.format("%d:%02d", minutes, seconds),
                                fontFamily = DmMonoFontFamily,
                                fontSize = 12.sp,
                                color = ChronicleColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    } else {
                        if (inputText.text.isEmpty() && pendingPhoto == null) {
                            Text(
                                text = "A thought, a moment, anything...",
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp,
                                color = ChronicleColors.TextDim
                            )
                        } else if (inputText.text.isEmpty() && pendingPhoto != null) {
                            Text(
                                text = "Add a caption...",
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp,
                                color = ChronicleColors.TextDim
                            )
                        }
                        
                        var lineCount by remember { mutableIntStateOf(1) }
                        
                        BasicTextField(
                            value = inputText,
                            onValueChange = { viewModel.onInputTextChanged(it, lineCount) },
                            textStyle = ChronicleTypography.bodyLarge.copy(color = ChronicleColors.TextPrimary),
                            cursorBrush = SolidColor(ChronicleColors.Orange),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 140.dp),
                            onTextLayout = { result: TextLayoutResult ->
                                lineCount = result.lineCount
                                viewModel.onInputTextChanged(inputText, lineCount)
                            }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = inputBarState is InputBarState.Typing && (inputBarState as InputBarState.Typing).isMultiline,
                    enter = slideInHorizontally(initialOffsetX = { it / 2 }, animationSpec = tween(250, easing = EaseInOutCubic)) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { it / 2 }, animationSpec = tween(200, easing = EaseInOutCubic)) + fadeOut()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 0.dp, end = 4.dp)) {
                        val activeFormat = (inputBarState as? InputBarState.Typing)?.activeFormat
                        
                        if (activeFormat == null || activeFormat == FormatType.CHECKLIST) {
                            Icon(
                                imageVector = Icons.Default.Checklist,
                                contentDescription = null,
                                tint = if (activeFormat == FormatType.CHECKLIST) ChronicleColors.Orange else ChronicleColors.TextMuted,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(if (activeFormat == FormatType.CHECKLIST) ChronicleColors.OrangeSoft else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setFormat(if (activeFormat == FormatType.CHECKLIST) null else FormatType.CHECKLIST) }
                                    .padding(4.dp)
                            )
                        }

                        if (activeFormat == null || activeFormat == FormatType.LIST) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ViewList,
                                contentDescription = null,
                                tint = if (activeFormat == FormatType.LIST) ChronicleColors.Orange else ChronicleColors.TextMuted,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(if (activeFormat == FormatType.LIST) ChronicleColors.OrangeSoft else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setFormat(if (activeFormat == FormatType.LIST) null else FormatType.LIST) }
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = inputBarState,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                        },
                        label = "action_button"
                    ) { state ->
                        when (state) {
                            is InputBarState.Recording -> {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(ChronicleColors.Orange, CircleShape)
                                        .clickable {
                                            audioUtils.stopRecording()
                                            viewModel.setInputState(InputBarState.Default)
                                            val audioPath = File(context.cacheDir, "audio_temp.3gp").absolutePath
                                            viewModel.addEntry(Entry(type = EntryType.AUDIO, mediaPath = audioPath))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(Color.White, RoundedCornerShape(2.dp)))
                                }
                            }
                            is InputBarState.Default, is InputBarState.AttachmentOpen -> {
                                if ((state as? InputBarState.AttachmentOpen)?.pendingPhoto != null) {
                                    SendButton {
                                        postEntry(viewModel, pendingPhoto)
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Record",
                                        tint = ChronicleColors.TextMuted,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .pointerInput(Unit) {
                                                detectTapGestures(
                                                    onLongPress = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        audioUtils.startRecording("audio_temp")
                                                        viewModel.setInputState(InputBarState.Recording(false, 0L))
                                                    },
                                                    onPress = {
                                                        val released = tryAwaitRelease()
                                                        if (released && inputBarState is InputBarState.Recording) {
                                                            audioUtils.stopRecording()
                                                            viewModel.setInputState(InputBarState.Default)
                                                            val audioPath = File(context.cacheDir, "audio_temp.3gp").absolutePath
                                                            viewModel.addEntry(Entry(type = EntryType.AUDIO, mediaPath = audioPath))
                                                        } else if (!released && inputBarState is InputBarState.Recording) {
                                                            audioUtils.stopRecording()
                                                            viewModel.setInputState(InputBarState.Default)
                                                        }
                                                    },
                                                    onTap = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        audioUtils.startRecording("audio_temp")
                                                        viewModel.setInputState(InputBarState.Recording(true, 0L))
                                                    }
                                                )
                                            }
                                    )
                                }
                            }
                            is InputBarState.Typing -> {
                                SendButton {
                                    postEntry(viewModel, null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SendButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(ChronicleColors.Orange, CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .border(2.dp, ChronicleColors.Surface, CircleShape)
            .shadow(4.dp, CircleShape, ambientColor = ChronicleColors.Orange, spotColor = ChronicleColors.Orange),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Send",
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

fun postEntry(viewModel: ChronicleViewModel, pendingPhoto: Uri? = null) {
    val text = viewModel.inputText.value.text.trim()
    val state = viewModel.inputBarState.value
    
    val hasCheckboxes = text.lineSequence().any { it.trimStart().startsWith("[]") }
    val isChecklistMode = (state is InputBarState.Typing && state.activeFormat == FormatType.CHECKLIST) || hasCheckboxes
    
    val entry = if (pendingPhoto != null) {
        Entry(type = EntryType.PHOTO, content = text, mediaPath = pendingPhoto.toString())
    } else if (isChecklistMode) {
        val items = text.split("\n").filter { it.isNotBlank() }.map { 
            val trimmed = it.trimStart()
            val isCheckbox = trimmed.startsWith("[]")
            val isBullet = trimmed.startsWith("-") || trimmed.startsWith("•")
            var label = trimmed.removePrefix("[]").removePrefix("-").removePrefix("•").trim()
            if (isBullet) label = "• $label"
            CheckItem(id = UUID.randomUUID().toString(), label = label, isDone = false, isCheckbox = isCheckbox) 
        }
        Entry(type = EntryType.CHECKLIST, content = "", checkItems = items.toJson())
    } else if (state is InputBarState.Typing && state.activeFormat == FormatType.LIST || text.lineSequence().any { it.trimStart().startsWith("-") || it.trimStart().startsWith("•") }) {
        val lists = text.split("\n").filter { it.isNotBlank() }.joinToString("\n") { 
            val trimmed = it.trimStart()
            if (trimmed.startsWith("-") || trimmed.startsWith("•")) {
                "• ${trimmed.removePrefix("-").removePrefix("•").trim()}"
            } else {
                trimmed
            }
        }
        Entry(type = EntryType.TEXT, content = lists)
    } else {
        Entry(type = EntryType.TEXT, content = text)
    }
    
    viewModel.addEntry(entry)
    viewModel.setInputState(InputBarState.Default)
}

@Composable
fun AttachmentPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .background(ChronicleColors.Surface, RoundedCornerShape(20.dp))
            .border(1.dp, ChronicleColors.Border, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .shadow(4.dp, ambientColor = Color.Black, spotColor = Color.Black),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ChronicleColors.TextPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontFamily = DmSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = ChronicleColors.TextPrimary
        )
    }
}
