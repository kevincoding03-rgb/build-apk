package com.cyberkit.app.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.cyberkit.app.ui.theme.CyanPrimary
import com.cyberkit.app.ui.theme.PurpleSecondary
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.WarningOrange

enum class AccentOption(
    val id: String,
    val label: String,
    val color: Color
) {
    Cyan("cyan", "电青", CyanPrimary),
    Purple("purple", "霓虹紫", PurpleSecondary),
    Green("green", "脉冲绿", SuccessGreen),
    Orange("orange", "琥珀橙", WarningOrange);

    companion object {
        fun fromId(id: String?): AccentOption =
            entries.find { it.id == id } ?: Cyan
    }
}

class AppSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var accent by mutableStateOf(AccentOption.fromId(prefs.getString(KEY_ACCENT, AccentOption.Cyan.id)))
        private set

    var showToolSubtitles by mutableStateOf(prefs.getBoolean(KEY_SUBTITLES, true))
        private set

    fun updateAccent(option: AccentOption) {
        accent = option
        prefs.edit().putString(KEY_ACCENT, option.id).apply()
    }

    fun updateShowToolSubtitles(enabled: Boolean) {
        showToolSubtitles = enabled
        prefs.edit().putBoolean(KEY_SUBTITLES, enabled).apply()
    }

    fun resetDefaults() {
        updateAccent(AccentOption.Cyan)
        updateShowToolSubtitles(true)
    }

    companion object {
        private const val PREFS = "cyberkit_settings"
        private const val KEY_ACCENT = "accent"
        private const val KEY_SUBTITLES = "show_tool_subtitles"
    }
}
