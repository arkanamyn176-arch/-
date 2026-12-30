package com.example.ui.screens

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FilterBAndW
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.AspectRatioOption
import com.example.data.BackgroundType
import com.example.data.ColorAdjustments
import com.example.data.EditorTool
import com.example.data.EffectPreset
import com.example.data.ExportResolution
import com.example.data.FilterPreset
import com.example.data.MediaType
import com.example.data.ProjectState
import com.example.data.TimelineClip
import com.example.data.TrackType
import com.example.media.MediaEngine
import com.example.ui.EditorUiState
import com.example.ui.components.EditorToolPanel
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ArkanBg
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanSurface
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanSurfaceElevated
import com.example.ui.theme.ArkanTextMuted
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.PlayheadWhite
import com.example.ui.theme.TrackAudio
import com.example.ui.theme.TrackOverlay
import com.example.ui.theme.TrackText
import com.example.ui.theme.TrackVideo
import com.example.ui.theme.appStrings
import java.io.File
import kotlin.math.roundToInt

@Composable
fun EditorScreen(
    uiState: EditorUiState,
    language: AppLanguage,
    onClose: () -> Unit,
    onOpenExport: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onSelectClip: (String?) -> Unit,
    onSelectTool: (EditorTool) -> Unit,
    onToggleMuteTrack: (TrackType) -> Unit,
    onPickAddVideo: () -> Unit,
    onPickAudio: () -> Unit,
    onPickOverlay: () -> Unit,
    onImportSrt: () -> Unit,
    onAddText: (String, Long, Float) -> Unit,
    onMoveOverlay: (String, Float, Float, Boolean) -> Unit,
    onSplit: () -> Unit,
    onTrim: (Long) -> Unit,
    onShift: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onRotate: () -> Unit,
    onDeleteClip: () -> Unit,
    onAutoCaptions: () -> Unit,
    onAutoCut: () -> Unit,
    onFilter: (FilterPreset) -> Unit,
    onEffect: (EffectPreset) -> Unit,
    onAdjust: (ColorAdjustments) -> Unit,
    onRatio: (AspectRatioOption) -> Unit,
    onBackground: (BackgroundType, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val project = uiState.activeProject ?: return
    val s = appStrings()

    BackHandler {
        if (uiState.isFullscreen) onToggleFullscreen()
        else if (uiState.activeTool != EditorTool.NONE) onSelectTool(EditorTool.NONE)
        else onClose()
    }

    val activeVideoClip = remember(project.clips, uiState.playheadMs) {
        project.clips.firstOrNull {
            it.trackType == TrackType.VIDEO && uiState.playheadMs in it.startMs..it.endMs
        } ?: project.clips.firstOrNull { it.trackType == TrackType.VIDEO }
    }

    val activeAudioClip = remember(project.clips, uiState.playheadMs) {
        project.clips.firstOrNull {
            it.trackType == TrackType.AUDIO && uiState.playheadMs in it.startMs..it.endMs
        }
    }

    // Real audio track playback sync via MediaPlayer
    SyncAudioPlayer(
        clip = activeAudioClip,
        playheadMs = uiState.playheadMs,
        isPlaying = uiState.isPlaying,
        trackMuted = project.mutedTracks.contains(TrackType.AUDIO),
    )

    val selectedClip = remember(project.clips, uiState.selectedClipId) {
        project.clips.find { it.id == uiState.selectedClipId }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArkanBg)
            .statusBarsPadding(),
    ) {
        // Top Editor Bar
        if (!uiState.isFullscreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("editor_close_btn"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = s.close, tint = ArkanTextPrimary)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = ArkanSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .border(1.dp, ArkanBorder, RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenExport)
                            .testTag("editor_res_chip"),
                    ) {
                        Text(
                            text = uiState.exportSettings.resolution.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = ArkanTextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }

                    Button(
                        onClick = onOpenExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArkanCyan,
                            contentColor = ArkanCyanDark,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("editor_export_btn"),
                    ) {
                        Text(
                            text = s.exportBtn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (uiState.isFullscreen) 1f else 1.25f)
                .background(Color(0xFF05070B))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            PreviewCanvas(
                project = project,
                activeVideoClip = activeVideoClip,
                playheadMs = uiState.playheadMs,
                isPlaying = uiState.isPlaying,
                selectedClipId = uiState.selectedClipId,
                onSelectClip = onSelectClip,
                onMoveOverlay = onMoveOverlay,
            )
        }

        // Transport Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArkanSurface)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUndo,
                    enabled = uiState.canUndo,
                    modifier = Modifier.testTag("editor_undo_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = s.undo,
                        tint = if (uiState.canUndo) ArkanTextPrimary else ArkanTextMuted,
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = uiState.canRedo,
                    modifier = Modifier.testTag("editor_redo_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = s.redo,
                        tint = if (uiState.canRedo) ArkanTextPrimary else ArkanTextMuted,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${MediaEngine.formatTimeMs(uiState.playheadMs)} / ${MediaEngine.formatTimeMs(project.totalDurationMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ArkanTextSecondary,
                )
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ArkanCyan.copy(alpha = 0.16f))
                        .testTag("editor_play_pause_btn"),
                ) {
                    Icon(
                        imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (uiState.isPlaying) s.pause else s.play,
                        tint = ArkanCyan,
                    )
                }
            }

            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.testTag("editor_fullscreen_btn"),
            ) {
                Icon(
                    imageVector = if (uiState.isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    contentDescription = if (uiState.isFullscreen) s.exitFullscreen else s.fullscreen,
                    tint = ArkanTextPrimary,
                )
            }
        }

        if (!uiState.isFullscreen) {
            // Contextual Tool Panel OR Multi-track Timeline
            if (uiState.activeTool != EditorTool.NONE) {
                EditorToolPanel(
                    tool = uiState.activeTool,
                    language = language,
                    project = project,
                    selectedClip = selectedClip,
                    onClose = { onSelectTool(EditorTool.NONE) },
                    onSplit = onSplit,
                    onTrim = onTrim,
                    onShift = onShift,
                    onSpeed = onSpeed,
                    onRotate = onRotate,
                    onDeleteClip = onDeleteClip,
                    onPickAudio = onPickAudio,
                    onPickOverlay = onPickOverlay,
                    onAddText = onAddText,
                    onImportSrt = onImportSrt,
                    onAutoCaptions = onAutoCaptions,
                    onAutoCut = onAutoCut,
                    onFilter = onFilter,
                    onEffect = onEffect,
                    onAdjust = onAdjust,
                    onRatio = onRatio,
                    onBackground = onBackground,
                )
            } else {
                MultiTrackTimeline(
                    project = project,
                    playheadMs = uiState.playheadMs,
                    selectedClipId = uiState.selectedClipId,
                    onSelectClip = onSelectClip,
                    onSeek = onSeek,
                    onToggleMute = onToggleMuteTrack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.95f),
                )
            }

            // Bottom Scrollable Toolbar (12 real actions)
            EditorBottomToolbar(
                activeTool = uiState.activeTool,
                onPickAddVideo = onPickAddVideo,
                onSelectTool = onSelectTool,
            )
        }
    }
}

@Composable
private fun PreviewCanvas(
    project: ProjectState,
    activeVideoClip: TimelineClip?,
    playheadMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?,
    onSelectClip: (String?) -> Unit,
    onMoveOverlay: (String, Float, Float, Boolean) -> Unit,
) {
    val density = LocalDensity.current
    val filter = project.filterPreset
    val adj = project.adjustments
    val colorMatrix = remember(filter, adj) {
        val cm = MediaEngine.buildColorMatrix(
            brightness = filter.brightness + adj.brightness,
            contrast = filter.contrast * adj.contrast,
            saturation = filter.saturation * adj.saturation,
            warmth = filter.warmth + adj.warmth,
        )
        ColorFilter.colorMatrix(ComposeColorMatrix(cm.array))
    }

    val isInEnding = project.hasDefaultEnding &&
        playheadMs >= (project.totalDurationMs - 2500L).coerceAtLeast(0L) &&
        project.totalDurationMs > 2500L

    BoxWithConstraints(
        modifier = Modifier
            .aspectRatio(project.aspectRatio.ratio)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when (project.backgroundType) {
                    BackgroundType.COLOR -> Color(project.backgroundColorHex)
                    BackgroundType.BLUR -> Color(0xFF1A2538)
                    BackgroundType.NONE -> Color(activeVideoClip?.colorHex ?: 0xFF0E1320)
                }
            )
            .border(1.dp, ArkanBorder, RoundedCornerShape(14.dp))
            .clickable { onSelectClip(activeVideoClip?.id) },
    ) {
        val stageWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val stageHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        // Base visual layer (Video or Image or Canvas)
        if (isInEnding) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF070B12), Color(0xFF0B2E2B)))),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "أركان تايم",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ArkanCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Arkan Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArkanTextSecondary,
                    )
                }
            }
        } else if (activeVideoClip != null) {
            when (activeVideoClip.mediaType) {
                MediaType.VIDEO -> {
                    if (!activeVideoClip.uriString.isNullOrBlank()) {
                        VideoTexturePreview(
                            clip = activeVideoClip,
                            playheadMs = playheadMs,
                            isPlaying = isPlaying,
                            trackMuted = project.mutedTracks.contains(TrackType.VIDEO),
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(activeVideoClip.rotationDeg),
                        )
                    }
                }

                MediaType.IMAGE -> {
                    if (!activeVideoClip.uriString.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(activeVideoClip.uriString),
                            contentDescription = activeVideoClip.label,
                            colorFilter = colorMatrix,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(activeVideoClip.rotationDeg),
                        )
                    }
                }

                MediaType.CANVAS, MediaType.AUDIO -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(activeVideoClip.colorHex),
                                        Color(0xFF0A0F1A),
                                    )
                                )
                            )
                    )
                }
            }
        }

        // Filter Tint Overlay (ensures instant feedback on Video & Canvas clips)
        val filterTint = when (project.filterPreset) {
            FilterPreset.CINEMA -> Color(0x28FF9800)
            FilterPreset.VIVID -> Color(0x1E00E5D4)
            FilterPreset.MONO -> Color(0x55222222)
            FilterPreset.COOL -> Color(0x2A38BDF8)
            FilterPreset.WARM -> Color(0x2AF59E0B)
            FilterPreset.MOODY -> Color(0x380F172A)
            FilterPreset.VINTAGE -> Color(0x2A92400E)
            FilterPreset.NONE -> Color.Transparent
        }
        if (filterTint != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(filterTint)
            )
        }

        // Effect Overlays
        when (project.effectPreset) {
            EffectPreset.VIGNETTE -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(listOf(Color.Transparent, Color(0xAA000000)))
                    )
            )
            EffectPreset.GLOW -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x18FFFFFF))
            )
            EffectPreset.FLASH -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(Color(0x28F59E0B), Color.Transparent, Color(0x2200E5D4))))
            )
            EffectPreset.FILM_GRAIN -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x142A2A2A))
            )
            EffectPreset.SCANLINE -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.11f)
                        .align(Alignment.TopCenter)
                        .background(Color.Black)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.11f)
                        .align(Alignment.BottomCenter)
                        .background(Color.Black)
                )
            }
            EffectPreset.NONE -> Unit
        }

        // Use LTR coordinate space for dragging overlays so touch drag matches finger 1:1 in Arabic RTL mode
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Overlay Image Track
                project.clips
                    .filter { it.trackType == TrackType.OVERLAY && playheadMs in it.startMs..it.endMs }
                    .forEach { ov ->
                        var localX by remember(ov.id, ov.posX) { mutableStateOf(ov.posX) }
                        var localY by remember(ov.id, ov.posY) { mutableStateOf(ov.posY) }
                        val xPx = ((localX * stageWidthPx) - 44f).roundToInt().coerceAtLeast(0)
                        val yPx = ((localY * stageHeightPx) - 44f).roundToInt().coerceAtLeast(0)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset { IntOffset(xPx, yPx) }
                                .size(88.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (ov.id == selectedClipId) 2.dp else 1.dp,
                                    color = if (ov.id == selectedClipId) ArkanCyan else Color.White.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .pointerInput(ov.id, stageWidthPx, stageHeightPx) {
                                    detectDragGestures(
                                        onDragStart = { onSelectClip(ov.id) },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            localX = (localX + dragAmount.x / stageWidthPx).coerceIn(0.08f, 0.92f)
                                            localY = (localY + dragAmount.y / stageHeightPx).coerceIn(0.08f, 0.92f)
                                        },
                                        onDragEnd = {
                                            onMoveOverlay(ov.id, localX, localY, true)
                                        },
                                    )
                                }
                        ) {
                            ov.uriString?.let { u ->
                                AsyncImage(
                                    model = Uri.parse(u),
                                    contentDescription = ov.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }

                // Draggable Text & Sticker Track Overlays
                project.clips
                    .filter { it.trackType == TrackType.TEXT && playheadMs in it.startMs..it.endMs }
                    .forEach { textClip ->
                        var localX by remember(textClip.id, textClip.posX) { mutableStateOf(textClip.posX) }
                        var localY by remember(textClip.id, textClip.posY) { mutableStateOf(textClip.posY) }
                        val isSelected = textClip.id == selectedClipId

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset {
                                    IntOffset(
                                        x = ((localX * stageWidthPx) - 85f).roundToInt().coerceAtLeast(0),
                                        y = ((localY * stageHeightPx) - 24f).roundToInt().coerceAtLeast(0),
                                    )
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0x66000000) else Color(0x40000000))
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) ArkanCyan else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .clickable { onSelectClip(textClip.id) }
                                .pointerInput(textClip.id, stageWidthPx, stageHeightPx) {
                                    detectDragGestures(
                                        onDragStart = { onSelectClip(textClip.id) },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            localX = (localX + dragAmount.x / stageWidthPx).coerceIn(0.08f, 0.92f)
                                            localY = (localY + dragAmount.y / stageHeightPx).coerceIn(0.08f, 0.92f)
                                        },
                                        onDragEnd = {
                                            onMoveOverlay(textClip.id, localX, localY, true)
                                        },
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = textClip.textContent,
                                color = Color(textClip.textColorHex),
                                fontSize = textClip.fontSizeSp.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
            }
        }
    }
}

@Composable
private fun VideoTexturePreview(
    clip: TimelineClip,
    playheadMs: Long,
    isPlaying: Boolean,
    trackMuted: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var prepared by remember { mutableStateOf(false) }

    DisposableEffect(clip.uriString) {
        onDispose {
            runCatching { mediaPlayer?.stop() }
            runCatching { mediaPlayer?.release() }
            mediaPlayer = null
            prepared = false
        }
    }

    LaunchedEffect(isPlaying, prepared, trackMuted, clip.speed) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (!prepared) return@LaunchedEffect
        val vol = if (trackMuted || clip.muted) 0f else 1f
        runCatching { mp.setVolume(vol, vol) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mp.playbackParams = mp.playbackParams.setSpeed(clip.speed.coerceIn(0.25f, 4f))
            }
        }
        val targetMs = (clip.sourceStartMs + ((playheadMs - clip.startMs) * clip.speed).toLong()).toInt()
        if (kotlin.math.abs(mp.currentPosition - targetMs) > 400) {
            runCatching { mp.seekTo(targetMs.coerceAtLeast(0)) }
        }
        if (isPlaying && !mp.isPlaying) {
            runCatching { mp.start() }
        } else if (!isPlaying && mp.isPlaying) {
            runCatching { mp.pause() }
        }
    }

    LaunchedEffect(playheadMs, prepared) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (!prepared || isPlaying) return@LaunchedEffect
        val targetMs = (clip.sourceStartMs + ((playheadMs - clip.startMs) * clip.speed).toLong()).toInt()
        if (kotlin.math.abs(mp.currentPosition - targetMs) > 120) {
            runCatching { mp.seekTo(targetMs.coerceAtLeast(0)) }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                        val uriStr = clip.uriString ?: return
                        runCatching {
                            val mp = MediaPlayer().apply {
                                setSurface(Surface(surface))
                                setDataSource(context, Uri.parse(uriStr))
                                isLooping = false
                                setOnPreparedListener {
                                    prepared = true
                                    val vol = if (trackMuted || clip.muted) 0f else 1f
                                    setVolume(vol, vol)
                                    val seekPos = clip.sourceStartMs.toInt().coerceAtLeast(0)
                                    seekTo(seekPos)
                                    if (isPlaying) start()
                                }
                                prepareAsync()
                            }
                            mediaPlayer = mp
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) = Unit
                    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                        runCatching { mediaPlayer?.release() }
                        mediaPlayer = null
                        prepared = false
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                }
            }
        }
    )
}

@Composable
private fun SyncAudioPlayer(
    clip: TimelineClip?,
    playheadMs: Long,
    isPlaying: Boolean,
    trackMuted: Boolean,
) {
    val context = LocalContext.current
    var mp by remember { mutableStateOf<MediaPlayer?>(null) }
    var prepared by remember { mutableStateOf(false) }

    DisposableEffect(clip?.uriString) {
        prepared = false
        val uri = clip?.uriString
        if (!uri.isNullOrBlank()) {
            runCatching {
                mp = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(uri))
                    setOnPreparedListener {
                        prepared = true
                        val vol = if (trackMuted) 0f else 1f
                        setVolume(vol, vol)
                    }
                    prepareAsync()
                }
            }
        }
        onDispose {
            runCatching { mp?.release() }
            mp = null
            prepared = false
        }
    }

    LaunchedEffect(isPlaying, prepared, trackMuted, playheadMs) {
        val player = mp ?: return@LaunchedEffect
        if (!prepared || clip == null) return@LaunchedEffect
        val vol = if (trackMuted || clip.muted) 0f else 1f
        runCatching { player.setVolume(vol, vol) }
        val offset = ((playheadMs - clip.startMs).coerceAtLeast(0L) + clip.sourceStartMs).toInt()
        if (kotlin.math.abs(player.currentPosition - offset) > 450) {
            runCatching { player.seekTo(offset) }
        }
        if (isPlaying && !player.isPlaying) runCatching { player.start() }
        if (!isPlaying && player.isPlaying) runCatching { player.pause() }
    }
}

@Composable
private fun MultiTrackTimeline(
    project: ProjectState,
    playheadMs: Long,
    selectedClipId: String?,
    onSelectClip: (String?) -> Unit,
    onSeek: (Long) -> Unit,
    onToggleMute: (TrackType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val scrollState = rememberScrollState()
    val pxPerSec = 58.dp
    val totalSec = ((project.totalDurationMs / 1000f).coerceAtLeast(10f) + 2f)
    val trackWidth = pxPerSec * totalSec
    val density = LocalDensity.current
    val pxPerMs = with(density) { (pxPerSec / 1000f).toPx() }

    Column(
        modifier = modifier
            .background(ArkanBg)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Time Ruler Bar (LTR time axis matching CapCut)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(74.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(scrollState)
                        .pointerInput(project.totalDurationMs) {
                            detectTapGestures { offset ->
                                onSeek((offset.x / pxPerMs).toLong())
                            }
                        },
                ) {
                    Box(modifier = Modifier.width(trackWidth).fillMaxHeight()) {
                        val maxTicks = (totalSec.toInt() / 2)
                        for (i in 0..maxTicks) {
                            val secMark = i * 2
                            Text(
                                text = MediaEngine.formatDurationShort(secMark * 1000L),
                                style = MaterialTheme.typography.labelSmall,
                                color = ArkanTextMuted,
                                modifier = Modifier
                                    .offset(x = pxPerSec * secMark.toFloat())
                                    .padding(start = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        val rows = listOf(
            Triple(TrackType.VIDEO, s.trackVideo, TrackVideo),
            Triple(TrackType.AUDIO, s.trackAudio, TrackAudio),
            Triple(TrackType.TEXT, s.trackText, TrackText),
            Triple(TrackType.OVERLAY, s.trackOverlay, TrackOverlay),
        )

        rows.forEach { (type, label, color) ->
            val clips = project.clips.filter { it.trackType == type }
            val muted = project.mutedTracks.contains(type)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mute button + Track Label
                Row(
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ArkanSurfaceCard)
                        .clickable { onToggleMute(type) }
                        .padding(horizontal = 4.dp)
                        .testTag("mute_track_${type.name}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = if (muted) s.unmuteTrack else s.muteTrack,
                        tint = if (muted) ArkanTextMuted else color,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (muted) ArkanTextMuted else ArkanTextPrimary,
                        maxLines = 1,
                    )
                }

                Spacer(Modifier.width(6.dp))

                // Scrollable LTR Clip Strip so playhead & scrubbing move naturally left-to-right
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArkanSurface)
                            .horizontalScroll(scrollState)
                            .pointerInput(project.totalDurationMs) {
                                detectTapGestures { offset ->
                                    onSeek((offset.x / pxPerMs).toLong())
                                }
                            },
                    ) {
                        Box(modifier = Modifier.width(trackWidth).fillMaxHeight()) {
                            clips.forEach { clip ->
                                val startDp = pxPerSec * (clip.startMs / 1000f)
                                val durDp = (pxPerSec * (clip.effectiveDurationMs / 1000f)).coerceAtLeast(38.dp)
                                val selected = clip.id == selectedClipId

                                Box(
                                    modifier = Modifier
                                        .offset(x = startDp)
                                        .width(durDp)
                                        .fillMaxHeight()
                                        .padding(vertical = 3.dp, horizontal = 1.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(color.copy(alpha = if (muted) 0.28f else 0.72f))
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) PlayheadWhite else color,
                                            shape = RoundedCornerShape(7.dp),
                                        )
                                        .clickable {
                                            onSelectClip(clip.id)
                                            onSeek(clip.startMs)
                                        }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = clip.textContent.ifBlank { clip.label },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            // Playhead line
                            Box(
                                modifier = Modifier
                                    .offset(x = pxPerSec * (playheadMs / 1000f))
                                    .width(2.dp)
                                    .fillMaxHeight()
                                    .background(PlayheadWhite),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorBottomToolbar(
    activeTool: EditorTool,
    onPickAddVideo: () -> Unit,
    onSelectTool: (EditorTool) -> Unit,
) {
    val s = appStrings()
    val items = listOf(
        ToolbarAction(s.addVideo, Icons.Outlined.AddBox, EditorTool.NONE, onPickAddVideo),
        ToolbarAction(s.toolEdit, Icons.Outlined.ContentCut, EditorTool.EDIT) { onSelectTool(EditorTool.EDIT) },
        ToolbarAction(s.toolAudio, Icons.Outlined.MusicNote, EditorTool.AUDIO) { onSelectTool(EditorTool.AUDIO) },
        ToolbarAction(s.toolText, Icons.Outlined.TextFields, EditorTool.TEXT) { onSelectTool(EditorTool.TEXT) },
        ToolbarAction(s.toolEffects, Icons.Outlined.AutoAwesome, EditorTool.EFFECTS) { onSelectTool(EditorTool.EFFECTS) },
        ToolbarAction(s.toolOverlay, Icons.Outlined.Layers, EditorTool.OVERLAY) { onSelectTool(EditorTool.OVERLAY) },
        ToolbarAction(s.toolSubtitles, Icons.Outlined.ClosedCaption, EditorTool.CAPTIONS) { onSelectTool(EditorTool.CAPTIONS) },
        ToolbarAction(s.toolFilters, Icons.Outlined.FilterBAndW, EditorTool.FILTERS) { onSelectTool(EditorTool.FILTERS) },
        ToolbarAction(s.toolAdjust, Icons.Outlined.Tune, EditorTool.ADJUST) { onSelectTool(EditorTool.ADJUST) },
        ToolbarAction(s.toolStickers, Icons.Outlined.SentimentSatisfiedAlt, EditorTool.STICKERS) { onSelectTool(EditorTool.STICKERS) },
        ToolbarAction(s.toolRatio, Icons.Outlined.AspectRatio, EditorTool.RATIO) { onSelectTool(EditorTool.RATIO) },
        ToolbarAction(s.toolBackground, Icons.Outlined.Palette, EditorTool.BACKGROUND) { onSelectTool(EditorTool.BACKGROUND) },
    )

    Surface(
        color = ArkanSurface,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEach { action ->
                val active = action.tool != EditorTool.NONE && action.tool == activeTool
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ArkanCyan.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable(onClick = action.onClick)
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = if (active) ArkanCyan else ArkanTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ArkanCyan else ArkanTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private data class ToolbarAction(
    val label: String,
    val icon: ImageVector,
    val tool: EditorTool,
    val onClick: () -> Unit,
)
