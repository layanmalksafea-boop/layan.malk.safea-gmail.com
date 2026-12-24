package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AspectRatioOption
import com.example.data.GiLevel
import com.example.data.PixoCatalog
import com.example.data.ProductionMode
import com.example.data.ResolutionOption
import com.example.ui.components.CompactProductionHeader
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.StudioMiniChip
import com.example.ui.theme.LocalPixoAccents
import com.example.viewmodel.AiGenerationState
import com.example.viewmodel.AppDestination
import com.example.viewmodel.PixoViewModel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun StudioScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val form by viewModel.studioForm.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val weeklyActivity by viewModel.weeklyActivity.collectAsStateWithLifecycle()
    val accents = LocalPixoAccents.current

    val activeStyle = PixoCatalog.productionStyles.firstOrNull { it.id == form.styleId }
        ?: PixoCatalog.productionStyles.first()

    val textImporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importTextFromUri(uri)
    }

    val mediaImporter = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.importMediaFromUri(uri)
    }

    // Real Android Speech-to-Text launcher for Arabic voice prompt input
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val merged = if (form.prompt.isBlank()) spoken else "${form.prompt} $spoken"
                viewModel.updatePrompt(merged)
                viewModel.notify("تمت إضافة الإدخال الصوتي بنجاح")
            }
        }
    }

    val totalPreviewSeconds = form.durationMinutes * 60
    val currentPreviewSeconds = (totalPreviewSeconds * form.previewProgress).toInt()
    val formatTime = { sec: Int -> "%02d:%02d".format(sec / 60, sec % 60) }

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
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Weekly Production (5/7 ring + Sunday->Saturday dots) + 100% progress bar
            item {
                CompactProductionHeader(
                    weeklyActivity = weeklyActivity,
                    progressPercent = form.progressPercent
                )
            }

            // 2. Production Mode Segmented Bar (نوع الإنتاج)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "نوع الإنتاج",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                ProductionMode.FREE_VIDEO to "فيديو حر (AI)",
                                ProductionMode.SERIES to "مسلسلات وحلقات",
                                ProductionMode.DOCUMENTARY to "فيلم وثائقي"
                            ).forEach { (mode, label) ->
                                val selected = form.mode == mode
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { viewModel.updateMode(mode) }
                                        .testTag("mode_${mode.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Hero Card: Prompt to Video + Media + Voice + GI Enhance + GI Level Segmented Bar
            item {
                PixoGlassCard(highlighted = true) {
                    Text(
                        text = "توليد المشهد بالذكاء الاصطناعي الحر — Prompt to Video",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = form.prompt,
                        onValueChange = viewModel::updatePrompt,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 98.dp)
                            .testTag("studio_prompt_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.5f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        placeholder = {
                            Text(
                                text = "ولّد مشهداً سينمائياً مشوقاً لمستكشف شاب يسير وسط أزقة مدينة مستقبلية غارقة في أضواء النيون الطائرة...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        maxLines = 5
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Inline action strip matching mockup: Attach Media | Voice Input | Import Text | Enhance with GI
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioToolPill(
                            icon = Icons.Rounded.AttachFile,
                            label = "إرفاق وسائط",
                            testTag = "import_media_button",
                            onClick = {
                                mediaImporter.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            }
                        )
                        StudioToolPill(
                            icon = Icons.Rounded.Mic,
                            label = "إدخال صوتي",
                            testTag = "voice_input_button",
                            onClick = {
                                runCatching {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("ar").toLanguageTag())
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث لوصف فكرة الفيديو...")
                                    }
                                    voiceLauncher.launch(intent)
                                }.onFailure {
                                    viewModel.notify("الإدخال الصوتي غير مدعوم على هذا الجهاز")
                                }
                            }
                        )
                        StudioToolPill(
                            icon = Icons.Rounded.Description,
                            label = "استيراد نص",
                            testTag = "import_text_button",
                            onClick = { textImporter.launch(arrayOf("text/*", "application/json")) }
                        )
                        StudioToolPill(
                            icon = Icons.Rounded.AutoAwesome,
                            label = if (form.isEnhancingPrompt) "جاري التحسين..." else "تحسين النص بـ GI",
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "enhance_prompt_button",
                            onClick = viewModel::enhanceStudioPrompt
                        )
                    }

                    if (!form.importedMediaLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تم إرفاق: ${form.importedMediaLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // GI Level Segmented Bar: Ultra | Pro | Fast
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GiLevel.entries.forEach { level ->
                                val selected = form.giLevel == level
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { viewModel.updateGiLevel(level) }
                                        .testTag("gi_level_${level.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = "${level.labelAr} ${level.badge.removePrefix("GI ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Inline Quick Character Designer (matching mockup)
            item {
                PixoGlassCard {
                    Text(
                        text = "مصمم الشخصيات (الخيارات العادية والموجهة)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LabeledChipRow(
                        label = "الفئة:",
                        options = listOf("شاب مغامر", "طفل", "قائد", "خيال علمي"),
                        selected = form.quickCategory,
                        onSelect = { viewModel.updateQuickCharacter(category = it) }
                    )
                    LabeledChipRow(
                        label = "الزي:",
                        options = listOf("سترة جلدية عملية", "عصري", "تاريخي", "مستقبلي"),
                        selected = form.quickOutfit,
                        onSelect = { viewModel.updateQuickCharacter(outfit = it) }
                    )
                    LabeledChipRow(
                        label = "الصوت:",
                        options = listOf("فصحى واثق", "شامي", "خليجي", "مصري"),
                        selected = form.quickVoice,
                        onSelect = { viewModel.updateQuickCharacter(voice = it) }
                    )
                    LabeledChipRow(
                        label = "المظهر:",
                        options = listOf("شعر داكن • ملامح حادة", "عيون بنية", "إضاءة درامية"),
                        selected = form.quickLook,
                        onSelect = { viewModel.updateQuickCharacter(look = it) }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.navigate(AppDestination.CHARACTERS) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quick_new_character_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إنشاء شخصية جديدة بالذكاء الاصطناعي", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 5. Global Directing Style & Video Specs Card (matching mockup)
            item {
                PixoGlassCard {
                    Text(
                        text = "أسلوب الإخراج العالمي ونوع الفيديو",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Styles
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("الأسلوب:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        PixoCatalog.productionStyles.forEach { style ->
                            StudioMiniChip(
                                label = style.titleAr,
                                selected = form.styleId == style.id,
                                accentColor = style.tintColor,
                                onClick = { viewModel.applyProductionStyle(style.id) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Aspects
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("الأبعاد:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        AspectRatioOption.entries.forEach { ratio ->
                            StudioMiniChip(
                                label = "${ratio.label} ${ratio.descAr}",
                                selected = form.aspect == ratio,
                                onClick = { viewModel.updateAspect(ratio) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Resolutions (all 6)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("الدقة:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        ResolutionOption.entries.forEach { res ->
                            StudioMiniChip(
                                label = res.label,
                                selected = form.resolution == res,
                                onClick = { viewModel.updateResolution(res) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Color Presets
                    LabeledChipRow(
                        label = "الألوان:",
                        options = listOf("سينمائي داكن", "نيون سايبر", "ألوان دافئة", "وثائقي"),
                        selected = form.selectedColorPreset,
                        onSelect = viewModel::updateColorPreset
                    )

                    // Duration slider up to 15 minutes
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("المدة المستهدفة:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "${form.durationMinutes} دقيقة (الحد الأقصى 15)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = form.durationMinutes.toFloat(),
                        onValueChange = { viewModel.updateDuration(it.toInt()) },
                        valueRange = 1f..15f,
                        steps = 13,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF22D3EE),
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // 6. Preview & Multi-Track Timeline Card (matching mockup)
            item {
                PixoGlassCard(highlighted = false) {
                    Text(
                        text = "الخط الزمني والمعاينة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Video preview strip with timecode & scrubber
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        Image(
                            painter = painterResource(id = activeStyle.previewRes),
                            contentDescription = "معاينة المشهد",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                    )
                                )
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(horizontal = 8.dp, vertical = 28.dp)
                        ) {
                            Text(
                                text = "${form.resolution.shortLabel} • 24fps",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = viewModel::togglePreviewPlayback,
                                modifier = Modifier.testTag("preview_play_toggle")
                            ) {
                                Icon(
                                    imageVector = if (form.isPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (form.isPreviewPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "${formatTime(currentPreviewSeconds)} / ${formatTime(totalPreviewSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Slider(
                                value = form.previewProgress,
                                onValueChange = viewModel::updatePreviewProgress,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = accents.gradientEnd
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Mini Multi-Track Timeline: Filmstrip / Subtitle / Audio Waveform
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        // Video filmstrip row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            ) {
                                repeat(6) {
                                    Image(
                                        painter = painterResource(id = activeStyle.previewRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .border(0.5.dp, Color.Black.copy(alpha = 0.35f))
                                    )
                                }
                            }
                        }
                        // Text/Subtitle track row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("الترجمة والنص", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        // Audio waveform row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val waveColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    val count = 48
                                    val step = size.width / count
                                    for (i in 0 until count) {
                                        val amp = (abs(sin(i * 0.55f)) * 0.75f + 0.15f) * size.height
                                        val x = i * step
                                        drawLine(
                                            color = waveColor,
                                            start = Offset(x, (size.height - amp) / 2f),
                                            end = Offset(x, (size.height + amp) / 2f),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                }
                                Text(
                                    text = "موسيقى تصويرية + مؤثرات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4 Quick action pills matching mockup
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioToolPill(Icons.Rounded.DashboardCustomize, "قوالب جاهزة", onClick = { viewModel.navigate(AppDestination.TEMPLATES) })
                        StudioToolPill(Icons.Rounded.GraphicEq, "دمج الصوت TTS", onClick = { viewModel.navigate(AppDestination.AUDIO) })
                        StudioToolPill(Icons.Rounded.Palette, "تعديل الألوان", onClick = { viewModel.navigate(AppDestination.VIDEO_EDITOR) })
                        StudioToolPill(Icons.Rounded.ContentCut, "قص ذكي", onClick = { viewModel.navigate(AppDestination.VIDEO_EDITOR) })
                    }
                }
            }

            // 7. Primary Gradient CTA matching mockup
            item {
                PixoGradientButton(
                    text = if (aiState is AiGenerationState.Loading) "جاري الإخراج عبر ${form.giLevel.badge}..." else "توليد وإخراج الفيديو بـ GI",
                    subtitle = "محلي وآمن • تصدير Pixo_GI.apk جاهز",
                    icon = Icons.Rounded.Bolt,
                    enabled = aiState !is AiGenerationState.Loading,
                    testTag = "generate_gi_button",
                    onClick = viewModel::generateWithGi
                )
            }

            // Live AI Result Card
            item {
                AnimatedVisibility(visible = aiState !is AiGenerationState.Idle) {
                    when (val state = aiState) {
                        is AiGenerationState.Loading -> {
                            PixoGlassCard(highlighted = true) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                                    Column {
                                        Text(state.statusAr, style = MaterialTheme.typography.titleSmall)
                                        if (state.receivedChars > 0) {
                                            Text("تم استقبال ${state.receivedChars} حرفاً...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        is AiGenerationState.Error -> {
                            PixoGlassCard {
                                Text("تنبيه محرك GI", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                Text(state.messageAr, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        is AiGenerationState.Success -> {
                            val plan = state.plan
                            PixoGlassCard(highlighted = true) {
                                Text("تم التوليد والحفظ المحلي: ${plan.title}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(plan.logline, style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                plan.scenes.forEach { scene ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${scene.index}. ${scene.title} (${scene.durationSeconds} ث)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(scene.narration, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { viewModel.navigate(AppDestination.VIDEO_EDITOR) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("open_generated_in_editor_button")
                                ) {
                                    Icon(Icons.Rounded.MovieCreation, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("فتح في محرر الفيديو GI")
                                }
                            }
                        }

                        AiGenerationState.Idle -> Unit
                    }
                }
            }

            // Share APK quick action
            item {
                OutlinedButton(
                    onClick = viewModel::sharePixoGiApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_share_apk_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تصدير ومشاركة Pixo_GI.apk")
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LabeledChipRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.widthIn(min = 44.dp)
        )
        options.forEach { option ->
            StudioMiniChip(
                label = option,
                selected = selected == option,
                onClick = { onSelect(option) }
            )
        }
    }
}

@Composable
private fun StudioToolPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}
