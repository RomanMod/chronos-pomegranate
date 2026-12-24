package com.example

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class InnerGazeLevel(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val emoji: String
) {
    CONTOURS(
        displayName = "1. Контуры",
        shortLabel = "Контуры",
        subtitle = "Простые силуэты (ложка, чашка, круг) против темноты и ряби",
        emoji = "⭕"
    ),
    VOLUME_DETAILS(
        displayName = "2. Объём и детали",
        shortLabel = "Объём",
        subtitle = "Яблоко, свеча, камень: форма → цвет → блик → текстура",
        emoji = "🍎"
    ),
    SENSORY_SOUND(
        displayName = "3. Звук и ощущения",
        shortLabel = "Ощущения",
        subtitle = "Отпечаток звука, запаха соснового леса и тепла в голове",
        emoji = "🎧"
    ),
    EVENING_REVIEW(
        displayName = "4. Пересмотр дня",
        shortLabel = "Вечер / Сны",
        subtitle = "Спокойное восстановление сцен дня перед сном для ярких снов",
        emoji = "🌙"
    ),
    CUSTOM_OBJECT(
        displayName = "5. Свой объект",
        shortLabel = "Свой объект",
        subtitle = "Своё фото с камеры, из галереи или картинка из интернета",
        emoji = "📷"
    )
}

enum class InnerGazeSessionMode(
    val displayName: String,
    val shortLabel: String,
    val defaultHoldSec: Int
) {
    MICRO_IMPULSE("Быстрый импульс (2–3 мин)", "Быстрый импульс", 15),
    FULL_PRACTICE("Обычная тренировка", "Тренировка", 25)
}

enum class InnerGazePhase(val title: String, val shortLabel: String) {
    LOOK_FIXATE("Смотрите и запоминайте", "СМОТРИТЕ"),
    HOLD_DARK_SCREEN("Закройте глаза • Внутренний экран", "УДЕРЖИВАЙТЕ"),
    REST_PHASE("Короткий отдых", "ОТДЫХ")
}

enum class InnerGazeClarityRating(val displayName: String, val emoji: String, val score: Int) {
    DARK_RIPPLE("Темно / рябь", "🌑", 1),
    SILHOUETTE("Силуэт", "🌗", 2),
    STEADY("Устойчиво", "🌔", 3),
    VIVID_DETAILS("Ярко с деталями", "🌕", 4)
}

enum class InnerGazeCustomSource(val displayName: String) {
    CAMERA("Камера"),
    GALLERY("Галерея"),
    URL("Интернет")
}

enum class InnerGazeBuiltinVisual {
    CIRCLE,
    SPOON,
    CUP,
    KEY,
    APPLE,
    CANDLE,
    STONE,
    LEAF,
    SOUND_WAVE,
    PINE_FOREST,
    DAY_MORNING,
    DAY_CONVERSATION,
    DAY_EVENING
}

data class InnerGazePromptItem(
    val id: String,
    val title: String,
    val level: InnerGazeLevel,
    val visual: InnerGazeBuiltinVisual?,
    val lookHint: String,
    val scanHint: String,
    val detailCue: String
)

@JsonClass(generateAdapter = true)
data class InnerGazeCustomObject(
    val id: String,
    val title: String,
    val source: InnerGazeCustomSource,
    val localPath: String,
    val sourceUrl: String = "",
    val createdAtMs: Long = 0L
)

data class InnerGazeProgressStats(
    val todayDateIso: String,
    val todayCount: Int,
    val dailyGoal: Int,
    val totalSessions: Int,
    val bestHoldSec: Int,
    val lastClarity: InnerGazeClarityRating?,
    val lastObjectTitle: String
)

data class InnerGazeSessionConfig(
    val level: InnerGazeLevel = InnerGazeLevel.CONTOURS,
    val mode: InnerGazeSessionMode = InnerGazeSessionMode.FULL_PRACTICE,
    val showReferenceBeforeHold: Boolean = true,
    val contourScanCueEnabled: Boolean = true,
    val voiceGuideEnabled: Boolean = true,
    val lookSec: Int = 8,
    val holdSec: Int = 25,
    val restSec: Int = 5,
    val dailyGoal: Int = 10,
    val activeCustomObjectId: String? = null
)

fun innerGazePromptsForLevel(level: InnerGazeLevel): List<InnerGazePromptItem> = when (level) {
    InnerGazeLevel.CONTOURS -> listOf(
        InnerGazePromptItem(
            id = "contour_circle",
            title = "Светящийся круг",
            level = level,
            visual = InnerGazeBuiltinVisual.CIRCLE,
            lookHint = "Запомните простую ровную линию круга.",
            scanHint = "Образ тает? Медленно ведите внимание по кругу по часовой стрелке.",
            detailCue = "Держите только край линии — не напрягайте глаза."
        ),
        InnerGazePromptItem(
            id = "contour_spoon",
            title = "Ложка",
            level = level,
            visual = InnerGazeBuiltinVisual.SPOON,
            lookHint = "Осмотрите овал черпака и ровную ручку ложки.",
            scanHint = "Пройдите вниманием от кончика ручки вокруг черпака и обратно.",
            detailCue = "Если исчезает — скользите по металлическому контуру."
        ),
        InnerGazePromptItem(
            id = "contour_cup",
            title = "Чашка",
            level = level,
            visual = InnerGazeBuiltinVisual.CUP,
            lookHint = "Отметьте силуэт чашки, верхний овал и изгиб ручки.",
            scanHint = "Обведите внутренним взглядом левый край, дно и дугу ручки.",
            detailCue = "Лёгкое сканирование края удерживает форму без усилия."
        ),
        InnerGazePromptItem(
            id = "contour_key",
            title = "Ключ",
            level = level,
            visual = InnerGazeBuiltinVisual.KEY,
            lookHint = "Запомните кольцо ключа, стержень и зубцы на конце.",
            scanHint = "Пройдите по кольцу и пересчитайте мысленно зубцы по краю.",
            detailCue = "Чёткий контур важнее яркости цвета."
        )
    )

    InnerGazeLevel.VOLUME_DETAILS -> listOf(
        InnerGazePromptItem(
            id = "volume_apple",
            title = "Сочное яблоко",
            level = level,
            visual = InnerGazeBuiltinVisual.APPLE,
            lookHint = "Яблоко с каплями росы, бликом света на боку и текстурой кожуры.",
            scanHint = "Ведите взгляд по боку яблока, затем перенесите внимание на блик.",
            detailCue = "Добавьте слои: форма → красный цвет → белый блик → капля росы."
        ),
        InnerGazePromptItem(
            id = "volume_candle",
            title = "Пламя свечи",
            level = level,
            visual = InnerGazeBuiltinVisual.CANDLE,
            lookHint = "Тёплое пламя, мягкое свечение вокруг фитиля и цилиндр воска.",
            scanHint = "Обведите каплевидный контур пламени от фитиля вверх.",
            detailCue = "Почувствуйте контраст светлого огня на тёмном экране."
        ),
        InnerGazePromptItem(
            id = "volume_stone",
            title = "Гладкий камень",
            level = level,
            visual = InnerGazeBuiltinVisual.STONE,
            lookHint = "Объёмный речной камень со светлым верхним краем и тенью снизу.",
            scanHint = "Проведите вниманием по округлому краю, ощущая гладкость.",
            detailCue = "Удерживайте светлую грань и прохладную текстуру."
        ),
        InnerGazePromptItem(
            id = "volume_leaf",
            title = "Зелёный лист",
            level = level,
            visual = InnerGazeBuiltinVisual.LEAF,
            lookHint = "Лист с центральной жилкой, тонкими прожилками и капелькой.",
            scanHint = "Скользите вниманием вдоль зубчатого края и центральной жилки.",
            detailCue = "Не держите всё сразу — рассматривайте мелкие прожилки."
        )
    )

    InnerGazeLevel.SENSORY_SOUND -> listOf(
        InnerGazePromptItem(
            id = "sensory_forest",
            title = "Сосновый лес и кора",
            level = level,
            visual = InnerGazeBuiltinVisual.PINE_FOREST,
            lookHint = "Вспомните шероховатую кору дерева и свежий запах хвои.",
            scanHint = "Пройдите вниманием по трещинкам коры и ощутите хвойный воздух.",
            detailCue = "Подключите осязание и запах — это снимает напряжение."
        ),
        InnerGazePromptItem(
            id = "sensory_sound",
            title = "Отпечаток звука",
            level = level,
            visual = InnerGazeBuiltinVisual.SOUND_WAVE,
            lookHint = "Мысленно воспроизведите знакомый звук: звон колокольчика или шум дождя.",
            scanHint = "Отслеживайте волну затухания звука на внутреннем экране.",
            detailCue = "Услышьте тембр, громкость и тишину после него."
        ),
        InnerGazePromptItem(
            id = "sensory_tea",
            title = "Тёплая кружка",
            level = level,
            visual = InnerGazeBuiltinVisual.CUP,
            lookHint = "Представьте тепло керамики в ладонях и аромат горячего чая.",
            scanHint = "Проведите вниманием по тёплому краю кружки и лёгкому пару.",
            detailCue = "Соедините визуальный контур и ощущение тепла."
        )
    )

    InnerGazeLevel.EVENING_REVIEW -> listOf(
        InnerGazePromptItem(
            id = "evening_morning",
            title = "Утро дня",
            level = level,
            visual = InnerGazeBuiltinVisual.DAY_MORNING,
            lookHint = "Вспомните одну яркую сцену сегодняшнего утра: свет, предметы, угол обзора.",
            scanHint = "Проведите внимание по контурам комнаты или улицы из того момента.",
            detailCue = "Спокойный пересмотр укрепляет память и делает сны детальнее."
        ),
        InnerGazePromptItem(
            id = "evening_conversation",
            title = "Лицо и разговор",
            level = level,
            visual = InnerGazeBuiltinVisual.DAY_CONVERSATION,
            lookHint = "Увидьте лицо человека, с которым вы сегодня общались, или место встречи.",
            scanHint = "Мягко обведите овал лица и детали одежды без оценки.",
            detailCue = "Отмечайте детали спокойно — как наблюдатель в кино."
        ),
        InnerGazePromptItem(
            id = "evening_route",
            title = "Фрагмент дороги или дела",
            level = level,
            visual = InnerGazeBuiltinVisual.DAY_EVENING,
            lookHint = "Воспроизведите цвет, предмет или кадр из дневной прогулки или дела.",
            scanHint = "Пройдите вниманием по краю самого заметного объекта в сцене.",
            detailCue = "Плавное внимание перед сном строит мост к осознанным снам."
        )
    )

    InnerGazeLevel.CUSTOM_OBJECT -> listOf(
        InnerGazePromptItem(
            id = "custom_default",
            title = "Свой объект",
            level = level,
            visual = null,
            lookHint = "Изучите ключевой силуэт и 2–3 яркие детали вашего объекта.",
            scanHint = "Если образ тает, медленно обведите его внешний край внутренним взором.",
            detailCue = "Запоминайте не название предмета, а свет, форму и текстуру."
        )
    )
}

fun computeInnerGazeContourScanCueTriggered(
    phase: InnerGazePhase,
    progress: Float
): Boolean = phase == InnerGazePhase.HOLD_DARK_SCREEN && progress >= 0.42f

fun computeInnerGazeDayDateString(epochMillis: Long = System.currentTimeMillis()): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMillis))
}

fun recordInnerGazeAttempt(
    stats: InnerGazeProgressStats,
    holdSec: Int,
    clarity: InnerGazeClarityRating,
    objectTitle: String,
    todayDateIso: String = computeInnerGazeDayDateString()
): InnerGazeProgressStats {
    val nextTodayCount = if (stats.todayDateIso == todayDateIso) {
        stats.todayCount + 1
    } else {
        1
    }
    return stats.copy(
        todayDateIso = todayDateIso,
        todayCount = nextTodayCount,
        totalSessions = stats.totalSessions + 1,
        bestHoldSec = maxOf(stats.bestHoldSec, holdSec),
        lastClarity = clarity,
        lastObjectTitle = objectTitle
    )
}

private val innerGazeMoshi: Moshi by lazy { Moshi.Builder().build() }
private val innerGazeCustomListAdapter by lazy {
    val listType = Types.newParameterizedType(List::class.java, InnerGazeCustomObject::class.java)
    innerGazeMoshi.adapter<List<InnerGazeCustomObject>>(listType)
}

fun serializeInnerGazeCustomObjectsJson(objects: List<InnerGazeCustomObject>): String {
    return innerGazeCustomListAdapter.toJson(objects)
}

fun deserializeInnerGazeCustomObjectsJson(raw: String?): List<InnerGazeCustomObject> {
    if (raw.isNullOrBlank()) return emptyList()
    return try {
        innerGazeCustomListAdapter.fromJson(raw).orEmpty()
    } catch (_: Exception) {
        emptyList()
    }
}

private const val PREF_IG_LEVEL = "inner_gaze_level"
private const val PREF_IG_MODE = "inner_gaze_mode"
private const val PREF_IG_SHOW_REF = "inner_gaze_show_ref"
private const val PREF_IG_CONTOUR_CUE = "inner_gaze_contour_cue"
private const val PREF_IG_VOICE_GUIDE = "inner_gaze_voice_guide"
private const val PREF_IG_LOOK_SEC = "inner_gaze_look_sec"
private const val PREF_IG_HOLD_SEC = "inner_gaze_hold_sec"
private const val PREF_IG_REST_SEC = "inner_gaze_rest_sec"
private const val PREF_IG_DAILY_GOAL = "inner_gaze_daily_goal"
private const val PREF_IG_ACTIVE_CUSTOM_ID = "inner_gaze_active_custom_id"
private const val PREF_IG_CUSTOM_OBJECTS = "inner_gaze_custom_objects_json"
private const val PREF_IG_TODAY_DATE = "inner_gaze_today_date"
private const val PREF_IG_TODAY_COUNT = "inner_gaze_today_count"
private const val PREF_IG_TOTAL_SESSIONS = "inner_gaze_total_sessions"
private const val PREF_IG_BEST_HOLD_SEC = "inner_gaze_best_hold_sec"
private const val PREF_IG_LAST_CLARITY = "inner_gaze_last_clarity"
private const val PREF_IG_LAST_TITLE = "inner_gaze_last_title"

fun loadInnerGazeConfig(prefs: SharedPreferences): InnerGazeSessionConfig {
    val level = try {
        InnerGazeLevel.valueOf(prefs.getString(PREF_IG_LEVEL, InnerGazeLevel.CONTOURS.name) ?: InnerGazeLevel.CONTOURS.name)
    } catch (_: Exception) {
        InnerGazeLevel.CONTOURS
    }
    val mode = try {
        InnerGazeSessionMode.valueOf(prefs.getString(PREF_IG_MODE, InnerGazeSessionMode.FULL_PRACTICE.name) ?: InnerGazeSessionMode.FULL_PRACTICE.name)
    } catch (_: Exception) {
        InnerGazeSessionMode.FULL_PRACTICE
    }
    return InnerGazeSessionConfig(
        level = level,
        mode = mode,
        showReferenceBeforeHold = prefs.getBoolean(PREF_IG_SHOW_REF, true),
        contourScanCueEnabled = prefs.getBoolean(PREF_IG_CONTOUR_CUE, true),
        voiceGuideEnabled = prefs.getBoolean(PREF_IG_VOICE_GUIDE, true),
        lookSec = prefs.getInt(PREF_IG_LOOK_SEC, 8).coerceIn(3, 20),
        holdSec = prefs.getInt(PREF_IG_HOLD_SEC, 25).coerceIn(10, 60),
        restSec = prefs.getInt(PREF_IG_REST_SEC, 5).coerceIn(3, 15),
        dailyGoal = prefs.getInt(PREF_IG_DAILY_GOAL, 10).coerceIn(5, 20),
        activeCustomObjectId = prefs.getString(PREF_IG_ACTIVE_CUSTOM_ID, null)
    )
}

fun saveInnerGazeConfig(prefs: SharedPreferences, config: InnerGazeSessionConfig) {
    prefs.edit()
        .putString(PREF_IG_LEVEL, config.level.name)
        .putString(PREF_IG_MODE, config.mode.name)
        .putBoolean(PREF_IG_SHOW_REF, config.showReferenceBeforeHold)
        .putBoolean(PREF_IG_CONTOUR_CUE, config.contourScanCueEnabled)
        .putBoolean(PREF_IG_VOICE_GUIDE, config.voiceGuideEnabled)
        .putInt(PREF_IG_LOOK_SEC, config.lookSec)
        .putInt(PREF_IG_HOLD_SEC, config.holdSec)
        .putInt(PREF_IG_REST_SEC, config.restSec)
        .putInt(PREF_IG_DAILY_GOAL, config.dailyGoal)
        .putString(PREF_IG_ACTIVE_CUSTOM_ID, config.activeCustomObjectId)
        .apply()
}

fun loadInnerGazeStats(
    prefs: SharedPreferences,
    todayDateIso: String = computeInnerGazeDayDateString()
): InnerGazeProgressStats {
    val savedDate = prefs.getString(PREF_IG_TODAY_DATE, todayDateIso) ?: todayDateIso
    val savedTodayCount = if (savedDate == todayDateIso) prefs.getInt(PREF_IG_TODAY_COUNT, 0) else 0
    val goal = prefs.getInt(PREF_IG_DAILY_GOAL, 10).coerceIn(5, 20)
    val lastClarityRaw = prefs.getString(PREF_IG_LAST_CLARITY, null)
    val lastClarity = lastClarityRaw?.let {
        try {
            InnerGazeClarityRating.valueOf(it)
        } catch (_: Exception) {
            null
        }
    }
    return InnerGazeProgressStats(
        todayDateIso = todayDateIso,
        todayCount = savedTodayCount,
        dailyGoal = goal,
        totalSessions = prefs.getInt(PREF_IG_TOTAL_SESSIONS, 0),
        bestHoldSec = prefs.getInt(PREF_IG_BEST_HOLD_SEC, 0),
        lastClarity = lastClarity,
        lastObjectTitle = prefs.getString(PREF_IG_LAST_TITLE, "") ?: ""
    )
}

fun saveInnerGazeStats(prefs: SharedPreferences, stats: InnerGazeProgressStats) {
    prefs.edit()
        .putString(PREF_IG_TODAY_DATE, stats.todayDateIso)
        .putInt(PREF_IG_TODAY_COUNT, stats.todayCount)
        .putInt(PREF_IG_TOTAL_SESSIONS, stats.totalSessions)
        .putInt(PREF_IG_BEST_HOLD_SEC, stats.bestHoldSec)
        .putString(PREF_IG_LAST_CLARITY, stats.lastClarity?.name)
        .putString(PREF_IG_LAST_TITLE, stats.lastObjectTitle)
        .apply()
}

fun loadInnerGazeCustomObjects(prefs: SharedPreferences): List<InnerGazeCustomObject> {
    return deserializeInnerGazeCustomObjectsJson(prefs.getString(PREF_IG_CUSTOM_OBJECTS, null))
}

fun saveInnerGazeCustomObjects(prefs: SharedPreferences, list: List<InnerGazeCustomObject>) {
    prefs.edit()
        .putString(PREF_IG_CUSTOM_OBJECTS, serializeInnerGazeCustomObjectsJson(list))
        .apply()
}

private fun ensureInnerGazeDir(context: Context): File {
    val dir = File(context.filesDir, "inner_gaze")
    if (!dir.exists()) dir.mkdirs()
    return dir
}

fun createInnerGazeCameraOutputFile(context: Context): File {
    val dir = ensureInnerGazeDir(context)
    return File(dir, "camera_${System.currentTimeMillis()}.jpg")
}

fun getInnerGazeFileProviderUri(context: Context, file: File): Uri {
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun decodeDownscaledBitmap(bytes: ByteArray, maxDim: Int = 1280): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
    val maxSide = maxOf(raw.width, raw.height)
    if (maxSide <= maxDim) return raw
    val ratio = maxDim.toFloat() / maxSide.toFloat()
    val targetW = (raw.width * ratio).toInt().coerceAtLeast(1)
    val targetH = (raw.height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(raw, targetW, targetH, true).also {
        if (it != raw) raw.recycle()
    }
}

suspend fun saveInnerGazeImageFromUri(
    context: Context,
    uri: Uri,
    prefix: String = "gallery"
): Result<String> = withContext(Dispatchers.IO) {
    try {
        val bytes = context.contentResolver.openInputStream(uri)?.use {
            ExternalMediaIntent.readBytesWithLimit(it, ExternalMediaIntent.MAX_INNER_GAZE_LOCAL_IMAGE_BYTES)
        } ?: return@withContext Result.failure(IllegalStateException("Не удалось прочитать выбранное изображение."))
        val bitmap = decodeDownscaledBitmap(bytes)
            ?: return@withContext Result.failure(IllegalArgumentException("Файл не является корректным изображением."))
        val safePrefix = ExternalMediaIntent.sanitizeFileName(prefix, "gallery")
        val dir = ensureInnerGazeDir(context)
        val outFile = File(dir, "${safePrefix}_${System.currentTimeMillis()}.jpg")
        if (!ExternalMediaIntent.isFileInsideDir(outFile, dir)) {
            bitmap.recycle()
            return@withContext Result.failure(IllegalArgumentException("Недопустимый путь сохранения."))
        }
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        bitmap.recycle()
        Result.success(outFile.absolutePath)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private val innerGazeHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()
}

suspend fun downloadInnerGazeImageFromUrl(
    context: Context,
    urlString: String
): Result<String> = withContext(Dispatchers.IO) {
    var currentUrl = urlString.trim()
    if (!ExternalMediaIntent.isHttpOrHttpsUrl(currentUrl)) {
        return@withContext Result.failure(IllegalArgumentException("Ссылка должна начинаться с http:// или https://"))
    }
    try {
        var hops = 0
        while (hops < 4) {
            if (!ExternalMediaIntent.isSafeRemoteImageUrl(currentUrl)) {
                return@withContext Result.failure(IllegalArgumentException("Недопустимый или недоступный адрес изображения."))
            }
            val request = Request.Builder()
                .url(currentUrl)
                .header("User-Agent", "ChronosApp/1.0")
                .build()
            innerGazeHttpClient.newCall(request).execute().use { response ->
                if (response.isRedirect) {
                    val location = response.header("Location")
                        ?: return@withContext Result.failure(IllegalStateException("Пустой редирект сервера."))
                    val resolved = response.request.url.resolve(location)?.toString()
                        ?: return@withContext Result.failure(IllegalArgumentException("Некорректный редирект."))
                    currentUrl = resolved
                    hops++
                    return@use
                }
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Ошибка загрузки: код ${response.code}"))
                }
                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Пустой ответ сервера."))
                val contentLength = body.contentLength()
                if (contentLength > ExternalMediaIntent.MAX_INNER_GAZE_REMOTE_IMAGE_BYTES) {
                    return@withContext Result.failure(IllegalArgumentException("Изображение слишком большое (более 15 МБ)."))
                }
                val bytes = body.byteStream().use { stream ->
                    ExternalMediaIntent.readBytesWithLimit(stream, ExternalMediaIntent.MAX_INNER_GAZE_REMOTE_IMAGE_BYTES)
                }
                val bitmap = decodeDownscaledBitmap(bytes)
                    ?: return@withContext Result.failure(IllegalArgumentException("По ссылке не найдено изображение (JPG/PNG/WebP)."))
                val outFile = File(ensureInnerGazeDir(context), "web_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                bitmap.recycle()
                return@withContext Result.success(outFile.absolutePath)
            }
        }
        Result.failure(IllegalStateException("Слишком много перенаправлений при загрузке изображения."))
    } catch (e: Exception) {
        Result.failure(e)
    }
}

fun loadLocalInnerGazeBitmap(path: String?): ImageBitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val file = File(path)
        if (!file.exists()) return null
        val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
        BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

internal class InnerGazeVoiceController(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        val ru = Locale("ru", "RU")
                        val res = tts?.setLanguage(ru)
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            tts?.setLanguage(Locale.getDefault())
                        }
                        tts?.setSpeechRate(0.92f)
                        isReady = true
                    } catch (_: Throwable) {
                        isReady = false
                    }
                }
            }
        } catch (_: Throwable) {
            tts = null
            isReady = false
        }
    }

    fun speak(text: String, volume: Float, enabled: Boolean) {
        if (!enabled || !isReady || text.isBlank()) return
        val gain = computePerceptualAudioGain(volume)
        if (gain <= 0f) return
        try {
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, gain.coerceIn(0.05f, 1.0f))
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "ig_${System.nanoTime()}")
        } catch (_: Throwable) {
            // ignore on devices without active TTS service
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        isReady = false
    }
}

@Composable
fun GlowingInnerGazeMascot(scale: Float, color: Color) {
    Canvas(modifier = Modifier.size(90.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val w = 36.dp.toPx() * (0.92f + 0.08f * scale)
        val h = 21.dp.toPx() * (0.85f + 0.15f * scale)

        val eyePath = Path().apply {
            moveTo(center.x - w, center.y)
            quadraticBezierTo(center.x, center.y - h * 1.45f, center.x + w, center.y)
            quadraticBezierTo(center.x, center.y + h * 1.45f, center.x - w, center.y)
            close()
        }
        drawPath(path = eyePath, color = color.copy(alpha = 0.14f))
        drawPath(path = eyePath, color = color, style = Stroke(width = 2.4.dp.toPx()))

        val irisRadius = 11.dp.toPx() * (0.88f + 0.14f * scale)
        drawCircle(
            color = color.copy(alpha = 0.28f),
            radius = irisRadius,
            center = center
        )
        drawCircle(
            color = color,
            radius = irisRadius,
            center = center,
            style = Stroke(width = 1.8.dp.toPx())
        )
        val pupilRadius = 4.6.dp.toPx() * (0.8f + 0.3f * scale)
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = pupilRadius,
            center = center
        )
        drawCircle(
            color = Color.White,
            radius = 2.dp.toPx(),
            center = Offset(center.x - irisRadius * 0.35f, center.y - irisRadius * 0.35f)
        )
    }
}

@Composable
fun InnerGazeObjectCanvas(
    visual: InnerGazeBuiltinVisual?,
    customBitmap: ImageBitmap?,
    phase: InnerGazePhase,
    phaseProgress: Float,
    contourScanHighlighted: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val clampedProgress = phaseProgress.coerceIn(0f, 1f)
    val isDarkHold = phase == InnerGazePhase.HOLD_DARK_SCREEN
    val isRest = phase == InnerGazePhase.REST_PHASE

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isDarkHold) Color(0xFF06070A) else Color(0xFF10131A))
            .border(
                width = if (isDarkHold) 1.5.dp else 2.dp,
                color = if (isDarkHold) {
                    accentColor.copy(alpha = if (contourScanHighlighted) 0.65f else 0.25f)
                } else {
                    accentColor.copy(alpha = 0.72f)
                },
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!isDarkHold && !isRest && customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Свой объект для внутреннего взора",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .clip(CircleShape)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f

            if (isDarkHold) {
                // Dark screen: subtle progress sweep & moving contour-scan point
                drawCircle(
                    color = accentColor.copy(alpha = 0.08f),
                    radius = r * 0.72f,
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawArc(
                    color = accentColor.copy(alpha = 0.52f),
                    startAngle = -90f,
                    sweepAngle = 360f * clampedProgress,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 0.86f, c.y - r * 0.86f),
                    size = Size(r * 1.72f, r * 1.72f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                if (contourScanHighlighted) {
                    val scanAngle = (-90.0 + (clampedProgress * 720.0)) * PI / 180.0
                    val dotPos = Offset(
                        x = c.x + (r * 0.62f * cos(scanAngle).toFloat()),
                        y = c.y + (r * 0.62f * sin(scanAngle).toFloat())
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.8f), Color.Transparent),
                            center = dotPos,
                            radius = 16.dp.toPx()
                        ),
                        radius = 16.dp.toPx(),
                        center = dotPos
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 4.dp.toPx(),
                        center = dotPos
                    )
                }
                return@Canvas
            }

            if (isRest) {
                val pulse = 0.25f + 0.12f * sin(clampedProgress * PI.toFloat())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.25f), Color.Transparent),
                        center = c,
                        radius = r * pulse * 2f
                    ),
                    radius = r * pulse * 2f,
                    center = c
                )
                return@Canvas
            }

            if (customBitmap == null) {
                drawBuiltinInnerGazeVisual(
                    visual = visual ?: InnerGazeBuiltinVisual.CIRCLE,
                    center = c,
                    radius = r * 0.68f,
                    accentColor = accentColor
                )
            } else {
                // Subtle focus ring around custom photo
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = r - 10.dp.toPx(),
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Look timer progress arc around outer edge
            drawArc(
                color = accentColor.copy(alpha = 0.85f),
                startAngle = -90f,
                sweepAngle = 360f * (1f - clampedProgress),
                useCenter = false,
                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBuiltinInnerGazeVisual(
    visual: InnerGazeBuiltinVisual,
    center: Offset,
    radius: Float,
    accentColor: Color
) {
    when (visual) {
        InnerGazeBuiltinVisual.CIRCLE -> {
            drawCircle(
                color = accentColor.copy(alpha = 0.14f),
                radius = radius * 0.72f,
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = radius * 0.72f,
                center = center,
                style = Stroke(width = 3.5.dp.toPx())
            )
            drawCircle(
                color = accentColor,
                radius = 4.dp.toPx(),
                center = center
            )
        }

        InnerGazeBuiltinVisual.SPOON -> {
            val bowlCenter = Offset(center.x, center.y - radius * 0.36f)
            drawOval(
                color = Color(0xFFDDE4F0).copy(alpha = 0.22f),
                topLeft = Offset(bowlCenter.x - radius * 0.28f, bowlCenter.y - radius * 0.38f),
                size = Size(radius * 0.56f, radius * 0.76f)
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(bowlCenter.x - radius * 0.28f, bowlCenter.y - radius * 0.38f),
                size = Size(radius * 0.56f, radius * 0.76f),
                style = Stroke(width = 3.dp.toPx())
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, bowlCenter.y + radius * 0.38f),
                end = Offset(center.x, center.y + radius * 0.85f),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = accentColor.copy(alpha = 0.85f),
                start = Offset(bowlCenter.x - radius * 0.12f, bowlCenter.y - radius * 0.2f),
                end = Offset(bowlCenter.x - radius * 0.14f, bowlCenter.y + radius * 0.08f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        InnerGazeBuiltinVisual.CUP -> {
            val bodyLeft = center.x - radius * 0.42f
            val bodyTop = center.y - radius * 0.34f
            val bodyW = radius * 0.74f
            val bodyH = radius * 0.74f
            drawRoundRect(
                color = accentColor.copy(alpha = 0.2f),
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
            // Handle
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(bodyLeft + bodyW - 6.dp.toPx(), bodyTop + bodyH * 0.22f),
                size = Size(radius * 0.34f, bodyH * 0.52f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            // Saucer line
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(bodyLeft - radius * 0.15f, bodyTop + bodyH + 8.dp.toPx()),
                end = Offset(bodyLeft + bodyW + radius * 0.2f, bodyTop + bodyH + 8.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        InnerGazeBuiltinVisual.KEY -> {
            val ringCenter = Offset(center.x - radius * 0.42f, center.y)
            drawCircle(
                color = Color(0xFFFFD57A),
                radius = radius * 0.26f,
                center = ringCenter,
                style = Stroke(width = 3.2.dp.toPx())
            )
            drawLine(
                color = Color(0xFFFFD57A),
                start = Offset(ringCenter.x + radius * 0.26f, center.y),
                end = Offset(center.x + radius * 0.65f, center.y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFD57A),
                start = Offset(center.x + radius * 0.36f, center.y),
                end = Offset(center.x + radius * 0.36f, center.y + radius * 0.24f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFD57A),
                start = Offset(center.x + radius * 0.56f, center.y),
                end = Offset(center.x + radius * 0.56f, center.y + radius * 0.28f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        InnerGazeBuiltinVisual.APPLE -> {
            val appleCenter = Offset(center.x, center.y + radius * 0.08f)
            val rA = radius * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF6D5A), Color(0xFFD32F2F), Color(0xFF7B1616)),
                    center = Offset(appleCenter.x - rA * 0.25f, appleCenter.y - rA * 0.28f),
                    radius = rA * 1.45f
                ),
                radius = rA,
                center = appleCenter
            )
            drawCircle(
                color = Color(0xFFFFB2A8).copy(alpha = 0.65f),
                radius = rA,
                center = appleCenter,
                style = Stroke(width = 1.8.dp.toPx())
            )
            // Specular highlight & dew droplet
            drawOval(
                color = Color.White.copy(alpha = 0.72f),
                topLeft = Offset(appleCenter.x - rA * 0.45f, appleCenter.y - rA * 0.42f),
                size = Size(rA * 0.26f, rA * 0.44f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 3.dp.toPx(),
                center = Offset(appleCenter.x + rA * 0.32f, appleCenter.y - rA * 0.1f)
            )
            // Stem & leaf
            drawLine(
                color = Color(0xFF8D6E63),
                start = Offset(appleCenter.x, appleCenter.y - rA * 0.85f),
                end = Offset(appleCenter.x + rA * 0.12f, appleCenter.y - rA * 1.24f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            val leaf = Path().apply {
                moveTo(appleCenter.x + rA * 0.08f, appleCenter.y - rA * 1.08f)
                quadraticBezierTo(
                    appleCenter.x + rA * 0.55f,
                    appleCenter.y - rA * 1.35f,
                    appleCenter.x + rA * 0.48f,
                    appleCenter.y - rA * 0.92f
                )
                close()
            }
            drawPath(leaf, color = Color(0xFF66BB6A))
        }

        InnerGazeBuiltinVisual.CANDLE -> {
            val waxTop = center.y
            val waxW = radius * 0.42f
            val waxH = radius * 0.76f
            drawRoundRect(
                color = Color(0xFFF3E5CF),
                topLeft = Offset(center.x - waxW / 2f, waxTop),
                size = Size(waxW, waxH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Flame glow + body
            val flameCenter = Offset(center.x, waxTop - radius * 0.35f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB74D).copy(alpha = 0.55f), Color.Transparent),
                    center = flameCenter,
                    radius = radius * 0.55f
                ),
                radius = radius * 0.55f,
                center = flameCenter
            )
            val flame = Path().apply {
                moveTo(center.x, waxTop - radius * 0.08f)
                quadraticBezierTo(center.x - radius * 0.24f, flameCenter.y, center.x, waxTop - radius * 0.72f)
                quadraticBezierTo(center.x + radius * 0.24f, flameCenter.y, center.x, waxTop - radius * 0.08f)
                close()
            }
            drawPath(flame, color = Color(0xFFFFB300))
        }

        InnerGazeBuiltinVisual.STONE -> {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFB5BDC8), Color(0xFF68717D), Color(0xFF3E444D))
                ),
                topLeft = Offset(center.x - radius * 0.68f, center.y - radius * 0.42f),
                size = Size(radius * 1.36f, radius * 0.84f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(center.x - radius * 0.68f, center.y - radius * 0.42f),
                size = Size(radius * 1.36f, radius * 0.84f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        InnerGazeBuiltinVisual.LEAF -> {
            val leaf = Path().apply {
                moveTo(center.x - radius * 0.58f, center.y + radius * 0.42f)
                quadraticBezierTo(center.x - radius * 0.4f, center.y - radius * 0.7f, center.x + radius * 0.62f, center.y - radius * 0.48f)
                quadraticBezierTo(center.x + radius * 0.4f, center.y + radius * 0.66f, center.x - radius * 0.58f, center.y + radius * 0.42f)
                close()
            }
            drawPath(leaf, color = Color(0xFF4CAF50).copy(alpha = 0.75f))
            drawPath(leaf, color = Color(0xFFA5D6A7), style = Stroke(width = 2.5.dp.toPx()))
            drawLine(
                color = Color(0xFFE8F5E9),
                start = Offset(center.x - radius * 0.55f, center.y + radius * 0.4f),
                end = Offset(center.x + radius * 0.48f, center.y - radius * 0.36f),
                strokeWidth = 2.dp.toPx()
            )
        }

        InnerGazeBuiltinVisual.SOUND_WAVE -> {
            for (i in 1..4) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.9f - i * 0.18f),
                    radius = radius * (i * 0.22f),
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = center)
        }

        InnerGazeBuiltinVisual.PINE_FOREST -> {
            val tree = Path().apply {
                moveTo(center.x, center.y - radius * 0.72f)
                lineTo(center.x - radius * 0.52f, center.y + radius * 0.45f)
                lineTo(center.x + radius * 0.52f, center.y + radius * 0.45f)
                close()
            }
            drawPath(tree, color = Color(0xFF2E7D5B))
            drawPath(tree, color = Color(0xFF81C784), style = Stroke(width = 2.dp.toPx()))
            drawRect(
                color = Color(0xFF795548),
                topLeft = Offset(center.x - 6.dp.toPx(), center.y + radius * 0.45f),
                size = Size(12.dp.toPx(), radius * 0.26f)
            )
        }

        InnerGazeBuiltinVisual.DAY_MORNING,
        InnerGazeBuiltinVisual.DAY_CONVERSATION,
        InnerGazeBuiltinVisual.DAY_EVENING -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD54F).copy(alpha = 0.55f), Color.Transparent),
                    center = center,
                    radius = radius * 0.85f
                ),
                radius = radius * 0.85f,
                center = center
            )
            drawCircle(
                color = Color(0xFFFFE082),
                radius = radius * 0.35f,
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.6f),
                radius = radius * 0.65f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

@Composable
fun InnerGazeSetupSettingsCard(
    config: InnerGazeSessionConfig,
    onConfigChange: (InnerGazeSessionConfig) -> Unit,
    customObjects: List<InnerGazeCustomObject>,
    onCustomObjectsChange: (List<InnerGazeCustomObject>) -> Unit,
    stats: InnerGazeProgressStats,
    totalTimeMinutes: Int,
    onDurationClick: () -> Unit,
    chimeTriggerCondition: ChimeTriggerCondition,
    onChimeTriggerConditionChange: (ChimeTriggerCondition) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusError by remember { mutableStateOf<String?>(null) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var urlInput by remember { mutableStateOf("") }
    var urlTitleInput by remember { mutableStateOf("") }
    var isDownloadingUrl by remember { mutableStateOf(false) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var editingObject by remember { mutableStateOf<InnerGazeCustomObject?>(null) }
    var editTitleInput by remember { mutableStateOf("") }

    fun addSavedCustomObject(
        localPath: String,
        source: InnerGazeCustomSource,
        title: String,
        sourceUrl: String = ""
    ) {
        val cleanTitle = title.trim().ifBlank {
            when (source) {
                InnerGazeCustomSource.CAMERA -> "Фото (${customObjects.size + 1})"
                InnerGazeCustomSource.GALLERY -> "Из галереи (${customObjects.size + 1})"
                InnerGazeCustomSource.URL -> "Из интернета (${customObjects.size + 1})"
            }
        }
        val item = InnerGazeCustomObject(
            id = "ig_${System.currentTimeMillis()}",
            title = cleanTitle,
            source = source,
            localPath = localPath,
            sourceUrl = sourceUrl,
            createdAtMs = System.currentTimeMillis()
        )
        val updated = listOf(item) + customObjects
        onCustomObjectsChange(updated)
        onConfigChange(config.copy(level = InnerGazeLevel.CUSTOM_OBJECT, activeCustomObjectId = item.id))
        statusError = null
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = saveInnerGazeImageFromUri(context, uri, prefix = "gallery")
                res.onSuccess { path ->
                    addSavedCustomObject(path, InnerGazeCustomSource.GALLERY, "")
                }.onFailure { err ->
                    statusError = err.localizedMessage ?: "Не удалось сохранить фото"
                }
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (success && !path.isNullOrBlank() && File(path).exists()) {
            addSavedCustomObject(path, InnerGazeCustomSource.CAMERA, "")
        } else if (!path.isNullOrBlank()) {
            ExternalMediaIntent.deleteFileInsideDir(path, ensureInnerGazeDir(context))
        }
    }

    fun launchCameraCapture() {
        try {
            val file = createInnerGazeCameraOutputFile(context)
            pendingCameraPath = file.absolutePath
            val uri = getInnerGazeFileProviderUri(context, file)
            takePictureLauncher.launch(uri)
        } catch (e: Exception) {
            pendingCameraPath = null
            statusError = "Камера недоступна: ${e.localizedMessage ?: "ошибка"}"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            statusError = "Разрешите доступ к камере, чтобы сфотографировать объект"
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2E3033), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F21).copy(alpha = 0.82f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Today micro-progress counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Внутренний взор",
                        style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Text(
                        text = "Тренировка удержания и сканирования образа",
                        style = TextStyle(fontSize = 11.sp, color = Color(0xFFA0A5B0))
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("inner_gaze_daily_progress_badge")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${stats.todayCount} / ${config.dailyGoal}",
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Text(
                            text = "сегодня",
                            style = TextStyle(fontSize = 9.sp, color = Color(0xFFCACDD4))
                        )
                    }
                }
            }

            if (stats.totalSessions > 0) {
                val lastInfo = buildString {
                    append("Всего подходов: ${stats.totalSessions}")
                    if (stats.bestHoldSec > 0) append(" • Рекорд удержания: ${stats.bestHoldSec}с")
                    if (stats.lastClarity != null) append(" • ${stats.lastClarity.emoji} ${stats.lastClarity.displayName}")
                }
                Text(
                    text = lastInfo,
                    style = TextStyle(fontSize = 10.sp, color = Color(0xFF9EA4B0)),
                    modifier = Modifier.testTag("inner_gaze_stats_summary")
                )
            }

            // 1. Level selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "УРОВЕНЬ И ТИП ПРАКТИКИ",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8F9194),
                        fontFamily = FontFamily.Monospace
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InnerGazeLevel.values().forEach { level ->
                        val active = config.level == level
                        Surface(
                            onClick = { onConfigChange(config.copy(level = level)) },
                            color = if (active) accentColor.copy(alpha = 0.22f) else Color(0xFF141519),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) accentColor else Color(0xFF2D313B)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("inner_gaze_level_${level.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(level.emoji, fontSize = 14.sp)
                                Text(
                                    text = level.shortLabel,
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) accentColor else Color(0xFFCACDD4)
                                    )
                                )
                            }
                        }
                    }
                }
                Text(
                    text = config.level.subtitle,
                    style = TextStyle(fontSize = 11.sp, color = Color(0xFFB3B8C4))
                )
            }

            // 2. Mode selector: Быстрый импульс vs Обычная тренировка
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InnerGazeSessionMode.values().forEach { mode ->
                    val active = config.mode == mode
                    Surface(
                        onClick = {
                            onConfigChange(
                                config.copy(
                                    mode = mode,
                                    holdSec = if (mode == InnerGazeSessionMode.MICRO_IMPULSE) 15 else config.holdSec.coerceAtLeast(20)
                                )
                            )
                        },
                        color = if (active) accentColor.copy(alpha = 0.2f) else Color(0xFF141519),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) accentColor else Color(0xFF2D313B)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("inner_gaze_mode_${mode.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) accentColor else Color(0xFFCACDD4)
                                ),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (mode == InnerGazeSessionMode.MICRO_IMPULSE) "3 подхода • ~2 мин" else "Полная сессия",
                                style = TextStyle(fontSize = 9.sp, color = Color(0xFF8F9194))
                            )
                        }
                    }
                }
            }

            // 3. Custom object section (Photo / Gallery / Internet URL)
            Surface(
                color = Color(0xFF14151A),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (config.level == InnerGazeLevel.CUSTOM_OBJECT) accentColor.copy(alpha = 0.5f) else Color(0xFF2A2D35)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "СВОЙ ОБЪЕКТ (ФОТО / ГАЛЕРЕЯ / ИНТЕРНЕТ)",
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (granted) launchCameraCapture() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("inner_gaze_add_camera_btn")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Сфотографировать", tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Фото", fontSize = 11.sp, color = Color.White, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("inner_gaze_add_gallery_btn")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Выбрать из галереи", tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Галерея", fontSize = 11.sp, color = Color.White, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                urlInput = ""
                                urlTitleInput = ""
                                statusError = null
                                showUrlDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("inner_gaze_add_url_btn")
                        ) {
                            Icon(Icons.Default.AddLink, contentDescription = "Загрузить по ссылке", tint = accentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ссылка", fontSize = 11.sp, color = Color.White, maxLines = 1)
                        }
                    }

                    if (!statusError.isNullOrBlank()) {
                        Text(
                            text = statusError!!,
                            style = TextStyle(fontSize = 11.sp, color = Color(0xFFFF8A80))
                        )
                    }

                    if (customObjects.isEmpty()) {
                        Text(
                            text = "Свои объекты пока не добавлены. Сфотографируйте предмет, выберите фото или вставьте ссылку.",
                            style = TextStyle(fontSize = 11.sp, color = Color(0xFF8F94A0))
                        )
                    } else {
                        val activeId = config.activeCustomObjectId ?: customObjects.first().id
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            customObjects.forEach { item ->
                                val isSelected = item.id == activeId && config.level == InnerGazeLevel.CUSTOM_OBJECT
                                val thumb = remember(item.localPath) { loadLocalInnerGazeBitmap(item.localPath) }
                                Surface(
                                    onClick = {
                                        onConfigChange(
                                            config.copy(
                                                level = InnerGazeLevel.CUSTOM_OBJECT,
                                                activeCustomObjectId = item.id
                                            )
                                        )
                                    },
                                    color = if (isSelected) accentColor.copy(alpha = 0.15f) else Color(0xFF1C1E24),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color(0xFF2D313B)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("inner_gaze_custom_item_${item.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF0E1015)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (thumb != null) {
                                                Image(
                                                    bitmap = thumb,
                                                    contentDescription = item.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color(0xFF7B808C), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.source.displayName,
                                                style = TextStyle(fontSize = 10.sp, color = accentColor.copy(alpha = 0.85f))
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Выбрано", tint = accentColor, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                editingObject = item
                                                editTitleInput = item.title
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Переименовать", tint = Color(0xFF9EA4B0), modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                val remaining = customObjects.filterNot { it.id == item.id }
                                                ExternalMediaIntent.deleteFileInsideDir(item.localPath, ensureInnerGazeDir(context))
                                                onCustomObjectsChange(remaining)
                                                if (config.activeCustomObjectId == item.id) {
                                                    onConfigChange(config.copy(activeCustomObjectId = remaining.firstOrNull()?.id))
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFE57373), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Phase timing sliders
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InnerGazeParamSlider(
                    label = "ПОКАЗ ОБЪЕКТА",
                    value = config.lookSec,
                    range = 3..15,
                    unit = "с",
                    accentColor = accentColor,
                    testTag = "inner_gaze_look_sec_slider",
                    onValueChange = { onConfigChange(config.copy(lookSec = it)) }
                )
                InnerGazeParamSlider(
                    label = "УДЕРЖАНИЕ (С ЗАКРЫТЫМИ ГЛАЗАМИ)",
                    value = config.holdSec,
                    range = 10..60,
                    unit = "с",
                    accentColor = accentColor,
                    testTag = "inner_gaze_hold_sec_slider",
                    onValueChange = { onConfigChange(config.copy(holdSec = it)) }
                )
                InnerGazeParamSlider(
                    label = "ОТДЫХ МЕЖДУ ПОДХОДАМИ",
                    value = config.restSec,
                    range = 3..15,
                    unit = "с",
                    accentColor = accentColor,
                    testTag = "inner_gaze_rest_sec_slider",
                    onValueChange = { onConfigChange(config.copy(restSec = it)) }
                )
                InnerGazeParamSlider(
                    label = "ДНЕВНАЯ ЦЕЛЬ МИКРОПОДХОДОВ",
                    value = config.dailyGoal,
                    range = 5..20,
                    unit = " раз",
                    accentColor = accentColor,
                    testTag = "inner_gaze_daily_goal_slider",
                    onValueChange = { onConfigChange(config.copy(dailyGoal = it)) }
                )
            }

            // 5. Practice switches
            InnerGazeSwitchRow(
                title = "Показывать объект перед закрытием",
                subtitle = "Отключите для практики чисто по памяти (в очереди / транспорте)",
                checked = config.showReferenceBeforeHold,
                accentColor = accentColor,
                testTag = "inner_gaze_switch_show_ref",
                onCheckedChange = { onConfigChange(config.copy(showReferenceBeforeHold = it)) }
            )
            InnerGazeSwitchRow(
                title = "Подсказка «Сканирование контура»",
                subtitle = "Напоминает вести внимание по краю, если образ тает",
                checked = config.contourScanCueEnabled,
                accentColor = accentColor,
                testTag = "inner_gaze_switch_contour_cue",
                onCheckedChange = { onConfigChange(config.copy(contourScanCueEnabled = it)) }
            )
            InnerGazeSwitchRow(
                title = "Голосовой гид",
                subtitle = "Озвучивает смену фаз и подсказки контура с закрытыми глазами",
                checked = config.voiceGuideEnabled,
                accentColor = accentColor,
                testTag = "inner_gaze_switch_voice_guide",
                onCheckedChange = { onConfigChange(config.copy(voiceGuideEnabled = it)) }
            )

            // 6. Session duration & Chime trigger row
            if (config.mode == InnerGazeSessionMode.FULL_PRACTICE) {
                Surface(
                    onClick = onDurationClick,
                    color = Color(0xFF17191E),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF2D313B)),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Длительность тренировки",
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "${totalTimeMinutes} мин",
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
                        )
                    }
                }
            }

            MeditationGuideChimeTriggerRow(
                guide = MeditationGuide.INNER_GAZE,
                selectedCondition = chimeTriggerCondition,
                onSelectCondition = onChimeTriggerConditionChange,
                testTagPrefix = "guide_chime_trigger_inner_gaze"
            )
        }
    }

    if (showUrlDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDownloadingUrl) showUrlDialog = false },
            containerColor = Color(0xFF191B20),
            title = {
                Text("Загрузить объект по ссылке", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Вставьте прямую ссылку на изображение (JPG/PNG/WebP). Картинка сохранится локально для практики офлайн.",
                        color = Color(0xFFB3B8C4),
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("URL картинки (https://...)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = Color(0xFF3A3E4C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = accentColor,
                            unfocusedLabelColor = Color(0xFF8F94A0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inner_gaze_url_input")
                    )
                    OutlinedTextField(
                        value = urlTitleInput,
                        onValueChange = { urlTitleInput = it },
                        label = { Text("Название (опционально)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = Color(0xFF3A3E4C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = accentColor,
                            unfocusedLabelColor = Color(0xFF8F94A0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (isDownloadingUrl) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = accentColor, strokeWidth = 2.dp)
                            Text("Загрузка изображения…", color = accentColor, fontSize = 12.sp)
                        }
                    }
                    if (!statusError.isNullOrBlank()) {
                        Text(statusError!!, color = Color(0xFFFF8A80), fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloadingUrl && urlInput.isNotBlank(),
                    onClick = {
                        isDownloadingUrl = true
                        statusError = null
                        scope.launch {
                            val res = downloadInnerGazeImageFromUrl(context, urlInput)
                            isDownloadingUrl = false
                            res.onSuccess { path ->
                                addSavedCustomObject(
                                    localPath = path,
                                    source = InnerGazeCustomSource.URL,
                                    title = urlTitleInput,
                                    sourceUrl = urlInput.trim()
                                )
                                showUrlDialog = false
                            }.onFailure { err ->
                                statusError = err.localizedMessage ?: "Не удалось загрузить изображение"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                    modifier = Modifier.testTag("inner_gaze_url_confirm_btn")
                ) {
                    Text("Загрузить", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDownloadingUrl,
                    onClick = { showUrlDialog = false }
                ) {
                    Text("Отмена", color = Color(0xFF9EA4B0))
                }
            }
        )
    }

    if (editingObject != null) {
        AlertDialog(
            onDismissRequest = { editingObject = null },
            containerColor = Color(0xFF191B20),
            title = { Text("Название объекта", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editTitleInput,
                    onValueChange = { editTitleInput = it },
                    label = { Text("Название") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color(0xFF3A3E4C),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = editingObject
                        if (target != null && editTitleInput.isNotBlank()) {
                            onCustomObjectsChange(
                                customObjects.map {
                                    if (it.id == target.id) it.copy(title = editTitleInput.trim()) else it
                                }
                            )
                        }
                        editingObject = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                ) {
                    Text("Сохранить", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingObject = null }) {
                    Text("Отмена", color = Color(0xFF9EA4B0))
                }
            }
        )
    }
}

@Composable
private fun InnerGazeParamSlider(
    label: String,
    value: Int,
    range: IntRange,
    unit: String,
    accentColor: Color,
    testTag: String,
    onValueChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFCACDD4), fontFamily = FontFamily.Monospace)
            )
            Text(
                text = "$value$unit",
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = accentColor, fontFamily = FontFamily.Monospace)
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(kotlin.math.round(it).toInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color(0xFF141416)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .testTag(testTag)
        )
    }
}

@Composable
private fun InnerGazeSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF17191E))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White))
            Text(subtitle, style = TextStyle(fontSize = 10.sp, color = Color(0xFF9EA4B0)))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accentColor
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun InnerGazeClarityRatingDialog(
    objectTitle: String,
    holdSec: Int,
    accentColor: Color,
    onSelectClarity: (InnerGazeClarityRating) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF181A20),
        title = {
            Text(
                text = "Как держался образ?",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Объект: «$objectTitle» • Удержание ${holdSec}с.\nВажен сам факт попытки — отметьте текущую чёткость:",
                    color = Color(0xFFB3B8C4),
                    fontSize = 12.sp
                )
                InnerGazeClarityRating.values().forEach { rating ->
                    Surface(
                        onClick = { onSelectClarity(rating) },
                        color = Color(0xFF22252E),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("inner_gaze_rating_${rating.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(rating.emoji, fontSize = 18.sp)
                            Text(
                                text = rating.displayName,
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Пропустить", color = Color(0xFF8F94A0))
            }
        }
    )
}
