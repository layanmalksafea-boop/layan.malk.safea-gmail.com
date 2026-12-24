package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PixoCatalog
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.viewmodel.DocGenState
import com.example.viewmodel.PixoViewModel

@Composable
fun DocumentaryScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val docState by viewModel.docState.collectAsStateWithLifecycle()
    var topic by remember { mutableStateOf("") }
    var chaptersCount by remember { mutableFloatStateOf(4f) }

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
                    title = "صانع الأفلام الوثائقية",
                    subtitle = "مقدمة • فصول ومحاور • لقطات أرشيفية • خاتمة • ترجمة متزامنة"
                )
            }

            item {
                PixoGlassCard(highlighted = true) {
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("موضوع الفيلم الوثائقي") },
                        placeholder = { Text("مثال: أسرار المدن الصحراوية القديمة وطرق التجارة") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("عدد الفصول والمحاور: ${chaptersCount.toInt()}", style = MaterialTheme.typography.labelMedium)
                    Slider(value = chaptersCount, onValueChange = { chaptersCount = it }, valueRange = 3f..6f, steps = 2)
                    PixoGradientButton(
                        text = if (docState is DocGenState.Loading) "جاري إعداد الوثائقي..." else "بناء الوثائقي والترجمة بـ GI",
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = docState !is DocGenState.Loading,
                        onClick = { viewModel.generateDocumentaryDraft(topic, chaptersCount.toInt()) }
                    )
                }
            }

            item {
                when (val state = docState) {
                    is DocGenState.Loading -> {
                        PixoGlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                                Text("كتابة السرد الوثائقي وتنسيق الفصول واللقطات الأرشيفية...")
                            }
                        }
                    }

                    is DocGenState.Error -> {
                        PixoGlassCard {
                            Text(state.messageAr, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    is DocGenState.Success -> {
                        val d = state.draft
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            PixoGlassCard(highlighted = true) {
                                Text(d.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("المقدمة:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(d.intro, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        val profile = PixoCatalog.dialectProfiles.first()
                                        viewModel.speakTts(d.intro, profile, profile.pitch, profile.rate)
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("سماع التعليق الرصين (TTS)")
                                }
                            }
                            PixoGlassCard {
                                Text("الفصول والمحاور", style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                d.chapters.forEachIndexed { idx, chapter ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Text("${idx + 1}. $chapter", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("اقتراحات اللقطات الأرشيفية", style = MaterialTheme.typography.titleSmall)
                                d.archivalSuggestions.forEach { shot ->
                                    Text("• $shot", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("الخاتمة:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(d.outro, style = MaterialTheme.typography.bodySmall)
                            }
                            PixoGlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("الترجمة المتزامنة تلقائياً", style = MaterialTheme.typography.titleSmall)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                d.subtitleLines.forEachIndexed { idx, line ->
                                    Text(
                                        text = "00:${"%02d".format(idx * 5)}  |  $line",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    DocGenState.Idle -> Unit
                }
            }
        }
    }
}
