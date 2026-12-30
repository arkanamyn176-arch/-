package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.ArkanDatabase
import com.example.data.AspectRatioOption
import com.example.data.BackgroundType
import com.example.data.ColorAdjustments
import com.example.data.EditorTool
import com.example.data.EffectPreset
import com.example.data.ExportResolution
import com.example.data.ExportSettings
import com.example.data.ExportUiState
import com.example.data.FilterPreset
import com.example.data.MediaType
import com.example.data.ProjectRepository
import com.example.data.ProjectState
import com.example.data.SettingsRepository
import com.example.data.TimelineClip
import com.example.data.TrackType
import com.example.media.MediaEngine
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val screen: AppScreen = AppScreen.HOME,
    val activeProject: ProjectState? = null,
    val selectedClipId: String? = null,
    val activeTool: EditorTool = EditorTool.NONE,
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val isFullscreen: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val showExportSheet: Boolean = false,
    val exportSettings: ExportSettings = ExportSettings(),
    val exportState: ExportUiState = ExportUiState.Idle,
    val cacheSizeBytes: Long = 0L,
    val snackbarMessage: String? = null,
)

class ArkanViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ArkanDatabase.getInstance(application)
    private val projectRepo = ProjectRepository(db.projectDao())
    private val settingsRepo = SettingsRepository(application)

    val projects: StateFlow<List<ProjectState>> = projectRepo.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val language: StateFlow<AppLanguage> = settingsRepo.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.AR)

    val defaultEndingEnabled: StateFlow<Boolean> = settingsRepo.defaultEndingEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<ProjectState>()
    private val redoStack = ArrayDeque<ProjectState>()
    private var playbackJob: Job? = null

    init {
        refreshCacheSize()
        seedStarterProjectIfEmpty()
    }

    private fun seedStarterProjectIfEmpty() {
        viewModelScope.launch {
            if (projectRepo.count() == 0) {
                val starter = ProjectState(
                    code = "ARK-1001",
                    title = "مشروع عرض سريع",
                    clips = listOf(
                        TimelineClip(
                            trackType = TrackType.VIDEO,
                            mediaType = MediaType.CANVAS,
                            label = "مشهد افتتاحي",
                            startMs = 0L,
                            sourceDurationMs = 6000L,
                            colorHex = 0xFF13263E,
                        ),
                        TimelineClip(
                            trackType = TrackType.TEXT,
                            mediaType = MediaType.CANVAS,
                            label = "عنوان رئيسي",
                            startMs = 400L,
                            sourceDurationMs = 4500L,
                            textContent = "مرحباً بك في أركان تايم",
                            textColorHex = 0xFF00E5D4,
                            fontSizeSp = 24f,
                            posX = 0.5f,
                            posY = 0.48f,
                        ),
                    ),
                    aspectRatio = AspectRatioOption.RATIO_9_16,
                    filterPreset = FilterPreset.CINEMA,
                    effectPreset = EffectPreset.VIGNETTE,
                    hasDefaultEnding = false,
                )
                projectRepo.save(starter)
            }
        }
    }

    // Navigation
    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.EDITOR) stopPlayback()
        _uiState.update {
            it.copy(
                screen = screen,
                isFullscreen = false,
                activeTool = EditorTool.NONE,
                showExportSheet = false,
            )
        }
        if (screen == AppScreen.SETTINGS) refreshCacheSize()
    }

    fun openProject(project: ProjectState) {
        undoStack.clear()
        redoStack.clear()
        stopPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.EDITOR,
                activeProject = project,
                selectedClipId = project.clips.firstOrNull { c -> c.trackType == TrackType.VIDEO }?.id,
                playheadMs = 0L,
                isPlaying = false,
                isFullscreen = false,
                canUndo = false,
                canRedo = false,
                activeTool = EditorTool.NONE,
            )
        }
    }

    fun createBlankProject(
        title: String? = null,
        ratio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
        initialTool: EditorTool = EditorTool.NONE,
    ) {
        val code = "ARK-${(1000..9999).random()}"
        val projTitle = title ?: if (language.value == AppLanguage.AR) "مشروع جديد" else "New Project"
        val project = ProjectState(
            code = code,
            title = projTitle,
            clips = listOf(
                TimelineClip(
                    trackType = TrackType.VIDEO,
                    mediaType = MediaType.CANVAS,
                    label = if (language.value == AppLanguage.AR) "لوحة فارغة" else "Blank Canvas",
                    startMs = 0L,
                    sourceDurationMs = 8000L,
                    colorHex = 0xFF141D2E,
                )
            ),
            aspectRatio = ratio,
            hasDefaultEnding = defaultEndingEnabled.value,
        )
        viewModelScope.launch {
            projectRepo.save(project)
            openProject(project)
            if (initialTool != EditorTool.NONE) {
                _uiState.update { it.copy(activeTool = initialTool) }
            }
        }
    }

    fun createProjectFromMedia(uri: Uri, forceImage: Boolean = false, initialTool: EditorTool = EditorTool.NONE) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val isVideo = if (forceImage) false else MediaEngine.isVideoUri(ctx, uri)
            val mType = if (isVideo) MediaType.VIDEO else MediaType.IMAGE
            val info = MediaEngine.extractMediaInfo(ctx, uri, mType)
            val code = "ARK-${(1000..9999).random()}"
            val clip = TimelineClip(
                trackType = TrackType.VIDEO,
                mediaType = mType,
                uriString = uri.toString(),
                label = info.displayName.take(22),
                startMs = 0L,
                sourceDurationMs = info.durationMs,
                thumbnailPath = info.thumbnailPath,
                colorHex = if (isVideo) 0xFF1A3152 else 0xFF282047,
            )
            val project = ProjectState(
                code = code,
                title = info.displayName.substringBeforeLast('.').take(24).ifBlank {
                    if (isVideo) "مونتاج فيديو" else "تعديل صورة"
                },
                clips = listOf(clip),
                aspectRatio = if (forceImage) AspectRatioOption.RATIO_4_5 else AspectRatioOption.RATIO_9_16,
                thumbnailPath = info.thumbnailPath,
                hasDefaultEnding = defaultEndingEnabled.value,
            )
            projectRepo.save(project)
            openProject(project)
            if (initialTool != EditorTool.NONE) {
                _uiState.update { it.copy(activeTool = initialTool) }
            }
        }
    }

    fun renameProject(project: ProjectState, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        val updated = project.copy(title = clean, updatedAtMs = System.currentTimeMillis())
        viewModelScope.launch {
            projectRepo.save(updated)
            if (_uiState.value.activeProject?.id == project.id) {
                _uiState.update { it.copy(activeProject = updated) }
            }
        }
    }

    fun duplicateProject(project: ProjectState) {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            code = "ARK-${(1000..9999).random()}",
            title = "${project.title} (نسخة)",
            createdAtMs = System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis(),
            clips = project.clips.map { it.copy(id = UUID.randomUUID().toString()) },
        )
        viewModelScope.launch {
            projectRepo.save(copy)
            emitSnackbar(if (language.value == AppLanguage.AR) "تم نسخ المشروع" else "Project duplicated")
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            projectRepo.delete(projectId)
            emitSnackbar(if (language.value == AppLanguage.AR) "تم حذف المشروع" else "Project deleted")
        }
    }

    // Core Editor Mutation with Undo/Redo & auto-save
    private fun mutateProject(recordUndo: Boolean = true, transform: (ProjectState) -> ProjectState) {
        val current = _uiState.value.activeProject ?: return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > 30) undoStack.removeFirst()
            redoStack.clear()
        }
        val next = transform(current).copy(updatedAtMs = System.currentTimeMillis())
        val firstThumb = next.clips.firstOrNull { it.trackType == TrackType.VIDEO && it.thumbnailPath != null }?.thumbnailPath
        val withThumb = next.copy(thumbnailPath = firstThumb ?: next.thumbnailPath)
        _uiState.update {
            it.copy(
                activeProject = withThumb,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
            )
        }
        viewModelScope.launch { projectRepo.save(withThumb) }
    }

    fun undo() {
        val current = _uiState.value.activeProject ?: return
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(current)
        _uiState.update {
            it.copy(
                activeProject = prev,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
            )
        }
        viewModelScope.launch { projectRepo.save(prev) }
    }

    fun redo() {
        val current = _uiState.value.activeProject ?: return
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(current)
        _uiState.update {
            it.copy(
                activeProject = next,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
            )
        }
        viewModelScope.launch { projectRepo.save(next) }
    }

    // Playback Clock
    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        val total = _uiState.value.activeProject?.totalDurationMs ?: 0L
        if (total <= 0L) return
        if (_uiState.value.playheadMs >= total - 50L) {
            _uiState.update { it.copy(playheadMs = 0L) }
        }
        _uiState.update { it.copy(isPlaying = true) }
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (_uiState.value.isPlaying) {
                delay(40L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceAtLeast(16L)
                lastTick = now
                val maxDur = _uiState.value.activeProject?.totalDurationMs ?: 0L
                val nextMs = _uiState.value.playheadMs + delta
                if (nextMs >= maxDur) {
                    _uiState.update { it.copy(playheadMs = maxDur, isPlaying = false) }
                    break
                } else {
                    _uiState.update { it.copy(playheadMs = nextMs) }
                }
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun seekTo(ms: Long) {
        val maxDur = _uiState.value.activeProject?.totalDurationMs ?: 0L
        _uiState.update { it.copy(playheadMs = ms.coerceIn(0L, maxDur.coerceAtLeast(0L))) }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun selectClip(clipId: String?) {
        _uiState.update { it.copy(selectedClipId = clipId) }
    }

    fun setActiveTool(tool: EditorTool) {
        _uiState.update {
            it.copy(activeTool = if (it.activeTool == tool) EditorTool.NONE else tool)
        }
    }

    fun toggleMuteTrack(trackType: TrackType) {
        mutateProject { proj ->
            val set = proj.mutedTracks.toMutableSet()
            if (!set.add(trackType)) set.remove(trackType)
            proj.copy(mutedTracks = set)
        }
    }

    // Adding Real Media Clips
    fun addMediaToActiveProject(uri: Uri, targetTrack: TrackType = TrackType.VIDEO) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val mType = when (targetTrack) {
                TrackType.AUDIO -> MediaType.AUDIO
                TrackType.OVERLAY -> MediaType.IMAGE
                else -> if (MediaEngine.isVideoUri(ctx, uri)) MediaType.VIDEO else MediaType.IMAGE
            }
            val info = MediaEngine.extractMediaInfo(ctx, uri, mType)
            val startAt = if (targetTrack == TrackType.VIDEO) {
                _uiState.value.activeProject?.clips
                    ?.filter { it.trackType == TrackType.VIDEO }
                    ?.maxOfOrNull { it.endMs } ?: 0L
            } else {
                _uiState.value.playheadMs
            }

            val clip = TimelineClip(
                trackType = targetTrack,
                mediaType = mType,
                uriString = uri.toString(),
                label = info.displayName.take(20),
                startMs = startAt,
                sourceDurationMs = info.durationMs,
                thumbnailPath = info.thumbnailPath,
                colorHex = when (targetTrack) {
                    TrackType.AUDIO -> 0xFF0A3D2F
                    TrackType.OVERLAY -> 0xFF34184E
                    else -> 0xFF1A3152
                },
                posX = 0.5f,
                posY = 0.35f,
            )
            mutateProject { proj ->
                // Remove placeholder blank canvas when real video is added first time
                val cleaned = if (targetTrack == TrackType.VIDEO &&
                    proj.clips.count { it.trackType == TrackType.VIDEO } == 1 &&
                    proj.clips.firstOrNull { it.trackType == TrackType.VIDEO }?.mediaType == MediaType.CANVAS
                ) {
                    proj.clips.filterNot { it.trackType == TrackType.VIDEO }
                } else {
                    proj.clips
                }
                val newStart = if (cleaned.size < proj.clips.size && targetTrack == TrackType.VIDEO) 0L else startAt
                proj.copy(clips = cleaned + clip.copy(startMs = newStart))
            }
            _uiState.update { it.copy(selectedClipId = clip.id) }
            emitSnackbar(if (language.value == AppLanguage.AR) "تمت إضافة الملف إلى الخط الزمني" else "Media added to timeline")
        }
    }

    fun addTextOverlay(text: String, colorHex: Long = 0xFFFFFFFF, fontSizeSp: Float = 24f) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val start = _uiState.value.playheadMs
        val clip = TimelineClip(
            trackType = TrackType.TEXT,
            mediaType = MediaType.CANVAS,
            label = clean.take(16),
            startMs = start,
            sourceDurationMs = 4000L,
            textContent = clean,
            textColorHex = colorHex,
            fontSizeSp = fontSizeSp,
            posX = 0.5f,
            posY = 0.45f,
        )
        mutateProject { proj -> proj.copy(clips = proj.clips + clip) }
        _uiState.update { it.copy(selectedClipId = clip.id) }
    }

    fun updateOverlayPosition(clipId: String, posX: Float, posY: Float, commitUndo: Boolean = false) {
        mutateProject(recordUndo = commitUndo) { proj ->
            proj.copy(
                clips = proj.clips.map { clip ->
                    if (clip.id == clipId) {
                        clip.copy(
                            posX = posX.coerceIn(0.08f, 0.92f),
                            posY = posY.coerceIn(0.08f, 0.92f),
                        )
                    } else {
                        clip
                    }
                }
            )
        }
    }

    fun importSrtCaptions(uri: Uri) {
        viewModelScope.launch {
            val imported = MediaEngine.parseSrtCaptions(getApplication(), uri)
            if (imported.isEmpty()) {
                emitSnackbar(if (language.value == AppLanguage.AR) "ملف SRT فارغ أو غير صالح" else "Invalid or empty SRT file")
                return@launch
            }
            mutateProject { proj -> proj.copy(clips = proj.clips + imported) }
            emitSnackbar(
                if (language.value == AppLanguage.AR) "تم استيراد ${imported.size} سطر شرح" else "Imported ${imported.size} caption lines"
            )
        }
    }

    fun generateLocalAutoCaptions() {
        val isAr = language.value == AppLanguage.AR
        val dur = (_uiState.value.activeProject?.totalDurationMs ?: 8000L).coerceAtLeast(4000L)
        val phrases = if (isAr) {
            listOf("مرحباً بالجميع في هذا الفيديو", "أركان تايم للمونتاج المحلي", "جودة عالية بدون علامة مائية")
        } else {
            listOf("Welcome everyone to this video", "Edited locally on Arkan Time", "Crisp export with zero watermark")
        }
        val segment = (dur / phrases.size).coerceAtLeast(1500L)
        val newClips = phrases.mapIndexed { idx, txt ->
            TimelineClip(
                trackType = TrackType.TEXT,
                mediaType = MediaType.CANVAS,
                label = txt.take(16),
                startMs = idx * segment,
                sourceDurationMs = segment - 200L,
                textContent = txt,
                textColorHex = 0xFFFFFFFF,
                fontSizeSp = 19f,
                posX = 0.5f,
                posY = 0.80f,
            )
        }
        mutateProject { proj -> proj.copy(clips = proj.clips + newClips) }
        emitSnackbar(if (isAr) "تم توليد شروحات محلية قابلة للتعديل" else "Local editable captions added")
    }

    fun runLocalAutoCut() {
        val isAr = language.value == AppLanguage.AR
        mutateProject { proj ->
            val videoClips = proj.clips.filter { it.trackType == TrackType.VIDEO }
            val otherClips = proj.clips.filter { it.trackType != TrackType.VIDEO }
            if (videoClips.isEmpty()) return@mutateProject proj

            val cutClips = mutableListOf<TimelineClip>()
            var cursor = 0L
            videoClips.forEach { clip ->
                if (clip.sourceDurationMs >= 3000L) {
                    val partDur = (clip.sourceDurationMs / 2L)
                    val first = clip.copy(
                        id = UUID.randomUUID().toString(),
                        startMs = cursor,
                        sourceDurationMs = partDur,
                        label = "${clip.label} (1)",
                    )
                    cursor += first.effectiveDurationMs
                    val second = clip.copy(
                        id = UUID.randomUUID().toString(),
                        startMs = cursor,
                        sourceStartMs = clip.sourceStartMs + partDur,
                        sourceDurationMs = clip.sourceDurationMs - partDur,
                        label = "${clip.label} (2)",
                    )
                    cursor += second.effectiveDurationMs
                    cutClips.add(first)
                    cutClips.add(second)
                } else {
                    val shifted = clip.copy(startMs = cursor)
                    cursor += shifted.effectiveDurationMs
                    cutClips.add(shifted)
                }
            }
            proj.copy(clips = cutClips + otherClips)
        }
        emitSnackbar(if (isAr) "تم تنفيذ القص الذكي المحلي (AutoCut)" else "Local AutoCut complete")
    }

    // Clip Editing Operations
    fun splitSelectedClipAtPlayhead() {
        val state = _uiState.value
        val clipId = state.selectedClipId ?: return
        val proj = state.activeProject ?: return
        val clip = proj.clips.find { it.id == clipId } ?: return
        val splitPoint = state.playheadMs
        if (splitPoint <= clip.startMs + 300L || splitPoint >= clip.endMs - 300L) {
            emitSnackbar(
                if (language.value == AppLanguage.AR) "حرّك المؤشر داخل المقطع للتقسيم" else "Move playhead inside the clip to split"
            )
            return
        }
        val firstEffDur = splitPoint - clip.startMs
        val firstSrcDur = (firstEffDur * clip.speed).toLong()
        val secondSrcDur = clip.sourceDurationMs - firstSrcDur
        val first = clip.copy(sourceDurationMs = firstSrcDur)
        val second = clip.copy(
            id = UUID.randomUUID().toString(),
            startMs = splitPoint,
            sourceStartMs = clip.sourceStartMs + firstSrcDur,
            sourceDurationMs = secondSrcDur.coerceAtLeast(300L),
            label = "${clip.label} •2",
        )
        mutateProject { p ->
            p.copy(clips = p.clips.flatMap { if (it.id == clipId) listOf(first, second) else listOf(it) })
        }
        _uiState.update { it.copy(selectedClipId = second.id) }
    }

    fun trimSelectedClip(deltaEndMs: Long) {
        val clipId = _uiState.value.selectedClipId ?: return
        mutateProject { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) {
                        clip.copy(sourceDurationMs = (clip.sourceDurationMs + deltaEndMs).coerceAtLeast(600L))
                    } else clip
                }
            )
        }
    }

    fun shiftSelectedClip(deltaStartMs: Long) {
        val clipId = _uiState.value.selectedClipId ?: return
        mutateProject { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) {
                        clip.copy(startMs = (clip.startMs + deltaStartMs).coerceAtLeast(0L))
                    } else clip
                }
            )
        }
    }

    fun setSelectedClipSpeed(speed: Float) {
        val clipId = _uiState.value.selectedClipId ?: return
        mutateProject { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) clip.copy(speed = speed.coerceIn(0.25f, 4f)) else clip
                }
            )
        }
    }

    fun rotateSelectedClip90() {
        val clipId = _uiState.value.selectedClipId ?: return
        mutateProject { p ->
            p.copy(
                clips = p.clips.map { clip ->
                    if (clip.id == clipId) clip.copy(rotationDeg = (clip.rotationDeg + 90f) % 360f) else clip
                }
            )
        }
    }

    fun deleteSelectedClip() {
        val clipId = _uiState.value.selectedClipId ?: return
        mutateProject { p -> p.copy(clips = p.clips.filterNot { it.id == clipId }) }
        _uiState.update { it.copy(selectedClipId = null) }
    }

    // Visual Controls
    fun setFilterPreset(preset: FilterPreset) {
        mutateProject { it.copy(filterPreset = preset) }
    }

    fun setEffectPreset(preset: EffectPreset) {
        mutateProject { it.copy(effectPreset = preset) }
    }

    fun updateAdjustments(adj: ColorAdjustments) {
        mutateProject(recordUndo = false) { it.copy(adjustments = adj) }
    }

    fun setAspectRatio(ratio: AspectRatioOption) {
        mutateProject { it.copy(aspectRatio = ratio) }
    }

    fun setBackground(type: BackgroundType, colorHex: Long = 0xFF0E1420) {
        mutateProject { it.copy(backgroundType = type, backgroundColorHex = colorHex) }
    }

    // Export Flow
    fun setShowExportSheet(show: Boolean) {
        if (show) stopPlayback()
        _uiState.update {
            it.copy(
                showExportSheet = show,
                exportState = if (!show) ExportUiState.Idle else it.exportState,
            )
        }
    }

    fun updateExportSettings(settings: ExportSettings) {
        _uiState.update { it.copy(exportSettings = settings) }
    }

    fun startExport() {
        val proj = _uiState.value.activeProject ?: return
        val settings = _uiState.value.exportSettings
        viewModelScope.launch {
            _uiState.update {
                it.copy(exportState = ExportUiState.Exporting(0.05f, "جارٍ البدء..."))
            }
            val result = MediaEngine.exportProject(
                context = getApplication(),
                project = proj,
                settings = settings,
            ) { progress, msg ->
                _uiState.update {
                    it.copy(exportState = ExportUiState.Exporting(progress, msg))
                }
            }
            result.onSuccess { (path, isVideo) ->
                _uiState.update {
                    it.copy(exportState = ExportUiState.Success(path, isVideo))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(exportState = ExportUiState.Error(err.message ?: "Export failed"))
                }
            }
        }
    }

    // Settings
    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { settingsRepo.setLanguage(lang) }
    }

    fun setDefaultEnding(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDefaultEnding(enabled) }
    }

    fun refreshCacheSize() {
        _uiState.update { it.copy(cacheSizeBytes = settingsRepo.calculateCacheSizeBytes()) }
    }

    fun clearCache() {
        val freed = settingsRepo.clearCache()
        refreshCacheSize()
        emitSnackbar(
            if (language.value == AppLanguage.AR)
                "تم مسح الكاش (${MediaEngine.formatBytes(freed)})"
            else
                "Cleared ${MediaEngine.formatBytes(freed)} cache"
        )
    }

    fun emitSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
    }
}
