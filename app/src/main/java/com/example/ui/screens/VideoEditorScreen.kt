package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AspectRatioOption
import com.example.data.PixoCatalog
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyAndProgressBanner
import com.example.viewmodel.PixoViewModel

@Composable
fun VideoEditorScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val editor by viewModel.videoEditor.collectAsStateWithLifecycle()
    val weekly by viewModel.weeklyActivity.collectAsStateWithLifecycle()
    val seriesList by viewModel.seriesList.collectAsStateWithLifecycle()
    var activeToolTab by remember { mutableIntStateOf(0) }
    var redirectPrompt by remember { mutableStateOf("") }
    var showSeriesDialog by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.importMediaFromUri(uri)
    }

    val colorMatrix = remember(editor.brightness, editor.contrast, editor.saturation) {
        val matrix = ColorMatrix()
        matrix.setToSaturation(editor.saturation)
        val c = editor.contrast
        val b = editor.brightness * 120f
        val bc = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, b,
                0f, c, 0f, 0f, b,
                0f, 0f, c, 0f, b,
                0f, 0f, 0f, 1f, 0f
            )
        )
        matrix.timesAssign(bc)
        ColorFilter.colorMatrix(matrix)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WeeklyAndProgressBanner(
                    weeklyActivity = weekly,
                    progressPercent = editor.progressPercent
                )
            }

            // Editor Toolbar: Undo / Redo / Import SAF
            item {
                PixoGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                editor.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${editor.aspect.label} • ${editor.resolution.shortLabel} • ${editor.filterName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = viewModel::undoEditor,
                                enabled = editor.undoDepth > 0,
                                modifier = Modifier.testTag("editor_undo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع")
                            }
                            IconButton(
                                onClick = viewModel::redoEditor,
                                enabled = editor.redoDepth > 0,
                                modifier = Modifier.testTag("editor_redo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "إعادة")
                            }
                            IconButton(
                                onClick = {
                                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                },
                                modifier = Modifier.testTag("editor_import_button")
                            ) {
                                Icon(Icons.Rounded.PermMedia, contentDescription = "استيراد وسائط عبر SAF")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Before/After Preview Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(editor.aspect.ratioValue.coerceIn(0.7f, 2.3f))
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black)
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        // Base "After" graded frame
                        if (editor.mediaUri != null) {
                            AsyncImage(
                                model = editor.mediaUri,
                                contentDescription = "المعاينة بعد التعديل",
                                contentScale = ContentScale.Crop,
                                colorFilter = colorMatrix,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_preview_scifi),
                                contentDescription = "المعاينة بعد التعديل",
                                contentScale = ContentScale.Crop,
                                colorFilter = colorMatrix,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // "Before" split overlay
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(editor.beforeAfterSplit)
                                .clipToBounds()
                                .align(Alignment.CenterStart)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_preview_scifi),
                                contentDescription = "المعاينة قبل التعديل",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Split divider line
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(editor.beforeAfterSplit)
                                .align(Alignment.CenterStart)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(2.dp)
                                    .fillMaxHeight()
                                    .background(Color.White)
                            )
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text("قبل / بعد", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = editor.overlayText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("مقارنة قبل / بعد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = editor.beforeAfterSplit,
                        onValueChange = viewModel::updateBeforeAfterSplit
                    )
                }
            }

            // Multi-Track Timeline (Video / Text / Audio)
            item {
                PixoGlassCard {
                    SectionHeader(
                        title = "الخط الزمني متعدد المسارات",
                        subtitle = "فيديو • نص • صوت (${editor.clips.size} مقطع)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    listOf(
                        "video" to "فيديو",
                        "text" to "نص",
                        "audio" to "صوت"
                    ).forEach { (trackKey, trackLabel) ->
                        val trackClips = editor.clips.filter { it.track == trackKey }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.width(58.dp)
                            ) {
                                Text(
                                    text = trackLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                trackClips.forEach { clip ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(clip.colorHex).copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, Color(clip.colorHex)),
                                        modifier = Modifier.widthIn(min = 96.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                            Text(
                                                text = clip.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${clip.durationSec} ث",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // Trim / Remove Gap / Transition quick toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::trimLastVideoClip,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("editor_trim_button")
                        ) {
                            Icon(Icons.Rounded.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("قص", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = viewModel::removeTimelineGaps,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("editor_remove_gap_button")
                        ) {
                            Icon(Icons.Rounded.SpaceBar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حذف فراغ", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = viewModel::addTransitionBetweenClips,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("editor_transition_button")
                        ) {
                            Icon(Icons.Rounded.LinearScale, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("انتقال", maxLines = 1)
                        }
                    }
                }
            }

            // 4 AI Editing Tools
            item {
                PixoGlassCard(highlighted = true) {
                    val toolTitles = listOf("إعادة إخراج", "قص وأبعاد", "ألوان وفلاتر", "صوت وخطوط")
                    val toolIcons = listOf(
                        Icons.Rounded.AutoAwesome,
                        Icons.Rounded.Crop,
                        Icons.Rounded.Palette,
                        Icons.Rounded.GraphicEq
                    )
                    TabRow(selectedTabIndex = activeToolTab) {
                        toolTitles.forEachIndexed { idx, label ->
                            Tab(
                                selected = activeToolTab == idx,
                                onClick = { activeToolTab = idx },
                                text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                icon = { Icon(toolIcons[idx], contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    when (activeToolTab) {
                        0 -> {
                            OutlinedTextField(
                                value = redirectPrompt,
                                onValueChange = { redirectPrompt = it },
                                label = { Text("تعليمات إعادة الإخراج بالنص") },
                                placeholder = { Text("مثال: اجعل المشهد أكثر تشويقاً مع إضاءة نيون وزاوية منخفضة") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.redirectEditorByPrompt(redirectPrompt) },
                                enabled = !editor.isRedirecting,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                if (editor.isRedirecting) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تطبيق إعادة الإخراج عبر GI")
                            }
                            if (!editor.aiRedirectResult.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = editor.aiRedirectResult.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("حركة الكاميرا (${PixoCatalog.cameraMovements.size}):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixoCatalog.cameraMovements.forEach { move ->
                                    FilterChip(
                                        selected = editor.activeCameraMove == move,
                                        onClick = { viewModel.updateEditorMeta(cameraMove = move) },
                                        label = { Text(move) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        1 -> {
                            Text("نسبة الأبعاد الذكية:", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AspectRatioOption.entries.forEach { ratio ->
                                    FilterChip(
                                        selected = editor.aspect == ratio,
                                        onClick = { viewModel.updateEditorAspect(ratio) },
                                        label = { Text(ratio.label) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("العناصر البصرية (${PixoCatalog.visualElements.size}):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixoCatalog.visualElements.forEach { el ->
                                    FilterChip(
                                        selected = editor.activeVisualElement == el,
                                        onClick = { viewModel.updateEditorMeta(visualElement = el) },
                                        label = { Text(el) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        2 -> {
                            Text("النمط السينمائي (${PixoCatalog.cinematicStyles.size}):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixoCatalog.cinematicStyles.forEach { style ->
                                    FilterChip(
                                        selected = editor.activeStyle == style,
                                        onClick = { viewModel.updateEditorColor(filterName = style) },
                                        label = { Text(style) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Text("السطوع", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = editor.brightness,
                                onValueChange = { viewModel.updateEditorColor(brightness = it) },
                                valueRange = -0.5f..0.5f
                            )
                            Text("التباين", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = editor.contrast,
                                onValueChange = { viewModel.updateEditorColor(contrast = it) },
                                valueRange = 0.5f..1.8f
                            )
                            Text("تشبّع الألوان", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = editor.saturation,
                                onValueChange = { viewModel.updateEditorColor(saturation = it) },
                                valueRange = 0f..2f
                            )
                        }

                        3 -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("الخط (${PixoCatalog.fontNames.size}):", style = MaterialTheme.typography.labelMedium)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixoCatalog.fontNames.forEach { f ->
                                    FilterChip(
                                        selected = editor.activeFont == f,
                                        onClick = { viewModel.updateEditorMeta(font = f) },
                                        label = { Text(f) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Text("نمط عرض النص (${PixoCatalog.textDisplayStyles.size}):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixoCatalog.textDisplayStyles.forEach { st ->
                                    FilterChip(
                                        selected = editor.activeTextStyle == st,
                                        onClick = { viewModel.updateEditorMeta(textStyle = st) },
                                        label = { Text(st) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = editor.overlayText,
                                onValueChange = { viewModel.updateEditorMeta(overlayText = it) },
                                label = { Text("نص الترجمة / العنوان على الشاشة") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Apply to Series + Export via MediaStore
            item {
                OutlinedButton(
                    onClick = {
                        if (seriesList.isEmpty()) {
                            viewModel.notify("أنشئ سلسلة أولاً من تبويب «السلاسل»")
                        } else {
                            showSeriesDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("editor_apply_to_series_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تطبيق على السلسلة")
                }
            }
            item {
                PixoGradientButton(
                    text = "تصدير بدون علامة مائية عبر MediaStore",
                    icon = Icons.Rounded.Download,
                    testTag = "editor_export_mediastore_button",
                    onClick = viewModel::exportEditorFrameToMediaStore
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSeriesDialog) {
        AlertDialog(
            onDismissRequest = { showSeriesDialog = false },
            title = { Text("تطبيق المشروع على سلسلة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    seriesList.forEach { series ->
                        OutlinedButton(
                            onClick = {
                                viewModel.applyEditorToSeries(series)
                                showSeriesDialog = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("${series.title} (${series.seasonTitle})")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSeriesDialog = false }) { Text("إغلاق") }
            }
        )
    }
}
