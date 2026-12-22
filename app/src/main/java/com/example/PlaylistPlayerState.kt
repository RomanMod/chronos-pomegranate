package com.example

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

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

internal const val FAVORITES_PLAYLIST_NAME = "Избранное"

enum class TrackSortMode(val key: String, val label: String) {
    DEFAULT("default", "По умолчанию"),
    RECENTLY_ADDED("recently_added", "Недавно добавленные"),
    NEWEST_FIRST("newest_first", "Новые → старые"),
    OLDEST_FIRST("oldest_first", "Старые → новые"),
    LONGEST_FIRST("longest_first", "Длинные → короткие"),
    SHORTEST_FIRST("shortest_first", "Короткие → длинные");

    companion object {
        fun fromKey(key: String?): TrackSortMode {
            return entries.find { it.key == key } ?: DEFAULT
        }
    }
}

enum class DualOutputRoutingMode(val key: String, val label: String, val description: String) {
    PREFERRED_SPEAKER(
        key = "preferred_speaker",
        label = "Динамик (Media)",
        description = "Стандартный запрос вывода на встроенный динамик"
    ),
    ALARM_CHANNEL(
        key = "alarm_channel",
        label = "Канал Alarm",
        description = "Обход через канал будильника — чаще звучит вместе с Bluetooth"
    ),
    RINGTONE_CHANNEL(
        key = "ringtone_channel",
        label = "Канал Ring",
        description = "Альтернативный обход через канал звонка"
    );

    companion object {
        fun fromKey(key: String?): DualOutputRoutingMode {
            return entries.find { it.key == key } ?: PREFERRED_SPEAKER
        }
    }
}

@JsonClass(generateAdapter = true)
data class MusicPlayerSavedState(
    val activePlaylistName: String = "All Songs",
    val lastTrackId: String? = null,
    val lastPositionMs: Long = 0L,
    val eqProfiles: Map<String, PlaylistEqProfile> = emptyMap(),
    val favoriteTrackIds: List<String> = emptyList(),
    val sortMode: String = TrackSortMode.DEFAULT.key,
    val trackAddedAtMs: Map<String, Long> = emptyMap(),
    val trackDateMs: Map<String, Long> = emptyMap(),
    val trackSourceLocations: Map<String, String> = emptyMap(),
    val dualOutputEnabled: Boolean = false,
    val dualOutputRoutingMode: String = DualOutputRoutingMode.PREFERRED_SPEAKER.key,
    val dualOutputSpeakerDelayMs: Int = 180,
    val dualOutputSpeakerVolume: Float = 1.0f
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
    if (savedName.equals(FAVORITES_PLAYLIST_NAME, ignoreCase = true)) return FAVORITES_PLAYLIST_NAME
    return playlists.find { it.name.equals(savedName, ignoreCase = true) }?.name ?: "All Songs"
}

private val DATE_FORMAT_SPECS: List<Pair<Regex, String>> = listOf(
    Regex("""^\d{8}T\d{6}\.\d{3}Z$""") to "yyyyMMdd'T'HHmmss.SSS'Z'",
    Regex("""^\d{8}T\d{6}Z$""") to "yyyyMMdd'T'HHmmss'Z'",
    Regex("""^\d{8}T\d{6}$""") to "yyyyMMdd'T'HHmmss",
    Regex("""^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z$""") to "yyyy-MM-dd'T'HH:mm:ss'Z'",
    Regex("""^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$""") to "yyyy-MM-dd'T'HH:mm:ss",
    Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$""") to "yyyy-MM-dd HH:mm:ss",
    Regex("""^\d{4}-\d{2}-\d{2}$""") to "yyyy-MM-dd",
    Regex("""^\d{4}/\d{2}/\d{2}$""") to "yyyy/MM/dd",
    Regex("""^\d{8}$""") to "yyyyMMdd"
)

internal fun parseTrackDateTimestampMs(dateStr: String?, yearStr: String?): Long? {
    val utc = TimeZone.getTimeZone("UTC")
    val cleanedDate = dateStr?.trim().orEmpty()
    if (cleanedDate.isNotEmpty()) {
        for ((regex, pattern) in DATE_FORMAT_SPECS) {
            if (regex.matches(cleanedDate)) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                        isLenient = false
                        timeZone = utc
                    }
                    val parsedMs = sdf.parse(cleanedDate)?.time ?: continue
                    val cal = Calendar.getInstance(utc).apply { timeInMillis = parsedMs }
                    val year = cal.get(Calendar.YEAR)
                    if (year in 1900..2100 && parsedMs > 0L) {
                        return parsedMs
                    }
                } catch (_: Exception) {
                }
            }
        }
        val yearFromDate = Regex("""\b(19\d{2}|20\d{2}|2100)\b""").find(cleanedDate)?.value?.toIntOrNull()
        if (yearFromDate != null) {
            return yearToUtcStartMs(yearFromDate)
        }
    }

    val cleanedYear = yearStr?.trim()?.take(4)?.toIntOrNull()
    if (cleanedYear != null && cleanedYear in 1900..2100) {
        return yearToUtcStartMs(cleanedYear)
    }
    return null
}

private fun yearToUtcStartMs(year: Int): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, Calendar.JANUARY, 1, 0, 0, 0)
    }
    return cal.timeInMillis.coerceAtLeast(1L)
}

internal fun sortTracksForDisplay(
    tracks: List<LocalTrack>,
    sortMode: TrackSortMode,
    trackAddedAtMs: Map<String, Long> = emptyMap(),
    trackDateMs: Map<String, Long> = emptyMap(),
    originalOrderIndex: Map<String, Int> = emptyMap()
): List<LocalTrack> {
    if (sortMode == TrackSortMode.DEFAULT || tracks.size <= 1) return tracks

    val indexed = tracks.mapIndexed { idx, track ->
        track to (originalOrderIndex[track.id] ?: idx)
    }

    fun effectiveDate(id: String): Long {
        val dateMs = trackDateMs[id] ?: 0L
        if (dateMs > 0L) return dateMs
        val addedMs = trackAddedAtMs[id] ?: 0L
        return if (addedMs > 0L) addedMs else 0L
    }

    val sorted = when (sortMode) {
        TrackSortMode.DEFAULT -> indexed
        TrackSortMode.RECENTLY_ADDED -> indexed.sortedWith(
            compareByDescending<Pair<LocalTrack, Int>> { trackAddedAtMs[it.first.id] ?: 0L }
                .thenByDescending { it.second }
        )
        TrackSortMode.NEWEST_FIRST -> indexed.sortedWith(
            compareByDescending<Pair<LocalTrack, Int>> { effectiveDate(it.first.id) }
                .thenByDescending { it.second }
        )
        TrackSortMode.OLDEST_FIRST -> indexed.sortedWith(
            compareBy<Pair<LocalTrack, Int>> { if (effectiveDate(it.first.id) > 0L) 0 else 1 }
                .thenBy { effectiveDate(it.first.id) }
                .thenBy { it.second }
        )
        TrackSortMode.LONGEST_FIRST -> indexed.sortedWith(
            compareBy<Pair<LocalTrack, Int>> { if (it.first.durationMs > 0L) 0 else 1 }
                .thenByDescending { it.first.durationMs }
                .thenBy { it.second }
        )
        TrackSortMode.SHORTEST_FIRST -> indexed.sortedWith(
            compareBy<Pair<LocalTrack, Int>> { if (it.first.durationMs > 0L) 0 else 1 }
                .thenBy { it.first.durationMs }
                .thenBy { it.second }
        )
    }

    return sorted.map { it.first }
}

private fun safeUrlDecodePreservingPlus(value: String): String {
    return try {
        java.net.URLDecoder.decode(value.replace("+", "%2B"), "UTF-8")
    } catch (_: Exception) {
        value
    }
}

internal fun formatReadableSourceLocation(rawUriString: String): String {
    val trimmed = rawUriString.trim()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        return trimmed
    }
    if (trimmed.startsWith("file://", ignoreCase = true)) {
        return safeUrlDecodePreservingPlus(trimmed.removePrefix("file://").removePrefix("file:/"))
    }
    if (trimmed.startsWith("content://", ignoreCase = true)) {
        val decoded = safeUrlDecodePreservingPlus(trimmed)
        // DocumentsContract externalstorage URI: .../document/primary:Music/track.mp3
        val externalDocMarker = "/com.android.externalstorage.documents/document/"
        val extIdx = decoded.indexOf(externalDocMarker)
        if (extIdx != -1) {
            val docId = decoded.substring(extIdx + externalDocMarker.length).substringBefore('?')
            val colonIdx = docId.indexOf(':')
            if (colonIdx != -1) {
                val volume = docId.substring(0, colonIdx)
                val relPath = docId.substring(colonIdx + 1).trimStart('/')
                val volumeLabel = if (volume.equals("primary", ignoreCase = true)) {
                    "Внутренняя память"
                } else {
                    "SD-карта ($volume)"
                }
                return if (relPath.isNotEmpty()) "$volumeLabel/$relPath" else volumeLabel
            }
        }
        // Raw path inside URI like /raw:/storage/emulated/0/...
        val rawMarker = "/raw:"
        val rawIdx = decoded.indexOf(rawMarker)
        if (rawIdx != -1) {
            val rawPath = decoded.substring(rawIdx + rawMarker.length).substringBefore('?')
            if (rawPath.startsWith("/")) return rawPath
        }
        return decoded
    }
    return trimmed
}

internal fun resolveTrackParentFolder(path: String): String? {
    val trimmed = path.trim()
    if (trimmed.isEmpty()) return null
    if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        val schemeEnd = trimmed.indexOf("://")
        val afterScheme = trimmed.substring(schemeEnd + 3)
        val host = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        return if (host.isNotBlank()) "${trimmed.substring(0, schemeEnd + 3)}$host" else null
    }
    val slashIdx = trimmed.lastIndexOf('/')
    return if (slashIdx > 0) trimmed.substring(0, slashIdx) else null
}

internal fun formatFileSizeBytes(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format(Locale.US, "%.2f ГБ", bytes / gb)
        bytes >= mb -> String.format(Locale.US, "%.1f МБ", bytes / mb)
        bytes >= kb -> String.format(Locale.US, "%.0f КБ", bytes / kb)
        else -> "$bytes Б"
    }
}

internal fun formatTrackInfoDate(ms: Long?): String {
    if (ms == null || ms <= 0L) return "—"
    return try {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        sdf.format(java.util.Date(ms))
    } catch (_: Exception) {
        "—"
    }
}

internal fun computeClampedDualSpeakerDelayMs(delayMs: Int): Int {
    return delayMs.coerceIn(0, 1500)
}

internal fun computeDualOutputSpeakerPositionMs(
    primaryPosMs: Long,
    speakerDelayMs: Int,
    totalDurationMs: Long
): Long {
    val delayed = (primaryPosMs - computeClampedDualSpeakerDelayMs(speakerDelayMs)).coerceAtLeast(0L)
    return if (totalDurationMs > 0L) {
        delayed.coerceIn(0L, (totalDurationMs - 200L).coerceAtLeast(0L))
    } else {
        delayed
    }
}


