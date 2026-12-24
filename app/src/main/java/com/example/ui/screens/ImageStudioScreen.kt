package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.ZoomOutMap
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AspectRatioOption
import com.example.data.PixoCatalog
import com.example.ui.components.PixoGlassCard
import com.example.ui.components.PixoGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyAndProgressBanner
import com.example.viewmodel.ImageStudioState
import com.example.viewmodel.PixoViewModel

@Composable
fun ImageStudioScreen(
    viewModel: PixoViewModel,
    contentPadding: PaddingValues
) {
    val imageState by viewModel.imageStudioState.collectAsStateWithLifecycle()
    val sourceBitmap by viewModel.sourceImageBitmap.collectAsStateWithLifecycle()
    val weekly by viewModel.weeklyActivity.collectAsStateWithLifecycle()
    val undoDepth by viewModel.imageUndoDepth.collectAsStateWithLifecycle()
    val redoDepth by viewModel.imageRedoDepth.collectAsStateWithLifecycle()
    val seriesList by viewModel.seriesList.collectAsStateWithLifecycle()

    var mode by remember { mutableIntStateOf(0) } // 0=Free Gen, 1=Guided/Character Sheet, 2=Smart Edit
    var smartAction by remember { mutableStateOf("إزالة عنصر/خلفية") }
    var prompt by remember { mutableStateOf("") }
    var aspect by remember { mutableStateOf(AspectRatioOption.LANDSCAPE_16_9) }
    var selectedFilter by remember { mutableStateOf(PixoCatalog.cinematicStyles.first()) }
    var split by remember { mutableFloatStateOf(0.5f) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var showSeriesDialog by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.loadImageUriForStudio(uri)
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
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WeeklyAndProgressBanner(
                    weeklyActivity = weekly,
                    progressPercent = when (imageState) {
                        is ImageStudioState.Success -> 100
                        is ImageStudioState.Loading -> 50
                        else -> 25
                    }
                )
            }

            item {
                SectionHeader(
                    title = "استوديو الصور (توليد وتعديل)",
                    subtitle = "3 أوضاع ذكية مدعومة بـ Nano Banana 2.1 بدون مفاتيح مكشوفة"
                )
            }

            // 3 Modes
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("توليد حر", "Character Sheet", "تعديل ذكي").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = mode == idx,
                            onClick = { mode = idx },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // Canvas Preview with Before/After, Zoom/Pan & Undo/Redo Toolbar
            item {
                PixoGlassCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "معاينة Canvas (${"%.1f".format(zoomScale)}x)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row {
                            IconButton(
                                onClick = viewModel::undoImageStudio,
                                enabled = undoDepth > 0,
                                modifier = Modifier.testTag("image_undo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع")
                            }
                            IconButton(
                                onClick = viewModel::redoImageStudio,
                                enabled = redoDepth > 0,
                                modifier = Modifier.testTag("image_redo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "إعادة")
                            }
                            IconButton(
                                onClick = {
                                    zoomScale = 1f; panX = 0f; panY = 0f
                                }
                            ) {
                                Icon(Icons.Rounded.ZoomOutMap, contentDescription = "إعادة ضبط التكبير")
                            }
                            IconButton(
                                onClick = {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ) {
                                Icon(Icons.Rounded.PermMedia, contentDescription = "استيراد صورة عبر SAF")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspect.ratioValue.coerceIn(0.75f, 2.2f))
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0A0F1A))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    zoomScale = (zoomScale * zoom).coerceIn(1f, 4f)
                                    if (zoomScale > 1f) {
                                        panX = (panX + pan.x).coerceIn(-300f, 300f)
                                        panY = (panY + pan.y).coerceIn(-300f, 300f)
                                    } else {
                                        panX = 0f; panY = 0f
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val imgMod = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = zoomScale,
                                scaleY = zoomScale,
                                translationX = panX,
                                translationY = panY
                            )
                        when (val state = imageState) {
                            is ImageStudioState.Loading -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        "جاري توليد/تعديل الصورة (قد يستغرق 30-60 ثانية)...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            }

                            is ImageStudioState.Success -> {
                                Image(
                                    bitmap = state.resultBitmap.asImageBitmap(),
                                    contentDescription = "الصورة المولدة",
                                    contentScale = ContentScale.Crop,
                                    modifier = imgMod
                                )
                                if (state.beforeBitmap != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(split)
                                            .clipToBounds()
                                            .align(Alignment.CenterStart)
                                    ) {
                                        Image(
                                            bitmap = state.beforeBitmap.asImageBitmap(),
                                            contentDescription = "الصورة الأصلية قبل التعديل",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            is ImageStudioState.Error -> {
                                Text(
                                    text = state.messageAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }

                            is ImageStudioState.Idle -> {
                                if (sourceBitmap != null) {
                                    Image(
                                        bitmap = sourceBitmap!!.asImageBitmap(),
                                        contentDescription = "الصورة المستوردة",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_preview_family),
                                        contentDescription = "معاينة أبعاد الاستوديو",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        alpha = 0.45f
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            "حدود الإطار ${aspect.label} • أدخل وصفاً أو استورد صورة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (imageState is ImageStudioState.Success && (imageState as ImageStudioState.Success).beforeBitmap != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("مقارنة قبل / بعد", style = MaterialTheme.typography.labelSmall)
                        Slider(value = split, onValueChange = { split = it })
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AspectRatioOption.entries.forEach { ratio ->
                            FilterChip(
                                selected = aspect == ratio,
                                onClick = { aspect = ratio },
                                label = { Text(ratio.label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            // Smart edit tools + prompt
            item {
                PixoGlassCard {
                    if (mode == 2) {
                        Text("أدوات التعديل الذكي:", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("إزالة عنصر/خلفية", "Outpaint توسعة الإطار", "رفع الدقة 4K", "تنظيف وتوضيح").forEach { action ->
                                FilterChip(
                                    selected = smartAction == action,
                                    onClick = { smartAction = action },
                                    label = { Text(action) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.PermMedia, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (sourceBitmap != null) "تغيير الصورة المصدر" else "استيراد صورة من الجهاز")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = {
                            Text(
                                when (mode) {
                                    1 -> "وصف الشخصية لإنتاج Character Sheet"
                                    2 -> "تفاصيل التعديل المطلوب ($smartAction)"
                                    else -> "وصف الصورة المطلوب توليدها"
                                }
                            )
                        },
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_studio_prompt_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("شريط الفلاتر السينمائية:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PixoCatalog.cinematicStyles.forEach { f ->
                            FilterChip(
                                selected = selectedFilter == f,
                                onClick = { selectedFilter = f },
                                label = { Text(f) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PixoGradientButton(
                        text = if (imageState is ImageStudioState.Loading) "جاري المعالجة..." else "تنفيذ في استوديو الصور",
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = imageState !is ImageStudioState.Loading,
                        testTag = "image_studio_generate_button",
                        onClick = {
                            val composedPrompt = when (mode) {
                                1 -> "Character sheet turnaround (front, side, back) on clean studio background, style $selectedFilter: $prompt"
                                2 -> "Smart edit ($smartAction), style $selectedFilter: $prompt"
                                else -> "$prompt, cinematic style: $selectedFilter"
                            }
                            viewModel.generateOrEditImage(composedPrompt, aspect, useSourceForEdit = mode == 2)
                        }
                    )
                }
            }

            // Actions: Save to MediaStore, Link to Series & Move to Scene (Timeline)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = viewModel::saveStudioImageToMediaStore,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حفظ محلي", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            if (seriesList.isEmpty()) {
                                viewModel.notify("أنشئ سلسلة أولاً من تبويب «السلاسل»")
                            } else {
                                showSeriesDialog = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ربط بسلسلة", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { viewModel.sendStudioImageToTimeline(prompt.take(20)) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("move_to_timeline_button")
                    ) {
                        Icon(Icons.Rounded.MovieCreation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("لمشهد", maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSeriesDialog) {
        AlertDialog(
            onDismissRequest = { showSeriesDialog = false },
            title = { Text("ربط اللقطة بسلسلة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    seriesList.forEach { series ->
                        OutlinedButton(
                            onClick = {
                                viewModel.linkStudioImageToSeries(series, prompt.take(28))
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
