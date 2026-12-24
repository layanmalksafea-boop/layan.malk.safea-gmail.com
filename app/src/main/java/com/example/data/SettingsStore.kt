package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.PixoThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pixoPrefs by preferencesDataStore(name = "pixo_gi_settings")

data class PixoSettings(
    val themeId: PixoThemeId = PixoThemeId.CINEMATIC_NIGHT,
    val useCairoForBody: Boolean = false,
    val fontScale: Float = 1.0f,
    val encryptLocalProjects: Boolean = true,
    val localNotificationsEnabled: Boolean = true,
    val directDownloadUrl: String = DEFAULT_DIRECT_DOWNLOAD_URL
)

const val DEFAULT_GITHUB_OWNER = "layanmalksafea-boop"
const val DEFAULT_GITHUB_REPO = "Pixo.gi"
const val DEFAULT_DIRECT_DOWNLOAD_URL =
    "https://github.com/$DEFAULT_GITHUB_OWNER/$DEFAULT_GITHUB_REPO/releases/latest/download/Pixo_GI.apk"

class SettingsStore(private val context: Context) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val USE_CAIRO_BODY = booleanPreferencesKey("use_cairo_body")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ENCRYPT_LOCAL = booleanPreferencesKey("encrypt_local")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val DOWNLOAD_URL = stringPreferencesKey("direct_download_url")
    }

    val settingsFlow: Flow<PixoSettings> = context.pixoPrefs.data.map { prefs ->
        PixoSettings(
            themeId = PixoThemeId.fromKey(prefs[Keys.THEME_ID]),
            useCairoForBody = prefs[Keys.USE_CAIRO_BODY] ?: false,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            encryptLocalProjects = prefs[Keys.ENCRYPT_LOCAL] ?: true,
            localNotificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            directDownloadUrl = prefs[Keys.DOWNLOAD_URL]
                ?.takeIf { it.isNotBlank() && !it.contains("/OWNER/") }
                ?: DEFAULT_DIRECT_DOWNLOAD_URL
        )
    }

    suspend fun setTheme(themeId: PixoThemeId) {
        context.pixoPrefs.edit { it[Keys.THEME_ID] = themeId.name }
    }

    suspend fun setUseCairoBody(useCairo: Boolean) {
        context.pixoPrefs.edit { it[Keys.USE_CAIRO_BODY] = useCairo }
    }

    suspend fun setFontScale(scale: Float) {
        context.pixoPrefs.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun setEncryptLocal(enabled: Boolean) {
        context.pixoPrefs.edit { it[Keys.ENCRYPT_LOCAL] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.pixoPrefs.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setDirectDownloadUrl(url: String) {
        context.pixoPrefs.edit { it[Keys.DOWNLOAD_URL] = url.trim() }
    }
}
