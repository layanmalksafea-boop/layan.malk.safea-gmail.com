package com.example.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.AspectRatioOption
import com.example.data.DialectVoiceProfile
import com.example.data.ResolutionOption
import com.example.data.SoundEffectItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class PixoMediaEngine(private val context: Context) : TextToSpeech.OnInitListener {
    private val tag = "PixoMediaEngine"
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }.onFailure {
            Log.e(tag, "TTS init error", it)
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, profile: DialectVoiceProfile, customPitch: Float? = null, customRate: Float? = null): Boolean {
        if (!ttsReady || tts == null || text.isBlank()) return false
        return runCatching {
            val locale = Locale.forLanguageTag(profile.localeTag)
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.forLanguageTag(if (profile.localeTag.startsWith("ar")) "ar" else "en-US"))
            }
            tts?.setPitch((customPitch ?: profile.pitch).coerceIn(0.5f, 1.8f))
            tts?.setSpeechRate((customRate ?: profile.rate).coerceIn(0.5f, 1.8f))
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pixo_tts_${System.currentTimeMillis()}")
            true
        }.getOrElse {
            Log.e(tag, "TTS speak failed", it)
            false
        }
    }

    fun stopSpeaking() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // Real procedural AudioTrack playback for all 31 sound effects
    suspend fun playSfx(effect: SoundEffectItem) = withContext(Dispatchers.IO) {
        runCatching {
            val sampleRate = 22050
            val numSamples = ((effect.durationMs / 1000.0) * sampleRate).toInt().coerceIn(2205, sampleRate * 2)
            val buffer = ShortArray(numSamples)
            var phase = 0.0
            val rng = Random(effect.id.hashCode())

            for (i in 0 until numSamples) {
                val t = i.toDouble() / numSamples
                val env = when {
                    t < 0.06 -> t / 0.06
                    else -> (1.0 - (t - 0.06) / 0.94).coerceAtLeast(0.0)
                }
                val freq = effect.freqStartHz + (effect.freqEndHz - effect.freqStartHz) * t
                phase += (2.0 * PI * freq) / sampleRate

                val raw = when (effect.waveform) {
                    "noise" -> (rng.nextDouble() * 2.0 - 1.0) * 0.55 * (0.4 + 0.6 * sin(phase * 0.15))
                    "pulse" -> if (sin(2.0 * PI * 4.5 * t) > 0.25) sin(phase) * 0.9 else sin(phase) * 0.08
                    "chord" -> (sin(phase) + 0.55 * sin(phase * 1.25) + 0.35 * sin(phase * 1.5)) / 1.9
                    "sweep" -> sin(phase) * (0.65 + 0.35 * sin(phase * 0.5))
                    else -> sin(phase)
                }
                buffer[i] = (raw * env * Short.MAX_VALUE * 0.72).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            Thread.sleep(effect.durationMs.toLong().coerceAtMost(2000L) + 100L)
            audioTrack.stop()
            audioTrack.release()
        }.onFailure {
            Log.e(tag, "SFX playback error for ${effect.id}", it)
        }
    }

    // Export generated or edited Bitmap to MediaStore (no broad storage permission on API 29+)
    suspend fun saveBitmapToMediaStore(bitmap: Bitmap, fileTitle: String): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = fileTitle.replace(Regex("[^a-zA-Z0-9_\\-\u0600-\u06FF]"), "_").take(40)
            val fileName = "PixoGI_${safeName}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Pixo GI")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext null
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        }.onFailure {
            Log.e(tag, "MediaStore image export failed", it)
        }.getOrNull()
    }

    // Renders a clean watermark-free storyboard/video frame card for MediaStore export
    fun renderStoryboardExportBitmap(
        title: String,
        subtitle: String,
        aspect: AspectRatioOption,
        resolution: ResolutionOption,
        filterName: String
    ): Bitmap {
        val w = 1080
        val h = (w / aspect.ratioValue).toInt().coerceIn(540, 1920)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#0B0F1A"), Color.parseColor("#1C2D52"), Color.parseColor("#3B2063")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#60A5FA")
            alpha = 140
        }
        canvas.drawRoundRect(36f, 36f, w - 36f, h - 36f, 32f, 32f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 32f
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(title.take(36), w / 2f, h * 0.42f, titlePaint)
        canvas.drawText(subtitle.take(60), w / 2f, h * 0.54f, bodyPaint)
        canvas.drawText("${resolution.label}  •  ${aspect.label}  •  $filterName", w / 2f, h * 0.66f, metaPaint)
        return bitmap
    }

    // Read real installed APK SHA-256 fingerprint for Settings > Distribution verification
    suspend fun computeInstalledApkSha256(): Pair<String, Long> = withContext(Dispatchers.IO) {
        runCatching {
            val apkPath = context.applicationInfo.sourceDir
            val file = File(apkPath)
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { fis ->
                val buf = ByteArray(16 * 1024)
                var read = fis.read(buf)
                while (read != -1) {
                    digest.update(buf, 0, read)
                    read = fis.read(buf)
                }
            }
            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            hex to file.length()
        }.getOrElse {
            "تعذر حساب البصمة على هذا الجهاز" to 0L
        }
    }

    // Copies the real installed APK to cache/exports/Pixo_GI.apk and shares via FileProvider
    suspend fun sharePixoGiApk(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val srcFile = File(context.applicationInfo.sourceDir)
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val destFile = File(exportsDir, "Pixo_GI.apk")
            srcFile.copyTo(destFile, overwrite = true)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Pixo_GI.apk — v1.0")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "مشاركة حزمة Pixo_GI.apk").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    // Share exported JSON project file via FileProvider
    suspend fun shareJsonFile(title: String, jsonContent: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safe = title.replace(Regex("[^a-zA-Z0-9_\\-\u0600-\u06FF]"), "_").take(32)
            val file = File(exportsDir, "PixoGI_${safe}.json")
            FileOutputStream(file).use { it.write(jsonContent.toByteArray(Charsets.UTF_8)) }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "مشاركة ملف المشروع .json").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            file
        }
    }
}
