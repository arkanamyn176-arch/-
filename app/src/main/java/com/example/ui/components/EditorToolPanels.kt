package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AspectRatioOption
import com.example.data.BackgroundType
import com.example.data.ColorAdjustments
import com.example.data.EditorTool
import com.example.data.EffectPreset
import com.example.data.FilterPreset
import com.example.data.ProjectState
import com.example.data.TimelineClip
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanRose
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.appStrings

@Composable
fun EditorToolPanel(
    tool: EditorTool,
    language: AppLanguage,
    project: ProjectState,
    selectedClip: TimelineClip?,
    onClose: () -> Unit,
    onSplit: () -> Unit,
    onTrim: (Long) -> Unit,
    onShift: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onRotate: () -> Unit,
    onDeleteClip: () -> Unit,
    onPickAudio: () -> Unit,
    onPickOverlay: () -> Unit,
    onAddText: (String, Long, Float) -> Unit,
    onImportSrt: () -> Unit,
    onAutoCaptions: () -> Unit,
    onAutoCut: () -> Unit,
    onFilter: (FilterPreset) -> Unit,
    onEffect: (EffectPreset) -> Unit,
    onAdjust: (ColorAdjustments) -> Unit,
    onRatio: (AspectRatioOption) -> Unit,
    onBackground: (BackgroundType, Long) -> Unit,
) {
    if (tool == EditorTool.NONE) return
    val s = appStrings()

    Surface(
        color = ArkanSurfaceCard,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArkanBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val title = when (tool) {
                    EditorTool.EDIT -> s.toolEdit
                    EditorTool.AUDIO -> s.toolAudio
                    EditorTool.TEXT -> s.toolText
                    EditorTool.EFFECTS -> s.toolEffects
                    EditorTool.OVERLAY -> s.toolOverlay
                    EditorTool.CAPTIONS -> s.toolSubtitles
                    EditorTool.FILTERS -> s.toolFilters
                    EditorTool.ADJUST -> s.toolAdjust
                    EditorTool.STICKERS -> s.toolStickers
                    EditorTool.RATIO -> s.toolRatio
                    EditorTool.BACKGROUND -> s.toolBackground
                    EditorTool.NONE -> ""
                }
                Text(title, style = MaterialTheme.typography.titleMedium, color = ArkanCyan)
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = s.close, tint = ArkanTextSecondary)
                }
            }

            when (tool) {
                EditorTool.EDIT -> EditControlsRow(
                    selectedClip = selectedClip,
                    onSplit = onSplit,
                    onTrim = onTrim,
                    onShift = onShift,
                    onSpeed = onSpeed,
                    onRotate = onRotate,
                    onDeleteClip = onDeleteClip,
                    onAutoCut = onAutoCut,
                )

                EditorTool.AUDIO -> {
                    Button(
                        onClick = onPickAudio,
                        colors = ButtonDefaults.buttonColors(containerColor = ArkanCyan, contentColor = ArkanCyanDark),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.AudioFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.pickAudioFile)
                    }
                }

                EditorTool.OVERLAY -> {
                    Button(
                        onClick = onPickOverlay,
                        colors = ButtonDefaults.buttonColors(containerColor = ArkanCyan, contentColor = ArkanCyanDark),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.pickOverlayImage)
                    }
                }

                EditorTool.TEXT -> AddTextPanel(onAddText = onAddText)

                EditorTool.CAPTIONS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onAutoCaptions,
                            colors = ButtonDefaults.buttonColors(containerColor = ArkanCyan, contentColor = ArkanCyanDark),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.generateAutoCaptions, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onImportSrt,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.FileOpen, contentDescription = null, tint = ArkanTextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.importSrt, color = ArkanTextPrimary, maxLines = 1)
                        }
                    }
                }

                EditorTool.FILTERS -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = project.filterPreset == preset,
                                onClick = { onFilter(preset) },
                                label = { Text(if (language == AppLanguage.AR) preset.labelAr else preset.labelEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkanCyan,
                                    selectedLabelColor = ArkanCyanDark,
                                ),
                            )
                        }
                    }
                }

                EditorTool.EFFECTS -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EffectPreset.entries.forEach { fx ->
                            FilterChip(
                                selected = project.effectPreset == fx,
                                onClick = { onEffect(fx) },
                                label = { Text(if (language == AppLanguage.AR) fx.labelAr else fx.labelEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkanCyan,
                                    selectedLabelColor = ArkanCyanDark,
                                ),
                            )
                        }
                    }
                }

                EditorTool.ADJUST -> {
                    val adj = project.adjustments
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AdjustSliderRow(s.brightness, adj.brightness, -0.4f..0.4f) {
                            onAdjust(adj.copy(brightness = it))
                        }
                        AdjustSliderRow(s.contrast, adj.contrast, 0.5f..1.8f) {
                            onAdjust(adj.copy(contrast = it))
                        }
                        AdjustSliderRow(s.saturation, adj.saturation, 0f..2f) {
                            onAdjust(adj.copy(saturation = it))
                        }
                        AdjustSliderRow(s.warmth, adj.warmth, -0.4f..0.4f) {
                            onAdjust(adj.copy(warmth = it))
                        }
                        OutlinedButton(
                            onClick = { onAdjust(ColorAdjustments()) },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(s.resetAdjust, color = ArkanCyan)
                        }
                    }
                }

                EditorTool.STICKERS -> {
                    val stickers = listOf("⭐", "🔥", "🎬", "❤️", "✨", "🎯", "💯", "🚀", "👏", "🎥")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        stickers.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1F283A))
                                    .clickable { onAddText(emoji, 0xFFFFFFFF, 34f) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }

                EditorTool.RATIO -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AspectRatioOption.entries.forEach { ratio ->
                            FilterChip(
                                selected = project.aspectRatio == ratio,
                                onClick = { onRatio(ratio) },
                                label = { Text(ratio.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkanCyan,
                                    selectedLabelColor = ArkanCyanDark,
                                ),
                            )
                        }
                    }
                }

                EditorTool.BACKGROUND -> {
                    val bgSwatches = listOf(0xFF0E1420, 0xFF000000, 0xFF182D42, 0xFF3A1A28, 0xFF12362C, 0xFF2E1E47)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = project.backgroundType == BackgroundType.NONE,
                                onClick = { onBackground(BackgroundType.NONE, 0xFF0E1420) },
                                label = { Text(s.bgNone) },
                            )
                            FilterChip(
                                selected = project.backgroundType == BackgroundType.BLUR,
                                onClick = { onBackground(BackgroundType.BLUR, 0xFF162133) },
                                label = { Text(s.bgBlur) },
                            )
                            FilterChip(
                                selected = project.backgroundType == BackgroundType.COLOR,
                                onClick = { onBackground(BackgroundType.COLOR, project.backgroundColorHex) },
                                label = { Text(s.bgColor) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            bgSwatches.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (project.backgroundColorHex == hex) 2.dp else 1.dp,
                                            color = if (project.backgroundColorHex == hex) ArkanCyan else ArkanBorder,
                                            shape = CircleShape,
                                        )
                                        .clickable { onBackground(BackgroundType.COLOR, hex) },
                                )
                            }
                        }
                    }
                }

                EditorTool.NONE -> Unit
            }
        }
    }
}

@Composable
private fun EditControlsRow(
    selectedClip: TimelineClip?,
    onSplit: () -> Unit,
    onTrim: (Long) -> Unit,
    onShift: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onRotate: () -> Unit,
    onDeleteClip: () -> Unit,
    onAutoCut: () -> Unit,
) {
    val s = appStrings()
    val speeds = listOf(0.5f, 1f, 1.5f, 2f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = onSplit) {
                Icon(Icons.Outlined.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArkanCyan)
                Spacer(Modifier.width(4.dp))
                Text(s.splitClip, color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = onAutoCut) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArkanCyan)
                Spacer(Modifier.width(4.dp))
                Text(s.toolAutoCut, color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = { onTrim(-500L) }) {
                Text("${s.trimClip} -0.5s", color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = { onTrim(+500L) }) {
                Text("${s.trimClip} +0.5s", color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = { onShift(-500L) }) {
                Text(s.moveLeft, color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = { onShift(+500L) }) {
                Text(s.moveRight, color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = onRotate) {
                Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArkanTextPrimary)
                Spacer(Modifier.width(4.dp))
                Text(s.rotate90, color = ArkanTextPrimary)
            }
            OutlinedButton(onClick = onDeleteClip) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArkanRose)
                Spacer(Modifier.width(4.dp))
                Text(s.deleteClip, color = ArkanRose)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(s.speedLabel, style = MaterialTheme.typography.labelMedium, color = ArkanTextSecondary)
            speeds.forEach { sp ->
                FilterChip(
                    selected = selectedClip != null && kotlin.math.abs(selectedClip.speed - sp) < 0.05f,
                    onClick = { onSpeed(sp) },
                    label = { Text("${sp}x") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArkanCyan,
                        selectedLabelColor = ArkanCyanDark,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AddTextPanel(onAddText: (String, Long, Float) -> Unit) {
    val s = appStrings()
    var text by remember { mutableStateOf("") }
    var colorHex by remember { mutableLongStateOf(0xFFFFFFFFL) }
    var sizeSp by remember { mutableFloatStateOf(24f) }
    val swatches = listOf(0xFFFFFFFFL, 0xFF00E5D4L, 0xFFF59E0BL, 0xFFF43F5EL, 0xFF2B8BFFL, 0xFF000000L)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(s.addTextHint) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                swatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (colorHex == hex) 2.5.dp else 1.dp,
                                color = if (colorHex == hex) ArkanCyan else ArkanBorder,
                                shape = CircleShape,
                            )
                            .clickable { colorHex = hex },
                    )
                }
            }
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onAddText(text, colorHex, sizeSp)
                        text = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ArkanCyan, contentColor = ArkanCyanDark),
            ) {
                Text(s.confirm)
            }
        }
    }
}

@Composable
private fun AdjustSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ArkanTextSecondary,
            modifier = Modifier.width(68.dp),
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = ArkanCyan, activeTrackColor = ArkanCyan),
            modifier = Modifier.weight(1f),
        )
    }
}
