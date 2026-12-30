package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AppScreen {
    HOME,
    ALL_TOOLS,
    EDITOR,
    SETTINGS,
}

enum class TrackType {
    VIDEO,
    AUDIO,
    TEXT,
    OVERLAY,
}

enum class MediaType {
    VIDEO,
    IMAGE,
    AUDIO,
    CANVAS,
}

enum class AspectRatioOption(val label: String, val ratio: Float, val w: Int, val h: Int) {
    RATIO_9_16("9:16", 9f / 16f, 1080, 1920),
    RATIO_16_9("16:9", 16f / 9f, 1920, 1080),
    RATIO_1_1("1:1", 1f, 1080, 1080),
    RATIO_4_5("4:5", 4f / 5f, 1080, 1350),
    RATIO_4_3("4:3", 4f / 3f, 1440, 1080),
}

enum class FilterPreset(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val warmth: Float = 0f,
) {
    NONE("none", "أصلي", "Original", 0f, 1f, 1f, 0f),
    CINEMA("cinema", "سينمائي", "Cinema", -0.04f, 1.18f, 0.88f, 0.14f),
    VIVID("vivid", "حيوي", "Vivid", 0.05f, 1.12f, 1.38f, 0.05f),
    MONO("mono", "أبيض وأسود", "Mono", 0.02f, 1.22f, 0f, 0f),
    COOL("cool", "بارد", "Cool", 0.02f, 1.06f, 0.96f, -0.2f),
    WARM("warm", "دافئ", "Warm", 0.04f, 1.08f, 1.12f, 0.25f),
    MOODY("moody", "غامض", "Moody", -0.08f, 1.25f, 0.72f, -0.08f),
    VINTAGE("vintage", "كلاسيكي", "Vintage", 0.03f, 0.92f, 0.75f, 0.2f),
}

enum class EffectPreset(val id: String, val labelAr: String, val labelEn: String) {
    NONE("none", "بدون", "None"),
    VIGNETTE("vignette", "تظليل الحواف", "Vignette"),
    GLOW("glow", "توهج ناعم", "Soft Glow"),
    FILM_GRAIN("grain", "حبيبات فيلم", "Film Grain"),
    FLASH("flash", "وميض خفيف", "Light Leak"),
    SCANLINE("scanline", "خطوط سينما", "Cinema Bars"),
}

enum class BackgroundType(val id: String) {
    NONE("none"),
    BLUR("blur"),
    COLOR("color"),
}

data class ColorAdjustments(
    val brightness: Float = 0f,   // -0.5 .. 0.5
    val contrast: Float = 1f,     // 0.5 .. 1.8
    val saturation: Float = 1f,   // 0 .. 2
    val warmth: Float = 0f,       // -0.5 .. 0.5
) {
    fun toJson(): JSONObject = JSONObject()
        .put("b", brightness.toDouble())
        .put("c", contrast.toDouble())
        .put("s", saturation.toDouble())
        .put("w", warmth.toDouble())

    companion object {
        fun fromJson(obj: JSONObject?): ColorAdjustments {
            if (obj == null) return ColorAdjustments()
            return ColorAdjustments(
                brightness = obj.optDouble("b", 0.0).toFloat(),
                contrast = obj.optDouble("c", 1.0).toFloat(),
                saturation = obj.optDouble("s", 1.0).toFloat(),
                warmth = obj.optDouble("w", 0.0).toFloat(),
            )
        }
    }
}

data class TimelineClip(
    val id: String = UUID.randomUUID().toString(),
    val trackType: TrackType,
    val mediaType: MediaType,
    val uriString: String? = null,
    val label: String,
    val startMs: Long = 0L,
    val sourceStartMs: Long = 0L,
    val sourceDurationMs: Long = 5000L,
    val speed: Float = 1f,
    val rotationDeg: Float = 0f,
    val muted: Boolean = false,
    val thumbnailPath: String? = null,
    val colorHex: Long = 0xFF1D2C44,
    // Text / Sticker / Overlay properties
    val textContent: String = "",
    val textColorHex: Long = 0xFFFFFFFF,
    val fontSizeSp: Float = 24f,
    val posX: Float = 0.5f, // Normalized 0..1 inside preview canvas
    val posY: Float = 0.5f, // Normalized 0..1 inside preview canvas
) {
    val effectiveDurationMs: Long
        get() = ((sourceDurationMs.coerceAtLeast(300L)) / speed.coerceIn(0.25f, 4f)).toLong()
            .coerceAtLeast(300L)

    val endMs: Long
        get() = startMs + effectiveDurationMs

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("trackType", trackType.name)
        .put("mediaType", mediaType.name)
        .put("uriString", uriString ?: JSONObject.NULL)
        .put("label", label)
        .put("startMs", startMs)
        .put("sourceStartMs", sourceStartMs)
        .put("sourceDurationMs", sourceDurationMs)
        .put("speed", speed.toDouble())
        .put("rotationDeg", rotationDeg.toDouble())
        .put("muted", muted)
        .put("thumbnailPath", thumbnailPath ?: JSONObject.NULL)
        .put("colorHex", colorHex)
        .put("textContent", textContent)
        .put("textColorHex", textColorHex)
        .put("fontSizeSp", fontSizeSp.toDouble())
        .put("posX", posX.toDouble())
        .put("posY", posY.toDouble())

    companion object {
        fun fromJson(obj: JSONObject): TimelineClip = TimelineClip(
            id = obj.optString("id", UUID.randomUUID().toString()),
            trackType = runCatching { TrackType.valueOf(obj.optString("trackType")) }
                .getOrDefault(TrackType.VIDEO),
            mediaType = runCatching { MediaType.valueOf(obj.optString("mediaType")) }
                .getOrDefault(MediaType.CANVAS),
            uriString = if (obj.isNull("uriString")) null else obj.optString("uriString"),
            label = obj.optString("label", "Clip"),
            startMs = obj.optLong("startMs", 0L),
            sourceStartMs = obj.optLong("sourceStartMs", 0L),
            sourceDurationMs = obj.optLong("sourceDurationMs", 5000L),
            speed = obj.optDouble("speed", 1.0).toFloat(),
            rotationDeg = obj.optDouble("rotationDeg", 0.0).toFloat(),
            muted = obj.optBoolean("muted", false),
            thumbnailPath = if (obj.isNull("thumbnailPath")) null else obj.optString("thumbnailPath"),
            colorHex = obj.optLong("colorHex", 0xFF1D2C44),
            textContent = obj.optString("textContent", ""),
            textColorHex = obj.optLong("textColorHex", 0xFFFFFFFF),
            fontSizeSp = obj.optDouble("fontSizeSp", 24.0).toFloat(),
            posX = obj.optDouble("posX", 0.5).toFloat(),
            posY = obj.optDouble("posY", 0.5).toFloat(),
        )
    }
}

data class ProjectState(
    val id: String = UUID.randomUUID().toString(),
    val code: String,
    val title: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val clips: List<TimelineClip> = emptyList(),
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val filterPreset: FilterPreset = FilterPreset.NONE,
    val effectPreset: EffectPreset = EffectPreset.NONE,
    val adjustments: ColorAdjustments = ColorAdjustments(),
    val backgroundType: BackgroundType = BackgroundType.NONE,
    val backgroundColorHex: Long = 0xFF0E1420,
    val mutedTracks: Set<TrackType> = emptySet(),
    val thumbnailPath: String? = null,
    val hasDefaultEnding: Boolean = false,
) {
    val totalDurationMs: Long
        get() {
            val clipsMax = clips.maxOfOrNull { it.endMs } ?: 0L
            return if (hasDefaultEnding) clipsMax + 2500L else clipsMax
        }

    val estimatedSizeBytes: Long
        get() {
            val basePerSec = 1_150_000L // ~1.1 MB/s at 1080p default estimate
            val sec = (totalDurationMs / 1000L).coerceAtLeast(1L)
            return basePerSec * sec / 2L + 420_000L
        }

    fun clipsToJson(): String {
        val arr = JSONArray()
        clips.forEach { arr.put(it.toJson()) }
        return arr.toString()
    }

    fun metaToJson(): String = JSONObject()
        .put("ratio", aspectRatio.name)
        .put("filter", filterPreset.name)
        .put("effect", effectPreset.name)
        .put("adjust", adjustments.toJson())
        .put("bgType", backgroundType.name)
        .put("bgColor", backgroundColorHex)
        .put("muted", JSONArray(mutedTracks.map { it.name }))
        .put("ending", hasDefaultEnding)
        .toString()

    companion object {
        fun clipsFromJson(raw: String): List<TimelineClip> = runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> TimelineClip.fromJson(arr.getJSONObject(idx)) }
        }.getOrDefault(emptyList())

        fun parseMeta(raw: String): ProjectMeta = runCatching {
            val obj = JSONObject(raw)
            val mutedArr = obj.optJSONArray("muted")
            val muted = mutableSetOf<TrackType>()
            if (mutedArr != null) {
                for (i in 0 until mutedArr.length()) {
                    runCatching { TrackType.valueOf(mutedArr.getString(i)) }.getOrNull()
                        ?.let { muted.add(it) }
                }
            }
            ProjectMeta(
                aspectRatio = runCatching { AspectRatioOption.valueOf(obj.optString("ratio")) }
                    .getOrDefault(AspectRatioOption.RATIO_9_16),
                filterPreset = runCatching { FilterPreset.valueOf(obj.optString("filter")) }
                    .getOrDefault(FilterPreset.NONE),
                effectPreset = runCatching { EffectPreset.valueOf(obj.optString("effect")) }
                    .getOrDefault(EffectPreset.NONE),
                adjustments = ColorAdjustments.fromJson(obj.optJSONObject("adjust")),
                backgroundType = runCatching { BackgroundType.valueOf(obj.optString("bgType")) }
                    .getOrDefault(BackgroundType.NONE),
                backgroundColorHex = obj.optLong("bgColor", 0xFF0E1420),
                mutedTracks = muted,
                hasDefaultEnding = obj.optBoolean("ending", false),
            )
        }.getOrDefault(ProjectMeta())
    }
}

data class ProjectMeta(
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val filterPreset: FilterPreset = FilterPreset.NONE,
    val effectPreset: EffectPreset = EffectPreset.NONE,
    val adjustments: ColorAdjustments = ColorAdjustments(),
    val backgroundType: BackgroundType = BackgroundType.NONE,
    val backgroundColorHex: Long = 0xFF0E1420,
    val mutedTracks: Set<TrackType> = emptySet(),
    val hasDefaultEnding: Boolean = false,
)

enum class ExportResolution(val label: String, val heightPx: Int, val sizeFactor: Float) {
    R480P("480P", 480, 0.45f),
    R720P("720P", 720, 0.72f),
    R1080P("1080P", 1080, 1.0f),
    R4K("4K", 2160, 2.65f),
}

data class ExportSettings(
    val resolution: ExportResolution = ExportResolution.R1080P,
    val fps: Int = 30,
    val bitrateMbps: Int = 16,
) {
    fun estimatedBytes(durationMs: Long): Long {
        val sec = (durationMs / 1000.0).coerceAtLeast(1.0)
        // bytes = (bitrateMbps * 1_000_000 / 8) * seconds * (small fps audio overhead)
        val audioBytesPerSec = 192_000.0 / 8.0
        val videoBytesPerSec = (bitrateMbps * 1_000_000.0) / 8.0
        val resScale = when (resolution) {
            ExportResolution.R480P -> 0.55
            ExportResolution.R720P -> 0.75
            ExportResolution.R1080P -> 1.0
            ExportResolution.R4K -> 1.25
        }
        return ((videoBytesPerSec * resScale + audioBytesPerSec) * sec).toLong()
    }
}

enum class EditorTool {
    NONE,
    EDIT,
    AUDIO,
    TEXT,
    EFFECTS,
    OVERLAY,
    CAPTIONS,
    FILTERS,
    ADJUST,
    STICKERS,
    RATIO,
    BACKGROUND,
}

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Exporting(val progress: Float, val statusMessage: String) : ExportUiState
    data class Success(val savedDisplayPath: String, val isVideo: Boolean) : ExportUiState
    data class Error(val message: String) : ExportUiState
}
