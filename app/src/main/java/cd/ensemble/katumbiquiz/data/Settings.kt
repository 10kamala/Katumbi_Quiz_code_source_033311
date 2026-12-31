package cd.ensemble.katumbiquiz.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) { SYSTEM("Système"), LIGHT("Clair"), DARK("Sombre") }

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val textScale: Float = 1f,
    val sounds: Boolean = true,
    val vibration: Boolean = true,
    val unlockAll: Boolean = false,
    /** Highest level unlocked by playing (FACILE at first). */
    val unlocked: Level = Level.FACILE,
    /** Date (yyyyMMdd) of the last completed daily challenge, and its score. */
    val dailyDoneDate: Int = 0,
    val dailyScore: Int = 0,
) {
    fun isUnlocked(level: Level) = unlockAll || level.ordinal <= unlocked.ordinal
}

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private object K {
        val theme = stringPreferencesKey("theme")
        val textScale = floatPreferencesKey("text_scale")
        val sounds = booleanPreferencesKey("sounds")
        val vibration = booleanPreferencesKey("vibration")
        val unlockAll = booleanPreferencesKey("unlock_all")
        val unlocked = stringPreferencesKey("unlocked")
        val dailyDate = intPreferencesKey("daily_date")
        val dailyScore = intPreferencesKey("daily_score")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p: Preferences ->
        AppSettings(
            theme = runCatching { ThemeMode.valueOf(p[K.theme] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
            textScale = p[K.textScale] ?: 1f,
            sounds = p[K.sounds] ?: true,
            vibration = p[K.vibration] ?: true,
            unlockAll = p[K.unlockAll] ?: false,
            unlocked = runCatching { Level.valueOf(p[K.unlocked] ?: "FACILE") }.getOrDefault(Level.FACILE),
            dailyDoneDate = p[K.dailyDate] ?: 0,
            dailyScore = p[K.dailyScore] ?: 0,
        )
    }

    suspend fun setTheme(t: ThemeMode) = context.dataStore.edit { it[K.theme] = t.name }
    suspend fun setTextScale(s: Float) = context.dataStore.edit { it[K.textScale] = s }
    suspend fun setSounds(b: Boolean) = context.dataStore.edit { it[K.sounds] = b }
    suspend fun setVibration(b: Boolean) = context.dataStore.edit { it[K.vibration] = b }
    suspend fun setUnlockAll(b: Boolean) = context.dataStore.edit { it[K.unlockAll] = b }
    suspend fun setUnlocked(l: Level) = context.dataStore.edit { it[K.unlocked] = l.name }
    suspend fun setDailyDone(date: Int, score: Int) = context.dataStore.edit { it[K.dailyDate] = date; it[K.dailyScore] = score }

    /** Clears statistics-related settings (progression and daily challenge); display settings are kept. */
    suspend fun resetProgress() = context.dataStore.edit {
        it.remove(K.unlocked); it.remove(K.dailyDate); it.remove(K.dailyScore)
    }
}
