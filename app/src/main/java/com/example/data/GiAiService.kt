package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GiAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class GeneratedVideoPlan(
    val title: String,
    val logline: String,
    val pacingNote: String,
    val audioMixNote: String,
    val scenes: List<StoryScene>
)

data class GeneratedCharacterDraft(
    val name: String,
    val categoryAge: String,
    val appearance: String,
    val outfitGear: String,
    val voiceToneDialect: String,
    val bodyLanguage: String,
    val roleSummary: String
)

data class GeneratedDocumentaryDraft(
    val title: String,
    val intro: String,
    val chapters: List<String>,
    val archivalSuggestions: List<String>,
    val outro: String,
    val subtitleLines: List<String>
)

class GiAiService {

    private val videoPlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic cinematic title for the video project"),
            "logline" to Schema.string(description = "Concise one-sentence Arabic summary"),
            "pacingNote" to Schema.string(description = "Editing pacing instruction in Arabic"),
            "audioMixNote" to Schema.string(description = "Audio mixing & soundtrack direction in Arabic"),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "index" to Schema.integer(description = "1-based scene number"),
                        "title" to Schema.string(description = "Short Arabic scene title"),
                        "durationSeconds" to Schema.integer(description = "Scene duration in seconds"),
                        "narration" to Schema.string(description = "Voiceover or dialogue in Arabic"),
                        "visualPrompt" to Schema.string(description = "Detailed visual direction in Arabic"),
                        "cameraMove" to Schema.string(description = "Camera movement name"),
                        "sfxSuggestion" to Schema.string(description = "Recommended sound effect in Arabic"),
                        "colorGrade" to Schema.string(description = "Color grading / filter look in Arabic")
                    )
                ),
                description = "Sequential list of 4 to 6 cinematic scenes"
            )
        )
    )

    private val characterSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Arabic character name"),
            "categoryAge" to Schema.string(description = "Category and age in Arabic"),
            "appearance" to Schema.string(description = "Facial features and look in Arabic"),
            "outfitGear" to Schema.string(description = "Clothing and gear in Arabic"),
            "voiceToneDialect" to Schema.string(description = "Voice tone and Arabic dialect"),
            "bodyLanguage" to Schema.string(description = "Body language and movement style in Arabic"),
            "roleSummary" to Schema.string(description = "Short dramatic role description in Arabic")
        )
    )

    private val documentarySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Arabic documentary title"),
            "intro" to Schema.string(description = "Calm documentary introduction voiceover in Arabic"),
            "chapters" to Schema.array(items = Schema.string(), description = "3 to 5 documentary chapters with summary"),
            "archivalSuggestions" to Schema.array(items = Schema.string(), description = "3 to 5 archival shot ideas in Arabic"),
            "outro" to Schema.string(description = "Reflective closing commentary in Arabic"),
            "subtitleLines" to Schema.array(items = Schema.string(), description = "Time-synced subtitle captions in Arabic")
        )
    )

    private fun structuredConfig(schema: Schema, level: ThinkingLevel, maxTokens: Int = 8192) =
        generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }

    private fun modelPairFor(
        giLevel: GiLevel,
        schema: Schema,
        maxTokens: Int = 8192
    ): Pair<GenerativeModel, GenerativeModel> {
        val fallback = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(schema, ThinkingLevel.MINIMAL, maxTokens)
        )
        val primary = when (giLevel) {
            GiLevel.ULTRA -> Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = structuredConfig(schema, ThinkingLevel.MEDIUM, maxTokens)
            )
            GiLevel.PRO -> Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = structuredConfig(schema, ThinkingLevel.LOW, maxTokens)
            )
            GiLevel.FAST -> fallback
        }
        return primary to fallback
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        if (primary === fallback) {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary GI model timed out; switching to GI Fast fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary GI model transient failure; switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        onProgress: ((String) -> Unit)? = null
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onProgress?.invoke(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun generateVideoPlan(
        promptText: String,
        mode: ProductionMode,
        giLevel: GiLevel,
        style: GlobalProductionStyle,
        resolution: ResolutionOption,
        aspect: AspectRatioOption,
        durationMinutes: Int,
        characterBibleContext: String = "",
        onChunk: ((Int) -> Unit)? = null
    ): GeneratedVideoPlan {
        val (primary, fallback) = modelPairFor(giLevel, videoPlanSchema, maxTokens = 8192)
        val systemPrompt = """
            أنت المخرج الذكي «جي آي» (GI) داخل تطبيق Pixo GI لإنتاج الفيديو والسينما محلياً.
            صمم خطة إنتاج كاملة باللغة العربية الفصحى الواضحة والسلسة بناءً على نص المستخدم:
            - الفكرة / النص: $promptText
            - وضع الإنتاج: ${mode.labelAr}
            - أسلوب الإخراج العالمي: ${style.titleAr} (${style.descriptionAr}) — بدون ذكر أي علامات تجارية خارجية
            - الدقة: ${resolution.label} | الأبعاد: ${aspect.label} | المدة المستهدفة: $durationMinutes دقيقة
            - الإيقاع المقترح: ${style.pacingLabel} | المزج الصوتي: ${style.audioMixLabel}
            ${if (characterBibleContext.isNotBlank()) "- شخصيات ثابتة (Character Bible): $characterBibleContext" else ""}
            أنشئ 4 إلى 6 مشاهد متتابعة متكاملة مع زوايا وحركات كاميرا متنوعة ومؤثرات صوتية وتدرج لوني مناسب.
        """.trimIndent()

        var receivedChars = 0
        val rawJson = streamJson(primary, fallback, systemPrompt) { partial ->
            receivedChars = partial.length
            onChunk?.invoke(receivedChars)
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("أعاد محرك GI استجابة فارغة.")
        }

        val root = JSONObject(rawJson)
        val scenesArr = root.optJSONArray("scenes") ?: JSONArray()
        val scenes = (0 until scenesArr.length()).map { i ->
            val o = scenesArr.getJSONObject(i)
            StoryScene(
                index = o.optInt("index", i + 1),
                title = o.optString("title", "المشهد ${i + 1}"),
                durationSeconds = o.optInt("durationSeconds", 15).coerceAtLeast(3),
                narration = o.optString("narration", ""),
                visualPrompt = o.optString("visualPrompt", ""),
                cameraMove = o.optString("cameraMove", "تقدم بطيء (Dolly In)"),
                sfxSuggestion = o.optString("sfxSuggestion", "ضربة سينمائية عميقة"),
                colorGrade = o.optString("colorGrade", style.filterName)
            )
        }
        return GeneratedVideoPlan(
            title = root.optString("title", "مشروع Pixo GI جديد"),
            logline = root.optString("logline", ""),
            pacingNote = root.optString("pacingNote", style.pacingLabel),
            audioMixNote = root.optString("audioMixNote", style.audioMixLabel),
            scenes = scenes
        )
    }

    suspend fun generateCharacter(
        description: String,
        guided: Boolean,
        categoryAge: String,
        appearance: String,
        outfit: String,
        dialect: String,
        bodyLanguage: String,
        giLevel: GiLevel
    ): GeneratedCharacterDraft {
        val (primary, fallback) = modelPairFor(giLevel, characterSchema, maxTokens = 4096)
        val prompt = if (guided) {
            """
            صمم ملف شخصية سينمائية متكامل (Character Bible) باللغة العربية لـ Pixo GI:
            - الفكرة الإضافية: $description
            - الفئة والعمر: $categoryAge
            - المظهر والملامح: $appearance
            - الزي والمعدات: $outfit
            - نبرة الصوت واللهجة: $dialect
            - لغة الجسد: $bodyLanguage
            """.trimIndent()
        } else {
            """
            ابتكر شخصية سينمائية عربية أصيلة ومتكاملة (Character Bible) لـ Pixo GI انطلاقاً من الوصف الحر التالي:
            $description
            """.trimIndent()
        }

        val rawJson = streamJson(primary, fallback, prompt)
        val root = JSONObject(rawJson)
        return GeneratedCharacterDraft(
            name = root.optString("name", "شخصية جديدة"),
            categoryAge = root.optString("categoryAge", categoryAge.ifBlank { "شاب • 28 سنة" }),
            appearance = root.optString("appearance", appearance),
            outfitGear = root.optString("outfitGear", outfit),
            voiceToneDialect = root.optString("voiceToneDialect", dialect),
            bodyLanguage = root.optString("bodyLanguage", bodyLanguage),
            roleSummary = root.optString("roleSummary", "شخصية رئيسية في المشروع")
        )
    }

    suspend fun generateDocumentary(
        topic: String,
        chaptersCount: Int,
        giLevel: GiLevel
    ): GeneratedDocumentaryDraft {
        val (primary, fallback) = modelPairFor(giLevel, documentarySchema, maxTokens = 6144)
        val prompt = """
            أنت مخرج أفلام وثائقية رصينة في استوديو Pixo GI.
            أنشئ هيكلاً وثائقياً متكاملاً باللغة العربية الفصحى الرصينة حول الموضوع التالي: "$topic"
            يتضمن: مقدمة مشوقة، $chaptersCount فصول/محاور، اقتراحات لقطات أرشيفية، خاتمة تأملية، وسطور ترجمة متزامنة.
        """.trimIndent()
        val rawJson = streamJson(primary, fallback, prompt)
        val root = JSONObject(rawJson)
        return GeneratedDocumentaryDraft(
            title = root.optString("title", topic),
            intro = root.optString("intro", ""),
            chapters = root.optJSONArray("chapters").toStringList(),
            archivalSuggestions = root.optJSONArray("archivalSuggestions").toStringList(),
            outro = root.optString("outro", ""),
            subtitleLines = root.optJSONArray("subtitleLines").toStringList()
        )
    }

    suspend fun redirectSceneText(
        currentScenePrompt: String,
        userInstruction: String,
        giLevel: GiLevel
    ): String {
        val model = Firebase.ai.generativeModel(
            modelName = if (giLevel == GiLevel.FAST) "gemini-3.5-flash-lite" else "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = if (giLevel == GiLevel.FAST) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
                }
            }
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
        val prompt = """
            أنت مساعد إعادة إخراج في محرر فيديو Pixo GI.
            المشهد الحالي: $currentScenePrompt
            تعديل المستخدم المطلوب: $userInstruction
            أعد كتابة توجيه المشهد وحركة الكاميرا والإضاءة والصوت بإيجاز سينمائي بالعربية (3 إلى 5 أسطر واضحة بدون markdown).
        """.trimIndent()
        return runWithFallback(model, fallback) { m ->
            val sb = StringBuilder()
            m.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString().trim()
        }
    }

    suspend fun enhancePrompt(
        rawPrompt: String,
        mode: ProductionMode,
        style: GlobalProductionStyle,
        giLevel: GiLevel
    ): String {
        val model = Firebase.ai.generativeModel(
            modelName = if (giLevel == GiLevel.FAST) "gemini-3.5-flash-lite" else "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = if (giLevel == GiLevel.FAST) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
                }
            }
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            }
        )
        val instruction = """
            أنت خبير هندسة أوامر سينمائية في استوديو Pixo GI.
            حسّن الوصف التالي ليصبح برومبت إخراجي سينمائي غني بالتفاصيل (الزاوية، الإضاءة، حركة الكاميرا، الإحساس البصري، والصوت) بفقرة عربية واحدة سلسة ومكثفة بدون عناوين أو markdown:
            - النص الأصلي: $rawPrompt
            - نوع الإنتاج: ${mode.labelAr}
            - أسلوب الإخراج: ${style.titleAr} (${style.filterName})
        """.trimIndent()
        return runWithFallback(model, fallback) { m ->
            val sb = StringBuilder()
            m.generateContentStream(instruction).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString().trim()
        }
    }

    // Real runtime image generation & editing via gemini-nano-banana-2.1
    private fun imageModelFor(aspect: AspectRatioOption): GenerativeModel {
        val mappedAspect = when (aspect) {
            AspectRatioOption.PORTRAIT_9_16 -> AspectRatio.PORTRAIT_9x16
            AspectRatioOption.LANDSCAPE_16_9 -> AspectRatio.LANDSCAPE_16x9
            AspectRatioOption.SQUARE_1_1 -> AspectRatio.SQUARE_1x1
            AspectRatioOption.CINEMA_21_9 -> AspectRatio.LANDSCAPE_21x9
        }
        return Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(mappedAspect)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
    }

    suspend fun generateStudioImage(
        prompt: String,
        aspect: AspectRatioOption,
        sourceBitmap: Bitmap? = null
    ): Bitmap {
        val model = imageModelFor(aspect)
        val response = withTimeout(IMAGE_TIMEOUT_MS) {
            if (sourceBitmap != null) {
                model.generateContent(
                    content {
                        image(sourceBitmap)
                        text(prompt)
                    }
                )
            } else {
                model.generateContent(prompt)
            }
        }
        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        return imagePart?.image
            ?: throw IllegalStateException("لم يُرجع نموذج توليد الصور أي صورة.")
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
    }
}
