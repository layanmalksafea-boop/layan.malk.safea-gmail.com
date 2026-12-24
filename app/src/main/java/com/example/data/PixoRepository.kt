package com.example.data

import com.example.security.LocalCryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class LocalProject(
    val id: Long,
    val title: String,
    val mode: ProductionMode,
    val giLevel: GiLevel,
    val styleId: String,
    val resolution: ResolutionOption,
    val aspect: AspectRatioOption,
    val durationMinutes: Int,
    val prompt: String,
    val scenes: List<StoryScene>,
    val progressPercent: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val mediaUri: String?
)

data class LocalSeries(
    val id: Long,
    val title: String,
    val seasonTitle: String,
    val plannedEpisodes: Int,
    val styleId: String,
    val pinnedCharacterIds: List<String>,
    val bibleSummary: String,
    val createdAt: Long
)

data class LocalEpisode(
    val id: Long,
    val seriesId: Long,
    val episodeNumber: Int,
    val title: String,
    val summary: String,
    val scenes: List<StoryScene>,
    val progressPercent: Int,
    val updatedAt: Long
)

class PixoRepository(private val db: PixoDatabase) {
    private val dayLabels = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

    val projects: Flow<List<LocalProject>> = db.projectDao().observeAll().map { rows ->
        rows.map { row ->
            LocalProject(
                id = row.id,
                title = row.title,
                mode = runCatching { ProductionMode.valueOf(row.modeName) }.getOrDefault(ProductionMode.FREE_VIDEO),
                giLevel = runCatching { GiLevel.valueOf(row.giLevelName) }.getOrDefault(GiLevel.PRO),
                styleId = row.styleId,
                resolution = runCatching { ResolutionOption.valueOf(row.resolutionName) }.getOrDefault(ResolutionOption.P1080),
                aspect = runCatching { AspectRatioOption.valueOf(row.aspectName) }.getOrDefault(AspectRatioOption.LANDSCAPE_16_9),
                durationMinutes = row.durationMinutes,
                prompt = LocalCryptoManager.decrypt(row.encryptedPrompt),
                scenes = decodeScenes(LocalCryptoManager.decrypt(row.encryptedScriptJson)),
                progressPercent = row.progressPercent,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
                mediaUri = row.mediaUri
            )
        }
    }

    val series: Flow<List<LocalSeries>> = db.seriesDao().observeAllSeries().map { rows ->
        rows.map { row ->
            LocalSeries(
                id = row.id,
                title = row.title,
                seasonTitle = row.seasonTitle,
                plannedEpisodes = row.plannedEpisodes,
                styleId = row.styleId,
                pinnedCharacterIds = row.pinnedCharacterIdsCsv.split(",").filter { it.isNotBlank() },
                bibleSummary = LocalCryptoManager.decrypt(row.encryptedBible),
                createdAt = row.createdAt
            )
        }
    }

    val episodes: Flow<List<LocalEpisode>> = db.seriesDao().observeAllEpisodes().map { rows ->
        rows.map { row ->
            LocalEpisode(
                id = row.id,
                seriesId = row.seriesId,
                episodeNumber = row.episodeNumber,
                title = row.title,
                summary = LocalCryptoManager.decrypt(row.encryptedSummary),
                scenes = decodeScenes(LocalCryptoManager.decrypt(row.encryptedScriptJson)),
                progressPercent = row.progressPercent,
                updatedAt = row.updatedAt
            )
        }
    }

    val customCharacters: Flow<List<CharacterEntity>> = db.characterDao().observeAll()
    val customTemplates: Flow<List<TemplateEntity>> = db.templateDao().observeAll()
    val exportHistory: Flow<List<ExportHistoryEntity>> = db.exportHistoryDao().observeAll()
    val weeklyActivity: Flow<List<WeeklyActivityEntity>> = db.weeklyActivityDao().observeAll()

    suspend fun ensureSeeded() {
        val currentWeek = db.weeklyActivityDao().observeAll().first()
        if (currentWeek.isEmpty()) {
            val seeds = dayLabels.mapIndexed { idx, label ->
                WeeklyActivityEntity(
                    dayIndex = idx,
                    dayLabelAr = label,
                    completedCount = when (idx) {
                        0, 1, 2, 3, 4 -> 1
                        else -> 0
                    }
                )
            }
            db.weeklyActivityDao().upsertAll(seeds)
        }
    }

    suspend fun saveProject(
        title: String,
        mode: ProductionMode,
        giLevel: GiLevel,
        styleId: String,
        resolution: ResolutionOption,
        aspect: AspectRatioOption,
        durationMinutes: Int,
        prompt: String,
        scenes: List<StoryScene>,
        progressPercent: Int,
        mediaUri: String? = null,
        encrypt: Boolean = true
    ): Long {
        val scriptJson = encodeScenes(scenes)
        val storedPrompt = if (encrypt) LocalCryptoManager.encrypt(prompt) else prompt
        val storedScript = if (encrypt) LocalCryptoManager.encrypt(scriptJson) else scriptJson
        val id = db.projectDao().insert(
            ProjectEntity(
                title = title.ifBlank { "مشروع Pixo GI جديد" },
                modeName = mode.name,
                giLevelName = giLevel.name,
                styleId = styleId,
                resolutionName = resolution.name,
                aspectName = aspect.name,
                durationMinutes = durationMinutes.coerceIn(1, 15),
                encryptedPrompt = storedPrompt,
                encryptedScriptJson = storedScript,
                progressPercent = progressPercent.coerceIn(0, 100),
                mediaUri = mediaUri
            )
        )
        recordActivityToday()
        return id
    }

    suspend fun updateProjectProgress(projectId: Long, progressPercent: Int, scenes: List<StoryScene>, encrypt: Boolean = true) {
        val raw = encodeScenes(scenes)
        val stored = if (encrypt) LocalCryptoManager.encrypt(raw) else raw
        db.projectDao().updateProgressAndScript(projectId, progressPercent.coerceIn(0, 100), stored, System.currentTimeMillis())
    }

    suspend fun deleteProject(projectId: Long) {
        db.projectDao().deleteById(projectId)
    }

    suspend fun createSeries(
        title: String,
        seasonTitle: String,
        plannedEpisodes: Int,
        styleId: String,
        pinnedCharacterIds: List<String>,
        bibleSummary: String,
        encrypt: Boolean = true
    ): Long {
        return db.seriesDao().insertSeries(
            SeriesEntity(
                title = title.trim(),
                seasonTitle = seasonTitle.trim().ifBlank { "الموسم الأول" },
                plannedEpisodes = plannedEpisodes.coerceIn(1, 50),
                styleId = styleId,
                pinnedCharacterIdsCsv = pinnedCharacterIds.joinToString(","),
                encryptedBible = if (encrypt) LocalCryptoManager.encrypt(bibleSummary) else bibleSummary
            )
        )
    }

    suspend fun addEpisode(
        seriesId: Long,
        episodeNumber: Int,
        title: String,
        summary: String,
        scenes: List<StoryScene>,
        progressPercent: Int = 50,
        encrypt: Boolean = true
    ): Long {
        val scriptJson = encodeScenes(scenes)
        val id = db.seriesDao().insertEpisode(
            EpisodeEntity(
                seriesId = seriesId,
                episodeNumber = episodeNumber,
                title = title,
                encryptedSummary = if (encrypt) LocalCryptoManager.encrypt(summary) else summary,
                encryptedScriptJson = if (encrypt) LocalCryptoManager.encrypt(scriptJson) else scriptJson,
                progressPercent = progressPercent
            )
        )
        recordActivityToday()
        return id
    }

    suspend fun deleteSeries(seriesId: Long) {
        db.seriesDao().deleteEpisodesForSeries(seriesId)
        db.seriesDao().deleteSeries(seriesId)
    }

    suspend fun saveCustomCharacter(preset: CharacterPreset): Long {
        return db.characterDao().insert(
            CharacterEntity(
                name = preset.name,
                categoryAge = preset.categoryAge,
                appearance = preset.appearance,
                outfitGear = preset.outfitGear,
                voiceToneDialect = preset.voiceToneDialect,
                bodyLanguage = preset.bodyLanguage,
                roleSummary = preset.roleSummary,
                accentHex = 0xFF3B82F6L
            )
        )
    }

    suspend fun deleteCustomCharacter(id: Long) = db.characterDao().deleteById(id)

    suspend fun saveCustomTemplate(template: TemplatePreset): Long {
        return db.templateDao().insert(
            TemplateEntity(
                title = template.title,
                category = template.category,
                description = template.description,
                defaultPrompt = template.defaultPrompt,
                durationMinutes = template.durationMinutes.coerceIn(1, 15),
                aspectName = template.aspect.name,
                styleId = template.styleId,
                resolutionName = template.resolution.name
            )
        )
    }

    suspend fun deleteCustomTemplate(id: Long) = db.templateDao().deleteById(id)

    suspend fun logExport(title: String, exportType: String, details: String, outputUri: String? = null) {
        db.exportHistoryDao().insert(
            ExportHistoryEntity(
                title = title,
                exportType = exportType,
                details = details,
                outputUri = outputUri
            )
        )
        recordActivityToday()
    }

    suspend fun clearExportHistory() = db.exportHistoryDao().clearAll()

    suspend fun recordActivityToday() {
        val cal = Calendar.getInstance()
        val dayIndex = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        db.weeklyActivityDao().incrementDay(dayIndex, System.currentTimeMillis())
    }

    fun exportProjectToJson(project: LocalProject): String {
        val root = JSONObject()
        root.put("app", "Pixo GI")
        root.put("schemaVersion", 1)
        root.put("title", project.title)
        root.put("mode", project.mode.name)
        root.put("giLevel", project.giLevel.name)
        root.put("styleId", project.styleId)
        root.put("resolution", project.resolution.name)
        root.put("aspect", project.aspect.name)
        root.put("durationMinutes", project.durationMinutes)
        root.put("prompt", project.prompt)
        root.put("progressPercent", project.progressPercent)
        root.put("scenes", JSONArray(encodeScenes(project.scenes)))
        return root.toString(2)
    }

    suspend fun importProjectFromJson(jsonText: String, encrypt: Boolean = true): Long {
        val root = JSONObject(jsonText)
        val scenesArray = root.optJSONArray("scenes") ?: JSONArray()
        val scenes = decodeScenes(scenesArray.toString())
        return saveProject(
            title = root.optString("title", "مشروع مستورد"),
            mode = runCatching { ProductionMode.valueOf(root.optString("mode")) }.getOrDefault(ProductionMode.FREE_VIDEO),
            giLevel = runCatching { GiLevel.valueOf(root.optString("giLevel")) }.getOrDefault(GiLevel.PRO),
            styleId = root.optString("styleId", PixoCatalog.productionStyles.first().id),
            resolution = runCatching { ResolutionOption.valueOf(root.optString("resolution")) }.getOrDefault(ResolutionOption.P1080),
            aspect = runCatching { AspectRatioOption.valueOf(root.optString("aspect")) }.getOrDefault(AspectRatioOption.LANDSCAPE_16_9),
            durationMinutes = root.optInt("durationMinutes", 2),
            prompt = root.optString("prompt", ""),
            scenes = scenes,
            progressPercent = root.optInt("progressPercent", 50),
            encrypt = encrypt
        )
    }

    companion object {
        fun encodeScenes(scenes: List<StoryScene>): String {
            val arr = JSONArray()
            scenes.forEach { scene ->
                val obj = JSONObject()
                obj.put("index", scene.index)
                obj.put("title", scene.title)
                obj.put("durationSeconds", scene.durationSeconds)
                obj.put("narration", scene.narration)
                obj.put("visualPrompt", scene.visualPrompt)
                obj.put("cameraMove", scene.cameraMove)
                obj.put("sfxSuggestion", scene.sfxSuggestion)
                obj.put("colorGrade", scene.colorGrade)
                arr.put(obj)
            }
            return arr.toString()
        }

        fun decodeScenes(raw: String): List<StoryScene> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    StoryScene(
                        index = o.optInt("index", i + 1),
                        title = o.optString("title", "المشهد ${i + 1}"),
                        durationSeconds = o.optInt("durationSeconds", 15),
                        narration = o.optString("narration", ""),
                        visualPrompt = o.optString("visualPrompt", ""),
                        cameraMove = o.optString("cameraMove", "تقدم بطيء (Dolly In)"),
                        sfxSuggestion = o.optString("sfxSuggestion", "ضربة سينمائية عميقة"),
                        colorGrade = o.optString("colorGrade", "تباين سينمائي")
                    )
                }
            }.getOrDefault(emptyList())
        }
    }
}
