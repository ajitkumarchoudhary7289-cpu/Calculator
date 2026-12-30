package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.ThemeCatalog
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calculator_pro_max_prefs"
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentTheme: AppThemePreset = ThemeCatalog.defaultTheme,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val useDegrees: Boolean = true,
    val currencySymbol: String = "₹",
    val pinnedTools: Set<String> = setOf("emi", "scientific", "gst", "converter")
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val USE_DEGREES = booleanPreferencesKey("use_degrees")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val PINNED_TOOLS = stringSetPreferencesKey("pinned_tools")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.DARK)
            } ?: ThemeMode.DARK

            val accentTheme = ThemeCatalog.fromId(prefs[Keys.ACCENT_THEME])

            UserSettings(
                themeMode = themeMode,
                accentTheme = accentTheme,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                useDegrees = prefs[Keys.USE_DEGREES] ?: true,
                currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "₹",
                pinnedTools = prefs[Keys.PINNED_TOOLS]
                    ?: setOf("emi", "scientific", "gst", "converter")
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentTheme(theme: AppThemePreset) {
        context.dataStore.edit { it[Keys.ACCENT_THEME] = theme.id }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setUseDegrees(useDegrees: Boolean) {
        context.dataStore.edit { it[Keys.USE_DEGREES] = useDegrees }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.dataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
    }

    suspend fun togglePinnedTool(toolId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.PINNED_TOOLS]
                ?: setOf("emi", "scientific", "gst", "converter")).toMutableSet()
            if (!current.add(toolId)) {
                current.remove(toolId)
            }
            prefs[Keys.PINNED_TOOLS] = current
        }
    }
}
