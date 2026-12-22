package com.example

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

private const val MUSIC_PLAYER_PREFS = "chronos_settings"
private const val MUSIC_PLAYER_STATE_KEY = "music_player_state_json"

@JsonClass(generateAdapter = true)
data class PlaylistEqProfile(
    val enabled: Boolean = false,
    val presetIndex: Int = -1,
    val bandLevels: Map<String, Int> = emptyMap(),
    val advancedPreset: String? = "Flat",
    val advancedPreampMb: Int = 0,
    val advancedBandLevels: List<Int> = emptyList()
) {
    fun hasCustomSettings(): Boolean {
        if (enabled) return true
        if (presetIndex >= 0) return true
        if (bandLevels.values.any { it != 0 }) return true
        if (advancedPreampMb != 0) return true
        if (advancedBandLevels.any { it != 0 }) return true
        if (advancedPreset != null && advancedPreset != "Flat") return true
        return false
    }

    fun hasAdvancedAdjustments(): Boolean {
        return advancedPreampMb != 0 ||
            advancedBandLevels.any { it != 0 } ||
            (advancedPreset != null && advancedPreset != "Flat")
    }
}

@JsonClass(generateAdapter = true)
data class MusicPlayerSavedState(
    val activePlaylistName: String = "All Songs",
    val lastTrackId: String? = null,
    val lastPositionMs: Long = 0L,
    val eqProfiles: Map<String, PlaylistEqProfile> = emptyMap()
)

private val musicPlayerStateMoshi: Moshi by lazy { Moshi.Builder().build() }
private val musicPlayerStateAdapter by lazy {
    musicPlayerStateMoshi.adapter(MusicPlayerSavedState::class.java)
}

internal fun normalizePlaylistEqKey(playlistName: String): String {
    return playlistName.trim().lowercase().ifEmpty { "all songs" }
}

internal fun serializeMusicPlayerState(state: MusicPlayerSavedState): String {
    return musicPlayerStateAdapter.toJson(state)
}

internal fun deserializeMusicPlayerState(json: String?): MusicPlayerSavedState {
    if (json.isNullOrBlank()) return MusicPlayerSavedState()
    return try {
        musicPlayerStateAdapter.fromJson(json) ?: MusicPlayerSavedState()
    } catch (_: Exception) {
        MusicPlayerSavedState()
    }
}

internal fun loadMusicPlayerState(context: Context): MusicPlayerSavedState {
    val prefs = context.getSharedPreferences(MUSIC_PLAYER_PREFS, Context.MODE_PRIVATE)
    return deserializeMusicPlayerState(prefs.getString(MUSIC_PLAYER_STATE_KEY, null))
}

internal fun saveMusicPlayerState(context: Context, state: MusicPlayerSavedState) {
    try {
        val prefs = context.getSharedPreferences(MUSIC_PLAYER_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(MUSIC_PLAYER_STATE_KEY, serializeMusicPlayerState(state)).apply()
    } catch (_: Exception) {
    }
}

internal fun resolveRestoredPlaylistName(
    savedName: String,
    playlists: List<LocalPlaylist>
): String {
    if (savedName == "All Songs") return "All Songs"
    return playlists.find { it.name.equals(savedName, ignoreCase = true) }?.name ?: "All Songs"
}
