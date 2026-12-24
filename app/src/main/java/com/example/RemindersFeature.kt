package com.example

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.SpaceCardBg
import com.example.ui.theme.SpaceDarkBg
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.random.Random

enum class ReminderScheduleMode(val label: String) {
    FIXED("Фиксированное время"),
    RANDOM("Рандомный период")
}

enum class ReminderCollisionMode(val label: String) {
    SEQUENTIAL("Поочерёдно с паузой"),
    COMBINED("Объединённо в одном окне")
}

data class ReminderBehaviorConfig(
    val collisionMode: ReminderCollisionMode = ReminderCollisionMode.SEQUENTIAL,
    val minPauseBetweenSec: Int = 120
)

enum class ReminderMelody(
    val displayName: String,
    val emoji: String,
    val notesHz: DoubleArray,
    val noteStepSec: Double = 0.85,
    val decayRate: Double = 3.2,
    val harmonic2Weight: Double = 0.22,
    val subOctaveWeight: Double = 0.18
) {
    LOTUS_CHORD(
        displayName = "Лотос (арпеджио)",
        emoji = "🪷",
        notesHz = doubleArrayOf(261.63, 329.63, 392.00, 493.88, 587.33),
        noteStepSec = 0.72,
        decayRate = 3.0,
        harmonic2Weight = 0.20,
        subOctaveWeight = 0.18
    ),
    AURORA_DRIFT(
        displayName = "Северное сияние",
        emoji = "🌌",
        notesHz = doubleArrayOf(220.00, 293.66, 329.63, 440.00, 523.25),
        noteStepSec = 0.96,
        decayRate = 2.4,
        harmonic2Weight = 0.18,
        subOctaveWeight = 0.28
    ),
    CRYSTAL_STREAM(
        displayName = "Хрустальный ручей",
        emoji = "💧",
        notesHz = doubleArrayOf(783.99, 659.25, 523.25, 440.00, 392.00),
        noteStepSec = 0.34,
        decayRate = 5.4,
        harmonic2Weight = 0.30,
        subOctaveWeight = 0.08
    ),
    TIBETAN_FLOW(
        displayName = "Тибетский поток",
        emoji = "🥣",
        notesHz = doubleArrayOf(174.61, 261.63, 349.23, 523.25),
        noteStepSec = 1.15,
        decayRate = 1.9,
        harmonic2Weight = 0.15,
        subOctaveWeight = 0.32
    ),
    SOLAR_TRIPLE(
        displayName = "Тройной перезвон",
        emoji = "☀️",
        notesHz = doubleArrayOf(523.25, 659.25, 783.99, 0.0, 659.25, 783.99, 1046.50, 0.0),
        noteStepSec = 0.26,
        decayRate = 6.2,
        harmonic2Weight = 0.28,
        subOctaveWeight = 0.08
    ),
    FOREST_ECHO(
        displayName = "Лесное эхо",
        emoji = "🌲",
        notesHz = doubleArrayOf(392.00, 587.33, 0.0, 196.00, 293.66, 0.0),
        noteStepSec = 0.44,
        decayRate = 3.8,
        harmonic2Weight = 0.22,
        subOctaveWeight = 0.24
    ),
    STARLIGHT_BOX(
        displayName = "Шкатулка",
        emoji = "✨",
        notesHz = doubleArrayOf(659.25, 783.99, 987.77, 1174.66, 987.77, 783.99),
        noteStepSec = 0.36,
        decayRate = 6.8,
        harmonic2Weight = 0.34,
        subOctaveWeight = 0.04
    ),
    ZEN_DOUBLE_TAP(
        displayName = "Двойной импульс",
        emoji = "🥁",
        notesHz = doubleArrayOf(293.66, 293.66, 440.00, 0.0, 349.23, 349.23, 523.25, 0.0),
        noteStepSec = 0.24,
        decayRate = 8.4,
        harmonic2Weight = 0.26,
        subOctaveWeight = 0.20
    ),
    MORNING_BIRDS(
        displayName = "Утренняя трель",
        emoji = "🐦",
        notesHz = doubleArrayOf(659.25, 783.99, 880.00, 1046.50, 0.0),
        noteStepSec = 0.28,
        decayRate = 5.8,
        harmonic2Weight = 0.28,
        subOctaveWeight = 0.06
    ),
    DEEP_OCEAN(
        displayName = "Глубокая волна",
        emoji = "🌊",
        notesHz = doubleArrayOf(293.66, 349.23, 440.00, 349.23),
        noteStepSec = 0.88,
        decayRate = 2.6,
        harmonic2Weight = 0.16,
        subOctaveWeight = 0.30
    ),
    CUSTOM_MELODY(
        displayName = "Своя мелодия",
        emoji = "📁",
        notesHz = doubleArrayOf(261.63, 329.63, 392.00, 523.25),
        noteStepSec = 0.75,
        decayRate = 3.2,
        harmonic2Weight = 0.22,
        subOctaveWeight = 0.18
    )
}

enum class ReminderAccentColor(
    val displayName: String,
    val colorHex: Long
) {
    CYAN("Бирюзовый", 0xFF00E5C4),
    GOLD("Золотой", 0xFFF6C177),
    VIOLET("Фиолетовый", 0xFFC8A2FF),
    CORAL("Коралловый", 0xFFFF7A90),
    EMERALD("Изумрудный", 0xFF4ADE80),
    SKY("Небесный", 0xFF60A5FA),
    AMBER("Янтарный", 0xFFFFB74D);

    val color: Color
        get() = Color(colorHex)
}

internal fun nextDistinctReminderColor(existing: List<AwarenessReminder>): ReminderAccentColor {
    val used = existing.map { it.accentColor }.toSet()
    return ReminderAccentColor.values().firstOrNull { it !in used }
        ?: ReminderAccentColor.values()[existing.size % ReminderAccentColor.values().size]
}

data class AwarenessReminder(
    val id: String = UUID.randomUUID().toString(),
    val message: String,
    val accentColor: ReminderAccentColor = ReminderAccentColor.CYAN,
    val enabled: Boolean = true,
    val scheduleMode: ReminderScheduleMode = ReminderScheduleMode.RANDOM,
    val fixedIntervalSec: Int = 3600,
    val randomMinSec: Int = 300,
    val randomMaxSec: Int = 3600,
    val displayDurationSec: Int = 10,
    val vibrationEnabled: Boolean = true,
    val screenFlashEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val transitionSound: TransitionSound = TransitionSound.BELL_CHIME,
    val customSoundPath: String? = null,
    val customSoundName: String? = null,
    val melodyEnabled: Boolean = true,
    val reminderMelody: ReminderMelody = ReminderMelody.LOTUS_CHORD,
    val customMelodyPath: String? = null,
    val customMelodyName: String? = null,
    val flashlightEnabled: Boolean = true,
    val nextTriggerAtMs: Long = 0L
)

data class ActiveReminderPopup(
    val reminders: List<AwarenessReminder>,
    val triggeredAtMs: Long,
    val expiresAtMs: Long,
    val isManualTest: Boolean = false
) {
    constructor(
        reminder: AwarenessReminder,
        triggeredAtMs: Long,
        expiresAtMs: Long,
        isManualTest: Boolean = false
    ) : this(listOf(reminder), triggeredAtMs, expiresAtMs, isManualTest)

    val primary: AwarenessReminder
        get() = reminders.first()

    val displayDurationSec: Int
        get() = reminders.maxOfOrNull { it.displayDurationSec } ?: 10
}

data class ReminderTickOutcome(
    val reminders: List<AwarenessReminder>,
    val activePopup: ActiveReminderPopup?,
    val lastPopupEndedAtMs: Long,
    val remindersChanged: Boolean
)

internal fun evaluateReminderTick(
    reminders: List<AwarenessReminder>,
    activePopup: ActiveReminderPopup?,
    lastPopupEndedAtMs: Long,
    config: ReminderBehaviorConfig,
    nowMs: Long,
    delayFn: (AwarenessReminder) -> Long = { computeNextReminderDelayMs(it) }
): ReminderTickOutcome {
    var currentPopup = activePopup
    var endedAtMs = lastPopupEndedAtMs
    if (currentPopup != null) {
        if (nowMs >= currentPopup.expiresAtMs) {
            endedAtMs = maxOf(endedAtMs, nowMs)
            currentPopup = null
        } else {
            return ReminderTickOutcome(
                reminders = reminders,
                activePopup = currentPopup,
                lastPopupEndedAtMs = endedAtMs,
                remindersChanged = false
            )
        }
    }

    val minPauseMs = config.minPauseBetweenSec.coerceIn(0, 3600) * 1000L
    if (endedAtMs > 0L && nowMs - endedAtMs < minPauseMs) {
        return ReminderTickOutcome(
            reminders = reminders,
            activePopup = null,
            lastPopupEndedAtMs = endedAtMs,
            remindersChanged = false
        )
    }

    val dueIndices = reminders.mapIndexedNotNull { idx, item ->
        if (item.enabled && item.nextTriggerAtMs in 1L..nowMs) idx else null
    }
    if (dueIndices.isEmpty()) {
        return ReminderTickOutcome(
            reminders = reminders,
            activePopup = null,
            lastPopupEndedAtMs = endedAtMs,
            remindersChanged = false
        )
    }

    return if (config.collisionMode == ReminderCollisionMode.COMBINED) {
        val dueSet = dueIndices.toSet()
        val dueList = dueIndices.map { reminders[it] }
        val updatedList = reminders.mapIndexed { idx, r ->
            if (idx in dueSet) r.copy(nextTriggerAtMs = nowMs + delayFn(r)) else r
        }
        val maxDurMs = (dueList.maxOfOrNull { it.displayDurationSec } ?: 10).coerceIn(3, 120) * 1000L
        ReminderTickOutcome(
            reminders = updatedList,
            activePopup = ActiveReminderPopup(
                reminders = dueList,
                triggeredAtMs = nowMs,
                expiresAtMs = nowMs + maxDurMs,
                isManualTest = false
            ),
            lastPopupEndedAtMs = endedAtMs,
            remindersChanged = true
        )
    } else {
        val firstDueIdx = dueIndices.first()
        val dueReminder = reminders[firstDueIdx]
        val updatedList = reminders.mapIndexed { idx, r ->
            if (idx == firstDueIdx) r.copy(nextTriggerAtMs = nowMs + delayFn(r)) else r
        }
        val durMs = dueReminder.displayDurationSec.coerceIn(3, 120) * 1000L
        ReminderTickOutcome(
            reminders = updatedList,
            activePopup = ActiveReminderPopup(
                reminders = listOf(dueReminder),
                triggeredAtMs = nowMs,
                expiresAtMs = nowMs + durMs,
                isManualTest = false
            ),
            lastPopupEndedAtMs = endedAtMs,
            remindersChanged = true
        )
    }
}

internal fun copyReminderAudioToInternalStorage(
    context: Context,
    uri: Uri,
    reminderId: String,
    kind: String
): Pair<String, String>? {
    return try {
        val resolver = context.contentResolver
        var displayName = if (kind == "sound") "custom_sound.mp3" else "custom_melody.mp3"
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx != -1 && cursor.moveToFirst()) {
                val found = cursor.getString(nameIdx)
                if (!found.isNullOrBlank()) {
                    displayName = found
                }
            }
        }
        val dir = File(context.filesDir, "reminder_audio")
        if (!dir.exists()) dir.mkdirs()
        val safeId = ExternalMediaIntent.sanitizeFileName(reminderId, "reminder")
        val safeKind = ExternalMediaIntent.sanitizeFileName(kind, "sound")
        val destFile = File(dir, "${safeId}_${safeKind}.audio")
        if (!ExternalMediaIntent.isFileInsideDir(destFile, dir)) return null
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                ExternalMediaIntent.copyStreamWithLimit(
                    input = input,
                    output = output,
                    maxBytes = ExternalMediaIntent.MAX_REMINDER_AUDIO_BYTES
                )
            }
        } ?: return null
        destFile.absolutePath to displayName
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

internal fun deleteReminderAudioFiles(reminder: AwarenessReminder?, context: Context? = null) {
    if (reminder == null) return
    val baseDir = context?.let { File(it.filesDir, "reminder_audio") }
    listOfNotNull(reminder.customSoundPath, reminder.customMelodyPath).forEach { path ->
        try {
            if (baseDir != null) {
                ExternalMediaIntent.deleteFileInsideDir(path, baseDir)
            } else {
                val f = File(path)
                if (f.parentFile?.name == "reminder_audio" && f.exists() && f.isFile) {
                    f.delete()
                }
            }
        } catch (_: Exception) {}
    }
}

internal fun computeNextReminderDelayMs(
    reminder: AwarenessReminder,
    randomFraction: Float = Random.nextFloat()
): Long {
    return if (reminder.scheduleMode == ReminderScheduleMode.FIXED) {
        maxOf(5, reminder.fixedIntervalSec) * 1000L
    } else {
        val rawMin = maxOf(5, minOf(reminder.randomMinSec, reminder.randomMaxSec))
        val rawMax = maxOf(rawMin, maxOf(reminder.randomMinSec, reminder.randomMaxSec))
        val minMs = rawMin * 1000L
        val maxMs = rawMax * 1000L
        val f = randomFraction.coerceIn(0f, 1f)
        minMs + ((maxMs - minMs) * f).toLong()
    }
}

internal fun defaultAwarenessReminders(nowMs: Long = System.currentTimeMillis()): List<AwarenessReminder> {
    val handsReminder = AwarenessReminder(
        id = "default_hands_space",
        message = "Посмотри на руки.\nПосмотри на окружающее пространство.",
        accentColor = ReminderAccentColor.GOLD,
        enabled = true,
        scheduleMode = ReminderScheduleMode.RANDOM,
        fixedIntervalSec = 3600,
        randomMinSec = 300,
        randomMaxSec = 3600,
        displayDurationSec = 10,
        vibrationEnabled = true,
        screenFlashEnabled = true,
        soundEnabled = true,
        transitionSound = TransitionSound.BELL_CHIME,
        melodyEnabled = true,
        reminderMelody = ReminderMelody.LOTUS_CHORD,
        flashlightEnabled = true
    )
    val dialogueReminder = AwarenessReminder(
        id = "default_inner_dialogue",
        message = "Останови внутренний диалог",
        accentColor = ReminderAccentColor.VIOLET,
        enabled = true,
        scheduleMode = ReminderScheduleMode.RANDOM,
        fixedIntervalSec = 3600,
        randomMinSec = 300,
        randomMaxSec = 3600,
        displayDurationSec = 10,
        vibrationEnabled = true,
        screenFlashEnabled = true,
        soundEnabled = true,
        transitionSound = TransitionSound.SOFT_GONG,
        melodyEnabled = true,
        reminderMelody = ReminderMelody.AURORA_DRIFT,
        flashlightEnabled = true
    )
    return listOf(
        handsReminder.copy(nextTriggerAtMs = nowMs + computeNextReminderDelayMs(handsReminder)),
        dialogueReminder.copy(nextTriggerAtMs = nowMs + computeNextReminderDelayMs(dialogueReminder))
    )
}

internal fun serializeAwarenessRemindersJson(reminders: List<AwarenessReminder>): String {
    val array = JSONArray()
    reminders.forEach { item ->
        val obj = JSONObject().apply {
            put("id", item.id)
            put("message", item.message)
            put("accentColor", item.accentColor.name)
            put("enabled", item.enabled)
            put("scheduleMode", item.scheduleMode.name)
            put("fixedIntervalSec", item.fixedIntervalSec)
            put("randomMinSec", item.randomMinSec)
            put("randomMaxSec", item.randomMaxSec)
            put("displayDurationSec", item.displayDurationSec)
            put("vibrationEnabled", item.vibrationEnabled)
            put("screenFlashEnabled", item.screenFlashEnabled)
            put("soundEnabled", item.soundEnabled)
            put("transitionSound", item.transitionSound.name)
            put("customSoundPath", item.customSoundPath ?: "")
            put("customSoundName", item.customSoundName ?: "")
            put("melodyEnabled", item.melodyEnabled)
            put("reminderMelody", item.reminderMelody.name)
            put("customMelodyPath", item.customMelodyPath ?: "")
            put("customMelodyName", item.customMelodyName ?: "")
            put("flashlightEnabled", item.flashlightEnabled)
            put("nextTriggerAtMs", item.nextTriggerAtMs)
        }
        array.put(obj)
    }
    return array.toString()
}

internal fun deserializeAwarenessRemindersJson(
    json: String?,
    fallbackNowMs: Long = System.currentTimeMillis()
): List<AwarenessReminder> {
    if (json.isNullOrBlank()) {
        return defaultAwarenessReminders(fallbackNowMs)
    }
    return try {
        val array = JSONArray(json)
        val result = ArrayList<AwarenessReminder>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val mode = try {
                ReminderScheduleMode.valueOf(obj.optString("scheduleMode", ReminderScheduleMode.RANDOM.name))
            } catch (_: Exception) {
                ReminderScheduleMode.RANDOM
            }
            val chime = try {
                TransitionSound.valueOf(obj.optString("transitionSound", TransitionSound.BELL_CHIME.name))
            } catch (_: Exception) {
                TransitionSound.BELL_CHIME
            }
            val melody = try {
                ReminderMelody.valueOf(obj.optString("reminderMelody", ReminderMelody.LOTUS_CHORD.name))
            } catch (_: Exception) {
                ReminderMelody.LOTUS_CHORD
            }
            val fixedSec = obj.optInt("fixedIntervalSec", 3600).coerceIn(5, 86400)
            val minSec = obj.optInt("randomMinSec", 300).coerceIn(5, 86400)
            val maxSec = obj.optInt("randomMaxSec", 3600).coerceIn(minSec, 86400)
            val colorName = obj.optString("accentColor", "")
            val parsedColor = ReminderAccentColor.values().firstOrNull { it.name == colorName }
                ?: ReminderAccentColor.values()[i % ReminderAccentColor.values().size]
            result.add(
                AwarenessReminder(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    message = obj.optString("message", "").ifBlank { "Осознанный момент" },
                    accentColor = parsedColor,
                    enabled = obj.optBoolean("enabled", true),
                    scheduleMode = mode,
                    fixedIntervalSec = fixedSec,
                    randomMinSec = minSec,
                    randomMaxSec = maxSec,
                    displayDurationSec = obj.optInt("displayDurationSec", 10).coerceIn(3, 120),
                    vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                    screenFlashEnabled = obj.optBoolean("screenFlashEnabled", true),
                    soundEnabled = obj.optBoolean("soundEnabled", true),
                    transitionSound = chime,
                    customSoundPath = obj.optString("customSoundPath", "").ifBlank { null },
                    customSoundName = obj.optString("customSoundName", "").ifBlank { null },
                    melodyEnabled = obj.optBoolean("melodyEnabled", true),
                    reminderMelody = melody,
                    customMelodyPath = obj.optString("customMelodyPath", "").ifBlank { null },
                    customMelodyName = obj.optString("customMelodyName", "").ifBlank { null },
                    flashlightEnabled = obj.optBoolean("flashlightEnabled", true),
                    nextTriggerAtMs = obj.optLong("nextTriggerAtMs", 0L)
                )
            )
        }
        result
    } catch (_: Exception) {
        defaultAwarenessReminders(fallbackNowMs)
    }
}

internal fun formatReminderDurationRu(totalSec: Int): String {
    val sec = totalSec.coerceAtLeast(1)
    return when {
        sec < 60 -> "$sec с"
        sec % 3600 == 0 -> "${sec / 3600} ч"
        sec >= 3600 -> {
            val h = sec / 3600
            val m = (sec % 3600) / 60
            if (m == 0) "$h ч" else "$h ч $m мин"
        }
        sec % 60 == 0 -> "${sec / 60} мин"
        else -> "${sec / 60} мин ${sec % 60} с"
    }
}

private val ReminderAccentCyan = Color(0xFF00E5C4)
private val ReminderAccentGold = Color(0xFFF6C177)
private val ReminderAccentViolet = Color(0xFFC8A2FF)

@Composable
fun ChronosRemindersDialog(
    viewModel: ChronosViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val reminders by viewModel.awarenessReminders.collectAsStateWithLifecycle()
    val activeReminderPopup by viewModel.activeReminderPopup.collectAsStateWithLifecycle()
    val behaviorConfig by viewModel.reminderBehaviorConfig.collectAsStateWithLifecycle()
    var isCollisionSettingsExpanded by rememberSaveable { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<AwarenessReminder?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceDarkBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = SpaceDarkBg
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF171E2E), SpaceDarkBg)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ReminderAccentGold.copy(alpha = 0.16f))
                                    .border(1.dp, ReminderAccentGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = ReminderAccentGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Напоминания",
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = 0.4.sp
                                    )
                                )
                                val activeCount = reminders.count { it.enabled }
                                Text(
                                    text = "Активно: $activeCount из ${reminders.size}",
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (activeCount > 0) ReminderAccentCyan else Color(0xFF8F9194)
                                    )
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButtonCompat(
                                onClick = {
                                    isCreatingNew = true
                                    editingReminder = AwarenessReminder(
                                        message = "",
                                        accentColor = nextDistinctReminderColor(reminders),
                                        enabled = true,
                                        scheduleMode = ReminderScheduleMode.RANDOM,
                                        fixedIntervalSec = 3600,
                                        randomMinSec = 300,
                                        randomMaxSec = 3600,
                                        displayDurationSec = 10,
                                        vibrationEnabled = true,
                                        screenFlashEnabled = true,
                                        soundEnabled = true,
                                        melodyEnabled = true,
                                        flashlightEnabled = true
                                    )
                                },
                                containerColor = ReminderAccentCyan.copy(alpha = 0.18f),
                                borderColor = ReminderAccentCyan.copy(alpha = 0.55f),
                                testTag = "reminders_add_btn"
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Новое напоминание",
                                    tint = ReminderAccentCyan
                                )
                            }

                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reminders_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color(0xFFCACDD4)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF262A34))

                // Compact collapsible bar for collision mode & minimum pause between reminders
                Surface(
                    onClick = { isCollisionSettingsExpanded = !isCollisionSettingsExpanded },
                    color = Color(0xFF141720),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("reminder_collision_toggle_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (behaviorConfig.collisionMode == ReminderCollisionMode.COMBINED) {
                                    Icons.Default.Layers
                                } else {
                                    Icons.Default.Tune
                                },
                                contentDescription = null,
                                tint = ReminderAccentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            val pauseSummary = if (behaviorConfig.minPauseBetweenSec <= 0) {
                                "без паузы"
                            } else {
                                "пауза ${formatReminderDurationRu(behaviorConfig.minPauseBetweenSec)}"
                            }
                            val modeSummary = if (behaviorConfig.collisionMode == ReminderCollisionMode.COMBINED) {
                                "Совпадение: В одном окне ($pauseSummary)"
                            } else {
                                "Совпадение: Поочерёдно ($pauseSummary)"
                            }
                            Text(
                                text = modeSummary,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFCACDD4)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (isCollisionSettingsExpanded) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = "Параметры совпадения",
                            tint = ReminderAccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = isCollisionSettingsExpanded) {
                    ReminderCollisionSettingsPanel(
                        config = behaviorConfig,
                        onModeChange = { viewModel.updateReminderCollisionMode(context, it) },
                        onMinPauseChange = { viewModel.updateReminderMinPauseSec(context, it) }
                    )
                }

                HorizontalDivider(color = Color(0xFF262A34))

                if (reminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.widthIn(max = 360.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = ReminderAccentGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Список напоминаний пуст",
                                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            )
                            Text(
                                text = "Создайте личные сообщения для практики осознанности с фиксированным или случайным таймером и сенсорным сопровождением.",
                                style = TextStyle(fontSize = 13.sp, color = Color(0xFF9EA3AE)),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        isCreatingNew = true
                                        editingReminder = AwarenessReminder(
                                            message = "",
                                            accentColor = nextDistinctReminderColor(reminders)
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ReminderAccentCyan, contentColor = Color(0xFF071112)),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("reminders_empty_create_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Создать", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.restoreDefaultReminders(context) },
                                    border = BorderStroke(1.dp, ReminderAccentGold.copy(alpha = 0.6f)),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("reminders_restore_defaults_btn")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = ReminderAccentGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Примеры", color = ReminderAccentGold)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("reminders_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(reminders, key = { it.id }) { item ->
                            ReminderItemCard(
                                reminder = item,
                                onToggle = { viewModel.toggleReminderEnabled(context, item.id) },
                                onEdit = {
                                    isCreatingNew = false
                                    editingReminder = item
                                },
                                onDelete = { viewModel.deleteReminder(context, item.id) },
                                onTest = { viewModel.triggerReminderNow(item) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    isCreatingNew = true
                                    editingReminder = AwarenessReminder(
                                        message = "",
                                        accentColor = nextDistinctReminderColor(reminders)
                                    )
                                },
                                border = BorderStroke(1.dp, ReminderAccentCyan.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("reminders_add_bottom_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = ReminderAccentCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Добавить своё сообщение", color = ReminderAccentCyan, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
                activeReminderPopup?.let { active ->
                    ReminderPopupOverlayContent(
                        active = active,
                        onDismiss = {
                            ZenSynthesizer.getInstance().stopReminderMelody()
                            viewModel.dismissActiveReminder()
                        }
                    )
                }
            }
        }
    }

    editingReminder?.let { target ->
        ReminderEditorDialog(
            initial = target,
            isNew = isCreatingNew,
            onDismiss = { editingReminder = null },
            onSave = { updated ->
                viewModel.upsertReminder(context, updated)
                editingReminder = null
            }
        )
    }
}

@Composable
private fun FilledTonalIconButtonCompat(
    onClick: () -> Unit,
    containerColor: Color,
    borderColor: Color,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun ReminderItemCard(
    reminder: AwarenessReminder,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTest: () -> Unit
) {
    val itemColor = reminder.accentColor.color
    val scheduleAccent = if (reminder.scheduleMode == ReminderScheduleMode.RANDOM) ReminderAccentViolet else ReminderAccentCyan
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_card_${reminder.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (reminder.enabled) {
                Color(0xFF171A23)
            } else {
                Color(0xFF141519)
            }
        ),
        border = BorderStroke(
            width = if (reminder.enabled) 1.5.dp else 1.dp,
            color = if (reminder.enabled) itemColor.copy(alpha = 0.58f) else Color(0xFF262830)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            itemColor.copy(alpha = if (reminder.enabled) 0.12f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .width(4.dp)
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(if (reminder.enabled) itemColor else itemColor.copy(alpha = 0.45f))
                    )
                    Text(
                        text = reminder.message,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (reminder.enabled) Color.White else Color(0xFF8F9194)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Switch(
                    checked = reminder.enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0A0E12),
                        checkedTrackColor = itemColor,
                        uncheckedThumbColor = Color(0xFF8F9194),
                        uncheckedTrackColor = Color(0xFF23262E)
                    ),
                    modifier = Modifier.testTag("reminder_switch_${reminder.id}")
                )
            }

            // Timing & Display Duration summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val scheduleText = if (reminder.scheduleMode == ReminderScheduleMode.RANDOM) {
                    "Рандом: ${formatReminderDurationRu(reminder.randomMinSec)}–${formatReminderDurationRu(reminder.randomMaxSec)}"
                } else {
                    "Каждые ${formatReminderDurationRu(reminder.fixedIntervalSec)}"
                }
                ReminderBadgePill(
                    icon = if (reminder.scheduleMode == ReminderScheduleMode.RANDOM) Icons.Default.Shuffle else Icons.Default.Schedule,
                    label = scheduleText,
                    color = itemColor
                )
                ReminderBadgePill(
                    icon = Icons.Default.Timer,
                    label = "Показ: ${reminder.displayDurationSec} с",
                    color = scheduleAccent
                )
            }

            // Sensory channels row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SensoryStatusPill("Вибро", Icons.Default.Vibration, reminder.vibrationEnabled)
                SensoryStatusPill("Экран", Icons.Default.PhoneAndroid, reminder.screenFlashEnabled)
                val soundLabel = if (reminder.soundEnabled && reminder.transitionSound == TransitionSound.CUSTOM_CHIME && !reminder.customSoundName.isNullOrBlank()) {
                    "Звук: ${reminder.customSoundName}"
                } else {
                    "Звук"
                }
                SensoryStatusPill(soundLabel, Icons.AutoMirrored.Filled.VolumeUp, reminder.soundEnabled)
                val melodyLabel = if (reminder.melodyEnabled && reminder.reminderMelody == ReminderMelody.CUSTOM_MELODY && !reminder.customMelodyName.isNullOrBlank()) {
                    "Мелодия: ${reminder.customMelodyName}"
                } else {
                    "Мелодия"
                }
                SensoryStatusPill(melodyLabel, Icons.Default.MusicNote, reminder.melodyEnabled)
                SensoryStatusPill("Фонарик", Icons.Default.FlashlightOn, reminder.flashlightEnabled)
            }

            HorizontalDivider(color = Color(0xFF282C36))

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onTest,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reminder_test_${reminder.id}")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Тест", color = itemColor, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reminder_edit_${reminder.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFFCACDD4), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Настроить", color = Color(0xFFCACDD4))
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reminder_delete_${reminder.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить",
                            tint = Color(0xFFE57373),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderBadgePill(
    icon: ImageVector,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Text(
                text = label,
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
            )
        }
    }
}

@Composable
private fun SensoryStatusPill(
    label: String,
    icon: ImageVector,
    enabled: Boolean
) {
    val fg = if (enabled) Color(0xFF81B29A) else Color(0xFF6B6E75)
    val bg = if (enabled) Color(0xFF81B29A).copy(alpha = 0.14f) else Color(0xFF191B20)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, if (enabled) fg.copy(alpha = 0.45f) else Color(0xFF282B33))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            Text(
                text = label,
                style = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = fg)
            )
        }
    }
}

@Composable
private fun ReminderEditorDialog(
    initial: AwarenessReminder,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (AwarenessReminder) -> Unit
) {
    val context = LocalContext.current
    var message by rememberSaveable(initial.id) { mutableStateOf(initial.message) }
    var accentColor by rememberSaveable(initial.id) { mutableStateOf(initial.accentColor) }
    var scheduleMode by rememberSaveable(initial.id) { mutableStateOf(initial.scheduleMode) }
    var fixedIntervalSec by rememberSaveable(initial.id) { mutableStateOf(initial.fixedIntervalSec) }
    var randomMinSec by rememberSaveable(initial.id) { mutableStateOf(initial.randomMinSec) }
    var randomMaxSec by rememberSaveable(initial.id) { mutableStateOf(initial.randomMaxSec) }
    var displayDurationSec by rememberSaveable(initial.id) { mutableStateOf(initial.displayDurationSec) }
    var vibrationEnabled by rememberSaveable(initial.id) { mutableStateOf(initial.vibrationEnabled) }
    var screenFlashEnabled by rememberSaveable(initial.id) { mutableStateOf(initial.screenFlashEnabled) }
    var soundEnabled by rememberSaveable(initial.id) { mutableStateOf(initial.soundEnabled) }
    var transitionSound by rememberSaveable(initial.id) { mutableStateOf(initial.transitionSound) }
    var customSoundPath by rememberSaveable(initial.id) { mutableStateOf(initial.customSoundPath) }
    var customSoundName by rememberSaveable(initial.id) { mutableStateOf(initial.customSoundName) }
    var melodyEnabled by rememberSaveable(initial.id) { mutableStateOf(initial.melodyEnabled) }
    var reminderMelody by rememberSaveable(initial.id) { mutableStateOf(initial.reminderMelody) }
    var customMelodyPath by rememberSaveable(initial.id) { mutableStateOf(initial.customMelodyPath) }
    var customMelodyName by rememberSaveable(initial.id) { mutableStateOf(initial.customMelodyName) }
    var flashlightEnabled by rememberSaveable(initial.id) { mutableStateOf(initial.flashlightEnabled) }

    val customSoundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val copied = copyReminderAudioToInternalStorage(context, it, initial.id, "sound")
            if (copied != null) {
                customSoundPath = copied.first
                customSoundName = copied.second
                transitionSound = TransitionSound.CUSTOM_CHIME
            }
        }
    }

    val customMelodyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val copied = copyReminderAudioToInternalStorage(context, it, initial.id, "melody")
            if (copied != null) {
                customMelodyPath = copied.first
                customMelodyName = copied.second
                reminderMelody = ReminderMelody.CUSTOM_MELODY
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF17181E),
            border = BorderStroke(1.dp, Color(0xFF2D313D))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isNew) "Новое напоминание" else "Параметры напоминания",
                        style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color(0xFFCACDD4))
                    }
                }
                HorizontalDivider(color = Color(0xFF262A34))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Message text
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ТЕКСТ СООБЩЕНИЯ",
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9EA3AE), fontFamily = FontFamily.Monospace)
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            placeholder = { Text("Например: Посмотри на руки...", color = Color(0xFF6B6E75)) },
                            minLines = 2,
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor.color,
                                unfocusedBorderColor = Color(0xFF2E323D),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = accentColor.color
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reminder_editor_message_input")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Посмотри на руки.\nПосмотри на окружающее пространство.",
                                "Останови внутренний диалог",
                                "Где сейчас моё внимание?",
                                "Расслабь плечи и сделай вдох"
                            ).forEach { template ->
                                Surface(
                                    onClick = { message = template },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF22252E),
                                    border = BorderStroke(1.dp, Color(0xFF333845)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = template.replace("\n", " • "),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontSize = 11.sp, color = Color(0xFFCACDD4)),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Per-message color picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ЦВЕТ СООБЩЕНИЯ: ${accentColor.displayName.uppercase()}",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor.color,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ReminderAccentColor.values().forEach { option ->
                                val selected = accentColor == option
                                Surface(
                                    onClick = { accentColor = option },
                                    shape = CircleShape,
                                    color = option.color,
                                    border = BorderStroke(
                                        width = if (selected) 3.dp else 1.5.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(44.dp)
                                        .testTag("reminder_color_${option.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = option.displayName,
                                                tint = Color(0xFF0A0D12),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Schedule mode
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "КОГДА ПОКАЗЫВАТЬ",
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9EA3AE), fontFamily = FontFamily.Monospace)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReminderScheduleMode.values().forEach { mode ->
                                val selected = scheduleMode == mode
                                val color = if (mode == ReminderScheduleMode.RANDOM) ReminderAccentViolet else ReminderAccentCyan
                                Surface(
                                    onClick = { scheduleMode = mode },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) color.copy(alpha = 0.18f) else Color(0xFF1F222A),
                                    border = BorderStroke(1.dp, if (selected) color else Color(0xFF2E323D)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("reminder_mode_${mode.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (mode == ReminderScheduleMode.RANDOM) Icons.Default.Shuffle else Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = if (selected) color else Color(0xFF8F9194),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (mode == ReminderScheduleMode.RANDOM) "Рандомно" else "Фиксированно",
                                            style = TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) color else Color(0xFFCACDD4)
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        if (scheduleMode == ReminderScheduleMode.FIXED) {
                            Text(
                                text = "Интервал: ${formatReminderDurationRu(fixedIntervalSec)}",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReminderAccentCyan)
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(15, 30, 60, 300, 900, 1800, 3600, 7200).forEach { sec ->
                                    val selected = fixedIntervalSec == sec
                                    PresetChip(
                                        label = formatReminderDurationRu(sec),
                                        selected = selected,
                                        accent = ReminderAccentCyan,
                                        onClick = { fixedIntervalSec = sec }
                                    )
                                }
                            }
                            StepAdjustRow(
                                valueText = formatReminderDurationRu(fixedIntervalSec),
                                onMinus = {
                                    val step = if (fixedIntervalSec > 60) 60 else 5
                                    fixedIntervalSec = maxOf(5, fixedIntervalSec - step)
                                },
                                onPlus = {
                                    val step = if (fixedIntervalSec >= 60) 60 else 5
                                    fixedIntervalSec = minOf(86400, fixedIntervalSec + step)
                                }
                            )
                        } else {
                            Text(
                                text = "Случайно в окне: ${formatReminderDurationRu(randomMinSec)} — ${formatReminderDurationRu(randomMaxSec)}",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ReminderAccentViolet)
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Triple("Раз в час (5–60 м)", 300, 3600),
                                    Triple("Каждые 30 м (3–30 м)", 180, 1800),
                                    Triple("Каждые 15 м (2–15 м)", 120, 900),
                                    Triple("Часто (15–60 с)", 15, 60)
                                ).forEach { (title, minS, maxS) ->
                                    PresetChip(
                                        label = title,
                                        selected = randomMinSec == minS && randomMaxSec == maxS,
                                        accent = ReminderAccentViolet,
                                        onClick = {
                                            randomMinSec = minS
                                            randomMaxSec = maxS
                                        }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("От (мин.)", style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA3AE)))
                                    StepAdjustRow(
                                        valueText = formatReminderDurationRu(randomMinSec),
                                        onMinus = {
                                            val step = if (randomMinSec > 60) 60 else 5
                                            randomMinSec = maxOf(5, randomMinSec - step)
                                        },
                                        onPlus = {
                                            val step = if (randomMinSec >= 60) 60 else 5
                                            randomMinSec = minOf(randomMaxSec, randomMinSec + step)
                                        }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("До (макс.)", style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA3AE)))
                                    StepAdjustRow(
                                        valueText = formatReminderDurationRu(randomMaxSec),
                                        onMinus = {
                                            val step = if (randomMaxSec > 60) 60 else 5
                                            randomMaxSec = maxOf(randomMinSec, randomMaxSec - step)
                                        },
                                        onPlus = {
                                            val step = if (randomMaxSec >= 60) 60 else 5
                                            randomMaxSec = minOf(86400, randomMaxSec + step)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Display duration
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ПРОДОЛЖИТЕЛЬНОСТЬ ПОКАЗА: $displayDurationSec с",
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ReminderAccentGold, fontFamily = FontFamily.Monospace)
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(5, 10, 15, 20, 30, 60).forEach { sec ->
                                PresetChip(
                                    label = "$sec с",
                                    selected = displayDurationSec == sec,
                                    accent = ReminderAccentGold,
                                    onClick = { displayDurationSec = sec }
                                )
                            }
                        }
                        StepAdjustRow(
                            valueText = "$displayDurationSec с",
                            onMinus = { displayDurationSec = maxOf(3, displayDurationSec - 1) },
                            onPlus = { displayDurationSec = minOf(120, displayDurationSec + 1) }
                        )
                    }

                    // Personal sensory accompaniments
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ЛИЧНОЕ СОПРОВОЖДЕНИЕ",
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9EA3AE), fontFamily = FontFamily.Monospace)
                        )

                        SensoryToggleRow("Вибро", "Тактильный импульс при показе", Icons.Default.Vibration, vibrationEnabled, "reminder_toggle_vibro") {
                            vibrationEnabled = it
                        }
                        SensoryToggleRow("Экран", "Световая пульсация и подсветка экрана", Icons.Default.PhoneAndroid, screenFlashEnabled, "reminder_toggle_screen") {
                            screenFlashEnabled = it
                        }
                        val soundSubtitle = if (transitionSound == TransitionSound.CUSTOM_CHIME) {
                            "Свой звук: ${customSoundName ?: "файл не выбран"}"
                        } else {
                            "Короткий сигнал (${transitionSound.displayName})"
                        }
                        SensoryToggleRow("Звук", soundSubtitle, Icons.AutoMirrored.Filled.VolumeUp, soundEnabled, "reminder_toggle_sound") {
                            soundEnabled = it
                        }
                        if (soundEnabled) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TransitionSound.values().forEach { chime ->
                                    val label = if (chime == TransitionSound.CUSTOM_CHIME) {
                                        "📁 Свой звук"
                                    } else {
                                        "${chime.emoji} ${chime.displayName}"
                                    }
                                    PresetChip(
                                        label = label,
                                        selected = transitionSound == chime,
                                        accent = ReminderAccentCyan,
                                        onClick = {
                                            transitionSound = chime
                                            if (chime == TransitionSound.CUSTOM_CHIME) {
                                                if (customSoundPath == null) {
                                                    customSoundLauncher.launch("audio/*")
                                                } else {
                                                    ZenSynthesizer.getInstance().playReminderCustomSound(
                                                        context = context,
                                                        customSoundPath = customSoundPath
                                                    )
                                                }
                                            } else {
                                                ZenSynthesizer.getInstance().playChime(context, chime)
                                            }
                                        }
                                    )
                                }
                            }
                            CustomAudioPickerRow(
                                buttonLabel = if (customSoundName.isNullOrBlank()) "Выбрать свой звук" else "Свой звук: $customSoundName",
                                hasFile = !customSoundPath.isNullOrBlank(),
                                alwaysShowPreview = true,
                                accent = ReminderAccentCyan,
                                testTag = "reminder_pick_custom_sound_btn",
                                onPickClick = { customSoundLauncher.launch("audio/*") },
                                onPreviewClick = {
                                    if (transitionSound == TransitionSound.CUSTOM_CHIME && !customSoundPath.isNullOrBlank()) {
                                        ZenSynthesizer.getInstance().playReminderCustomSound(
                                            context = context,
                                            customSoundPath = customSoundPath
                                        )
                                    } else {
                                        val chimeToPlay = if (transitionSound == TransitionSound.CUSTOM_CHIME) {
                                            TransitionSound.BELL_CHIME
                                        } else {
                                            transitionSound
                                        }
                                        ZenSynthesizer.getInstance().playChime(context, chimeToPlay)
                                    }
                                },
                                onClearClick = {
                                    customSoundPath = null
                                    customSoundName = null
                                    if (transitionSound == TransitionSound.CUSTOM_CHIME) {
                                        transitionSound = TransitionSound.BELL_CHIME
                                    }
                                }
                            )
                        }

                        val melodySubtitle = if (reminderMelody == ReminderMelody.CUSTOM_MELODY) {
                            "Своя мелодия: ${customMelodyName ?: "файл не выбран"}"
                        } else {
                            "Мелодия (${reminderMelody.displayName})"
                        }
                        SensoryToggleRow("Мелодия", melodySubtitle, Icons.Default.MusicNote, melodyEnabled, "reminder_toggle_melody") {
                            melodyEnabled = it
                        }
                        if (melodyEnabled) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ReminderMelody.values().forEach { melody ->
                                    PresetChip(
                                        label = "${melody.emoji} ${melody.displayName}",
                                        selected = reminderMelody == melody,
                                        accent = ReminderAccentViolet,
                                        onClick = {
                                            reminderMelody = melody
                                            if (melody == ReminderMelody.CUSTOM_MELODY && customMelodyPath == null) {
                                                customMelodyLauncher.launch("audio/*")
                                            } else {
                                                ZenSynthesizer.getInstance().playReminderMelody(
                                                    melody = melody,
                                                    durationSec = 3,
                                                    customMelodyPath = customMelodyPath
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                            CustomAudioPickerRow(
                                buttonLabel = if (customMelodyName.isNullOrBlank()) "Выбрать свою мелодию" else "Своя мелодия: $customMelodyName",
                                hasFile = !customMelodyPath.isNullOrBlank(),
                                alwaysShowPreview = true,
                                accent = ReminderAccentViolet,
                                testTag = "reminder_pick_custom_melody_btn",
                                onPickClick = { customMelodyLauncher.launch("audio/*") },
                                onPreviewClick = {
                                    ZenSynthesizer.getInstance().playReminderMelody(
                                        melody = if (customMelodyPath != null && reminderMelody == ReminderMelody.CUSTOM_MELODY) {
                                            ReminderMelody.CUSTOM_MELODY
                                        } else {
                                            reminderMelody
                                        },
                                        durationSec = 4,
                                        customMelodyPath = customMelodyPath
                                    )
                                },
                                onClearClick = {
                                    ZenSynthesizer.getInstance().stopReminderMelody()
                                    customMelodyPath = null
                                    customMelodyName = null
                                    if (reminderMelody == ReminderMelody.CUSTOM_MELODY) {
                                        reminderMelody = ReminderMelody.LOTUS_CHORD
                                    }
                                }
                            )
                        }

                        SensoryToggleRow("Фонарик", "Световые вспышки вспышки камеры", Icons.Default.FlashlightOn, flashlightEnabled, "reminder_toggle_flash") {
                            flashlightEnabled = it
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF262A34))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Отмена", color = Color(0xFF9EA3AE))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanMsg = message.trim().ifBlank { "Посмотри на руки.\nПосмотри на окружающее пространство." }
                            val safeMin = minOf(randomMinSec, randomMaxSec).coerceAtLeast(5)
                            val safeMax = maxOf(randomMinSec, randomMaxSec).coerceAtLeast(safeMin)
                            val draft = initial.copy(
                                message = cleanMsg,
                                accentColor = accentColor,
                                scheduleMode = scheduleMode,
                                fixedIntervalSec = fixedIntervalSec.coerceAtLeast(5),
                                randomMinSec = safeMin,
                                randomMaxSec = safeMax,
                                displayDurationSec = displayDurationSec.coerceIn(3, 120),
                                vibrationEnabled = vibrationEnabled,
                                screenFlashEnabled = screenFlashEnabled,
                                soundEnabled = soundEnabled,
                                transitionSound = transitionSound,
                                customSoundPath = customSoundPath,
                                customSoundName = customSoundName,
                                melodyEnabled = melodyEnabled,
                                reminderMelody = reminderMelody,
                                customMelodyPath = customMelodyPath,
                                customMelodyName = customMelodyName,
                                flashlightEnabled = flashlightEnabled
                            )
                            val scheduled = if (draft.enabled) {
                                draft.copy(nextTriggerAtMs = System.currentTimeMillis() + computeNextReminderDelayMs(draft))
                            } else {
                                draft
                            }
                            onSave(scheduled)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor.color,
                            contentColor = Color(0xFF071112)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reminder_editor_save_btn")
                    ) {
                        Text("Сохранить", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else Color(0xFF21242D),
        border = BorderStroke(1.dp, if (selected) accent else Color(0xFF323643)),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) accent else Color(0xFFCACDD4)
                )
            )
        }
    }
}

@Composable
private fun StepAdjustRow(
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1F222A), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF2D313D), RoundedCornerShape(10.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMinus, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text(
            text = valueText,
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Monospace)
        )
        IconButton(onClick = onPlus, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun SensoryToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(12.dp),
        color = if (checked) Color(0xFF1B2428) else Color(0xFF1B1D24),
        border = BorderStroke(1.dp, if (checked) ReminderAccentCyan.copy(alpha = 0.4f) else Color(0xFF2B2E38)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) ReminderAccentCyan else Color(0xFF8F9194),
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Text(
                        text = subtitle,
                        style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA3AE)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF071112),
                    checkedTrackColor = ReminderAccentCyan
                )
            )
        }
    }
}

@Composable
private fun ReminderCollisionSettingsPanel(
    config: ReminderBehaviorConfig,
    onModeChange: (ReminderCollisionMode) -> Unit,
    onMinPauseChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF12151D))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("reminder_collision_settings_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "РЕЖИМ ПРИ СОВПАДЕНИИ НЕСКОЛЬКИХ",
            style = TextStyle(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9EA3AE),
                fontFamily = FontFamily.Monospace
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReminderCollisionMode.values().forEach { mode ->
                val selected = config.collisionMode == mode
                val accent = if (mode == ReminderCollisionMode.COMBINED) ReminderAccentViolet else ReminderAccentCyan
                Surface(
                    onClick = { onModeChange(mode) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.18f) else Color(0xFF1D2028),
                    border = BorderStroke(1.dp, if (selected) accent else Color(0xFF2D313D)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("reminder_collision_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (mode == ReminderCollisionMode.COMBINED) Icons.Default.Layers else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (selected) accent else Color(0xFF8F9194),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (mode == ReminderCollisionMode.COMBINED) "В одном окне" else "Поочерёдно",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) accent else Color(0xFFCACDD4)
                            )
                        )
                    }
                }
            }
        }

        Text(
            text = if (config.collisionMode == ReminderCollisionMode.COMBINED) {
                "Если несколько сообщений совпадут по времени, они откроются вместе в одном окне."
            } else {
                "Сообщения показываются строго по очереди, второе сработает после минимальной паузы."
            },
            style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA3AE))
        )

        Text(
            text = if (config.minPauseBetweenSec <= 0) {
                "МИНИМАЛЬНАЯ ПАУЗА МЕЖДУ ПОКАЗАМИ: БЕЗ ПАУЗЫ (0 с)"
            } else {
                "МИНИМАЛЬНАЯ ПАУЗА МЕЖДУ ПОКАЗАМИ: ${formatReminderDurationRu(config.minPauseBetweenSec)}"
            },
            style = TextStyle(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = ReminderAccentGold,
                fontFamily = FontFamily.Monospace
            )
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0, 30, 60, 120, 300, 600).forEach { sec ->
                PresetChip(
                    label = if (sec == 0) "0 с (сразу)" else formatReminderDurationRu(sec),
                    selected = config.minPauseBetweenSec == sec,
                    accent = ReminderAccentGold,
                    onClick = { onMinPauseChange(sec) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1F222A), RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFF2D313D), RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    val step = if (config.minPauseBetweenSec > 60) 60 else 15
                    onMinPauseChange(maxOf(0, config.minPauseBetweenSec - step))
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reminder_pause_minus")
            ) {
                Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Text(
                text = if (config.minPauseBetweenSec <= 0) "0 с" else formatReminderDurationRu(config.minPauseBetweenSec),
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Monospace)
            )
            IconButton(
                onClick = {
                    val step = if (config.minPauseBetweenSec >= 60) 60 else 15
                    onMinPauseChange(minOf(3600, config.minPauseBetweenSec + step))
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reminder_pause_plus")
            ) {
                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun CustomAudioPickerRow(
    buttonLabel: String,
    hasFile: Boolean,
    accent: Color,
    testTag: String,
    onPickClick: () -> Unit,
    onPreviewClick: () -> Unit,
    onClearClick: () -> Unit,
    alwaysShowPreview: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onPickClick,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Icon(
                imageVector = if (hasFile) Icons.Default.FolderOpen else Icons.Default.Upload,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = buttonLabel,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (hasFile || alwaysShowPreview) {
            Surface(
                onClick = onPreviewClick,
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    modifier = Modifier.padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Прослушать",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (hasFile) {
            IconButton(
                onClick = onClearClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Сбросить файл",
                    tint = Color(0xFF9EA3AE),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ReminderPopupOverlay(
    popup: ActiveReminderPopup?,
    onDismiss: () -> Unit
) {
    val active = popup ?: return
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ReminderPopupOverlayContent(active = active, onDismiss = onDismiss)
    }
}

@Composable
fun ReminderPopupOverlayContent(
    active: ActiveReminderPopup,
    onDismiss: () -> Unit
) {
    var secondsLeft by remember(active.triggeredAtMs) {
        mutableStateOf(active.displayDurationSec)
    }
    var progressFraction by remember(active.triggeredAtMs) {
        mutableStateOf(1f)
    }

    LaunchedEffect(active.triggeredAtMs) {
        val totalMs = maxOf(1000L, active.expiresAtMs - active.triggeredAtMs)
        while (true) {
            val remainingMs = active.expiresAtMs - System.currentTimeMillis()
            if (remainingMs <= 0L) {
                secondsLeft = 0
                progressFraction = 0f
                onDismiss()
                break
            }
            secondsLeft = kotlin.math.ceil(remainingMs / 1000.0).toInt().coerceAtLeast(1)
            progressFraction = (remainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            delay(100L)
        }
    }

    val remindersList = active.reminders
    val hasScreenFlash = remindersList.any { it.screenFlashEnabled }
    val hasVibro = remindersList.any { it.vibrationEnabled }
    val hasSound = remindersList.any { it.soundEnabled }
    val hasMelody = remindersList.any { it.melodyEnabled }
    val hasFlashlight = remindersList.any { it.flashlightEnabled }
    val isCombined = remindersList.size > 1
    val primaryColor = active.primary.accentColor.color

    val pulseTransition = rememberInfiniteTransition(label = "reminder_screen_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (hasScreenFlash) {
                    primaryColor.copy(alpha = pulseAlpha)
                } else {
                    Color.Black.copy(alpha = 0.55f)
                }
            )
            .then(
                if (hasScreenFlash) {
                    Modifier.border(4.dp, primaryColor.copy(alpha = pulseAlpha * 2.2f))
                } else {
                    Modifier
                }
            )
            .testTag("reminder_popup_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
        Card(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .pointerInput(Unit) {
                    detectTapGestures { }
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141821)),
            border = BorderStroke(
                width = 1.5.dp,
                color = primaryColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isCombined) "НАПОМИНАНИЯ (${remindersList.size})" else "НАПОМИНАНИЕ",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = primaryColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${secondsLeft} с",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryColor,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!isCombined) {
                    val singleItem = remindersList.firstOrNull()
                    val singleColor = singleItem?.accentColor?.color ?: primaryColor
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = singleColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, singleColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = singleItem?.message.orEmpty(),
                            style = TextStyle(
                                fontSize = 20.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("reminder_popup_message")
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState())
                            .testTag("reminder_popup_message"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        remindersList.forEachIndexed { idx, item ->
                            val itemColor = item.accentColor.color
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = itemColor.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, itemColor.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = itemColor.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, itemColor.copy(alpha = 0.5f)),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = TextStyle(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = itemColor,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.message,
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = primaryColor,
                    trackColor = Color(0xFF252A36),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasVibro) SensoryStatusPill("Вибро", Icons.Default.Vibration, true)
                    if (hasScreenFlash) SensoryStatusPill("Экран", Icons.Default.PhoneAndroid, true)
                    if (hasSound) SensoryStatusPill("Звук", Icons.AutoMirrored.Filled.VolumeUp, true)
                    if (hasMelody) SensoryStatusPill("Мелодия", Icons.Default.MusicNote, true)
                    if (hasFlashlight) SensoryStatusPill("Фонарик", Icons.Default.FlashlightOn, true)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        contentColor = Color(0xFF071112)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("reminder_popup_dismiss_btn")
                ) {
                    Text(
                        text = "Принято • Закрыть",
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}
