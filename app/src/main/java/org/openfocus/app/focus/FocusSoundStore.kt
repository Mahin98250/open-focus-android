package org.openfocus.app.focus

import android.content.Context

enum class FocusSound(val label: String, val emoji: String) {
    NONE("No sound", "🔇"),
    RAIN("Rain", "🌧️"),
    LOFI("Lo-fi beats", "🎵"),
    WHITE_NOISE("White noise", "〰️"),
    NATURE("Nature", "🌿"),
    SPACE("Deep space", "🌌"),
    BINAURAL("Binaural tones", "🧠"),
    CAFE("Coffee shop", "☕")
}

/** Persists the user's preferred ambient focus sound selection. */
class FocusSoundStore(context: Context) {
    private val prefs = context.getSharedPreferences("focus_sound", Context.MODE_PRIVATE)

    fun load(): FocusSound {
        val name = prefs.getString(KEY_SOUND, FocusSound.NONE.name) ?: FocusSound.NONE.name
        return FocusSound.entries.firstOrNull { it.name == name } ?: FocusSound.NONE
    }

    fun save(sound: FocusSound) {
        prefs.edit().putString(KEY_SOUND, sound.name).apply()
    }

    fun clearForDataDeletion() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val KEY_SOUND = "selected_sound"
    }
}
