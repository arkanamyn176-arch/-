package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FilterBAndW
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AspectRatioOption
import com.example.data.EditorTool
import com.example.ui.theme.ArkanAmber
import com.example.ui.theme.ArkanBg
import com.example.ui.theme.ArkanBlue
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanMint
import com.example.ui.theme.ArkanRose
import com.example.ui.theme.ArkanSurface
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.ArkanViolet
import com.example.ui.theme.appStrings

@Composable
fun AllToolsScreen(
    onBack: () -> Unit,
    onNewProject: () -> Unit,
    onLaunchVideoWithTool: (AspectRatioOption, EditorTool) -> Unit,
    onLaunchPhotoWithTool: (EditorTool) -> Unit,
    onLaunchAutoCut: () -> Unit,
    onLaunchCaptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArkanBg)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("all_tools_back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = s.back,
                        tint = ArkanTextPrimary,
                    )
                }
                Text(
                    text = s.allToolsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = ArkanTextPrimary,
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    ToolSectionCard(
                        title = s.secQuickActions,
                        items = listOf(
                            ToolTileData(s.toolEdit, Icons.Outlined.ContentCut, ArkanCyan) { onLaunchVideoWithTool(AspectRatioOption.RATIO_9_16, EditorTool.EDIT) },
                            ToolTileData(s.toolAudio, Icons.Outlined.MusicNote, ArkanMint) { onLaunchVideoWithTool(AspectRatioOption.RATIO_9_16, EditorTool.AUDIO) },
                            ToolTileData(s.toolText, Icons.Outlined.TextFields, ArkanAmber) { onLaunchVideoWithTool(AspectRatioOption.RATIO_9_16, EditorTool.TEXT) },
                            ToolTileData(s.toolRatio, Icons.Outlined.AspectRatio, ArkanBlue) { onLaunchVideoWithTool(AspectRatioOption.RATIO_9_16, EditorTool.RATIO) },
                        ),
                    )
                }

                item {
                    ToolSectionCard(
                        title = s.secLocalAi,
                        items = listOf(
                            ToolTileData(s.toolAutoCut, Icons.Outlined.AutoAwesome, ArkanCyan, onLaunchAutoCut),
                            ToolTileData(s.toolCaptions, Icons.Outlined.ClosedCaption, ArkanAmber, onLaunchCaptions),
                            ToolTileData(s.toolBgRemove, Icons.Outlined.LayersClear, ArkanBlue) { onLaunchPhotoWithTool(EditorTool.BACKGROUND) },
                            ToolTileData(s.toolRetouch, Icons.Outlined.AutoFixHigh, ArkanRose) { onLaunchPhotoWithTool(EditorTool.ADJUST) },
                        ),
                    )
                }

                item {
                    ToolSectionCard(
                        title = s.secPhotoEdit,
                        items = listOf(
                            ToolTileData(s.toolPhotoEditor, Icons.Outlined.Image, ArkanViolet) { onLaunchPhotoWithTool(EditorTool.FILTERS) },
                            ToolTileData(s.toolFilters, Icons.Outlined.FilterBAndW, ArkanCyan) { onLaunchPhotoWithTool(EditorTool.FILTERS) },
                            ToolTileData(s.toolAdjust, Icons.Outlined.Tune, ArkanMint) { onLaunchPhotoWithTool(EditorTool.ADJUST) },
                            ToolTileData(s.toolStickers, Icons.Outlined.SentimentSatisfiedAlt, ArkanAmber) { onLaunchPhotoWithTool(EditorTool.STICKERS) },
                        ),
                    )
                }

                item {
                    ToolSectionCard(
                        title = s.secMarketing,
                        items = listOf(
                            ToolTileData(s.toolCoverMaker, Icons.Outlined.MovieCreation, ArkanViolet) { onLaunchVideoWithTool(AspectRatioOption.RATIO_16_9, EditorTool.TEXT) },
                            ToolTileData(s.toolDesktopEdit, Icons.Outlined.DesktopWindows, ArkanMint) { onLaunchVideoWithTool(AspectRatioOption.RATIO_16_9, EditorTool.RATIO) },
                            ToolTileData(s.toolBackground, Icons.Outlined.Palette, ArkanRose) { onLaunchVideoWithTool(AspectRatioOption.RATIO_4_5, EditorTool.BACKGROUND) },
                            ToolTileData("9:16 Reels", Icons.Outlined.AspectRatio, ArkanCyan) { onLaunchVideoWithTool(AspectRatioOption.RATIO_9_16, EditorTool.EFFECTS) },
                        ),
                    )
                }
            }
        }

        // Bottom Pinned "+ New Project" button
        Surface(
            color = ArkanSurface.copy(alpha = 0.96f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Button(
                    onClick = onNewProject,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArkanCyan,
                        contentColor = ArkanCyanDark,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("all_tools_new_project_btn"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = s.newProjectBtn.replace("+ ", ""),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private data class ToolTileData(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit,
)

@Composable
private fun ToolSectionCard(title: String, items: List<ToolTileData>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ArkanTextPrimary,
        )
        Surface(
            color = ArkanSurfaceCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ArkanBorder, RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                items.forEach { tool ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = tool.onClick)
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tool.tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = tool.label,
                                tint = tool.tint,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = tool.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = ArkanTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
