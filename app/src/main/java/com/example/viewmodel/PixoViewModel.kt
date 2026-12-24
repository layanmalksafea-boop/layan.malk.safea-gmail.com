package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AspectRatioOption
import com.example.data.CharacterEntity
import com.example.data.CharacterPreset
import com.example.data.DialectVoiceProfile
import com.example.data.EditorSnapshot
import com.example.data.ExportHistoryEntity
import com.example.data.GeneratedDocumentaryDraft
import com.example.data.GeneratedVideoPlan
import com.example.data.GiAiService
import com.example.data.GiLevel
import com.example.data.LocalEpisode
import com.example.data.LocalProject
import com.example.data.LocalSeries
import com.example.data.PixoCatalog
import com.example.data.PixoDatabase
import com.example.data.PixoRepository
import com.example.data.PixoSettings
import com.example.data.ProductionMode
import com.example.data.ResolutionOption
import com.example.data.SettingsStore
import com.example.data.SoundEffectItem
import com.example.data.StoryScene
import com.example.data.TemplateEntity
import com.example.data.TemplatePreset
import com.example.data.TimelineClip
import com.example.data.WeeklyActivityEntity
import com.example.media.PixoMediaEngine
import com.example.security.LocalCryptoManager
import com.example.ui.theme.PixoThemeId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data class Loading(val statusAr: String, val receivedChars: Int = 0) : AiGenerationState
    data class Success(val plan: GeneratedVideoPlan) : AiGenerationState
    data class Error(val messageAr: String) : AiGenerationState
}

sealed interface ImageStudioState {
    data object Idle : ImageStudioState
    data object Loading : ImageStudioState
    data class Success(val resultBitmap: Bitmap, val beforeBitmap: Bitmap?) : ImageStudioState
    data class Error(val messageAr: String) : ImageStudioState
}

sealed interface DocGenState {
    data object Idle : DocGenState
    data object Loading : DocGenState
    data class Success(val draft: GeneratedDocumentaryDraft) : DocGenState
    data class Error(val messageAr: String) : DocGenState
}

enum class AppDestination(val labelAr: String) {
    STUDIO("الاستوديو"),
    SERIES("السلاسل"),
    CHARACTERS("الشخصيات"),
    TEMPLATES("القوالب"),
    AUDIO("الصوت"),
    SETTINGS("الإعدادات"),
    VIDEO_EDITOR("تعديل الفيديو بـ GI"),
    IMAGE_STUDIO("استوديو الصور"),
    DOCUMENTARY("صانع الوثائقيات"),
    SAVED_PROJECTS("المشاريع المحفوظة"),
    ASSET_BANK("بنك الأصول"),
    DIRECT_DOWNLOAD("التحميل المباشر"),
    EXPORT_HISTORY("تاريخ التصدير")
}

data class StudioFormState(
    val prompt: String = "",
    val mode: ProductionMode = ProductionMode.FREE_VIDEO,
    val giLevel: GiLevel = GiLevel.PRO,
    val styleId: String = PixoCatalog.productionStyles.first().id,
    val resolution: ResolutionOption = ResolutionOption.P1080,
    val aspect: AspectRatioOption = AspectRatioOption.LANDSCAPE_16_9,
    val durationMinutes: Int = 2,
    val importedMediaUri: String? = null,
    val importedMediaLabel: String? = null,
    val progressPercent: Int = 25,
    val activeProjectId: Long? = null,
    val isEnhancingPrompt: Boolean = false,
    val selectedColorPreset: String = "سينمائي داكن",
    val quickCategory: String = "شاب مغامر",
    val quickOutfit: String = "سترة جلدية عملية",
    val quickVoice: String = "فصحى واثق",
    val quickLook: String = "شعر داكن • ملامح حادة",
    val isPreviewPlaying: Boolean = true,
    val previewProgress: Float = 0.27f
)

data class VideoEditorState(
    val title: String = "مشروع تحرير نشط",
    val aspect: AspectRatioOption = AspectRatioOption.LANDSCAPE_16_9,
    val resolution: ResolutionOption = ResolutionOption.P1080,
    val filterName: String = "تباين سينمائي",
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val clips: List<TimelineClip> = listOf(
        TimelineClip("v1", "المشهد 1 — افتتاحية", "video", 0, 12, 0xFF3B82F6L, "لقطة جوية واسعة"),
        TimelineClip("v2", "المشهد 2 — ذروة", "video", 12, 16, 0xFF8B5CF6L, "حركة تتبع سريعة"),
        TimelineClip("t1", "عنوان رئيسي متحرك", "text", 2, 8, 0xFF22D3EEL, "Pixo GI — إنتاج أصلي"),
        TimelineClip("a1", "خلفية صوتية + تعليق", "audio", 0, 28, 0xFF10B981L, "مزج سينمائي متوازن")
    ),
    val activeCameraMove: String = PixoCatalog.cameraMovements[1],
    val activeStyle: String = PixoCatalog.cinematicStyles[0],
    val activeVisualElement: String = PixoCatalog.visualElements[2],
    val activeFont: String = PixoCatalog.fontNames[0],
    val activeTextStyle: String = PixoCatalog.textDisplayStyles[0],
    val overlayText: String = "كل فكرة تبدأ بإطار سينمائي واحد",
    val mediaUri: String? = null,
    val beforeAfterSplit: Float = 0.5f,
    val progressPercent: Int = 75,
    val aiRedirectResult: String? = null,
    val isRedirecting: Boolean = false,
    val undoDepth: Int = 0,
    val redoDepth: Int = 0
)

class PixoViewModel(application: Application) : AndroidViewModel(application) {
    private val tag = "PixoViewModel"
    private val db = PixoDatabase.getInstance(application)
    private val repository = PixoRepository(db)
    private val settingsStore = SettingsStore(application)
    private val aiService = GiAiService()
    val mediaEngine = PixoMediaEngine(application)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val settings: StateFlow<PixoSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PixoSettings())

    val projects: StateFlow<List<LocalProject>> = repository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val seriesList: StateFlow<List<LocalSeries>> = repository.series
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val episodesList: StateFlow<List<LocalEpisode>> = repository.episodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exportHistory: StateFlow<List<ExportHistoryEntity>> = repository.exportHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyActivity: StateFlow<List<WeeklyActivityEntity>> = repository.weeklyActivity
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCharacters: StateFlow<List<CharacterPreset>> = repository.customCharacters
        .combine(MutableStateFlow(PixoCatalog.presetCharacters)) { custom: List<CharacterEntity>, presets ->
            val mappedCustom = custom.map { entity ->
                CharacterPreset(
                    id = "custom_${entity.id}",
                    name = entity.name,
                    categoryAge = entity.categoryAge,
                    appearance = entity.appearance,
                    outfitGear = entity.outfitGear,
                    voiceToneDialect = entity.voiceToneDialect,
                    bodyLanguage = entity.bodyLanguage,
                    accentColor = androidx.compose.ui.graphics.Color(entity.accentHex),
                    roleSummary = entity.roleSummary,
                    isCustom = true
                )
            }
            mappedCustom + presets
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PixoCatalog.presetCharacters)

    val allTemplates: StateFlow<List<TemplatePreset>> = repository.customTemplates
        .combine(MutableStateFlow(PixoCatalog.presetTemplates)) { custom: List<TemplateEntity>, presets ->
            val mappedCustom = custom.map { entity ->
                TemplatePreset(
                    id = "custom_${entity.id}",
                    title = entity.title,
                    category = entity.category,
                    description = entity.description,
                    defaultPrompt = entity.defaultPrompt,
                    durationMinutes = entity.durationMinutes,
                    aspect = runCatching { AspectRatioOption.valueOf(entity.aspectName) }.getOrDefault(AspectRatioOption.LANDSCAPE_16_9),
                    styleId = entity.styleId,
                    resolution = runCatching { ResolutionOption.valueOf(entity.resolutionName) }.getOrDefault(ResolutionOption.P1080),
                    previewRes = com.example.R.drawable.img_studio_hero,
                    isCustom = true
                )
            }
            mappedCustom + presets
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PixoCatalog.presetTemplates)

    private val _currentDestination = MutableStateFlow(AppDestination.STUDIO)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _studioForm = MutableStateFlow(StudioFormState())
    val studioForm: StateFlow<StudioFormState> = _studioForm.asStateFlow()

    private val _aiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val aiState: StateFlow<AiGenerationState> = _aiState.asStateFlow()

    private val _videoEditor = MutableStateFlow(VideoEditorState())
    val videoEditor: StateFlow<VideoEditorState> = _videoEditor.asStateFlow()

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()

    private val _imageStudioState = MutableStateFlow<ImageStudioState>(ImageStudioState.Idle)
    val imageStudioState: StateFlow<ImageStudioState> = _imageStudioState.asStateFlow()

    private val imageUndoStack = ArrayDeque<ImageStudioState>()
    private val imageRedoStack = ArrayDeque<ImageStudioState>()
    private val _imageUndoDepth = MutableStateFlow(0)
    val imageUndoDepth: StateFlow<Int> = _imageUndoDepth.asStateFlow()
    private val _imageRedoDepth = MutableStateFlow(0)
    val imageRedoDepth: StateFlow<Int> = _imageRedoDepth.asStateFlow()

    private val _sourceImageBitmap = MutableStateFlow<Bitmap?>(null)
    val sourceImageBitmap: StateFlow<Bitmap?> = _sourceImageBitmap.asStateFlow()

    private val _docState = MutableStateFlow<DocGenState>(DocGenState.Idle)
    val docState: StateFlow<DocGenState> = _docState.asStateFlow()

    private val _characterGenLoading = MutableStateFlow(false)
    val characterGenLoading: StateFlow<Boolean> = _characterGenLoading.asStateFlow()

    private val _apkSha256 = MutableStateFlow("جاري الحساب...")
    val apkSha256: StateFlow<String> = _apkSha256.asStateFlow()

    private val _apkSizeMb = MutableStateFlow(0.0)
    val apkSizeMb: StateFlow<Double> = _apkSizeMb.asStateFlow()

    private val _keystoreReady = MutableStateFlow(true)
    val keystoreReady: StateFlow<Boolean> = _keystoreReady.asStateFlow()

    private val _playingSfxId = MutableStateFlow<String?>(null)
    val playingSfxId: StateFlow<String?> = _playingSfxId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _keystoreReady.value = LocalCryptoManager.isKeystoreAvailable()
            val (sha, bytes) = mediaEngine.computeInstalledApkSha256()
            _apkSha256.value = sha
            _apkSizeMb.value = bytes / (1024.0 * 1024.0)
        }
    }

    fun navigate(destination: AppDestination) {
        _currentDestination.value = destination
    }

    fun notify(message: String) {
        _messages.tryEmit(message)
    }

    // Studio Form Updates
    fun updatePrompt(value: String) = _studioForm.update { it.copy(prompt = value) }
    fun updateMode(mode: ProductionMode) = _studioForm.update { it.copy(mode = mode) }
    fun updateGiLevel(level: GiLevel) = _studioForm.update { it.copy(giLevel = level) }
    fun updateResolution(res: ResolutionOption) = _studioForm.update { it.copy(resolution = res) }
    fun updateAspect(aspect: AspectRatioOption) = _studioForm.update { it.copy(aspect = aspect) }
    fun updateDuration(minutes: Int) = _studioForm.update { it.copy(durationMinutes = minutes.coerceIn(1, 15)) }
    fun updateColorPreset(preset: String) = _studioForm.update { it.copy(selectedColorPreset = preset) }
    fun updateQuickCharacter(
        category: String? = null,
        outfit: String? = null,
        voice: String? = null,
        look: String? = null
    ) = _studioForm.update {
        it.copy(
            quickCategory = category ?: it.quickCategory,
            quickOutfit = outfit ?: it.quickOutfit,
            quickVoice = voice ?: it.quickVoice,
            quickLook = look ?: it.quickLook
        )
    }
    fun togglePreviewPlayback() = _studioForm.update { it.copy(isPreviewPlaying = !it.isPreviewPlaying) }
    fun updatePreviewProgress(value: Float) = _studioForm.update { it.copy(previewProgress = value.coerceIn(0f, 1f)) }

    fun enhanceStudioPrompt() {
        val form = _studioForm.value
        if (form.prompt.isBlank()) {
            notify("اكتب فكرة مبدئية أولاً ليحسّنها GI")
            return
        }
        val style = PixoCatalog.productionStyles.firstOrNull { it.id == form.styleId }
            ?: PixoCatalog.productionStyles.first()
        viewModelScope.launch {
            _studioForm.update { it.copy(isEnhancingPrompt = true) }
            try {
                val improved = aiService.enhancePrompt(form.prompt, form.mode, style, form.giLevel)
                if (improved.isNotBlank()) {
                    _studioForm.update { it.copy(prompt = improved, isEnhancingPrompt = false, progressPercent = 50) }
                    notify("تم تحسين النص سينمائياً بواسطة ${form.giLevel.badge}")
                } else {
                    _studioForm.update { it.copy(isEnhancingPrompt = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _studioForm.update { it.copy(isEnhancingPrompt = false) }
                notify("تعذر تحسين النص: ${e.localizedMessage ?: "تحقق من اتصال GI"}")
            }
        }
    }

    fun applyProductionStyle(styleId: String) {
        val style = PixoCatalog.productionStyles.firstOrNull { it.id == styleId } ?: return
        _studioForm.update { it.copy(styleId = style.id, aspect = style.defaultAspect) }
        pushUndo()
        _videoEditor.update {
            it.copy(
                aspect = style.defaultAspect,
                filterName = style.filterName,
                activeStyle = style.titleAr
            )
        }
        notify("تم تطبيق أسلوب «${style.titleAr}» وضبط الأبعاد والفلتر والإيقاع")
    }

    fun importTextFromUri(uri: Uri) {
        viewModelScope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BufferedReader(InputStreamReader(stream)).readText()
                    }
                }.getOrNull()
            }
            if (!content.isNullOrBlank()) {
                _studioForm.update { it.copy(prompt = content.take(4000), progressPercent = 25) }
                notify("تم استيراد النص محلياً عبر SAF")
            } else {
                notify("تعذر قراءة الملف النصي")
            }
        }
    }

    fun importMediaFromUri(uri: Uri) {
        val label = uri.lastPathSegment?.substringAfterLast('/') ?: "وسائط مستوردة"
        _studioForm.update { it.copy(importedMediaUri = uri.toString(), importedMediaLabel = label) }
        pushUndo()
        _videoEditor.update { it.copy(mediaUri = uri.toString()) }
        notify("تم استيراد الوسائط عبر SAF بدون صلاحيات تخزين شاملة")
    }

    fun loadImageUriForStudio(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            }
            if (bitmap != null) {
                _sourceImageBitmap.value = bitmap
                notify("تم تحميل الصورة في استوديو الصور للمعالجة الذكية")
            } else {
                notify("تعذر فتح الصورة المختارة")
            }
        }
    }

    fun generateWithGi() {
        val form = _studioForm.value
        if (form.prompt.isBlank()) {
            notify("اكتب فكرتك أو الصق نصك أولاً ليبدأ GI")
            return
        }
        val style = PixoCatalog.productionStyles.firstOrNull { it.id == form.styleId }
            ?: PixoCatalog.productionStyles.first()

        viewModelScope.launch {
            _studioForm.update { it.copy(progressPercent = 25) }
            _aiState.value = AiGenerationState.Loading("تحليل النص وبناء السيناريو عبر ${form.giLevel.badge}...")
            try {
                val plan = aiService.generateVideoPlan(
                    promptText = form.prompt,
                    mode = form.mode,
                    giLevel = form.giLevel,
                    style = style,
                    resolution = form.resolution,
                    aspect = form.aspect,
                    durationMinutes = form.durationMinutes,
                    onChunk = { count ->
                        _aiState.value = AiGenerationState.Loading(
                            statusAr = "توليد المشاهد وتوزيع الكاميرا (${form.giLevel.badge})...",
                            receivedChars = count
                        )
                        _studioForm.update { it.copy(progressPercent = if (count > 200) 50 else 25) }
                    }
                )
                val savedId = repository.saveProject(
                    title = plan.title,
                    mode = form.mode,
                    giLevel = form.giLevel,
                    styleId = form.styleId,
                    resolution = form.resolution,
                    aspect = form.aspect,
                    durationMinutes = form.durationMinutes,
                    prompt = form.prompt,
                    scenes = plan.scenes,
                    progressPercent = 75,
                    mediaUri = form.importedMediaUri,
                    encrypt = settings.value.encryptLocalProjects
                )
                _studioForm.update { it.copy(progressPercent = 100, activeProjectId = savedId) }
                _aiState.value = AiGenerationState.Success(plan)
                loadPlanIntoEditor(plan, form.aspect, form.resolution, style.filterName, form.importedMediaUri)
                notify("تم توليد وحفظ مشروع «${plan.title}» محلياً بتشفير AES-256")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "GI generation failed", e)
                _aiState.value = AiGenerationState.Error(
                    "تعذر الاتصال بخدمة GI: ${e.localizedMessage ?: "تحقق من الشبكة وApp Check"}"
                )
            }
        }
    }

    fun loadPlanIntoEditor(
        plan: GeneratedVideoPlan,
        aspect: AspectRatioOption,
        resolution: ResolutionOption,
        filterName: String,
        mediaUri: String? = null
    ) {
        val clips = mutableListOf<TimelineClip>()
        var cursor = 0
        plan.scenes.forEachIndexed { idx, scene ->
            val dur = scene.durationSeconds.coerceIn(4, 30)
            val color = when (idx % 3) {
                0 -> 0xFF3B82F6L
                1 -> 0xFF8B5CF6L
                else -> 0xFF22D3EEL
            }
            clips.add(TimelineClip("sc_${idx}", scene.title, "video", cursor, dur, color, scene.cameraMove))
            if (scene.narration.isNotBlank()) {
                clips.add(TimelineClip("tx_${idx}", scene.narration.take(28), "text", cursor, dur, 0xFFF59E0BL, scene.narration))
            }
            clips.add(TimelineClip("au_${idx}", scene.sfxSuggestion, "audio", cursor, dur, 0xFF10B981L, scene.sfxSuggestion))
            cursor += dur
        }
        pushUndo()
        _videoEditor.update {
            it.copy(
                title = plan.title,
                aspect = aspect,
                resolution = resolution,
                filterName = filterName,
                clips = clips,
                overlayText = plan.logline.ifBlank { plan.title },
                mediaUri = mediaUri ?: it.mediaUri,
                progressPercent = 75
            )
        }
    }

    fun openProjectInEditor(project: LocalProject) {
        val plan = GeneratedVideoPlan(
            title = project.title,
            logline = project.prompt.take(90),
            pacingNote = "محمّل من المشاريع المحفوظة",
            audioMixNote = "إعدادات الصوت المحلية",
            scenes = project.scenes
        )
        loadPlanIntoEditor(plan, project.aspect, project.resolution, "تباين سينمائي", project.mediaUri)
        _studioForm.update {
            it.copy(
                prompt = project.prompt,
                mode = project.mode,
                giLevel = project.giLevel,
                styleId = project.styleId,
                resolution = project.resolution,
                aspect = project.aspect,
                durationMinutes = project.durationMinutes,
                progressPercent = project.progressPercent,
                activeProjectId = project.id
            )
        }
        navigate(AppDestination.VIDEO_EDITOR)
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            notify("تم حذف المشروع من الجهاز")
        }
    }

    // Templates
    fun useTemplate(template: TemplatePreset) {
        _studioForm.update {
            it.copy(
                prompt = template.defaultPrompt,
                durationMinutes = template.durationMinutes,
                aspect = template.aspect,
                styleId = template.styleId,
                resolution = template.resolution,
                progressPercent = 25
            )
        }
        navigate(AppDestination.STUDIO)
        notify("تم تحويل قالب «${template.title}» إلى مشروع جاهز للتعديل")
    }

    fun saveCustomTemplate(title: String, category: String, description: String, prompt: String, durationMin: Int, aspect: AspectRatioOption) {
        viewModelScope.launch {
            repository.saveCustomTemplate(
                TemplatePreset(
                    id = "",
                    title = title,
                    category = category.ifBlank { "مخصص" },
                    description = description.ifBlank { "قالب من إنشاء المستخدم" },
                    defaultPrompt = prompt,
                    durationMinutes = durationMin,
                    aspect = aspect,
                    styleId = _studioForm.value.styleId,
                    resolution = _studioForm.value.resolution,
                    previewRes = com.example.R.drawable.img_studio_hero,
                    isCustom = true
                )
            )
            notify("تم حفظ القالب الخاص محلياً")
        }
    }

    // Series & Episodes
    fun createSeries(title: String, seasonTitle: String, plannedEpisodes: Int, pinnedIds: List<String>, bible: String) {
        if (title.isBlank()) {
            notify("أدخل عنوان المسلسل أولاً")
            return
        }
        viewModelScope.launch {
            repository.createSeries(
                title = title,
                seasonTitle = seasonTitle,
                plannedEpisodes = plannedEpisodes,
                styleId = _studioForm.value.styleId,
                pinnedCharacterIds = pinnedIds,
                bibleSummary = bible,
                encrypt = settings.value.encryptLocalProjects
            )
            notify("تم إنشاء المسلسل وحفظ ملف الشخصيات محلياً")
        }
    }

    fun generateNextEpisode(series: LocalSeries, existingCount: Int, episodeHint: String) {
        viewModelScope.launch {
            _aiState.value = AiGenerationState.Loading("توليد الحلقة ${existingCount + 1} من «${series.title}» بنفس السياق...")
            try {
                val style = PixoCatalog.productionStyles.firstOrNull { it.id == series.styleId }
                    ?: PixoCatalog.productionStyles.first()
                val chars = allCharacters.value.filter { it.id in series.pinnedCharacterIds }
                val bibleText = buildString {
                    append(series.bibleSummary)
                    if (chars.isNotEmpty()) {
                        append(" | الشخصيات الثابتة: ")
                        append(chars.joinToString("، ") { "${it.name} (${it.roleSummary} - ${it.voiceToneDialect})" })
                    }
                }
                val prompt = "اكتب الحلقة رقم ${existingCount + 1} من المسلسل «${series.title}» (${series.seasonTitle}). التوجيه: ${episodeHint.ifBlank { "استكمال الحبكة الدرامية بتصاعد مشوّق" }}"
                val plan = aiService.generateVideoPlan(
                    promptText = prompt,
                    mode = ProductionMode.SERIES,
                    giLevel = _studioForm.value.giLevel,
                    style = style,
                    resolution = _studioForm.value.resolution,
                    aspect = style.defaultAspect,
                    durationMinutes = 5,
                    characterBibleContext = bibleText
                )
                repository.addEpisode(
                    seriesId = series.id,
                    episodeNumber = existingCount + 1,
                    title = plan.title,
                    summary = plan.logline,
                    scenes = plan.scenes,
                    progressPercent = 75,
                    encrypt = settings.value.encryptLocalProjects
                )
                _aiState.value = AiGenerationState.Success(plan)
                notify("تم توليد الحلقة ${existingCount + 1} وإضافتها للخط الزمني")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "Episode gen failed", e)
                _aiState.value = AiGenerationState.Error("تعذر توليد الحلقة: ${e.localizedMessage ?: "خطأ غير متوقع"}")
            }
        }
    }

    fun openEpisodeInEditor(series: LocalSeries, episode: LocalEpisode) {
        val style = PixoCatalog.productionStyles.firstOrNull { it.id == series.styleId }
            ?: PixoCatalog.productionStyles.first()
        val plan = GeneratedVideoPlan(
            title = "${series.title} • ح${episode.episodeNumber}: ${episode.title}",
            logline = episode.summary,
            pacingNote = style.pacingLabel,
            audioMixNote = style.audioMixLabel,
            scenes = episode.scenes
        )
        loadPlanIntoEditor(plan, style.defaultAspect, ResolutionOption.P1080, style.filterName)
        navigate(AppDestination.VIDEO_EDITOR)
    }

    // Characters
    fun addCustomCharacter(preset: CharacterPreset) {
        viewModelScope.launch {
            repository.saveCustomCharacter(preset)
            notify("تم حفظ شخصية «${preset.name}» محلياً")
        }
    }

    fun generateAndSaveCharacter(
        description: String,
        guided: Boolean,
        categoryAge: String,
        appearance: String,
        outfit: String,
        dialect: String,
        bodyLanguage: String
    ) {
        viewModelScope.launch {
            _characterGenLoading.value = true
            try {
                val draft = aiService.generateCharacter(
                    description = description.ifBlank { "بطل درامي عربي معاصر" },
                    guided = guided,
                    categoryAge = categoryAge,
                    appearance = appearance,
                    outfit = outfit,
                    dialect = dialect,
                    bodyLanguage = bodyLanguage,
                    giLevel = _studioForm.value.giLevel
                )
                repository.saveCustomCharacter(
                    CharacterPreset(
                        id = "",
                        name = draft.name,
                        categoryAge = draft.categoryAge,
                        appearance = draft.appearance,
                        outfitGear = draft.outfitGear,
                        voiceToneDialect = draft.voiceToneDialect,
                        bodyLanguage = draft.bodyLanguage,
                        accentColor = androidx.compose.ui.graphics.Color(0xFF8B5CF6),
                        roleSummary = draft.roleSummary,
                        isCustom = true
                    )
                )
                notify("تم توليد وحفظ شخصية «${draft.name}» عبر GI")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "Character AI generation failed", e)
                notify("فشل توليد الشخصية: ${e.localizedMessage ?: "تحقق من اتصال GI"}")
            } finally {
                _characterGenLoading.value = false
            }
        }
    }

    // Documentary
    fun generateDocumentaryDraft(topic: String, chaptersCount: Int) {
        if (topic.isBlank()) {
            notify("أدخل موضوع الفيلم الوثائقي أولاً")
            return
        }
        viewModelScope.launch {
            _docState.value = DocGenState.Loading
            try {
                val draft = aiService.generateDocumentary(topic, chaptersCount, _studioForm.value.giLevel)
                _docState.value = DocGenState.Success(draft)
                repository.recordActivityToday()
                notify("تم إعداد سيناريو الوثائقي والترجمة المتزامنة")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "Documentary gen failed", e)
                _docState.value = DocGenState.Error("تعذر توليد الوثائقي: ${e.localizedMessage ?: "خطأ"}")
            }
        }
    }

    // Video Editor + Undo/Redo
    private fun snapshotEditor(): EditorSnapshot {
        val e = _videoEditor.value
        return EditorSnapshot(
            aspect = e.aspect,
            filterName = e.filterName,
            brightness = e.brightness,
            contrast = e.contrast,
            saturation = e.saturation,
            clips = e.clips,
            activeCameraMove = e.activeCameraMove,
            activeStyle = e.activeStyle,
            activeVisualElement = e.activeVisualElement,
            activeFont = e.activeFont,
            activeTextStyle = e.activeTextStyle,
            overlayText = e.overlayText
        )
    }

    private fun applySnapshot(s: EditorSnapshot) {
        _videoEditor.update {
            it.copy(
                aspect = s.aspect,
                filterName = s.filterName,
                brightness = s.brightness,
                contrast = s.contrast,
                saturation = s.saturation,
                clips = s.clips,
                activeCameraMove = s.activeCameraMove,
                activeStyle = s.activeStyle,
                activeVisualElement = s.activeVisualElement,
                activeFont = s.activeFont,
                activeTextStyle = s.activeTextStyle,
                overlayText = s.overlayText,
                undoDepth = undoStack.size,
                redoDepth = redoStack.size
            )
        }
    }

    private fun pushUndo() {
        undoStack.addLast(snapshotEditor())
        if (undoStack.size > 25) undoStack.removeFirst()
        redoStack.clear()
        _videoEditor.update { it.copy(undoDepth = undoStack.size, redoDepth = 0) }
    }

    fun undoEditor() {
        if (undoStack.isEmpty()) return
        redoStack.addLast(snapshotEditor())
        applySnapshot(undoStack.removeLast())
    }

    fun redoEditor() {
        if (redoStack.isEmpty()) return
        undoStack.addLast(snapshotEditor())
        applySnapshot(redoStack.removeLast())
    }

    fun updateEditorAspect(aspect: AspectRatioOption) {
        pushUndo()
        _videoEditor.update { it.copy(aspect = aspect) }
    }

    fun updateEditorColor(filterName: String? = null, brightness: Float? = null, contrast: Float? = null, saturation: Float? = null) {
        pushUndo()
        _videoEditor.update {
            it.copy(
                filterName = filterName ?: it.filterName,
                brightness = brightness ?: it.brightness,
                contrast = contrast ?: it.contrast,
                saturation = saturation ?: it.saturation
            )
        }
    }

    fun updateEditorMeta(
        cameraMove: String? = null,
        style: String? = null,
        visualElement: String? = null,
        font: String? = null,
        textStyle: String? = null,
        overlayText: String? = null
    ) {
        pushUndo()
        _videoEditor.update {
            it.copy(
                activeCameraMove = cameraMove ?: it.activeCameraMove,
                activeStyle = style ?: it.activeStyle,
                activeVisualElement = visualElement ?: it.activeVisualElement,
                activeFont = font ?: it.activeFont,
                activeTextStyle = textStyle ?: it.activeTextStyle,
                overlayText = overlayText ?: it.overlayText
            )
        }
    }

    fun updateBeforeAfterSplit(value: Float) {
        _videoEditor.update { it.copy(beforeAfterSplit = value.coerceIn(0f, 1f)) }
    }

    fun addTimelineClip(track: String, label: String, detail: String = "") {
        pushUndo()
        val end = _videoEditor.value.clips.filter { it.track == track }.maxOfOrNull { it.startSec + it.durationSec } ?: 0
        val color = when (track) {
            "video" -> 0xFF3B82F6L
            "text" -> 0xFFF59E0BL
            else -> 0xFF10B981L
        }
        val clip = TimelineClip(UUID.randomUUID().toString(), label, track, end, 6, color, detail)
        _videoEditor.update { it.copy(clips = it.clips + clip) }
        notify("تمت إضافة «$label» إلى مسار $track")
    }

    fun redirectEditorByPrompt(instruction: String) {
        if (instruction.isBlank()) {
            notify("اكتب تعليمات إعادة الإخراج أولاً")
            return
        }
        viewModelScope.launch {
            _videoEditor.update { it.copy(isRedirecting = true) }
            try {
                val res = aiService.redirectSceneText(
                    currentScenePrompt = _videoEditor.value.overlayText,
                    userInstruction = instruction,
                    giLevel = _studioForm.value.giLevel
                )
                _videoEditor.update { it.copy(isRedirecting = false, aiRedirectResult = res, progressPercent = 100) }
                notify("تم تحديث توجيه الإخراج بواسطة GI")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _videoEditor.update { it.copy(isRedirecting = false) }
                notify("فشلت إعادة الإخراج: ${e.localizedMessage ?: "خطأ"}")
            }
        }
    }

    fun trimLastVideoClip() {
        val clips = _videoEditor.value.clips
        val lastVideo = clips.lastOrNull { it.track == "video" } ?: return
        if (lastVideo.durationSec <= 3) {
            notify("المقطع قصير بالفعل")
            return
        }
        pushUndo()
        val updated = clips.map {
            if (it.id == lastVideo.id) it.copy(durationSec = it.durationSec - 2) else it
        }
        _videoEditor.update { it.copy(clips = updated) }
        notify("تم قص ثانيتين من «${lastVideo.label}»")
    }

    fun removeTimelineGaps() {
        pushUndo()
        val updated = mutableListOf<TimelineClip>()
        listOf("video", "text", "audio").forEach { track ->
            var cursor = 0
            _videoEditor.value.clips.filter { it.track == track }.sortedBy { it.startSec }.forEach { clip ->
                updated.add(clip.copy(startSec = cursor))
                cursor += clip.durationSec
            }
        }
        _videoEditor.update { it.copy(clips = updated) }
        notify("تم حذف الفراغات ومحاذاة المسارات تلقائياً")
    }

    fun addTransitionBetweenClips() {
        addTimelineClip("video", "انتقال سينمائي", "تلاشٍ ضوئي سلس")
    }

    fun saveEditorDraft() {
        val e = _videoEditor.value
        val f = _studioForm.value
        viewModelScope.launch {
            val scenes = e.clips.filter { it.track == "video" }.mapIndexed { idx, clip ->
                StoryScene(
                    index = idx + 1,
                    title = clip.label,
                    durationSeconds = clip.durationSec,
                    narration = e.overlayText,
                    visualPrompt = clip.detail,
                    cameraMove = e.activeCameraMove,
                    sfxSuggestion = "مؤثر مدمج",
                    colorGrade = e.filterName
                )
            }
            repository.saveProject(
                title = e.title,
                mode = f.mode,
                giLevel = f.giLevel,
                styleId = f.styleId,
                resolution = e.resolution,
                aspect = e.aspect,
                durationMinutes = f.durationMinutes,
                prompt = f.prompt.ifBlank { e.overlayText },
                scenes = scenes,
                progressPercent = e.progressPercent,
                mediaUri = e.mediaUri,
                encrypt = settings.value.encryptLocalProjects
            )
            notify("تم حفظ المسودة محلياً بتشفير AES-256-GCM")
        }
    }

    fun applyEditorToSeries(series: LocalSeries) {
        val e = _videoEditor.value
        viewModelScope.launch {
            val existingCount = episodesList.value.count { it.seriesId == series.id }
            val scenes = e.clips.filter { it.track == "video" }.mapIndexed { idx, clip ->
                StoryScene(
                    index = idx + 1,
                    title = clip.label,
                    durationSeconds = clip.durationSec,
                    narration = e.overlayText,
                    visualPrompt = clip.detail,
                    cameraMove = e.activeCameraMove,
                    sfxSuggestion = "مؤثر مدمج",
                    colorGrade = e.filterName
                )
            }
            repository.addEpisode(
                seriesId = series.id,
                episodeNumber = existingCount + 1,
                title = e.title,
                summary = e.overlayText,
                scenes = scenes,
                progressPercent = 100,
                encrypt = settings.value.encryptLocalProjects
            )
            notify("تم تطبيق المشروع على سلسلة «${series.title}»")
        }
    }

    fun exportEditorFrameToMediaStore() {
        val e = _videoEditor.value
        viewModelScope.launch {
            val bitmap = mediaEngine.renderStoryboardExportBitmap(
                title = e.title,
                subtitle = e.overlayText,
                aspect = e.aspect,
                resolution = e.resolution,
                filterName = e.filterName
            )
            val uri = mediaEngine.saveBitmapToMediaStore(bitmap, e.title)
            if (uri != null) {
                _videoEditor.update { it.copy(progressPercent = 100) }
                repository.logExport(
                    title = e.title,
                    exportType = "MEDIASTORE_IMAGE",
                    details = "${e.resolution.label} • ${e.aspect.label} • ${e.filterName}",
                    outputUri = uri.toString()
                )
                notify("تم التصدير بدون علامة مائية إلى Pictures/Pixo GI عبر MediaStore")
            } else {
                notify("تعذر التصدير عبر MediaStore")
            }
        }
    }

    // Image Studio (real gemini-nano-banana-2.1)
    fun generateOrEditImage(prompt: String, aspect: AspectRatioOption, useSourceForEdit: Boolean) {
        if (prompt.isBlank()) {
            notify("أدخل وصف الصورة أو التعديل المطلوب")
            return
        }
        viewModelScope.launch {
            imageUndoStack.addLast(_imageStudioState.value)
            if (imageUndoStack.size > 10) imageUndoStack.removeFirst()
            imageRedoStack.clear()
            _imageUndoDepth.value = imageUndoStack.size
            _imageRedoDepth.value = 0
            _imageStudioState.value = ImageStudioState.Loading
            try {
                val input = if (useSourceForEdit) _sourceImageBitmap.value else null
                val bitmap = aiService.generateStudioImage(prompt, aspect, input)
                _imageStudioState.value = ImageStudioState.Success(bitmap, input)
                repository.recordActivityToday()
                notify("تم توليد/تعديل الصورة بنجاح في استوديو الصور")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "Image Studio error", e)
                _imageStudioState.value = ImageStudioState.Error(
                    "تعذر توليد الصورة: ${e.localizedMessage ?: "تأكد من تفعيل Billing/App Check لمشروع Firebase"}"
                )
            }
        }
    }

    fun undoImageStudio() {
        if (imageUndoStack.isEmpty()) return
        imageRedoStack.addLast(_imageStudioState.value)
        _imageStudioState.value = imageUndoStack.removeLast()
        _imageUndoDepth.value = imageUndoStack.size
        _imageRedoDepth.value = imageRedoStack.size
    }

    fun redoImageStudio() {
        if (imageRedoStack.isEmpty()) return
        imageUndoStack.addLast(_imageStudioState.value)
        _imageStudioState.value = imageRedoStack.removeLast()
        _imageUndoDepth.value = imageUndoStack.size
        _imageRedoDepth.value = imageRedoStack.size
    }

    fun linkStudioImageToSeries(series: LocalSeries, label: String) {
        viewModelScope.launch {
            val count = episodesList.value.count { it.seriesId == series.id }
            repository.addEpisode(
                seriesId = series.id,
                episodeNumber = count + 1,
                title = label.ifBlank { "مشهد مصور من استوديو الصور" },
                summary = "لقطة مرجعية مربوطة من استوديو الصور",
                scenes = listOf(
                    StoryScene(
                        index = 1,
                        title = label.ifBlank { "إطار مفتاحي" },
                        durationSeconds = 8,
                        narration = label,
                        visualPrompt = label,
                        cameraMove = "تقدم بطيء (Dolly In)",
                        sfxSuggestion = "شرارة ذكاء GI",
                        colorGrade = "سينمائي داكن"
                    )
                ),
                progressPercent = 75,
                encrypt = settings.value.encryptLocalProjects
            )
            notify("تم ربط اللقطة بسلسلة «${series.title}»")
        }
    }

    fun saveStudioImageToMediaStore() {
        val state = _imageStudioState.value
        if (state !is ImageStudioState.Success) {
            notify("ولّد أو عدّل صورة أولاً قبل الحفظ")
            return
        }
        viewModelScope.launch {
            val uri = mediaEngine.saveBitmapToMediaStore(state.resultBitmap, "StudioImage")
            if (uri != null) {
                repository.logExport("صورة استوديو GI", "MEDIASTORE_IMAGE", "1K • بدون علامة مائية", uri.toString())
                notify("تم حفظ الصورة في المعرض عبر MediaStore")
            } else {
                notify("تعذر حفظ الصورة")
            }
        }
    }

    fun sendStudioImageToTimeline(label: String) {
        addTimelineClip("video", label.ifBlank { "لقطة استوديو الصور" }, "محوّلة من استوديو الصور")
        navigate(AppDestination.VIDEO_EDITOR)
    }

    // Audio & SFX
    fun playSoundEffect(effect: SoundEffectItem) {
        viewModelScope.launch {
            _playingSfxId.value = effect.id
            mediaEngine.playSfx(effect)
            if (_playingSfxId.value == effect.id) {
                _playingSfxId.value = null
            }
        }
    }

    fun speakTts(text: String, profile: DialectVoiceProfile, pitch: Float, rate: Float) {
        val ok = mediaEngine.speak(text, profile, pitch, rate)
        if (!ok) {
            notify("محرك TTS غير جاهز أو اللغة غير مثبّتة على الجهاز")
        }
    }

    fun stopTts() = mediaEngine.stopSpeaking()

    // Saved Projects JSON Export/Import
    fun shareProjectJson(project: LocalProject) {
        viewModelScope.launch {
            val json = repository.exportProjectToJson(project)
            val result = mediaEngine.shareJsonFile(project.title, json)
            result.onSuccess {
                repository.logExport(project.title, "PROJECT_JSON", "ملف مشروع محلي .json", it.name)
                notify("تم تجهيز ملف ${it.name} للمشاركة")
            }.onFailure {
                notify("تعذر مشاركة ملف المشروع")
            }
        }
    }

    fun importProjectJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        BufferedReader(InputStreamReader(stream)).readText()
                    }
                }.getOrNull()
            }
            if (!text.isNullOrBlank()) {
                runCatching {
                    repository.importProjectFromJson(text, settings.value.encryptLocalProjects)
                }.onSuccess {
                    notify("تم استيراد المشروع .json وتشفيره محلياً بنجاح")
                }.onFailure {
                    notify("صيغة ملف JSON غير متوافقة")
                }
            } else {
                notify("تعذر قراءة ملف JSON")
            }
        }
    }

    fun clearExportHistory() {
        viewModelScope.launch {
            repository.clearExportHistory()
            notify("تم مسح سجل التصدير المحلي")
        }
    }

    // Distribution: Share real Pixo_GI.apk
    fun sharePixoGiApk() {
        viewModelScope.launch {
            mediaEngine.sharePixoGiApk()
                .onSuccess {
                    repository.logExport("Pixo_GI.apk", "APK_SHARE", "حزمة تثبيت v1.0 • SHA-256: ${_apkSha256.value.take(16)}...")
                    notify("تم تجهيز حزمة Pixo_GI.apk للمشاركة المحلية")
                }
                .onFailure {
                    notify("تعذر مشاركة حزمة APK: ${it.localizedMessage}")
                }
        }
    }

    // Settings
    fun setTheme(themeId: PixoThemeId) = viewModelScope.launch { settingsStore.setTheme(themeId) }
    fun setUseCairoBody(value: Boolean) = viewModelScope.launch { settingsStore.setUseCairoBody(value) }
    fun setFontScale(scale: Float) = viewModelScope.launch { settingsStore.setFontScale(scale) }
    fun setEncryptLocal(enabled: Boolean) = viewModelScope.launch { settingsStore.setEncryptLocal(enabled) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { settingsStore.setNotificationsEnabled(enabled) }
    fun setDownloadUrl(url: String) = viewModelScope.launch {
        settingsStore.setDirectDownloadUrl(url)
        notify("تم حفظ رابط التحميل المباشر")
    }

    override fun onCleared() {
        super.onCleared()
        mediaEngine.shutdown()
    }
}
