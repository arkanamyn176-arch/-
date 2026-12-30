package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.data.EditorTool
import com.example.data.TrackType
import com.example.ui.ArkanViewModel
import com.example.ui.components.ExportSettingsSheet
import com.example.ui.screens.AllToolsScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ArkanBg
import com.example.ui.theme.ArkanTimeTheme
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.stringsFor

private enum class MediaPickPurpose {
    NEW_VIDEO_PROJECT,
    NEW_PHOTO_PROJECT,
    ADD_TO_VIDEO_TRACK,
    ADD_OVERLAY_IMAGE,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            val viewModel: ArkanViewModel = viewModel()
            val language by viewModel.language.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
                ArkanTimeTheme(language = language) {
                    ArkanTimeRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ArkanTimeRoot(viewModel: ArkanViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val defaultEnding by viewModel.defaultEndingEnabled.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingPurpose by remember { mutableStateOf(MediaPickPurpose.NEW_VIDEO_PROJECT) }
    var pendingTool by remember { mutableStateOf(EditorTool.NONE) }

    // Zero-permission Android Photo Picker
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        when (pendingPurpose) {
            MediaPickPurpose.NEW_VIDEO_PROJECT -> viewModel.createProjectFromMedia(uri, forceImage = false, initialTool = pendingTool)
            MediaPickPurpose.NEW_PHOTO_PROJECT -> viewModel.createProjectFromMedia(uri, forceImage = true, initialTool = pendingTool)
            MediaPickPurpose.ADD_TO_VIDEO_TRACK -> viewModel.addMediaToActiveProject(uri, TrackType.VIDEO)
            MediaPickPurpose.ADD_OVERLAY_IMAGE -> viewModel.addMediaToActiveProject(uri, TrackType.OVERLAY)
        }
    }

    // Zero-permission Audio Picker
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.addMediaToActiveProject(uri, TrackType.AUDIO)
        }
    }

    // Zero-permission SRT Caption Picker
    val srtPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importSrtCaptions(uri)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = ArkanBg,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = uiState.screen,
                label = "arkan_screen_transition",
            ) { screen ->
                when (screen) {
                    AppScreen.HOME -> HomeScreen(
                        projects = projects,
                        onPickNewVideo = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.NONE
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onCreateBlankProject = { ratio, tool ->
                            viewModel.createBlankProject(ratio = ratio, initialTool = tool)
                        },
                        onPickPhotoEdit = { tool ->
                            pendingPurpose = MediaPickPurpose.NEW_PHOTO_PROJECT
                            pendingTool = tool
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onOpenProject = { viewModel.openProject(it) },
                        onRenameProject = { p, title -> viewModel.renameProject(p, title) },
                        onDuplicateProject = { viewModel.duplicateProject(it) },
                        onDeleteProject = { viewModel.deleteProject(it.id) },
                        onOpenAllTools = { viewModel.navigateTo(AppScreen.ALL_TOOLS) },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        onQuickActionAutoCut = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.EDIT
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        onQuickActionCaptions = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.CAPTIONS
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                    )

                    AppScreen.ALL_TOOLS -> AllToolsScreen(
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                        onNewProject = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.NONE
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onLaunchVideoWithTool = { ratio, tool ->
                            viewModel.createBlankProject(ratio = ratio, initialTool = tool)
                        },
                        onLaunchPhotoWithTool = { tool ->
                            pendingPurpose = MediaPickPurpose.NEW_PHOTO_PROJECT
                            pendingTool = tool
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onLaunchAutoCut = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.EDIT
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        onLaunchCaptions = {
                            pendingPurpose = MediaPickPurpose.NEW_VIDEO_PROJECT
                            pendingTool = EditorTool.CAPTIONS
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                    )

                    AppScreen.EDITOR -> EditorScreen(
                        uiState = uiState,
                        language = language,
                        onClose = { viewModel.navigateTo(AppScreen.HOME) },
                        onOpenExport = { viewModel.setShowExportSheet(true) },
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onSeek = { viewModel.seekTo(it) },
                        onUndo = { viewModel.undo() },
                        onRedo = { viewModel.redo() },
                        onToggleFullscreen = { viewModel.toggleFullscreen() },
                        onSelectClip = { viewModel.selectClip(it) },
                        onSelectTool = { viewModel.setActiveTool(it) },
                        onToggleMuteTrack = { viewModel.toggleMuteTrack(it) },
                        onPickAddVideo = {
                            pendingPurpose = MediaPickPurpose.ADD_TO_VIDEO_TRACK
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                        onPickOverlay = {
                            pendingPurpose = MediaPickPurpose.ADD_OVERLAY_IMAGE
                            mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onImportSrt = { srtPicker.launch(arrayOf("*/*")) },
                        onAddText = { txt, color, size -> viewModel.addTextOverlay(txt, color, size) },
                        onMoveOverlay = { id, x, y, commit -> viewModel.updateOverlayPosition(id, x, y, commit) },
                        onSplit = { viewModel.splitSelectedClipAtPlayhead() },
                        onTrim = { viewModel.trimSelectedClip(it) },
                        onShift = { viewModel.shiftSelectedClip(it) },
                        onSpeed = { viewModel.setSelectedClipSpeed(it) },
                        onRotate = { viewModel.rotateSelectedClip90() },
                        onDeleteClip = { viewModel.deleteSelectedClip() },
                        onAutoCaptions = { viewModel.generateLocalAutoCaptions() },
                        onAutoCut = { viewModel.runLocalAutoCut() },
                        onFilter = { viewModel.setFilterPreset(it) },
                        onEffect = { viewModel.setEffectPreset(it) },
                        onAdjust = { viewModel.updateAdjustments(it) },
                        onRatio = { viewModel.setAspectRatio(it) },
                        onBackground = { type, color -> viewModel.setBackground(type, color) },
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        language = language,
                        defaultEndingEnabled = defaultEnding,
                        cacheSizeBytes = uiState.cacheSizeBytes,
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onDefaultEndingChange = { viewModel.setDefaultEnding(it) },
                        onClearCache = { viewModel.clearCache() },
                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    )
                }
            }
        }

        if (uiState.showExportSheet && uiState.activeProject != null) {
            ExportSettingsSheet(
                settings = uiState.exportSettings,
                durationMs = uiState.activeProject!!.totalDurationMs,
                exportState = uiState.exportState,
                onSettingsChange = { viewModel.updateExportSettings(it) },
                onStartExport = { viewModel.startExport() },
                onDismiss = { viewModel.setShowExportSheet(false) },
            )
        }
    }
}
