package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.viewmodel.AppDestination
import com.example.viewmodel.PixoViewModel

@Composable
fun SeriesScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val seriesList by viewModel.seriesList.collectAsStateWithLifecycle()
    val allEpisodes by viewModel.episodesList.collectAsStateWithLifecycle()
    val allCharacters by viewModel.allCharacters.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "صانع المسلسلات والحلقات",
                    subtitle = "ثبّت شخصياتك (Character Bible) وولّد الحلقات المترابطة بنفس السياق",
                    trailing = {
                        OutlinedButton(
                            onClick = { viewModel.navigate(AppDestination.DOCUMENTARY) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("وثائقيات")
                        }
                    }
                )
            }

            item {
                PixoGradientButton(
                    text = "إنشاء موسم أو مسلسل جديد",
                    icon = Icons.Rounded.Add,
                    testTag = "create_series_button",
                    onClick = { showCreateDialog = true }
                )
            }

            if (seriesList.isEmpty()) {
                item {
                    PixoGlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text("لا توجد سلاسل محفوظة بعد", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "أنشئ أول مسلسل وحدد عنوان الموسم وعدد الحلقات والشخصيات الثابتة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(seriesList, key = { it.id }) { series ->
                    val episodes = allEpisodes.filter { it.seriesId == series.id }
                    val pinnedNames = allCharacters
                        .filter { it.id in series.pinnedCharacterIds }
                        .map { it.name }

                    PixoGlassCard(highlighted = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(series.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${series.seasonTitle} • ${episodes.size}/${series.plannedEpisodes} حلقات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "محلي مشفّر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (pinnedNames.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "الشخصيات المثبتة: ${pinnedNames.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (series.bibleSummary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(series.bibleSummary, style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Episodes Timeline
                        if (episodes.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                episodes.forEach { ep ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "الحلقة ${ep.episodeNumber}: ${ep.title}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    ep.summary.ifBlank { "${ep.scenes.size} مشاهد جاهزة" },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.openEpisodeInEditor(series, ep) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Rounded.MovieCreation, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("المحرر")
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.generateNextEpisode(series, episodes.size, "")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("generate_next_episode_${series.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("توليد الحلقة ${episodes.size + 1} بنفس السياق والشخصيات")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var seasonTitle by remember { mutableStateOf("الموسم الأول") }
        var plannedEpisodes by remember { mutableFloatStateOf(8f) }
        var bible by remember { mutableStateOf("") }
        val pinnedIds = remember { mutableStateListOf<String>() }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("إنشاء مسلسل جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان المسلسل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = seasonTitle,
                        onValueChange = { seasonTitle = it },
                        label = { Text("عنوان الموسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("عدد الحلقات المخططة: ${plannedEpisodes.toInt()}", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = plannedEpisodes,
                        onValueChange = { plannedEpisodes = it },
                        valueRange = 2f..24f,
                        steps = 21
                    )
                    OutlinedTextField(
                        value = bible,
                        onValueChange = { bible = it },
                        label = { Text("ملخص العالم والحبكة (Series Bible)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("تثبيت الشخصيات:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allCharacters.take(10).forEach { ch ->
                            val selected = ch.id in pinnedIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) pinnedIds.remove(ch.id) else pinnedIds.add(ch.id)
                                },
                                label = { Text(ch.name) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createSeries(title, seasonTitle, plannedEpisodes.toInt(), pinnedIds.toList(), bible)
                        showCreateDialog = false
                    }
                ) {
                    Icon(Icons.Rounded.PlaylistPlay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ المسلسل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
