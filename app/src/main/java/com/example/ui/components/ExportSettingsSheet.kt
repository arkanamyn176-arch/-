package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExportResolution
import com.example.data.ExportSettings
import com.example.data.ExportUiState
import com.example.media.MediaEngine
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanMint
import com.example.ui.theme.ArkanRose
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanSurfaceElevated
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.appStrings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSettingsSheet(
    settings: ExportSettings,
    durationMs: Long,
    exportState: ExportUiState,
    onSettingsChange: (ExportSettings) -> Unit,
    onStartExport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val estSize = MediaEngine.formatBytes(settings.estimatedBytes(durationMs))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArkanSurfaceElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.exportSettingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = ArkanTextPrimary,
                )
                Surface(
                    color = ArkanCyan.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = s.freeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            when (exportState) {
                is ExportUiState.Idle -> {
                    // Resolution Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.resolutionLabel, style = MaterialTheme.typography.titleSmall, color = ArkanTextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExportResolution.entries.forEach { res ->
                                val selected = settings.resolution == res
                                Surface(
                                    onClick = { onSettingsChange(settings.copy(resolution = res)) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) ArkanCyan else ArkanSurfaceCard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) ArkanCyan else ArkanBorder,
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .testTag("export_res_${res.label}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = res.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) ArkanCyanDark else ArkanTextPrimary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // FPS Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(s.fpsLabel, style = MaterialTheme.typography.titleSmall, color = ArkanTextSecondary)
                            Text("${settings.fps} FPS", style = MaterialTheme.typography.titleSmall, color = ArkanCyan)
                        }
                        Slider(
                            value = settings.fps.toFloat(),
                            onValueChange = { onSettingsChange(settings.copy(fps = it.roundToInt())) },
                            valueRange = 24f..60f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = ArkanCyan,
                                activeTrackColor = ArkanCyan,
                            ),
                            modifier = Modifier.testTag("export_fps_slider"),
                        )
                    }

                    // Bitrate Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(s.bitrateLabel, style = MaterialTheme.typography.titleSmall, color = ArkanTextSecondary)
                            Text("${settings.bitrateMbps} Mbps", style = MaterialTheme.typography.titleSmall, color = ArkanCyan)
                        }
                        Slider(
                            value = settings.bitrateMbps.toFloat(),
                            onValueChange = { onSettingsChange(settings.copy(bitrateMbps = it.roundToInt())) },
                            valueRange = 5f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = ArkanCyan,
                                activeTrackColor = ArkanCyan,
                            ),
                            modifier = Modifier.testTag("export_bitrate_slider"),
                        )
                    }

                    // Estimated File Size Box
                    Surface(
                        color = ArkanSurfaceCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ArkanBorder, RoundedCornerShape(14.dp)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(s.estFileSize, style = MaterialTheme.typography.bodyMedium, color = ArkanTextSecondary)
                            Text(
                                text = estSize,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ArkanCyan,
                            )
                        }
                    }

                    Text(
                        text = s.noWatermarkNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanMint,
                    )

                    Button(
                        onClick = onStartExport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArkanCyan,
                            contentColor = ArkanCyanDark,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_export_btn"),
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.exportStartBtn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }

                is ExportUiState.Exporting -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "${(exportState.progress * 100).roundToInt()}%",
                            style = MaterialTheme.typography.displaySmall,
                            color = ArkanCyan,
                        )
                        LinearProgressIndicator(
                            progress = { exportState.progress.coerceIn(0f, 1f) },
                            color = ArkanCyan,
                            trackColor = ArkanSurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        Text(
                            text = exportState.statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArkanTextSecondary,
                        )
                    }
                }

                is ExportUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ArkanMint,
                            modifier = Modifier.size(54.dp),
                        )
                        Text(
                            text = s.exportSuccess,
                            style = MaterialTheme.typography.titleMedium,
                            color = ArkanTextPrimary,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ArkanSurfaceCard)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = exportState.savedDisplayPath,
                                style = MaterialTheme.typography.labelSmall,
                                color = ArkanCyan,
                            )
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArkanCyan,
                                contentColor = ArkanCyanDark,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(s.exportDoneClose, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is ExportUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ArkanRose,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = exportState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArkanTextPrimary,
                        )
                        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                            Text(s.close)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
