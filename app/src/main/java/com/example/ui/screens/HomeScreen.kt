package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AspectRatioOption
import com.example.data.EditorTool
import com.example.data.ProjectState
import com.example.media.MediaEngine
import com.example.ui.theme.ArkanAmber
import com.example.ui.theme.ArkanBg
import com.example.ui.theme.ArkanBlue
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanMint
import com.example.ui.theme.ArkanRose
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanSurfaceElevated
import com.example.ui.theme.ArkanTextMuted
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.ArkanViolet
import com.example.ui.theme.appStrings
import java.io.File

@Composable
fun HomeScreen(
    projects: List<ProjectState>,
    onPickNewVideo: () -> Unit,
    onCreateBlankProject: (AspectRatioOption, EditorTool) -> Unit,
    onPickPhotoEdit: (EditorTool) -> Unit,
    onOpenProject: (ProjectState) -> Unit,
    onRenameProject: (ProjectState, String) -> Unit,
    onDuplicateProject: (ProjectState) -> Unit,
    onDeleteProject: (ProjectState) -> Unit,
    onOpenAllTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickActionAutoCut: () -> Unit,
    onQuickActionCaptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    var showNewDialog by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ProjectState?>(null) }
    var renameText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArkanBg)
            .statusBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(ArkanCyan, ArkanBlue))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ArkanCyanDark,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.titleLarge,
                        color = ArkanTextPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "${s.freeBadge} • ${s.offlineBadge}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanCyan,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showNotifDialog = true },
                    modifier = Modifier.testTag("home_notifications_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = s.notificationsTitle,
                        tint = ArkanTextPrimary,
                    )
                }
                IconButton(
                    onClick = { showAboutDialog = true },
                    modifier = Modifier.testTag("home_account_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = s.accountTitle,
                        tint = ArkanTextPrimary,
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = s.settingsTitle,
                        tint = ArkanTextPrimary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Dual Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Card 1: New Video
                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .height(146.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF00E5D4), Color(0xFF1E88FF))
                                )
                            )
                            .clickable { showNewDialog = true }
                            .testTag("new_video_card")
                            .padding(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0x33000000)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = s.newVideo,
                                    tint = ArkanCyanDark,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = s.newVideo,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ArkanCyanDark,
                                )
                                Text(
                                    text = s.newVideoSub,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xCC002420),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Card 2: Edit Photo with Free Templates badge + artwork
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_arkan_template_banner_1798597356672)
                    } else null

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(146.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, ArkanBorder, RoundedCornerShape(22.dp))
                            .background(ArkanSurfaceCard)
                            .clickable { onPickPhotoEdit(EditorTool.FILTERS) }
                            .testTag("edit_photo_card"),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_arkan_template_banner_1798597356672,
                            contentDescription = s.editPhoto,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            alpha = 0.45f,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x2207090E), Color(0xE60B0F17))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xAA1C2332)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoCamera,
                                            contentDescription = s.editPhoto,
                                            tint = ArkanCyan,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Surface(
                                        color = ArkanCyan.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = s.freeTemplatesBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArkanCyan,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = s.editPhoto,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkanTextPrimary,
                                    )
                                    Text(
                                        text = s.editPhotoSub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArkanTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tools Grid (8 items: 2 rows x 4 columns)
            item {
                val quickTools = listOf(
                    QuickToolItem(s.toolAutoCut, Icons.Outlined.ContentCut, ArkanCyan, "tool_autocut", onQuickActionAutoCut),
                    QuickToolItem(s.toolRetouch, Icons.Outlined.AutoFixHigh, ArkanRose, "tool_retouch") { onPickPhotoEdit(EditorTool.ADJUST) },
                    QuickToolItem(s.toolCaptions, Icons.Outlined.ClosedCaption, ArkanAmber, "tool_captions", onQuickActionCaptions),
                    QuickToolItem(s.toolPhotoEditor, Icons.Outlined.Image, ArkanBlue, "tool_photo_editor") { onPickPhotoEdit(EditorTool.FILTERS) },
                    QuickToolItem(s.toolCoverMaker, Icons.Outlined.MovieCreation, ArkanViolet, "tool_cover") { onCreateBlankProject(AspectRatioOption.RATIO_16_9, EditorTool.TEXT) },
                    QuickToolItem(s.toolDesktopEdit, Icons.Outlined.DesktopWindows, ArkanMint, "tool_desktop") { onCreateBlankProject(AspectRatioOption.RATIO_16_9, EditorTool.RATIO) },
                    QuickToolItem(s.toolBgRemove, Icons.Outlined.LayersClear, Color(0xFF38BDF8), "tool_bg_remove") { onPickPhotoEdit(EditorTool.BACKGROUND) },
                    QuickToolItem(s.toolAllTools, Icons.Outlined.GridView, ArkanTextPrimary, "tool_all", onOpenAllTools),
                )

                Surface(
                    color = ArkanSurfaceCard,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArkanBorder, RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            quickTools.take(4).forEach { tool ->
                                QuickToolButton(tool, Modifier.weight(1f))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            quickTools.drop(4).forEach { tool ->
                                QuickToolButton(tool, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Recent Projects Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = s.recentProjects,
                        style = MaterialTheme.typography.titleMedium,
                        color = ArkanTextPrimary,
                    )
                    Text(
                        text = "${projects.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArkanCyan,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ArkanCyan.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    Surface(
                        color = ArkanSurfaceCard,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ArkanBorder, RoundedCornerShape(18.dp)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = ArkanCyan,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = s.noProjectsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = ArkanTextPrimary,
                            )
                            Text(
                                text = s.noProjectsSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = ArkanTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { project ->
                    ProjectRowCard(
                        project = project,
                        onClick = { onOpenProject(project) },
                        onRename = {
                            renameTarget = project
                            renameText = project.title
                        },
                        onDuplicate = { onDuplicateProject(project) },
                        onDelete = { onDeleteProject(project) },
                    )
                }
            }
        }
    }

    // New Project Chooser Dialog
    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            containerColor = ArkanSurfaceElevated,
            title = {
                Text(s.newVideo, style = MaterialTheme.typography.titleLarge, color = ArkanTextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showNewDialog = false
                            onPickNewVideo()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArkanCyan,
                            contentColor = ArkanCyanDark,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_media_dialog_btn"),
                    ) {
                        Text(s.pickVideoOrPhoto)
                    }
                    OutlinedButton(
                        onClick = {
                            showNewDialog = false
                            onCreateBlankProject(AspectRatioOption.RATIO_9_16, EditorTool.NONE)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("blank_project_dialog_btn"),
                    ) {
                        Text(s.blankProject, color = ArkanTextPrimary)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showNewDialog = false }) {
                    Text(s.cancel, color = ArkanTextSecondary)
                }
            },
        )
    }

    // Rename Dialog
    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = ArkanSurfaceElevated,
            title = { Text(s.renameProjectTitle, color = ArkanTextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(s.projectNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameProject(target, renameText)
                        renameTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ArkanCyan, contentColor = ArkanCyanDark),
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(s.cancel, color = ArkanTextSecondary)
                }
            },
        )
    }

    if (showNotifDialog) {
        AlertDialog(
            onDismissRequest = { showNotifDialog = false },
            containerColor = ArkanSurfaceElevated,
            title = { Text(s.notificationsTitle, color = ArkanTextPrimary) },
            text = {
                Text(
                    text = "${s.freeBadge} — ${s.noWatermarkNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ArkanTextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotifDialog = false }) {
                    Text(s.done, color = ArkanCyan)
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = ArkanSurfaceElevated,
            title = { Text(s.accountTitle, color = ArkanTextPrimary) },
            text = {
                Text(
                    text = s.accountDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ArkanTextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(s.done, color = ArkanCyan)
                }
            },
        )
    }
}

private data class QuickToolItem(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
private fun QuickToolButton(item: QuickToolItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = item.onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(item.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(item.tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = item.tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = ArkanTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProjectRowCard(
    project: ProjectState,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    val s = appStrings()
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        color = ArkanSurfaceCard,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArkanBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("project_card_${project.code}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1D283D)),
                contentAlignment = Alignment.Center,
            ) {
                val thumbFile = project.thumbnailPath?.let { File(it) }
                if (thumbFile != null && thumbFile.exists()) {
                    AsyncImage(
                        model = Uri.fromFile(thumbFile),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ArkanCyan,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Surface(
                    color = Color(0xCC000000),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp),
                ) {
                    Text(
                        text = MediaEngine.formatDurationShort(project.totalDurationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanTextPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ArkanTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = project.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanCyan,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanTextMuted,
                    )
                    Text(
                        text = MediaEngine.formatDate(project.updatedAtMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = ArkanTextSecondary,
                    )
                }
                Text(
                    text = "${MediaEngine.formatBytes(project.estimatedSizeBytes)} • ${project.aspectRatio.label} • ${project.clips.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ArkanTextMuted,
                )
            }

            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.testTag("project_menu_${project.code}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = null,
                        tint = ArkanTextSecondary,
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = ArkanSurfaceElevated,
                ) {
                    DropdownMenuItem(
                        text = { Text(s.rename, color = ArkanTextPrimary) },
                        onClick = {
                            menuOpen = false
                            onRename()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(s.duplicate, color = ArkanTextPrimary) },
                        onClick = {
                            menuOpen = false
                            onDuplicate()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(s.delete, color = ArkanRose) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}
