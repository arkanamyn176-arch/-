package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.data.ExportSettings
import com.example.data.MediaType
import com.example.data.ProjectState
import com.example.data.TimelineClip
import com.example.data.TrackType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ExtractedMediaInfo(
    val displayName: String,
    val durationMs: Long,
    val thumbnailPath: String?,
)

object MediaEngine {

    fun formatTimeMs(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        val tenths = (ms.coerceAtLeast(0L) % 1000L) / 100L
        return String.format(Locale.US, "%02d:%02d.%d", min, sec, tenths)
    }

    fun formatDurationShort(ms: Long): String {
        val totalSec = (ms.coerceAtLeast(0L) / 1000L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d", min, sec)
    }

    fun formatBytes(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun formatDate(ms: Long): String =
        SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(ms))

    fun queryDisplayName(context: Context, uri: Uri, fallback: String): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback

    fun isVideoUri(context: Context, uri: Uri): Boolean {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        if (mime.startsWith("video/")) return true
        if (mime.startsWith("image/")) return false
        val path = uri.toString().lowercase(Locale.US)
        return path.endsWith(".mp4") || path.endsWith(".mov") || path.endsWith(".mkv") || path.endsWith(".webm")
    }

    suspend fun extractMediaInfo(
        context: Context,
        uri: Uri,
        mediaType: MediaType,
    ): ExtractedMediaInfo = withContext(Dispatchers.IO) {
        val name = queryDisplayName(
            context,
            uri,
            when (mediaType) {
                MediaType.VIDEO -> "Video Clip"
                MediaType.AUDIO -> "Audio Track"
                MediaType.IMAGE -> "Image Clip"
                MediaType.CANVAS -> "Canvas"
            },
        )
        val thumbDir = File(context.cacheDir, "thumbs").apply { mkdirs() }
        var duration = when (mediaType) {
            MediaType.IMAGE -> 5000L
            MediaType.AUDIO -> 15000L
            else -> 8000L
        }
        var thumbPath: String? = null

        when (mediaType) {
            MediaType.VIDEO -> {
                val retriever = MediaMetadataRetriever()
                runCatching {
                    retriever.setDataSource(context, uri)
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull()
                        ?.let { if (it > 0L) duration = it }
                    val frame = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (frame != null) {
                        val file = File(thumbDir, "thumb_${UUID.randomUUID()}.jpg")
                        val scaled = Bitmap.createScaledBitmap(frame, 360, (360f * frame.height / frame.width.coerceAtLeast(1)).toInt().coerceAtLeast(120), true)
                        FileOutputStream(file).use { scaled.compress(Bitmap.CompressFormat.JPEG, 82, it) }
                        if (scaled != frame) scaled.recycle()
                        frame.recycle()
                        thumbPath = file.absolutePath
                    }
                }
                runCatching { retriever.release() }
            }

            MediaType.AUDIO -> {
                val retriever = MediaMetadataRetriever()
                runCatching {
                    retriever.setDataSource(context, uri)
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull()
                        ?.let { if (it > 0L) duration = it }
                }
                runCatching { retriever.release() }
            }

            MediaType.IMAGE -> {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bmp = BitmapFactory.decodeStream(input)
                        if (bmp != null) {
                            val file = File(thumbDir, "thumb_${UUID.randomUUID()}.jpg")
                            val targetW = 360
                            val targetH = (360f * bmp.height / bmp.width.coerceAtLeast(1)).toInt().coerceIn(120, 640)
                            val scaled = Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
                            FileOutputStream(file).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                            if (scaled != bmp) scaled.recycle()
                            bmp.recycle()
                            thumbPath = file.absolutePath
                        }
                    }
                }
            }

            MediaType.CANVAS -> Unit
        }

        ExtractedMediaInfo(displayName = name, durationMs = duration, thumbnailPath = thumbPath)
    }

    suspend fun parseSrtCaptions(context: Context, uri: Uri): List<TimelineClip> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<TimelineClip>()
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val content = BufferedReader(InputStreamReader(stream)).readText()
                    val blocks = content.replace("\r\n", "\n").split("\n\n")
                    blocks.forEach { block ->
                        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        val timeLineIdx = lines.indexOfFirst { it.contains("-->") }
                        if (timeLineIdx >= 0 && timeLineIdx < lines.lastIndex) {
                            val parts = lines[timeLineIdx].split("-->")
                            val start = parseSrtTime(parts.getOrNull(0)?.trim().orEmpty())
                            val end = parseSrtTime(parts.getOrNull(1)?.trim().orEmpty())
                            val text = lines.drop(timeLineIdx + 1).joinToString(" ")
                            if (text.isNotBlank() && end > start) {
                                result.add(
                                    TimelineClip(
                                        trackType = TrackType.TEXT,
                                        mediaType = MediaType.CANVAS,
                                        label = text.take(18),
                                        startMs = start,
                                        sourceDurationMs = (end - start).coerceAtLeast(600L),
                                        textContent = text,
                                        textColorHex = 0xFFFFFFFF,
                                        fontSizeSp = 18f,
                                        posX = 0.5f,
                                        posY = 0.82f,
                                    )
                                )
                            }
                        }
                    }
                }
            }
            result
        }

    private fun parseSrtTime(raw: String): Long = runCatching {
        val clean = raw.replace(',', '.')
        val hms = clean.split(":")
        val h = hms[0].toLong()
        val m = hms[1].toLong()
        val secParts = hms[2].split(".")
        val s = secParts[0].toLong()
        val ms = secParts.getOrNull(1)?.padEnd(3, '0')?.take(3)?.toLong() ?: 0L
        ((h * 3600 + m * 60 + s) * 1000L) + ms
    }.getOrDefault(0L)

    fun buildColorMatrix(
        brightness: Float,
        contrast: Float,
        saturation: Float,
        warmth: Float,
    ): ColorMatrix {
        val satMatrix = ColorMatrix().apply { setSaturation(saturation.coerceIn(0f, 2.5f)) }
        val c = contrast.coerceIn(0.4f, 2f)
        val b = brightness * 255f
        val rWarm = warmth * 40f
        val bCool = -warmth * 36f
        val translate = (-0.5f * c + 0.5f) * 255f + b
        val adjustMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, translate + rWarm,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate + bCool,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        satMatrix.postConcat(adjustMatrix)
        return satMatrix
    }

    suspend fun exportProject(
        context: Context,
        project: ProjectState,
        settings: ExportSettings,
        onProgress: (Float, String) -> Unit,
    ): Result<Pair<String, Boolean>> = withContext(Dispatchers.IO) {
        runCatching {
            val firstVideo = project.clips
                .filter { it.trackType == TrackType.VIDEO && it.mediaType == MediaType.VIDEO && !it.uriString.isNullOrBlank() }
                .minByOrNull { it.startMs }

            if (firstVideo != null) {
                val displayPath = exportTrimmedVideo(
                    context = context,
                    sourceUri = Uri.parse(firstVideo.uriString),
                    trimStartMs = firstVideo.sourceStartMs,
                    trimEndMs = firstVideo.sourceStartMs + firstVideo.sourceDurationMs,
                    title = project.title,
                    onProgress = onProgress,
                )
                Pair(displayPath, true)
            } else {
                val displayPath = exportRenderedSnapshot(
                    context = context,
                    project = project,
                    settings = settings,
                    onProgress = onProgress,
                )
                Pair(displayPath, false)
            }
        }
    }

    private suspend fun exportTrimmedVideo(
        context: Context,
        sourceUri: Uri,
        trimStartMs: Long,
        trimEndMs: Long,
        title: String,
        onProgress: (Float, String) -> Unit,
    ): String {
        val safeName = title.replace(Regex("[^a-zA-Z0-9_\\u0600-\\u06FF-]"), "_").ifBlank { "ArkanTime" }
        val fileName = "${safeName}_${System.currentTimeMillis()}.mp4"
        val tempFile = File(context.cacheDir, fileName)

        onProgress(0.08f, "تجهيز المقاطع...")

        val extractor = MediaExtractor()
        extractor.setDataSource(context, sourceUri, null)

        val muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val indexMap = HashMap<Int, Int>()
        var maxBufferSize = 1024 * 1024

        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                extractor.selectTrack(i)
                val dstIdx = muxer.addTrack(format)
                indexMap[i] = dstIdx
                if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    maxBufferSize = maxOf(maxBufferSize, format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                }
            }
        }

        if (indexMap.isEmpty()) {
            extractor.release()
            muxer.release()
            error("لم يتم العثور على مسارات فيديو أو صوت صالحة في الملف")
        }

        val startUs = trimStartMs * 1000L
        val endUs = trimEndMs * 1000L
        val durationUs = (endUs - startUs).coerceAtLeast(1_000_000L)

        muxer.start()
        if (startUs > 0) {
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
        }

        val buffer = ByteBuffer.allocate(maxBufferSize)
        val bufferInfo = MediaCodec.BufferInfo()
        var lastReported = 0.08f

        while (true) {
            bufferInfo.offset = 0
            bufferInfo.size = extractor.readSampleData(buffer, 0)
            if (bufferInfo.size < 0) break

            val sampleTime = extractor.sampleTime
            if (endUs > startUs && sampleTime > endUs) break

            bufferInfo.presentationTimeUs = (sampleTime - startUs).coerceAtLeast(0L)
            val sampleFlags = extractor.sampleFlags
            bufferInfo.flags = if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                MediaCodec.BUFFER_FLAG_SYNC_FRAME
            } else {
                0
            }

            val trackIndex = extractor.sampleTrackIndex
            indexMap[trackIndex]?.let { dst ->
                muxer.writeSampleData(dst, buffer, bufferInfo)
            }

            val p = (0.1f + 0.78f * ((sampleTime - startUs).toFloat() / durationUs.toFloat())).coerceIn(0.1f, 0.88f)
            if (p - lastReported >= 0.04f) {
                lastReported = p
                onProgress(p, "دمج الفيديو (${(p * 100).toInt()}%)")
            }
            extractor.advance()
        }

        extractor.release()
        muxer.stop()
        muxer.release()

        onProgress(0.92f, "حفظ في المعرض...")

        val displayPath = saveVideoToMediaStore(context, tempFile, fileName)
        tempFile.delete()
        onProgress(1f, "مكتمل")
        return displayPath
    }

    private fun saveVideoToMediaStore(context: Context, source: File, fileName: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/ArkanTime")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("تعذّر حفظ الملف في المعرض")
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Movies/ArkanTime/$fileName"
        } else {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "ArkanTime").apply { mkdirs() }
            val dst = File(dir, fileName)
            source.copyTo(dst, overwrite = true)
            return dst.absolutePath
        }
    }

    private suspend fun exportRenderedSnapshot(
        context: Context,
        project: ProjectState,
        settings: ExportSettings,
        onProgress: (Float, String) -> Unit,
    ): String {
        val ratio = project.aspectRatio
        val width = when {
            ratio.ratio >= 1f -> (settings.resolution.heightPx * ratio.ratio).toInt().coerceAtMost(2160)
            else -> settings.resolution.heightPx.coerceAtMost(1440)
        }
        val height = (width / ratio.ratio).toInt().coerceIn(480, 2160)

        onProgress(0.2f, "رسم الطبقات والفلاتر...")
        delay(180)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(project.backgroundColorHex.toInt())

        val filter = project.filterPreset
        val adj = project.adjustments
        val matrix = buildColorMatrix(
            brightness = filter.brightness + adj.brightness,
            contrast = filter.contrast * adj.contrast,
            saturation = filter.saturation * adj.saturation,
            warmth = filter.warmth + adj.warmth,
        )
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(matrix)
        }

        // Draw primary image clip if available
        val visualClip = project.clips.firstOrNull {
            it.trackType == TrackType.VIDEO && it.mediaType == MediaType.IMAGE && !it.uriString.isNullOrBlank()
        }
        if (visualClip?.uriString != null) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(visualClip.uriString))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { src ->
                        val scale = maxOf(width.toFloat() / src.width, height.toFloat() / src.height)
                        val dw = src.width * scale
                        val dh = src.height * scale
                        val dst = RectF((width - dw) / 2f, (height - dh) / 2f, (width + dw) / 2f, (height + dh) / 2f)
                        canvas.save()
                        canvas.rotate(visualClip.rotationDeg, width / 2f, height / 2f)
                        canvas.drawBitmap(src, null, dst, imgPaint)
                        canvas.restore()
                        src.recycle()
                    }
                }
            }
        }

        onProgress(0.6f, "تطبيق النصوص والملصقات...")
        delay(180)

        // Draw text & sticker clips
        project.clips.filter { it.trackType == TrackType.TEXT }.forEach { clip ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = clip.textColorHex.toInt()
                textSize = (clip.fontSizeSp / 100f) * width * 0.25f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setShadowLayer(8f, 0f, 3f, Color.argb(180, 0, 0, 0))
            }
            val x = clip.posX * width
            val y = clip.posY * height
            canvas.drawText(clip.textContent, x, y, paint)
        }

        val safeName = project.title.replace(Regex("[^a-zA-Z0-9_\\u0600-\\u06FF-]"), "_").ifBlank { "ArkanTime" }
        val fileName = "${safeName}_${System.currentTimeMillis()}.png"

        onProgress(0.85f, "حفظ الصورة محلياً...")

        val displayPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ArkanTime")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("تعذّر حفظ الصورة")
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Pictures/ArkanTime/$fileName"
        } else {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ArkanTime").apply { mkdirs() }
            val dst = File(dir, fileName)
            FileOutputStream(dst).use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
            dst.absolutePath
        }
        bitmap.recycle()
        onProgress(1f, "مكتمل")
        return displayPath
    }
}
