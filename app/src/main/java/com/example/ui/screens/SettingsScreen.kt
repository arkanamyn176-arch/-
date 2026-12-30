package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.media.MediaEngine
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ArkanBg
import com.example.ui.theme.ArkanBorder
import com.example.ui.theme.ArkanCyan
import com.example.ui.theme.ArkanCyanDark
import com.example.ui.theme.ArkanSurfaceCard
import com.example.ui.theme.ArkanSurfaceElevated
import com.example.ui.theme.ArkanTextMuted
import com.example.ui.theme.ArkanTextPrimary
import com.example.ui.theme.ArkanTextSecondary
import com.example.ui.theme.appStrings

@Composable
fun SettingsScreen(
    language: AppLanguage,
    defaultEndingEnabled: Boolean,
    cacheSizeBytes: Long,
    onLanguageChange: (AppLanguage) -> Unit,
    onDefaultEndingChange: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    var showLicenses by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArkanBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = s.back,
                    tint = ArkanTextPrimary,
                )
            }
            Text(
                text = s.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = ArkanTextPrimary,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Language Card
            item {
                Surface(
                    color = ArkanSurfaceCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArkanBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Language, contentDescription = null, tint = ArkanCyan)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = s.languageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = ArkanTextPrimary,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    label = { Text(lang.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ArkanCyan,
                                        selectedLabelColor = ArkanCyanDark,
                                    ),
                                    modifier = Modifier.testTag("lang_chip_${lang.code}"),
                                )
                            }
                        }
                    }
                }
            }

            // Default Ending & Cache Card
            item {
                Surface(
                    color = ArkanSurfaceCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArkanBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.VideoSettings, contentDescription = null, tint = ArkanCyan)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.defaultEndingTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArkanTextPrimary,
                                )
                                Text(
                                    text = s.defaultEndingSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArkanTextSecondary,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = defaultEndingEnabled,
                                onCheckedChange = onDefaultEndingChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ArkanCyanDark,
                                    checkedTrackColor = ArkanCyan,
                                ),
                                modifier = Modifier.testTag("default_ending_switch"),
                            )
                        }

                        HorizontalDivider(color = ArkanBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.CleaningServices, contentDescription = null, tint = ArkanCyan)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.cacheSizeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArkanTextPrimary,
                                )
                                Text(
                                    text = MediaEngine.formatBytes(cacheSizeBytes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArkanCyan,
                                )
                            }
                            OutlinedButton(
                                onClick = onClearCache,
                                modifier = Modifier.testTag("clear_cache_btn"),
                            ) {
                                Text(s.clearCacheBtn, color = ArkanTextPrimary)
                            }
                        }
                    }
                }
            }

            // Open Source & Version Card
            item {
                Surface(
                    color = ArkanSurfaceCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArkanBorder, RoundedCornerShape(18.dp)),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLicenses = true }
                                .padding(16.dp)
                                .testTag("open_source_row"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Code, contentDescription = null, tint = ArkanCyan)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.openSourceTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArkanTextPrimary,
                                )
                                Text(
                                    text = s.openSourceSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArkanTextSecondary,
                                )
                            }
                        }

                        HorizontalDivider(color = ArkanBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = ArkanTextMuted)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.versionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ArkanTextPrimary,
                                )
                                Text(
                                    text = "1.0.0 (Offline Studio Build)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArkanTextSecondary,
                                )
                            }
                            Text(
                                text = s.freeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ArkanCyan,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            containerColor = ArkanSurfaceElevated,
            title = { Text(s.openSourceTitle, color = ArkanTextPrimary) },
            text = {
                Text(
                    text = "AndroidX Jetpack Compose (Apache 2.0)\nRoom Database (Apache 2.0)\nDataStore Preferences (Apache 2.0)\nCoil Image Loading (Apache 2.0)\nIBM Plex Sans Arabic & JetBrains Mono (SIL OFL)",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArkanTextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) {
                    Text(s.done, color = ArkanCyan)
                }
            },
        )
    }
}
