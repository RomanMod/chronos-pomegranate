package com.example

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.SpaceCardBg
import com.example.ui.theme.SpaceDarkBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

internal const val MAX_BELLY_HISTORY_PER_GUIDE = 10

private val BellyAccentTeal = Color(0xFF00E5C4)
private val BellyAccentEmerald = Color(0xFF4ADE80)
private val BellyAccentSky = Color(0xFF38BDF8)
private val BellyAccentGold = Color(0xFFF6C177)
private val BellyAccentCoral = Color(0xFFFF7A90)
private val BellyAccentInhaleTurn = Color(0xFFA3E635)
private val BellyAccentExhaleTurn = Color(0xFFFB923C)
private val BellyAccentExpected = Color(0xFFE879F9)

enum class BellyCalibrationStage {
    IDLE,
    PREP_PLACE_PHONE,
    EXHALE_HOLD,
    PAUSE_AFTER_EXHALE,
    INHALE_HOLD,
    PAUSE_AFTER_INHALE,
    RHYTHM_TEST,
    MONITORING
}

enum class BellyAlertType {
    NONE,
    SHALLOW_BELLY,
    RHYTHM_DRIFT
}

enum class BellySensorSource(val label: String) {
    GYROSCOPE("Гироскоп"),
    ACCELEROMETER_FALLBACK("Акселерометр (резерв)"),
    UNAVAILABLE("Датчик не найден")
}

enum class BellyPosture(
    val label: String,
    val emoji: String,
    val prepPromptText: String,
    val prepSpokenText: String,
    val minMotionDeg: Float,
    val defaultAmplitudeDeg: Float
) {
    LYING(
        label = "Лёжа",
        emoji = "🛌",
        prepPromptText = "Положите телефон на живот экраном вверх и не двигайтесь",
        prepSpokenText = "Практика лёжа. Положите телефон на живот экраном вверх и не двигайтесь. Настройка начинается.",
        minMotionDeg = 0.45f,
        defaultAmplitudeDeg = 2.0f
    ),
    SITTING(
        label = "Сидя",
        emoji = "🧘",
        prepPromptText = "Разместите телефон у живота сидя и не двигайтесь",
        prepSpokenText = "Практика сидя. Разместите телефон у живота, выпрямите спину и не двигайтесь. Настройка начинается.",
        minMotionDeg = 0.25f,
        defaultAmplitudeDeg = 0.9f
    )
}

enum class BellyPhoneOrientation(
    val label: String,
    val shortLabel: String,
    val placementPhrase: String,
    val axisDescription: String,
    val defaultAxisX: Float,
    val defaultAxisY: Float,
    val defaultAxisZ: Float
) {
    AUTO(
        label = "Авто (3D)",
        shortLabel = "Авто",
        placementPhrase = "как удобно (вдоль, поперёк или наискосок)",
        axisDescription = "Ось макс. хода",
        defaultAxisX = 1f,
        defaultAxisY = 0f,
        defaultAxisZ = 0f
    ),
    VERTICAL(
        label = "Вертикально",
        shortLabel = "Вертик.",
        placementPhrase = "вертикально (вдоль тела)",
        axisDescription = "Вдоль живота • X",
        defaultAxisX = 1f,
        defaultAxisY = 0f,
        defaultAxisZ = 0f
    ),
    HORIZONTAL(
        label = "Горизонтально",
        shortLabel = "Горизонт.",
        placementPhrase = "горизонтально (поперёк живота)",
        axisDescription = "Поперёк живота • Y",
        defaultAxisX = 0f,
        defaultAxisY = 1f,
        defaultAxisZ = 0f
    ),
    DIAGONAL(
        label = "Наискосок",
        shortLabel = "Наискосок",
        placementPhrase = "наискосок по животу",
        axisDescription = "Диагональная ось",
        defaultAxisX = 0.7071f,
        defaultAxisY = 0.7071f,
        defaultAxisZ = 0f
    );

    companion object {
        val selectableModes: List<BellyPhoneOrientation>
            get() = listOf(AUTO, VERTICAL, HORIZONTAL)
    }
}

data class BellyProfileKey(
    val guide: MeditationGuide,
    val posture: BellyPosture = BellyPosture.LYING
)

data class BellyAlertSettings(
    val voiceGuidanceEnabled: Boolean = true,
    val chimeSoundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val amplitudeSensitivityPct: Int = 50,
    val rhythmTolerancePct: Int = 30,
    val reminderCooldownSec: Int = 30,
    val autoSkipIfHistoryReady: Boolean = false
)

data class BellyPracticeRecord(
    val id: String = UUID.randomUUID().toString(),
    val guide: MeditationGuide,
    val posture: BellyPosture = BellyPosture.LYING,
    val phoneOrientation: BellyPhoneOrientation = BellyPhoneOrientation.VERTICAL,
    val timestampMs: Long = System.currentTimeMillis(),
    val exhaleTroughDeg: Float,
    val inhalePeakDeg: Float,
    val calibratedAmplitudeDeg: Float,
    val workingAmplitudeDeg: Float,
    val targetCycleSec: Float,
    val measuredCycleSec: Float,
    val durationSec: Int,
    val remindersTriggered: Int,
    val qualityScore: Int,
    val cyclesCompleted: Int = -1,
    val isWorkingResult: Boolean = computeIsBellyRecordWorking(
        calibratedAmplitudeDeg = calibratedAmplitudeDeg,
        workingAmplitudeDeg = workingAmplitudeDeg,
        durationSec = durationSec,
        qualityScore = qualityScore,
        cyclesCompleted = cyclesCompleted,
        posture = posture
    ),
    val sensorSummary: String = "Гироскоп"
)

internal fun computeIsBellyRecordWorking(
    calibratedAmplitudeDeg: Float,
    workingAmplitudeDeg: Float,
    durationSec: Int,
    qualityScore: Int,
    cyclesCompleted: Int,
    posture: BellyPosture = BellyPosture.LYING
): Boolean {
    val hasRealMotion = workingAmplitudeDeg >= posture.minMotionDeg &&
        workingAmplitudeDeg >= calibratedAmplitudeDeg * 0.45f
    val hasEnoughCycles = if (cyclesCompleted >= 0) cyclesCompleted >= 2 else durationSec >= 10
    return hasRealMotion && hasEnoughCycles && durationSec >= 10 && qualityScore >= 70
}

data class BellyIndividualBaseline(
    val guide: MeditationGuide,
    val posture: BellyPosture = BellyPosture.LYING,
    val sampleCount: Int,
    val workingCount: Int,
    val canSkipAutoCalibration: Boolean,
    val isPersonalizedReady: Boolean,
    val exhaleTroughDeg: Float,
    val inhalePeakDeg: Float,
    val amplitudeDeg: Float,
    val workingCycleSec: Float,
    val averageQualityScore: Int
)

data class BellyCalibrationResult(
    val axisX: Float,
    val axisY: Float,
    val axisZ: Float = 0f,
    val exhaleTroughDeg: Float,
    val inhalePeakDeg: Float,
    val calibratedAmplitudeDeg: Float
)

data class BellyBreathCycle(
    val startMs: Long,
    val peakMs: Long,
    val endMs: Long,
    val minDeg: Float,
    val maxDeg: Float,
    val amplitudeDeg: Float,
    val durationSec: Float
)

data class BellyDriftEvaluation(
    val alertType: BellyAlertType,
    val shouldEmitReminder: Boolean,
    val statusLabel: String,
    val spokenPrompt: String,
    val detailText: String,
    val amplitudeRatio: Float,
    val measuredCycleSec: Float?
)

internal fun bellyGuideDisplayLabel(guide: MeditationGuide): String = when (guide) {
    MeditationGuide.TURTLE -> "Черепаха"
    MeditationGuide.OWL -> "Сокол"
    MeditationGuide.BEAR -> "Волк / Медведь"
    MeditationGuide.CHAKRA -> "Чакры"
    MeditationGuide.INNER_GAZE -> "Внутренний взор"
}

internal fun bellyGuideOrders(): List<MeditationGuide> = listOf(
    MeditationGuide.TURTLE,
    MeditationGuide.OWL,
    MeditationGuide.BEAR,
    MeditationGuide.CHAKRA
)

internal fun computeBellyTargetCycleSec(
    guide: MeditationGuide,
    falconInhaleSec: Float,
    falconExhaleSec: Float,
    bearInhaleSec: Float,
    bearExhaleSec: Float,
    turtleAvgPhaseSec: Float,
    chakraPhase1Sec: Float,
    chakraMicroPauseSec: Float,
    chakraPhase2Sec: Float,
    chakraLongPhaseSec: Float
): Float {
    val raw = when (guide) {
        MeditationGuide.OWL -> max(1.5f, falconInhaleSec + falconExhaleSec)
        MeditationGuide.BEAR -> max(1.5f, bearInhaleSec + bearExhaleSec)
        MeditationGuide.TURTLE -> max(2.0f, turtleAvgPhaseSec * 2f)
        MeditationGuide.CHAKRA -> max(2.0f, chakraPhase1Sec + chakraMicroPauseSec + chakraPhase2Sec + chakraLongPhaseSec)
        MeditationGuide.INNER_GAZE -> 10.0f
    }
    return raw.coerceIn(2.0f, 45.0f)
}

internal fun computeBellyTargetPhaseSecs(
    guide: MeditationGuide,
    falconInhaleSec: Float,
    falconExhaleSec: Float,
    bearInhaleSec: Float,
    bearExhaleSec: Float,
    turtleAvgPhaseSec: Float,
    chakraPhase1Sec: Float,
    chakraMicroPauseSec: Float,
    chakraPhase2Sec: Float,
    chakraLongPhaseSec: Float,
    chakraMirrorMode: Boolean = false
): Pair<Float, Float> = when (guide) {
    MeditationGuide.OWL -> falconInhaleSec.coerceAtLeast(0.6f) to falconExhaleSec.coerceAtLeast(0.8f)
    MeditationGuide.BEAR -> bearInhaleSec.coerceAtLeast(0.8f) to bearExhaleSec.coerceAtLeast(0.6f)
    MeditationGuide.TURTLE -> turtleAvgPhaseSec.coerceAtLeast(1.0f) to turtleAvgPhaseSec.coerceAtLeast(1.0f)
    MeditationGuide.CHAKRA -> {
        val doubleSec = (chakraPhase1Sec + chakraMicroPauseSec + chakraPhase2Sec).coerceAtLeast(1.0f)
        val longSec = chakraLongPhaseSec.coerceAtLeast(1.0f)
        if (chakraMirrorMode) longSec to doubleSec else doubleSec to longSec
    }
    MeditationGuide.INNER_GAZE -> 5.0f to 5.0f
}

internal fun isBellyKeepScreenOnActive(
    stage: BellyCalibrationStage,
    isPaused: Boolean
): Boolean = stage != BellyCalibrationStage.IDLE && !isPaused

internal fun bellyGuideRhythmDescription(
    guide: MeditationGuide,
    falconInhaleSec: Float,
    falconExhaleSec: Float,
    bearInhaleSec: Float,
    bearExhaleSec: Float,
    turtleAvgPhaseSec: Float,
    chakraPhase1Sec: Float,
    chakraMicroPauseSec: Float,
    chakraPhase2Sec: Float,
    chakraLongPhaseSec: Float
): String = when (guide) {
    MeditationGuide.TURTLE -> String.format(
        Locale.US,
        "Вдох ~%.1f с • Выдох ~%.1f с",
        turtleAvgPhaseSec,
        turtleAvgPhaseSec
    )
    MeditationGuide.OWL -> String.format(
        Locale.US,
        "Вдох %.1f с • Выдох %.1f с",
        falconInhaleSec,
        falconExhaleSec
    )
    MeditationGuide.BEAR -> String.format(
        Locale.US,
        "Вдох %.1f с • Выдох %.1f с",
        bearInhaleSec,
        bearExhaleSec
    )
    MeditationGuide.CHAKRA -> String.format(
        Locale.US,
        "%.1f+%.1f+%.1f с / %.1f с",
        chakraPhase1Sec,
        chakraMicroPauseSec,
        chakraPhase2Sec,
        chakraLongPhaseSec
    )
    MeditationGuide.INNER_GAZE -> "Тренировка образа"
}

internal class BellyGyroIntegrator {
    var angleXDeg: Float = 0f
        private set
    var angleYDeg: Float = 0f
        private set
    var angleZDeg: Float = 0f
        private set
    var lastAngularRateDegPerSec: Float = 0f
        private set

    fun reset() {
        angleXDeg = 0f
        angleYDeg = 0f
        angleZDeg = 0f
        lastAngularRateDegPerSec = 0f
    }

    fun feedGyroSample(
        gxRadPerSec: Float,
        gyRadPerSec: Float,
        dtSec: Float,
        leakTauSec: Float = 24f,
        gzRadPerSec: Float = 0f
    ) {
        val dt = dtSec.coerceIn(0.001f, 0.1f)
        val dxDeg = Math.toDegrees((gxRadPerSec * dt).toDouble()).toFloat()
        val dyDeg = Math.toDegrees((gyRadPerSec * dt).toDouble()).toFloat()
        val dzDeg = Math.toDegrees((gzRadPerSec * dt).toDouble()).toFloat()
        val leak = if (leakTauSec > 0f) exp((-dt / leakTauSec).toDouble()).toFloat() else 1f
        angleXDeg = (angleXDeg * leak) + dxDeg
        angleYDeg = (angleYDeg * leak) + dyDeg
        angleZDeg = (angleZDeg * leak) + dzDeg
        val speedRad = kotlin.math.sqrt(
            (gxRadPerSec * gxRadPerSec + gyRadPerSec * gyRadPerSec + gzRadPerSec * gzRadPerSec).toDouble()
        )
        lastAngularRateDegPerSec = Math.toDegrees(speedRad).toFloat()
    }

    fun feedTiltAngleSample(pitchDeg: Float, rollDeg: Float, prevPitchDeg: Float?, prevRollDeg: Float?, dtSec: Float) {
        angleXDeg = pitchDeg
        angleYDeg = rollDeg
        angleZDeg = 0f
        if (prevPitchDeg != null && prevRollDeg != null && dtSec > 0.001f) {
            lastAngularRateDegPerSec = (hypot((pitchDeg - prevPitchDeg).toDouble(), (rollDeg - prevRollDeg).toDouble()) / dtSec).toFloat()
        }
    }
}

internal data class BellyAxisDetectionResult(
    val axisX: Float,
    val axisY: Float,
    val axisZ: Float,
    val detectedPlacement: BellyPhoneOrientation,
    val tiltAngleDeg: Int,
    val peakToPeakAmpDeg: Float,
    val isConfident: Boolean
)

internal fun classifyBellyAxisPlacement(
    axisX: Float,
    axisY: Float,
    @Suppress("UNUSED_PARAMETER") axisZ: Float = 0f
): Pair<BellyPhoneOrientation, Int> {
    val absX = abs(axisX)
    val absY = abs(axisY)
    val planarMag = hypot(absX.toDouble(), absY.toDouble()).toFloat()
    if (planarMag < 0.05f) {
        return BellyPhoneOrientation.VERTICAL to 0
    }
    val angleDeg = Math.toDegrees(kotlin.math.atan2(absY.toDouble(), absX.toDouble())).roundToInt().coerceIn(0, 90)
    val placement = when {
        angleDeg <= 20 -> BellyPhoneOrientation.VERTICAL
        angleDeg >= 70 -> BellyPhoneOrientation.HORIZONTAL
        else -> BellyPhoneOrientation.DIAGONAL
    }
    return placement to angleDeg
}

/**
 * Automatically determines the 3D gyroscope axis with the highest oscillation amplitude
 * across vertical, horizontal, or arbitrary diagonal ("наискосок") phone placements using
 * rolling 3D covariance principal-component analysis.
 */
internal class BellyAutoAxisTracker(
    private val maxSamples: Int = 140,
    private val minSampleIntervalMs: Long = 50L
) {
    private data class Sample3D(val tsMs: Long, val x: Float, val y: Float, val z: Float)

    private val samples = ArrayList<Sample3D>(maxSamples + 8)
    private var lastFeedMs = 0L
    private var locked = false
    private var curX = 1f
    private var curY = 0f
    private var curZ = 0f
    private var lastSpanDeg = 0f
    private var prevFeedX = 0f
    private var prevFeedY = 0f
    private var prevFeedZ = 0f
    private var hasPrevFeed = false

    fun reset(initialOrientation: BellyPhoneOrientation = BellyPhoneOrientation.AUTO) {
        samples.clear()
        lastFeedMs = 0L
        locked = false
        curX = initialOrientation.defaultAxisX
        curY = initialOrientation.defaultAxisY
        curZ = initialOrientation.defaultAxisZ
        lastSpanDeg = 0f
        prevFeedX = 0f
        prevFeedY = 0f
        prevFeedZ = 0f
        hasPrevFeed = false
    }

    fun seedAxis(axX: Float, axY: Float, axZ: Float) {
        val norm = kotlin.math.sqrt((axX * axX + axY * axY + axZ * axZ).toDouble()).toFloat()
        if (norm > 1e-4f) {
            curX = axX / norm
            curY = axY / norm
            curZ = axZ / norm
            locked = true
        }
    }

    fun flipPolarity() {
        curX = -curX
        curY = -curY
        curZ = -curZ
        locked = true
    }

    fun currentResult(): BellyAxisDetectionResult {
        val (placement, angle) = classifyBellyAxisPlacement(curX, curY, curZ)
        return BellyAxisDetectionResult(
            axisX = curX,
            axisY = curY,
            axisZ = curZ,
            detectedPlacement = placement,
            tiltAngleDeg = angle,
            peakToPeakAmpDeg = lastSpanDeg,
            isConfident = locked
        )
    }

    fun feed(
        timestampMs: Long,
        angleXDeg: Float,
        angleYDeg: Float,
        angleZDeg: Float,
        minMotionDeg: Float = 0.45f
    ): BellyAxisDetectionResult {
        if (samples.isNotEmpty() && (timestampMs - lastFeedMs) < minSampleIntervalMs) {
            return currentResult()
        }
        val dtSec = if (hasPrevFeed && lastFeedMs > 0L) ((timestampMs - lastFeedMs) / 1000f).coerceAtLeast(0.01f) else 0.05f
        if (hasPrevFeed) {
            val dxStep = angleXDeg - prevFeedX
            val dyStep = angleYDeg - prevFeedY
            val dzStep = angleZDeg - prevFeedZ
            val jumpDeg = kotlin.math.sqrt((dxStep * dxStep + dyStep * dyStep + dzStep * dzStep).toDouble()).toFloat()
            if (jumpDeg > 3.8f || (jumpDeg / dtSec) > 42f) {
                samples.clear()
                locked = false
                lastSpanDeg = 0f
            }
        }
        prevFeedX = angleXDeg
        prevFeedY = angleYDeg
        prevFeedZ = angleZDeg
        hasPrevFeed = true
        lastFeedMs = timestampMs
        samples.add(Sample3D(timestampMs, angleXDeg, angleYDeg, angleZDeg))
        if (samples.size > maxSamples) {
            samples.removeAt(0)
        }
        if (samples.size < 16) {
            return currentResult()
        }

        val n = samples.size.toFloat()
        var mx = 0f
        var my = 0f
        var mz = 0f
        samples.forEach {
            mx += it.x
            my += it.y
            mz += it.z
        }
        mx /= n
        my /= n
        mz /= n

        var cxx = 0f
        var cyy = 0f
        var czz = 0f
        var cxy = 0f
        var cxz = 0f
        var cyz = 0f
        var maxDistSq = 0f
        var seedX = 1f
        var seedY = 0f
        var seedZ = 0f

        samples.forEach { s ->
            val dx = s.x - mx
            val dy = s.y - my
            val dz = s.z - mz
            cxx += dx * dx
            cyy += dy * dy
            czz += dz * dz
            cxy += dx * dy
            cxz += dx * dz
            cyz += dy * dz
            val dSq = dx * dx + dy * dy + dz * dz
            if (dSq > maxDistSq) {
                maxDistSq = dSq
                seedX = dx
                seedY = dy
                seedZ = dz
            }
        }

        val seedNorm = kotlin.math.sqrt((seedX * seedX + seedY * seedY + seedZ * seedZ).toDouble()).toFloat()
        if (seedNorm < minMotionDeg * 0.35f) {
            return currentResult()
        }

        var vx = seedX / seedNorm
        var vy = seedY / seedNorm
        var vz = seedZ / seedNorm

        repeat(16) {
            val nx = cxx * vx + cxy * vy + cxz * vz
            val ny = cxy * vx + cyy * vy + cyz * vz
            val nz = cxz * vx + cyz * vy + czz * vz
            val nNorm = kotlin.math.sqrt((nx * nx + ny * ny + nz * nz).toDouble()).toFloat()
            if (nNorm > 1e-6f) {
                vx = nx / nNorm
                vy = ny / nNorm
                vz = nz / nNorm
            }
        }

        var minProj = Float.POSITIVE_INFINITY
        var maxProj = Float.NEGATIVE_INFINITY
        samples.forEach { s ->
            val proj = s.x * vx + s.y * vy + s.z * vz
            if (proj < minProj) minProj = proj
            if (proj > maxProj) maxProj = proj
        }
        val spanDeg = (maxProj - minProj).coerceAtLeast(0f)
        lastSpanDeg = spanDeg

        if (spanDeg < minMotionDeg * 0.70f) {
            return currentResult()
        }

        if (!locked) {
            val signSum = vx + vy + vz
            if (signSum < -0.05f || (abs(signSum) <= 0.05f && (vx < 0f || vy < 0f))) {
                vx = -vx
                vy = -vy
                vz = -vz
            }
            curX = vx
            curY = vy
            curZ = vz
            locked = true
        } else {
            val dot = curX * vx + curY * vy + curZ * vz
            if (dot < 0f) {
                vx = -vx
                vy = -vy
                vz = -vz
            }
            val bx = curX * 0.72f + vx * 0.28f
            val by = curY * 0.72f + vy * 0.28f
            val bz = curZ * 0.72f + vz * 0.28f
            val bNorm = kotlin.math.sqrt((bx * bx + by * by + bz * bz).toDouble()).toFloat()
            if (bNorm > 1e-4f) {
                curX = bx / bNorm
                curY = by / bNorm
                curZ = bz / bNorm
            }
        }

        return currentResult()
    }
}

internal fun selectBellyFallbackAxis(
    orientation: BellyPhoneOrientation
): Triple<Float, Float, Float> = Triple(
    orientation.defaultAxisX,
    orientation.defaultAxisY,
    orientation.defaultAxisZ
)

internal fun buildBellyPrepPrompt(
    posture: BellyPosture,
    orientation: BellyPhoneOrientation
): Pair<String, String> = when (posture) {
    BellyPosture.LYING -> {
        "Положите телефон на живот ${orientation.placementPhrase}, экраном вверх, и не двигайтесь" to
            "Положите телефон на живот и не двигайтесь."
    }
    BellyPosture.SITTING -> {
        "Разместите телефон у живота ${orientation.placementPhrase}, выпрямите спину и не двигайтесь" to
            "Держите телефон у живота и не двигайтесь."
    }
}

internal data class BellyPausedTimerShift(
    val monitoringStartedAtMs: Long,
    val lastBreathActivityAtMs: Long,
    val lastAlertAtMs: Long
)

internal fun shiftBellyMonitoringTimestampsForPause(
    pausedDeltaMs: Long,
    monitoringStartedAtMs: Long,
    lastBreathActivityAtMs: Long,
    lastAlertAtMs: Long
): BellyPausedTimerShift {
    val safeDelta = pausedDeltaMs.coerceAtLeast(0L)
    return BellyPausedTimerShift(
        monitoringStartedAtMs = if (monitoringStartedAtMs > 0L) monitoringStartedAtMs + safeDelta else 0L,
        lastBreathActivityAtMs = if (lastBreathActivityAtMs > 0L) lastBreathActivityAtMs + safeDelta else 0L,
        lastAlertAtMs = if (lastAlertAtMs > 0L) lastAlertAtMs + safeDelta else 0L
    )
}

internal fun calibrateBellyBaselineFromWindows(
    exhaleSamples: List<Pair<Float, Float>>,
    inhaleSamples: List<Pair<Float, Float>>,
    rhythmCycles: List<BellyBreathCycle> = emptyList(),
    posture: BellyPosture = BellyPosture.LYING,
    fallbackOrientation: BellyPhoneOrientation = BellyPhoneOrientation.VERTICAL
): BellyCalibrationResult = calibrateBellyBaseline3D(
    exhaleSamples = exhaleSamples.map { Triple(it.first, it.second, 0f) },
    inhaleSamples = inhaleSamples.map { Triple(it.first, it.second, 0f) },
    rhythmCycles = rhythmCycles,
    posture = posture,
    fallbackOrientation = fallbackOrientation
)

internal fun calibrateBellyBaseline3D(
    exhaleSamples: List<Triple<Float, Float, Float>>,
    inhaleSamples: List<Triple<Float, Float, Float>>,
    rhythmCycles: List<BellyBreathCycle> = emptyList(),
    posture: BellyPosture = BellyPosture.LYING,
    fallbackOrientation: BellyPhoneOrientation = BellyPhoneOrientation.VERTICAL
): BellyCalibrationResult {
    val (fbX, fbY, fbZ) = selectBellyFallbackAxis(fallbackOrientation)
    val exX = if (exhaleSamples.isNotEmpty()) exhaleSamples.map { it.first }.average().toFloat() else 0f
    val exY = if (exhaleSamples.isNotEmpty()) exhaleSamples.map { it.second }.average().toFloat() else 0f
    val exZ = if (exhaleSamples.isNotEmpty()) exhaleSamples.map { it.third }.average().toFloat() else 0f
    val inX = if (inhaleSamples.isNotEmpty()) inhaleSamples.map { it.first }.average().toFloat() else exX + fbX * posture.defaultAmplitudeDeg
    val inY = if (inhaleSamples.isNotEmpty()) inhaleSamples.map { it.second }.average().toFloat() else exY + fbY * posture.defaultAmplitudeDeg
    val inZ = if (inhaleSamples.isNotEmpty()) inhaleSamples.map { it.third }.average().toFloat() else exZ + fbZ * posture.defaultAmplitudeDeg

    val diffX = inX - exX
    val diffY = inY - exY
    val diffZ = inZ - exZ
    val norm = kotlin.math.sqrt((diffX * diffX + diffY * diffY + diffZ * diffZ).toDouble()).toFloat()

    val (axX, axY, axZ) = if (norm >= 0.10f) {
        Triple(diffX / norm, diffY / norm, diffZ / norm)
    } else {
        Triple(fbX, fbY, fbZ)
    }

    val exhaleProj = exX * axX + exY * axY + exZ * axZ
    val inhaleProj = inX * axX + inY * axY + inZ * axZ
    val holdAmplitude = abs(inhaleProj - exhaleProj)
    val rhythmAvgAmplitude = if (rhythmCycles.isNotEmpty()) {
        rhythmCycles.map { it.amplitudeDeg }.average().toFloat()
    } else {
        0f
    }
    val minAmpFloor = posture.minMotionDeg * 0.85f
    val combinedAmp = when {
        holdAmplitude >= minAmpFloor && rhythmAvgAmplitude >= minAmpFloor -> (holdAmplitude * 0.55f + rhythmAvgAmplitude * 0.45f)
        holdAmplitude >= minAmpFloor -> holdAmplitude
        rhythmAvgAmplitude >= minAmpFloor -> rhythmAvgAmplitude
        else -> posture.defaultAmplitudeDeg * 0.7f
    }.coerceIn(posture.minMotionDeg * 0.8f, 35.0f)

    return BellyCalibrationResult(
        axisX = axX,
        axisY = axY,
        axisZ = axZ,
        exhaleTroughDeg = exhaleProj,
        inhalePeakDeg = exhaleProj + combinedAmp,
        calibratedAmplitudeDeg = combinedAmp
    )
}

internal class BellyBreathCycleTracker {
    private var initialized = false
    private var smoothedDeg = 0f
    private var lookingForPeak = true
    private var cycleOriginTroughMs = 0L
    private var currentTroughDeg = 0f
    private var currentTroughMs = 0L
    private var currentPeakDeg = 0f
    private var currentPeakMs = 0L

    private val completedCycles = ArrayList<BellyBreathCycle>()

    fun reset() {
        initialized = false
        smoothedDeg = 0f
        lookingForPeak = true
        cycleOriginTroughMs = 0L
        currentTroughDeg = 0f
        currentTroughMs = 0L
        currentPeakDeg = 0f
        currentPeakMs = 0L
        completedCycles.clear()
    }

    fun recentCycles(limit: Int = 6): List<BellyBreathCycle> {
        return if (completedCycles.size <= limit) completedCycles.toList() else completedCycles.takeLast(limit)
    }

    fun lastCompletedCycle(): BellyBreathCycle? = completedCycles.lastOrNull()

    fun feed(
        timestampMs: Long,
        rawDisplacementDeg: Float,
        expectedAmplitudeDeg: Float,
        minMotionDeg: Float = 0.45f
    ): BellyBreathCycle? {
        if (!initialized) {
            initialized = true
            smoothedDeg = rawDisplacementDeg
            cycleOriginTroughMs = timestampMs
            currentTroughDeg = rawDisplacementDeg
            currentTroughMs = timestampMs
            currentPeakDeg = rawDisplacementDeg
            currentPeakMs = timestampMs
            lookingForPeak = true
            return null
        }

        // Responsive low-pass filter removing tremor spikes without adding heavy phase lag
        smoothedDeg = smoothedDeg * 0.55f + rawDisplacementDeg * 0.45f
        val hysteresis = max(minMotionDeg * 0.34f, expectedAmplitudeDeg * 0.16f)
        val minCycleDurationMs = 900L

        if (lookingForPeak) {
            if (smoothedDeg < currentTroughDeg) {
                currentTroughDeg = smoothedDeg
                currentTroughMs = timestampMs
                cycleOriginTroughMs = timestampMs
            }
            if (smoothedDeg > currentPeakDeg) {
                currentPeakDeg = smoothedDeg
                currentPeakMs = timestampMs
            }
            // Once rising significantly above trough and now turning downward past hysteresis -> peak confirmed
            if ((currentPeakDeg - currentTroughDeg) >= hysteresis &&
                (currentPeakDeg - smoothedDeg) >= hysteresis * 0.6f
            ) {
                lookingForPeak = false
                currentTroughDeg = smoothedDeg
                currentTroughMs = timestampMs
            }
        } else {
            if (smoothedDeg < currentTroughDeg) {
                currentTroughDeg = smoothedDeg
                currentTroughMs = timestampMs
            }
            // Turning upward past hysteresis after a peak -> exhale trough confirmed -> emit cycle
            if ((currentPeakDeg - currentTroughDeg) >= hysteresis &&
                (smoothedDeg - currentTroughDeg) >= hysteresis * 0.6f
            ) {
                val cycleStart = if (completedCycles.isNotEmpty()) completedCycles.last().endMs else cycleOriginTroughMs
                val cycleEnd = currentTroughMs.coerceAtLeast(cycleStart + minCycleDurationMs)
                val cycleDurationSec = ((cycleEnd - cycleStart).coerceAtLeast(minCycleDurationMs) / 1000f)
                val amp = abs(currentPeakDeg - currentTroughDeg)
                val cycle = BellyBreathCycle(
                    startMs = cycleStart,
                    peakMs = currentPeakMs,
                    endMs = cycleEnd,
                    minDeg = currentTroughDeg,
                    maxDeg = currentPeakDeg,
                    amplitudeDeg = amp,
                    durationSec = cycleDurationSec
                )
                completedCycles.add(cycle)
                if (completedCycles.size > 40) {
                    completedCycles.removeAt(0)
                }
                cycleOriginTroughMs = currentTroughMs
                lookingForPeak = true
                currentPeakDeg = smoothedDeg
                currentPeakMs = timestampMs
                return cycle
            }
        }
        return null
    }
}

internal fun evaluateBellyPracticeAlert(
    recentCycles: List<BellyBreathCycle>,
    calibratedAmplitudeDeg: Float,
    targetCycleSec: Float,
    monitoringStartedAtMs: Long,
    lastBreathActivityAtMs: Long,
    lastAlertAtMs: Long,
    nowMs: Long,
    settings: BellyAlertSettings,
    guide: MeditationGuide,
    posture: BellyPosture = BellyPosture.LYING,
    targetInhaleSec: Float? = null,
    targetExhaleSec: Float? = null
): BellyDriftEvaluation {
    val safeTargetAmp = calibratedAmplitudeDeg.coerceAtLeast(posture.minMotionDeg * 0.8f)
    val ampThresholdRatio = (settings.amplitudeSensitivityPct.coerceIn(25, 85) / 100f)
    val rhythmToleranceRatio = (settings.rhythmTolerancePct.coerceIn(10, 60) / 100f)
    val cooldownMs = settings.reminderCooldownSec.coerceIn(10, 120) * 1000L
    val cooldownClear = (lastAlertAtMs <= 0L) || ((nowMs - lastAlertAtMs) >= cooldownMs)
    val hasFreshPostAlertCycles = (lastAlertAtMs <= 0L) || (recentCycles.count { it.endMs > lastAlertAtMs } >= 2)

    val latestWindow = recentCycles.takeLast(2)
    val avgAmp = if (latestWindow.isNotEmpty()) latestWindow.map { it.amplitudeDeg }.average().toFloat() else safeTargetAmp
    val ampRatio = (avgAmp / safeTargetAmp).coerceIn(0f, 2.0f)
    val avgCycleSec = if (latestWindow.isNotEmpty()) latestWindow.map { it.durationSec }.average().toFloat() else null

    val stagnationLimitMs = max((targetCycleSec * 2.2f * 1000f).toLong(), 14_000L)
    val referenceActivityMs = max(monitoringStartedAtMs, lastBreathActivityAtMs)
    val stalled = (nowMs - referenceActivityMs) >= stagnationLimitMs

    if (stalled) {
        return BellyDriftEvaluation(
            alertType = BellyAlertType.SHALLOW_BELLY,
            shouldEmitReminder = cooldownClear,
            statusLabel = "Сделайте глубокий вдох",
            spokenPrompt = "Сделайте глубокий вдох.",
            detailText = "Движение ослабло",
            amplitudeRatio = if (latestWindow.isEmpty()) 0f else ampRatio,
            measuredCycleSec = avgCycleSec
        )
    }

    if (latestWindow.size >= 2 && ampRatio < ampThresholdRatio) {
        val pct = (ampRatio * 100f).roundToInt()
        return BellyDriftEvaluation(
            alertType = BellyAlertType.SHALLOW_BELLY,
            shouldEmitReminder = cooldownClear && hasFreshPostAlertCycles,
            statusLabel = "Сделайте глубокий вдох ($pct%)",
            spokenPrompt = "Сделайте глубокий вдох.",
            detailText = "Амплитуда $pct% от нормы",
            amplitudeRatio = ampRatio,
            measuredCycleSec = avgCycleSec
        )
    }

    if (latestWindow.size >= 2 && avgCycleSec != null) {
        val deviationRatio = abs(avgCycleSec - targetCycleSec) / max(1f, targetCycleSec)
        val validInhales = latestWindow.mapNotNull { c ->
            if (c.peakMs > c.startMs) ((c.peakMs - c.startMs) / 1000f).takeIf { it in 0.3f..35f } else null
        }
        val validExhales = latestWindow.mapNotNull { c ->
            if (c.endMs > c.peakMs) ((c.endMs - c.peakMs) / 1000f).takeIf { it in 0.3f..35f } else null
        }
        val avgInSec = if (validInhales.isNotEmpty()) validInhales.average().toFloat() else null
        val avgExSec = if (validExhales.isNotEmpty()) validExhales.average().toFloat() else null

        val safeTargetIn = targetInhaleSec?.coerceAtLeast(0.5f)
        val safeTargetEx = targetExhaleSec?.coerceAtLeast(0.5f)
        val inErr = if (safeTargetIn != null && avgInSec != null) (avgInSec - safeTargetIn) / safeTargetIn else null
        val exErr = if (safeTargetEx != null && avgExSec != null) (avgExSec - safeTargetEx) / safeTargetEx else null
        val phaseTol = max(0.28f, rhythmToleranceRatio * 1.15f)
        val phaseDeviated = inErr != null && exErr != null && max(abs(inErr), abs(exErr)) > phaseTol

        if (deviationRatio > rhythmToleranceRatio || phaseDeviated) {
            val (status, prompt, detail) = when {
                inErr != null && exErr != null && abs(exErr) >= abs(inErr) && abs(exErr) >= 0.16f -> {
                    val d = String.format(Locale.US, "Выдох %.1f с (цель %.1f с)", avgExSec!!, safeTargetEx!!)
                    if (exErr < 0f) {
                        Triple("Медленнее на выдохе", "Дышите медленнее на выдохе.", d)
                    } else {
                        Triple("Быстрее на выдохе", "Дышите быстрее на выдохе.", d)
                    }
                }
                inErr != null && abs(inErr) >= 0.16f -> {
                    val d = String.format(Locale.US, "Вдох %.1f с (цель %.1f с)", avgInSec!!, safeTargetIn!!)
                    if (inErr < 0f) {
                        Triple("Медленнее на вдохе", "Дышите медленнее на вдохе.", d)
                    } else {
                        Triple("Быстрее на вдохе", "Дышите быстрее на вдохе.", d)
                    }
                }
                else -> {
                    val d = String.format(Locale.US, "Цикл %.1f с (цель %.1f с)", avgCycleSec, targetCycleSec)
                    if (avgCycleSec < targetCycleSec) {
                        Triple("Дышите медленнее", "Дышите медленнее.", d)
                    } else {
                        Triple("Дышите быстрее", "Дышите быстрее.", d)
                    }
                }
            }
            return BellyDriftEvaluation(
                alertType = BellyAlertType.RHYTHM_DRIFT,
                shouldEmitReminder = cooldownClear && hasFreshPostAlertCycles,
                statusLabel = status,
                spokenPrompt = prompt,
                detailText = detail,
                amplitudeRatio = ampRatio,
                measuredCycleSec = avgCycleSec
            )
        }
    }

    return BellyDriftEvaluation(
        alertType = BellyAlertType.NONE,
        shouldEmitReminder = false,
        statusLabel = "В норме",
        spokenPrompt = "",
        detailText = if (avgCycleSec != null) {
            String.format(Locale.US, "Амплитуда %d%% • Цикл %.1f с", (ampRatio * 100f).roundToInt(), avgCycleSec)
        } else {
            "Слушаем дыхание..."
        },
        amplitudeRatio = ampRatio,
        measuredCycleSec = avgCycleSec
    )
}

internal fun adjustBellyMinBound(
    currentMaxDeg: Float,
    candidateMinDeg: Float,
    minSpanDeg: Float = 0.25f
): Float = candidateMinDeg.coerceIn(-25.0f, currentMaxDeg - minSpanDeg)

internal fun adjustBellyMaxBound(
    currentMinDeg: Float,
    candidateMaxDeg: Float,
    minSpanDeg: Float = 0.25f
): Float = candidateMaxDeg.coerceIn(currentMinDeg + minSpanDeg, 35.0f)

internal fun adjustBellyZeroLine(
    candidateZeroDeg: Float
): Float = candidateZeroDeg.coerceIn(-25.0f, 35.0f)

internal data class BellyWaveSample(
    val timestampMs: Long,
    val deg: Float
)

internal enum class BellyReversalKind {
    INHALE_PEAK,
    EXHALE_TROUGH
}

internal data class BellyReversalPoint(
    val timestampMs: Long,
    val deg: Float,
    val kind: BellyReversalKind
)

internal data class BellyReversalSummary(
    val points: List<BellyReversalPoint>,
    val upperExcursionDeg: Float?,
    val lowerExcursionDeg: Float?
)

internal fun adjustBellyTimeWindowSec(
    currentSec: Int,
    deltaSec: Int
): Int = (currentSec + deltaSec).coerceIn(5, 120)

internal fun sliceBellyWaveWindow(
    samples: List<BellyWaveSample>,
    windowSec: Int
): List<BellyWaveSample> {
    if (samples.isEmpty()) return emptyList()
    val latestMs = samples.last().timestampMs
    val minTs = latestMs - windowSec.coerceIn(5, 120) * 1000L
    val idx = samples.indexOfFirst { it.timestampMs >= minTs }
    return when {
        idx <= 0 -> samples
        else -> samples.subList(idx - 1, samples.size)
    }
}

internal fun extractBellyReversals(
    samples: List<BellyWaveSample>,
    minMotionDeg: Float = 0.45f,
    expectedSpanDeg: Float = 1.8f
): BellyReversalSummary {
    if (samples.size < 4) {
        return BellyReversalSummary(points = emptyList(), upperExcursionDeg = null, lowerExcursionDeg = null)
    }
    val minTurnDeg = max(minMotionDeg * 0.34f, expectedSpanDeg * 0.16f).coerceAtLeast(0.10f)
    val minGapMs = 600L

    val points = ArrayList<BellyReversalPoint>()
    var seekingPeak: Boolean? = null
    var extremeIdx = 0
    var extremeVal = samples.first().deg
    val originVal = samples.first().deg
    var lastTurnMs = 0L

    for (i in 1 until samples.size) {
        val s = samples[i]
        val v = s.deg
        when (seekingPeak) {
            null -> {
                if (v - originVal >= minTurnDeg) {
                    seekingPeak = true
                    extremeIdx = i
                    extremeVal = v
                } else if (originVal - v >= minTurnDeg) {
                    seekingPeak = false
                    extremeIdx = i
                    extremeVal = v
                }
            }
            true -> {
                if (v >= extremeVal) {
                    extremeIdx = i
                    extremeVal = v
                } else if ((extremeVal - v) >= minTurnDeg && (samples[extremeIdx].timestampMs - lastTurnMs) >= minGapMs) {
                    val turnSample = samples[extremeIdx]
                    points.add(BellyReversalPoint(turnSample.timestampMs, turnSample.deg, BellyReversalKind.INHALE_PEAK))
                    lastTurnMs = turnSample.timestampMs
                    seekingPeak = false
                    extremeIdx = i
                    extremeVal = v
                }
            }
            false -> {
                if (v <= extremeVal) {
                    extremeIdx = i
                    extremeVal = v
                } else if ((v - extremeVal) >= minTurnDeg && (samples[extremeIdx].timestampMs - lastTurnMs) >= minGapMs) {
                    val turnSample = samples[extremeIdx]
                    points.add(BellyReversalPoint(turnSample.timestampMs, turnSample.deg, BellyReversalKind.EXHALE_TROUGH))
                    lastTurnMs = turnSample.timestampMs
                    seekingPeak = true
                    extremeIdx = i
                    extremeVal = v
                }
            }
        }
    }

    val recentPeaks = points.filter { it.kind == BellyReversalKind.INHALE_PEAK }.takeLast(4)
    val recentTroughs = points.filter { it.kind == BellyReversalKind.EXHALE_TROUGH }.takeLast(4)
    val upperAvg = if (recentPeaks.isNotEmpty()) recentPeaks.map { it.deg }.average().toFloat() else null
    val lowerAvg = if (recentTroughs.isNotEmpty()) recentTroughs.map { it.deg }.average().toFloat() else null

    return BellyReversalSummary(
        points = points,
        upperExcursionDeg = upperAvg,
        lowerExcursionDeg = lowerAvg
    )
}

internal enum class BellyPaceStatus {
    COLLECTING,
    ON_PACE,
    TOO_FAST,
    TOO_SLOW
}

internal data class BellyBreathPhaseTiming(
    val lastInhaleSec: Float?,
    val lastExhaleSec: Float?,
    val targetInhaleSec: Float,
    val targetExhaleSec: Float,
    val paceStatus: BellyPaceStatus,
    val paceLabel: String
)

internal fun extractBellyPhaseTiming(
    reversalPoints: List<BellyReversalPoint>,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    rhythmTolerancePct: Int = 25
): BellyBreathPhaseTiming {
    val safeTargetIn = targetInhaleSec.coerceAtLeast(0.5f)
    val safeTargetOut = targetExhaleSec.coerceAtLeast(0.5f)
    val inhales = ArrayList<Float>()
    val exhales = ArrayList<Float>()

    for (i in 0 until reversalPoints.size - 1) {
        val prev = reversalPoints[i]
        val curr = reversalPoints[i + 1]
        val durSec = (curr.timestampMs - prev.timestampMs) / 1000f
        if (durSec in 0.4f..35.0f) {
            if (prev.kind == BellyReversalKind.EXHALE_TROUGH && curr.kind == BellyReversalKind.INHALE_PEAK) {
                inhales.add(durSec)
            } else if (prev.kind == BellyReversalKind.INHALE_PEAK && curr.kind == BellyReversalKind.EXHALE_TROUGH) {
                exhales.add(durSec)
            }
        }
    }

    fun recentSmooth(values: List<Float>): Float? = when {
        values.isEmpty() -> null
        values.size == 1 -> values.last()
        else -> values[values.lastIndex] * 0.65f + values[values.lastIndex - 1] * 0.35f
    }

    val lastIn = recentSmooth(inhales)
    val lastEx = recentSmooth(exhales)
    val tol = (rhythmTolerancePct.coerceIn(10, 50) / 100f)

    val inErr = lastIn?.let { (it - safeTargetIn) / safeTargetIn }
    val exErr = lastEx?.let { (it - safeTargetOut) / safeTargetOut }
    val relErr: Float? = when {
        lastIn != null && lastEx != null -> {
            val actualTotal = lastIn + lastEx
            val targetTotal = safeTargetIn + safeTargetOut
            (actualTotal - targetTotal) / targetTotal
        }
        inErr != null -> inErr
        exErr != null -> exErr
        else -> null
    }

    val phaseTol = max(0.28f, tol * 1.15f)
    val (paceStatus, paceLabel) = when {
        relErr == null -> BellyPaceStatus.COLLECTING to "Сбор темпа"
        inErr != null && exErr != null -> {
            val cycleDeviated = abs(relErr) > tol
            val phaseDeviated = max(abs(inErr), abs(exErr)) > phaseTol
            when {
                !cycleDeviated && !phaseDeviated -> BellyPaceStatus.ON_PACE to "В норме"
                abs(exErr) >= abs(inErr) && abs(exErr) >= 0.16f -> {
                    if (exErr < 0f) BellyPaceStatus.TOO_FAST to "Медленнее на выдохе"
                    else BellyPaceStatus.TOO_SLOW to "Быстрее на выдохе"
                }
                abs(inErr) >= 0.16f -> {
                    if (inErr < 0f) BellyPaceStatus.TOO_FAST to "Медленнее на вдохе"
                    else BellyPaceStatus.TOO_SLOW to "Быстрее на вдохе"
                }
                relErr < 0f -> BellyPaceStatus.TOO_FAST to "Дышите медленнее"
                else -> BellyPaceStatus.TOO_SLOW to "Дышите быстрее"
            }
        }
        inErr != null -> when {
            inErr < -tol -> BellyPaceStatus.TOO_FAST to "Медленнее на вдохе"
            inErr > tol -> BellyPaceStatus.TOO_SLOW to "Быстрее на вдохе"
            else -> BellyPaceStatus.ON_PACE to "В норме"
        }
        exErr != null -> when {
            exErr < -tol -> BellyPaceStatus.TOO_FAST to "Медленнее на выдохе"
            exErr > tol -> BellyPaceStatus.TOO_SLOW to "Быстрее на выдохе"
            else -> BellyPaceStatus.ON_PACE to "В норме"
        }
        else -> BellyPaceStatus.ON_PACE to "В норме"
    }

    return BellyBreathPhaseTiming(
        lastInhaleSec = lastIn,
        lastExhaleSec = lastEx,
        targetInhaleSec = safeTargetIn,
        targetExhaleSec = safeTargetOut,
        paceStatus = paceStatus,
        paceLabel = paceLabel
    )
}

/**
 * Detects inverted sensor polarity during asymmetric breath practices (e.g. Сокол, Медведь, Чакры):
 * if physical belly expansion tilts the phone negatively along the tracked axis, slow vs fast
 * rising and falling durations appear swapped relative to the practice guide's inhale vs exhale.
 */
internal fun shouldInvertBellyPolarityForAsymmetry(
    reversalPoints: List<BellyReversalPoint>,
    targetInhaleSec: Float,
    targetExhaleSec: Float
): Boolean {
    val safeTargetIn = targetInhaleSec.coerceAtLeast(0.4f)
    val safeTargetOut = targetExhaleSec.coerceAtLeast(0.4f)
    val maxTarget = max(safeTargetIn, safeTargetOut)
    val minTarget = kotlin.math.min(safeTargetIn, safeTargetOut)
    if ((maxTarget - minTarget) < 0.8f || maxTarget < minTarget * 1.25f) {
        return false
    }

    val excursions = ArrayList<Float>()
    for (i in 0 until reversalPoints.size - 1) {
        val prev = reversalPoints[i]
        val curr = reversalPoints[i + 1]
        val durSec = (curr.timestampMs - prev.timestampMs) / 1000f
        if (durSec in 0.4f..35.0f) {
            excursions.add(abs(curr.deg - prev.deg))
        }
    }
    if (excursions.size < 4) {
        return false
    }
    val sortedExcursions = excursions.sorted()
    val medianExcursion = sortedExcursions[sortedExcursions.size / 2]
    val minValidExcursion = medianExcursion * 0.35f

    val risingDurs = ArrayList<Float>()
    val fallingDurs = ArrayList<Float>()
    for (i in 0 until reversalPoints.size - 1) {
        val prev = reversalPoints[i]
        val curr = reversalPoints[i + 1]
        val durSec = (curr.timestampMs - prev.timestampMs) / 1000f
        val exc = abs(curr.deg - prev.deg)
        if (durSec in 0.4f..35.0f && exc >= minValidExcursion) {
            if (prev.kind == BellyReversalKind.EXHALE_TROUGH && curr.kind == BellyReversalKind.INHALE_PEAK) {
                risingDurs.add(durSec)
            } else if (prev.kind == BellyReversalKind.INHALE_PEAK && curr.kind == BellyReversalKind.EXHALE_TROUGH) {
                fallingDurs.add(durSec)
            }
        }
    }
    if (risingDurs.size < 2 || fallingDurs.size < 2) {
        return false
    }

    fun robustRecentDuration(list: List<Float>): Float {
        val recent = list.takeLast(4)
        return if (recent.size >= 3) {
            val sorted = recent.sorted()
            val mid = sorted.size / 2
            if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) * 0.5f
        } else {
            recent.average().toFloat()
        }
    }

    val avgRising = robustRecentDuration(risingDurs)
    val avgFalling = robustRecentDuration(fallingDurs)

    val targetFastInSlowOut = safeTargetOut > safeTargetIn * 1.25f
    val targetSlowInFastOut = safeTargetIn > safeTargetOut * 1.25f

    return when {
        targetFastInSlowOut && avgRising > avgFalling * 1.20f -> true
        targetSlowInFastOut && avgFalling > avgRising * 1.20f -> true
        else -> false
    }
}

/**
 * Early phase-correlation polarity check against an active guided breathing practice:
 * allows automatic polarity correction within the very first breath cycle (~4–9s) even on
 * symmetric guides like TURTLE (where inhale == exhale duration) if the user breathes along
 * with the active visual/audio guide after placing the phone on the belly.
 */
internal fun shouldInvertBellyPolarityAgainstGuide(
    samples: List<BellyWaveSample>,
    phaseOriginMs: Long,
    guide: MeditationGuide,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    chakraPhase1Sec: Float = 1.6f,
    chakraMicroPauseSec: Float = 0.2f,
    chakraPhase2Sec: Float = 5.0f,
    chakraMirrorMode: Boolean = false,
    minMotionDeg: Float = 0.45f,
    minCleanStartMs: Long = phaseOriginMs + 400L
): Boolean {
    if (phaseOriginMs <= 0L || samples.size < 16) return false
    val startMs = max(phaseOriginMs + 400L, minCleanStartMs)
    val clean = samples.filter { it.timestampMs >= startMs }
    if (clean.size < 16) return false

    val cycleSec = (targetInhaleSec.coerceAtLeast(0.4f) + targetExhaleSec.coerceAtLeast(0.4f))
    val minWindowSec = max(3.6f, kotlin.math.min(cycleSec * 0.72f, 8.5f))
    val spanSec = (clean.last().timestampMs - clean.first().timestampMs) / 1000f
    if (spanSec < minWindowSec) return false

    var minDeg = Float.POSITIVE_INFINITY
    var maxDeg = Float.NEGATIVE_INFINITY
    for (i in clean.indices) {
        val d = clean[i].deg
        if (d < minDeg) minDeg = d
        if (d > maxDeg) maxDeg = d
        if (i > 0 && abs(d - clean[i - 1].deg) > 6.0f) {
            return false
        }
    }
    val amp = maxDeg - minDeg
    if (amp < max(minMotionDeg * 0.85f, 0.35f) || amp > 25.0f) return false

    val lagsMs = longArrayOf(0L, 350L, 700L, 1050L)
    var bestDirectR = Float.NEGATIVE_INFINITY
    var worstDirectR = Float.POSITIVE_INFINITY

    val n = clean.size
    var meanW = 0.0
    for (s in clean) meanW += s.deg.toDouble()
    meanW /= n.toDouble()
    var varW = 0.0
    for (s in clean) {
        val dw = s.deg.toDouble() - meanW
        varW += dw * dw
    }
    if (varW <= 1e-6) return false

    for (lagMs in lagsMs) {
        var meanE = 0.0
        val expectedVals = DoubleArray(n)
        for (i in 0 until n) {
            val elapsedSec = (clean[i].timestampMs - phaseOriginMs - lagMs) / 1000f
            val e = evaluateBellyExpectedFraction(
                elapsedSec = elapsedSec,
                guide = guide,
                targetInhaleSec = targetInhaleSec,
                targetExhaleSec = targetExhaleSec,
                chakraPhase1Sec = chakraPhase1Sec,
                chakraMicroPauseSec = chakraMicroPauseSec,
                chakraPhase2Sec = chakraPhase2Sec,
                chakraMirrorMode = chakraMirrorMode
            ).toDouble()
            expectedVals[i] = e
            meanE += e
        }
        meanE /= n.toDouble()

        var cov = 0.0
        var varE = 0.0
        for (i in 0 until n) {
            val dw = clean[i].deg.toDouble() - meanW
            val de = expectedVals[i] - meanE
            cov += dw * de
            varE += de * de
        }
        if (varE <= 1e-6) continue
        val r = (cov / kotlin.math.sqrt(varW * varE)).toFloat()
        if (r > bestDirectR) bestDirectR = r
        if (r < worstDirectR) worstDirectR = r
    }

    if (bestDirectR == Float.NEGATIVE_INFINITY) return false
    val bestInvertedR = -worstDirectR
    return bestInvertedR >= 0.52f && bestDirectR <= -0.35f && (bestInvertedR - bestDirectR) >= 0.90f
}

internal data class BellyPolarityFlipResult(
    val newOriginDeg: Float,
    val flippedLiveDeg: Float,
    val flippedSamples: List<BellyWaveSample>
)

internal fun flipBellyWaveInPlace(
    samples: List<BellyWaveSample>,
    liveDeg: Float,
    originDeg: Float
): BellyPolarityFlipResult {
    val minDeg = samples.minOfOrNull { it.deg }
    val maxDeg = samples.maxOfOrNull { it.deg }
    val midDeg = if (minDeg != null && maxDeg != null) (minDeg + maxDeg) * 0.5f else liveDeg
    val doubledMid = 2f * midDeg
    val flippedSamples = samples.map { it.copy(deg = doubledMid - it.deg) }
    val flippedLive = doubledMid - liveDeg
    val newOrigin = -originDeg - doubledMid
    return BellyPolarityFlipResult(
        newOriginDeg = newOrigin,
        flippedLiveDeg = flippedLive,
        flippedSamples = flippedSamples
    )
}

internal data class BellyHeartRateEstimate(
    val bpm: Int?,
    val confidence: Float,
    val hasEnoughData: Boolean,
    val sampleDurationSec: Float,
    val lastBeatTimestampMs: Long = 0L,
    val beatCount: Long = 0L
)

/**
 * Estimates resting heart rate (BPM) via ballistocardiographic / gyrocardiographic (GCG)
 * micro-angular impulses extracted from 3-axis gyroscope signals on the abdomen.
 */
internal class BellyHeartRateTracker {
    companion object {
        private const val BIN_MS = 25L // 40 Hz uniform resampling
        private const val BIN_SEC = 0.025f
        private const val MAX_BINS = 400 // 10 seconds rolling window
        private const val MIN_BINS = 200 // >= 5 seconds of steady data required
        private const val MIN_LAG_BINS = 18 // 0.45s -> 133 BPM max
        private const val MAX_LAG_BINS = 54 // 1.35s -> 44 BPM min
        private const val MIN_ACF_CONFIDENCE = 0.24f
        private const val MIN_BEAT_ENVELOPE = 0.0010f
        private const val MAX_BEAT_ENVELOPE = 0.055f
        private const val MIN_BEAT_DELTA_ABOVE_BASE = 0.00035f
        private const val BEAT_BASELINE_RATIO = 1.26f
        private const val JOLT_SUPPRESS_INST_MAG = 0.11f
    }

    private var hpInit = false
    private var lpX = 0f
    private var lpY = 0f
    private var lpZ = 0f
    private var envelope = 0f
    private var beatBaseline = 0f
    private var prevEnvelope = 0f
    private var prevPrevEnvelope = 0f
    private var prevTimestampMs = 0L
    private var joltSuppressUntilMs = 0L

    var lastBeatTimestampMs: Long = 0L
        private set
    var beatCount: Long = 0L
        private set

    private var currentBinStartMs = 0L
    private var currentBinSum = 0f
    private var currentBinCount = 0
    private var lastFeedTimestampMs = 0L
    private val bins = ArrayList<Float>(MAX_BINS + 8)
    private val centeredBuf = FloatArray(MAX_BINS + 8)
    private val acfBuf = FloatArray(MAX_LAG_BINS + 4)
    private var smoothedBpm: Float? = null

    fun reset() {
        hpInit = false
        lpX = 0f
        lpY = 0f
        lpZ = 0f
        envelope = 0f
        beatBaseline = 0f
        prevEnvelope = 0f
        prevPrevEnvelope = 0f
        prevTimestampMs = 0L
        joltSuppressUntilMs = 0L
        lastBeatTimestampMs = 0L
        beatCount = 0L
        currentBinStartMs = 0L
        currentBinSum = 0f
        currentBinCount = 0
        lastFeedTimestampMs = 0L
        bins.clear()
        smoothedBpm = null
    }

    fun feed(
        timestampMs: Long,
        gxRadPerSec: Float,
        gyRadPerSec: Float,
        gzRadPerSec: Float,
        dtSec: Float
    ) {
        lastFeedTimestampMs = timestampMs
        val safeDt = dtSec.coerceIn(0.002f, 0.12f)
        if (!hpInit) {
            hpInit = true
            lpX = gxRadPerSec
            lpY = gyRadPerSec
            lpZ = gzRadPerSec
            envelope = 0f
            beatBaseline = 0f
            prevEnvelope = 0f
            prevPrevEnvelope = 0f
            prevTimestampMs = timestampMs
            joltSuppressUntilMs = 0L
            currentBinStartMs = timestampMs
            currentBinSum = 0f
            currentBinCount = 0
            return
        }

        // First-order HPF (~1.3 Hz cutoff) strips slow abdominal breathing sway
        val hpAlpha = safeDt / (0.12f + safeDt)
        lpX += hpAlpha * (gxRadPerSec - lpX)
        lpY += hpAlpha * (gyRadPerSec - lpY)
        lpZ += hpAlpha * (gzRadPerSec - lpZ)

        val hpX = gxRadPerSec - lpX
        val hpY = gyRadPerSec - lpY
        val hpZ = gzRadPerSec - lpZ

        val instMag = kotlin.math.sqrt((hpX * hpX + hpY * hpY + hpZ * hpZ).toDouble()).toFloat()
        if (instMag > JOLT_SUPPRESS_INST_MAG) {
            joltSuppressUntilMs = timestampMs + 500L
        }
        // Clip heavy handling jolts while keeping normal micro-cardiac impulses intact
        val clippedMag = instMag.coerceAtMost(0.28f)
        val envAlpha = safeDt / (0.045f + safeDt)
        envelope += envAlpha * (clippedMag - envelope)

        val baseAlpha = safeDt / (0.65f + safeDt)
        beatBaseline += baseAlpha * (envelope - beatBaseline)

        val elapsedFromBinStart = timestampMs - currentBinStartMs
        if (elapsedFromBinStart > 1000L) {
            // Long pause or sensor interruption: reset continuous cardiac window
            bins.clear()
            smoothedBpm = null
            beatBaseline = envelope
            prevEnvelope = envelope
            prevPrevEnvelope = 0f
            prevTimestampMs = timestampMs
            currentBinStartMs = timestampMs
            currentBinSum = envelope
            currentBinCount = 1
            return
        }

        if (prevTimestampMs >= joltSuppressUntilMs &&
            prevPrevEnvelope > 0f &&
            prevEnvelope > prevPrevEnvelope &&
            prevEnvelope >= envelope &&
            prevEnvelope in MIN_BEAT_ENVELOPE..MAX_BEAT_ENVELOPE &&
            prevEnvelope > max(MIN_BEAT_ENVELOPE, beatBaseline * BEAT_BASELINE_RATIO) &&
            (prevEnvelope - beatBaseline) > MIN_BEAT_DELTA_ABOVE_BASE
        ) {
            val expectedPeriodMs = smoothedBpm?.let { (60_000f / it).toLong() } ?: 780L
            val minRefractoryMs = max(360L, (expectedPeriodMs * 0.56f).toLong())
            if (lastBeatTimestampMs == 0L || (prevTimestampMs - lastBeatTimestampMs) >= minRefractoryMs) {
                lastBeatTimestampMs = prevTimestampMs
                beatCount += 1L
            }
        }
        prevPrevEnvelope = prevEnvelope
        prevEnvelope = envelope
        prevTimestampMs = timestampMs

        currentBinSum += envelope
        currentBinCount += 1

        if (elapsedFromBinStart >= BIN_MS) {
            val binVal = currentBinSum / max(1, currentBinCount)
            val stepCount = (elapsedFromBinStart / BIN_MS).toInt().coerceIn(1, 6)
            repeat(stepCount) {
                bins.add(binVal)
                if (bins.size > MAX_BINS) {
                    bins.removeAt(0)
                }
            }
            currentBinStartMs += stepCount * BIN_MS
            currentBinSum = 0f
            currentBinCount = 0
        }
    }

    fun estimate(): BellyHeartRateEstimate {
        val n = bins.size
        val durationSec = n * BIN_SEC
        if (n < MIN_BINS) {
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = 0f,
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        var mean = 0.0
        for (v in bins) mean += v.toDouble()
        mean /= n.toDouble()

        val centered = centeredBuf
        var energySum = 0.0
        for (i in 0 until n) {
            val d = (bins[i].toDouble() - mean).toFloat()
            centered[i] = d
            energySum += d * d
        }
        val rms = kotlin.math.sqrt(energySum / n.toDouble()).toFloat()
        if (rms < 1e-5f) {
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = 0f,
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        val acf = acfBuf
        acf.fill(0f)
        var maxCorr = 0f
        for (lag in (MIN_LAG_BINS - 1)..(MAX_LAG_BINS + 1)) {
            if (lag >= n - 2) continue
            var dot = 0.0
            var e1 = 0.0
            var e2 = 0.0
            val count = n - lag
            for (i in 0 until count) {
                val a = centered[i].toDouble()
                val b = centered[i + lag].toDouble()
                dot += a * b
                e1 += a * a
                e2 += b * b
            }
            val denom = kotlin.math.sqrt(e1 * e2)
            val corr = if (denom > 1e-9) (dot / denom).toFloat() else 0f
            acf[lag] = corr
            if (lag in MIN_LAG_BINS..MAX_LAG_BINS && corr > maxCorr) {
                maxCorr = corr
            }
        }

        if (maxCorr < MIN_ACF_CONFIDENCE) {
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = maxCorr.coerceIn(0f, 1f),
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        // Select the shortest strong local ACF peak so fundamental rate wins over 2x period subharmonics
        val threshold = max(MIN_ACF_CONFIDENCE, maxCorr * 0.78f)
        var chosenLag = -1
        for (lag in MIN_LAG_BINS..MAX_LAG_BINS) {
            val c = acf[lag]
            if (c >= threshold && c >= acf[lag - 1] && c >= acf[lag + 1]) {
                chosenLag = lag
                break
            }
        }
        if (chosenLag < 0) {
            chosenLag = (MIN_LAG_BINS..MAX_LAG_BINS).maxByOrNull { acf[it] } ?: MIN_LAG_BINS
        }

        // Parabolic peak interpolation for sub-bin BPM resolution
        val cPrev = acf[chosenLag - 1]
        val cMid = acf[chosenLag]
        val cNext = acf[chosenLag + 1]
        val denomInterp = 2f * (cPrev - 2f * cMid + cNext)
        val delta = if (abs(denomInterp) > 1e-5f) ((cPrev - cNext) / denomInterp).coerceIn(-0.5f, 0.5f) else 0f
        val refinedLag = (chosenLag + delta).coerceIn(MIN_LAG_BINS.toFloat(), MAX_LAG_BINS.toFloat())
        val rawBpm = (60f / (refinedLag * BIN_SEC)).coerceIn(45f, 135f)

        val prevSmooth = smoothedBpm
        val stableBpm = if (prevSmooth == null || abs(rawBpm - prevSmooth) > 14f) {
            rawBpm
        } else {
            prevSmooth * 0.55f + rawBpm * 0.45f
        }
        smoothedBpm = stableBpm

        return BellyHeartRateEstimate(
            bpm = stableBpm.roundToInt().coerceIn(45, 135),
            confidence = acf[chosenLag].coerceIn(0f, 1f),
            hasEnoughData = true,
            sampleDurationSec = durationSec,
            lastBeatTimestampMs = lastBeatTimestampMs,
            beatCount = beatCount
        )
    }

    /**
     * Strict cardiac estimator used where the phone might sit stationary on a bed/table nearby
     * or experience random handling jolts. Rejects sensor noise, non-periodic bumps, stale streams,
     * and returns null BPM unless periodic gyrocardiographic beats are genuinely present right now.
     */
    fun estimateStrictPulse(nowMs: Long = lastFeedTimestampMs): BellyHeartRateEstimate {
        val n = bins.size
        val durationSec = n * BIN_SEC
        if (lastFeedTimestampMs <= 0L || (nowMs - lastFeedTimestampMs) > 2000L || n < 240) {
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = 0f,
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        var mean = 0.0
        for (v in bins) mean += v.toDouble()
        mean /= n.toDouble()

        val centered = centeredBuf
        var energySum = 0.0
        for (i in 0 until n) {
            val d = (bins[i].toDouble() - mean).toFloat()
            centered[i] = d
            energySum += d * d
        }
        val rms = kotlin.math.sqrt(energySum / n.toDouble()).toFloat()
        if (rms < 0.00028f) {
            smoothedBpm = null
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = 0f,
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        // Verify cardiac impulses are still occurring in the most recent ~2.5s window (clears quickly
        // if phone is moved from body onto the bed) and reject excessive walking/handling jolts.
        val recentCount = minOf(100, n)
        val recentStart = n - recentCount
        var recentMean = 0.0
        var highJoltCount = 0
        for (i in recentStart until n) {
            val v = bins[i]
            recentMean += v.toDouble()
            if (v > 0.055f) highJoltCount++
        }
        recentMean /= recentCount.toDouble()
        var recentEnergy = 0.0
        for (i in recentStart until n) {
            val d = bins[i].toDouble() - recentMean
            recentEnergy += d * d
        }
        val recentRms = kotlin.math.sqrt(recentEnergy / recentCount.toDouble()).toFloat()
        val highJoltFraction = highJoltCount.toFloat() / recentCount.toFloat()
        if (recentRms < 0.00024f || recentMean > 0.035 || highJoltFraction > 0.05f) {
            smoothedBpm = null
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = 0f,
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        val acf = acfBuf
        acf.fill(0f)
        var maxCorr = 0f
        for (lag in (MIN_LAG_BINS - 1)..(MAX_LAG_BINS + 1)) {
            if (lag >= n - 2) continue
            var dot = 0.0
            var e1 = 0.0
            var e2 = 0.0
            val count = n - lag
            for (i in 0 until count) {
                val a = centered[i].toDouble()
                val b = centered[i + lag].toDouble()
                dot += a * b
                e1 += a * a
                e2 += b * b
            }
            val denom = kotlin.math.sqrt(e1 * e2)
            val corr = if (denom > 1e-9) (dot / denom).toFloat() else 0f
            acf[lag] = corr
            if (lag in MIN_LAG_BINS..MAX_LAG_BINS && corr > maxCorr) {
                maxCorr = corr
            }
        }

        val strictMinConf = 0.34f
        if (maxCorr < strictMinConf) {
            smoothedBpm = null
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = maxCorr.coerceIn(0f, 1f),
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        val threshold = max(strictMinConf, maxCorr * 0.78f)
        var chosenLag = -1
        for (lag in MIN_LAG_BINS..MAX_LAG_BINS) {
            val c = acf[lag]
            if (c >= threshold && c >= acf[lag - 1] && c >= acf[lag + 1]) {
                chosenLag = lag
                break
            }
        }
        if (chosenLag < 0) {
            chosenLag = (MIN_LAG_BINS..MAX_LAG_BINS).maxByOrNull { acf[it] } ?: MIN_LAG_BINS
        }

        // Peak prominence over unrelated lags ensures true periodicity rather than bed/noise drift
        val bgValues = ArrayList<Float>(MAX_LAG_BINS - MIN_LAG_BINS + 1)
        for (lag in MIN_LAG_BINS..MAX_LAG_BINS) {
            if (abs(lag - chosenLag) > 3 && abs(lag - chosenLag * 2) > 3) {
                bgValues.add(acf[lag])
            }
        }
        bgValues.sort()
        val medianBg = if (bgValues.isNotEmpty()) bgValues[bgValues.size / 2] else 0f
        val prominence = acf[chosenLag] - medianBg
        if (prominence < 0.22f) {
            smoothedBpm = null
            return BellyHeartRateEstimate(
                bpm = null,
                confidence = acf[chosenLag].coerceIn(0f, 1f),
                hasEnoughData = false,
                sampleDurationSec = durationSec
            )
        }

        val cPrev = acf[chosenLag - 1]
        val cMid = acf[chosenLag]
        val cNext = acf[chosenLag + 1]
        val denomInterp = 2f * (cPrev - 2f * cMid + cNext)
        val delta = if (abs(denomInterp) > 1e-5f) ((cPrev - cNext) / denomInterp).coerceIn(-0.5f, 0.5f) else 0f
        val refinedLag = (chosenLag + delta).coerceIn(MIN_LAG_BINS.toFloat(), MAX_LAG_BINS.toFloat())
        val rawBpm = (60f / (refinedLag * BIN_SEC)).coerceIn(45f, 135f)

        val prevSmooth = smoothedBpm
        val stableBpm = if (prevSmooth == null || abs(rawBpm - prevSmooth) > 14f) {
            rawBpm
        } else {
            prevSmooth * 0.55f + rawBpm * 0.45f
        }
        smoothedBpm = stableBpm

        return BellyHeartRateEstimate(
            bpm = stableBpm.roundToInt().coerceIn(45, 135),
            confidence = acf[chosenLag].coerceIn(0f, 1f),
            hasEnoughData = true,
            sampleDurationSec = durationSec,
            lastBeatTimestampMs = lastBeatTimestampMs,
            beatCount = beatCount
        )
    }
}

internal class StopwatchPulseGate {
    private var candidateBpm: Int? = null
    private var confirmHits: Int = 0
    private var missHits: Int = 0
    var confirmedBpm: Int? = null
        private set

    fun reset() {
        candidateBpm = null
        confirmHits = 0
        missHits = 0
        confirmedBpm = null
    }

    fun update(estimate: BellyHeartRateEstimate): Int? {
        if (estimate.hasEnoughData && estimate.bpm != null) {
            missHits = 0
            val bpm = estimate.bpm
            if (confirmedBpm != null) {
                confirmedBpm = bpm
            } else if (candidateBpm != null && abs(bpm - candidateBpm!!) <= 12) {
                confirmHits++
                if (confirmHits >= 2) {
                    confirmedBpm = bpm
                }
            } else {
                candidateBpm = bpm
                confirmHits = 1
            }
        } else {
            confirmHits = 0
            candidateBpm = null
            if (confirmedBpm != null) {
                missHits++
                if (missHits >= 2) {
                    confirmedBpm = null
                    missHits = 0
                }
            }
        }
        return confirmedBpm
    }
}

internal fun computeBellyVisualizerRange(
    waveSamples: List<Float>,
    liveDeg: Float,
    minBoundDeg: Float,
    maxBoundDeg: Float,
    minSpanDeg: Float = 0.25f,
    zeroLineDeg: Float = 0f,
    upperExcursionDeg: Float? = null,
    lowerExcursionDeg: Float? = null
): Pair<Float, Float> {
    val safeMax = max(maxBoundDeg, minBoundDeg + minSpanDeg)
    var low = minOf(minBoundDeg, liveDeg, zeroLineDeg)
    var high = max(safeMax, max(liveDeg, zeroLineDeg))
    if (upperExcursionDeg != null) {
        low = minOf(low, upperExcursionDeg)
        high = max(high, upperExcursionDeg)
    }
    if (lowerExcursionDeg != null) {
        low = minOf(low, lowerExcursionDeg)
        high = max(high, lowerExcursionDeg)
    }
    waveSamples.forEach { sample ->
        if (sample < low) low = sample
        if (sample > high) high = sample
    }
    val span = max(high - low, max(safeMax - minBoundDeg, 0.8f))
    val margin = max(span * 0.22f, 0.20f)
    return (low - margin) to (high + margin)
}

internal fun computeBellyAutoWaveRange(
    waveSamples: List<Float>,
    liveDeg: Float,
    upperExcursionDeg: Float? = null,
    lowerExcursionDeg: Float? = null,
    minSpanDeg: Float = 0.55f
): Pair<Float, Float> {
    var low = liveDeg
    var high = liveDeg
    if (upperExcursionDeg != null) {
        low = minOf(low, upperExcursionDeg)
        high = max(high, upperExcursionDeg)
    }
    if (lowerExcursionDeg != null) {
        low = minOf(low, lowerExcursionDeg)
        high = max(high, lowerExcursionDeg)
    }
    waveSamples.forEach { sample ->
        if (sample < low) low = sample
        if (sample > high) high = sample
    }
    val safeMinSpan = minSpanDeg.coerceAtLeast(0.25f)
    if (high - low < safeMinSpan) {
        val mid = (low + high) * 0.5f
        low = mid - safeMinSpan * 0.5f
        high = mid + safeMinSpan * 0.5f
    }
    val span = max(high - low, safeMinSpan)
    val margin = max(span * 0.22f, 0.14f)
    return (low - margin) to (high + margin)
}

internal data class BellyExpectedWavePoint(
    val timestampMs: Long,
    val deg: Float
)

internal fun evaluateBellyExpectedFraction(
    elapsedSec: Float,
    guide: MeditationGuide,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    chakraPhase1Sec: Float = 1.6f,
    chakraMicroPauseSec: Float = 0.2f,
    chakraPhase2Sec: Float = 5.0f,
    chakraMirrorMode: Boolean = false
): Float {
    val safeIn = targetInhaleSec.coerceAtLeast(0.1f)
    val safeEx = targetExhaleSec.coerceAtLeast(0.1f)
    val totalCycle = (safeIn + safeEx).coerceAtLeast(0.2f)
    val t = ((elapsedSec % totalCycle) + totalCycle) % totalCycle

    fun smoothCos(p: Float): Float =
        (1f - cos(p.coerceIn(0f, 1f) * Math.PI.toFloat())) * 0.5f

    if (guide == MeditationGuide.CHAKRA) {
        val rawP1 = chakraPhase1Sec.coerceAtLeast(0.1f)
        val rawMp = chakraMicroPauseSec.coerceAtLeast(0.05f)
        val rawP2 = chakraPhase2Sec.coerceAtLeast(0.1f)
        val rawDoubleSum = (rawP1 + rawMp + rawP2).coerceAtLeast(0.3f)
        val firstRatio = (rawP1 / (rawP1 + rawP2)).coerceIn(0.30f, 0.72f)
        val recoilDepth = (firstRatio * 0.16f).coerceIn(0.05f, 0.08f)

        if (!chakraMirrorMode) {
            val scale = safeIn / rawDoubleSum
            val sP1 = rawP1 * scale
            val sMp = rawMp * scale
            val sP2 = (safeIn - sP1 - sMp).coerceAtLeast(0.05f)
            val recoilTarget = (firstRatio - recoilDepth).coerceAtLeast(0.18f)

            return when {
                t < sP1 -> firstRatio * smoothCos(t / sP1)
                t < sP1 + sMp -> {
                    val p = (t - sP1) / sMp
                    firstRatio - (firstRatio - recoilTarget) * smoothCos(p)
                }
                t < safeIn -> {
                    val p = (t - sP1 - sMp) / sP2
                    recoilTarget + (1f - recoilTarget) * smoothCos(p)
                }
                else -> {
                    val p = (t - safeIn) / safeEx
                    1f - smoothCos(p)
                }
            }
        } else {
            val scale = safeEx / rawDoubleSum
            val sP1 = rawP1 * scale
            val sMp = rawMp * scale
            val sP2 = (safeEx - sP1 - sMp).coerceAtLeast(0.05f)
            val midDropLevel = 1f - firstRatio
            val mirrorRecoilLevel = (midDropLevel + recoilDepth).coerceAtMost(0.82f)

            return when {
                t < safeIn -> smoothCos(t / safeIn)
                t < safeIn + sP1 -> {
                    val p = (t - safeIn) / sP1
                    1f - (1f - midDropLevel) * smoothCos(p)
                }
                t < safeIn + sP1 + sMp -> {
                    val p = (t - safeIn - sP1) / sMp
                    midDropLevel + (mirrorRecoilLevel - midDropLevel) * smoothCos(p)
                }
                else -> {
                    val p = (t - safeIn - sP1 - sMp) / sP2
                    mirrorRecoilLevel * (1f - smoothCos(p))
                }
            }
        }
    }

    return if (t <= safeIn) {
        smoothCos(t / safeIn)
    } else {
        1f - smoothCos((t - safeIn) / safeEx)
    }
}

internal fun computeBellyExpectedEnvelope(
    upperExcursionDeg: Float?,
    lowerExcursionDeg: Float?,
    visibleWave: List<BellyWaveSample>,
    liveDeg: Float,
    expectedSpanDeg: Float,
    minMotionDeg: Float
): Pair<Float, Float> {
    if (upperExcursionDeg != null && lowerExcursionDeg != null && (upperExcursionDeg - lowerExcursionDeg) >= 0.20f) {
        return lowerExcursionDeg to upperExcursionDeg
    }
    if (visibleWave.size >= 2) {
        var minW = Float.POSITIVE_INFINITY
        var maxW = Float.NEGATIVE_INFINITY
        visibleWave.forEach { s ->
            if (s.deg < minW) minW = s.deg
            if (s.deg > maxW) maxW = s.deg
        }
        if (maxW - minW >= minMotionDeg * 0.6f) {
            return minW to maxW
        }
    }
    val gentleSpan = minOf(max(minMotionDeg * 0.6f, 0.36f), minOf(expectedSpanDeg, 0.48f)).coerceAtLeast(0.32f)
    val low = liveDeg - gentleSpan * 0.45f
    val high = liveDeg + gentleSpan * 0.55f
    return low to high
}

internal fun selectBellyExpectedPhaseAnchorMs(
    reversalPoints: List<BellyReversalPoint>,
    monitoringStartedAtMs: Long,
    fallbackStartTsMs: Long
): Long {
    val firstTrough = reversalPoints.firstOrNull { it.kind == BellyReversalKind.EXHALE_TROUGH }?.timestampMs
    return firstTrough ?: monitoringStartedAtMs.takeIf { it > 0L } ?: fallbackStartTsMs
}

internal fun buildBellyExpectedTrajectory(
    startTsMs: Long,
    endTsMs: Long,
    anchorTsMs: Long,
    lowDeg: Float,
    highDeg: Float,
    guide: MeditationGuide,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    chakraPhase1Sec: Float = 1.6f,
    chakraMicroPauseSec: Float = 0.2f,
    chakraPhase2Sec: Float = 5.0f,
    chakraMirrorMode: Boolean = false,
    sampleCount: Int = 96
): List<BellyExpectedWavePoint> {
    val count = sampleCount.coerceAtLeast(16)
    val spanMs = (endTsMs - startTsMs).coerceAtLeast(1_000L)
    val amp = (highDeg - lowDeg).coerceAtLeast(0.10f)
    val result = ArrayList<BellyExpectedWavePoint>(count)
    for (i in 0 until count) {
        val ratio = i.toFloat() / (count - 1).toFloat()
        val ts = startTsMs + (spanMs * ratio).toLong()
        val elapsedSec = (ts - anchorTsMs) / 1000f
        val frac = evaluateBellyExpectedFraction(
            elapsedSec = elapsedSec,
            guide = guide,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraMirrorMode = chakraMirrorMode
        )
        result.add(BellyExpectedWavePoint(timestampMs = ts, deg = lowDeg + amp * frac))
    }
    return result
}

internal fun computeBellyCorridorFraction(
    liveDeg: Float,
    minBoundDeg: Float,
    maxBoundDeg: Float
): Float {
    val span = max(maxBoundDeg - minBoundDeg, 0.15f)
    return ((liveDeg - minBoundDeg) / span).coerceIn(0f, 1.35f)
}

internal fun computeBellyIndividualBaseline(
    guide: MeditationGuide,
    records: List<BellyPracticeRecord>,
    fallbackTargetCycleSec: Float,
    posture: BellyPosture = BellyPosture.LYING
): BellyIndividualBaseline {
    if (records.isEmpty()) {
        return BellyIndividualBaseline(
            guide = guide,
            posture = posture,
            sampleCount = 0,
            workingCount = 0,
            canSkipAutoCalibration = false,
            isPersonalizedReady = false,
            exhaleTroughDeg = 0f,
            inhalePeakDeg = posture.defaultAmplitudeDeg,
            amplitudeDeg = posture.defaultAmplitudeDeg,
            workingCycleSec = fallbackTargetCycleSec,
            averageQualityScore = 0
        )
    }
    val workingRecords = records.filter { it.isWorkingResult }
        .sortedWith(compareByDescending<BellyPracticeRecord> { it.qualityScore }.thenByDescending { it.timestampMs })
    // Prefer exclusively accumulated working benchmarks so non-working sessions never dilute the baseline
    val sourceForBaseline = if (workingRecords.isNotEmpty()) {
        workingRecords.take(MAX_BELLY_HISTORY_PER_GUIDE)
    } else {
        records.sortedByDescending { it.timestampMs }.take(MAX_BELLY_HISTORY_PER_GUIDE)
    }

    var weightSum = 0f
    var wExhale = 0f
    var wInhale = 0f
    var wAmp = 0f
    var wCycle = 0f
    var qualitySum = 0
    sourceForBaseline.forEachIndexed { idx, rec ->
        val qualityWeight = (rec.qualityScore.coerceIn(20, 100) / 50f)
        val rankWeight = max(1f, (sourceForBaseline.size - idx).toFloat() * 0.35f)
        val w = qualityWeight * rankWeight
        weightSum += w
        wExhale += rec.exhaleTroughDeg * w
        wInhale += rec.inhalePeakDeg * w
        val effectiveAmp = if (rec.workingAmplitudeDeg >= posture.minMotionDeg * 0.8f) {
            (rec.calibratedAmplitudeDeg * 0.55f + rec.workingAmplitudeDeg * 0.45f)
        } else {
            rec.calibratedAmplitudeDeg
        }
        wAmp += effectiveAmp * w
        wCycle += rec.measuredCycleSec.coerceIn(2f, 45f) * w
        qualitySum += rec.qualityScore
    }
    val amp = (wAmp / weightSum).coerceIn(posture.minMotionDeg * 0.8f, 35.0f)
    return BellyIndividualBaseline(
        guide = guide,
        posture = posture,
        sampleCount = records.size.coerceAtMost(MAX_BELLY_HISTORY_PER_GUIDE),
        workingCount = workingRecords.size.coerceAtMost(MAX_BELLY_HISTORY_PER_GUIDE),
        canSkipAutoCalibration = records.isNotEmpty(),
        isPersonalizedReady = workingRecords.size >= 3 || (workingRecords.isNotEmpty() && records.size >= 3),
        exhaleTroughDeg = wExhale / weightSum,
        inhalePeakDeg = wInhale / weightSum,
        amplitudeDeg = amp,
        workingCycleSec = (wCycle / weightSum).coerceIn(2f, 45f),
        averageQualityScore = (qualitySum.toFloat() / sourceForBaseline.size).roundToInt().coerceIn(0, 100)
    )
}

internal fun sortBellyRecordsForDisplay(records: List<BellyPracticeRecord>): List<BellyPracticeRecord> {
    val working = records.filter { it.isWorkingResult }
        .sortedWith(compareByDescending<BellyPracticeRecord> { it.qualityScore }.thenByDescending { it.timestampMs })
    val nonWorking = records.filterNot { it.isWorkingResult }
        .sortedByDescending { it.timestampMs }
    return (working + nonWorking).take(MAX_BELLY_HISTORY_PER_GUIDE)
}

internal fun appendBellyPracticeRecord(
    historyByProfile: Map<BellyProfileKey, List<BellyPracticeRecord>>,
    record: BellyPracticeRecord
): Map<BellyProfileKey, List<BellyPracticeRecord>> {
    val key = BellyProfileKey(record.guide, record.posture)
    val existing = historyByProfile[key].orEmpty().distinctBy { it.id }
    val updatedForKey = if (existing.size < MAX_BELLY_HISTORY_PER_GUIDE) {
        sortBellyRecordsForDisplay(listOf(record) + existing.filterNot { it.id == record.id })
    } else {
        val existingWorking = existing.filter { it.isWorkingResult }
        val existingNonWorking = existing.filterNot { it.isWorkingResult }
        when {
            // If any non-working slots exist, replace the oldest non-working one with the new record
            existingNonWorking.isNotEmpty() -> {
                val victim = existingNonWorking.minWith(
                    compareBy<BellyPracticeRecord> { it.timestampMs }.thenBy { it.qualityScore }
                )
                sortBellyRecordsForDisplay(listOf(record) + existing.filterNot { it.id == victim.id || it.id == record.id })
            }
            // All 10 slots already hold working results: only keep the top 10 highest-quality working results
            record.isWorkingResult -> {
                val combinedWorking = (listOf(record) + existingWorking.filterNot { it.id == record.id })
                    .sortedWith(compareByDescending<BellyPracticeRecord> { it.qualityScore }.thenByDescending { it.timestampMs })
                    .take(MAX_BELLY_HISTORY_PER_GUIDE)
                sortBellyRecordsForDisplay(combinedWorking)
            }
            // All 10 slots hold working results and incoming session is non-working -> do not overwrite best working results
            else -> sortBellyRecordsForDisplay(existingWorking)
        }
    }
    return historyByProfile.toMutableMap().apply {
        put(key, updatedForKey)
    }
}

internal fun serializeBellyHistoryJson(historyByProfile: Map<BellyProfileKey, List<BellyPracticeRecord>>): String {
    val root = JSONObject()
    MeditationGuide.values().forEach { guide ->
        BellyPosture.values().forEach { posture ->
            val key = BellyProfileKey(guide, posture)
            val list = sortBellyRecordsForDisplay(historyByProfile[key].orEmpty())
            if (list.isEmpty()) return@forEach
            val arr = JSONArray()
            list.forEach { rec ->
                arr.put(
                    JSONObject().apply {
                        put("id", rec.id)
                        put("guide", rec.guide.name)
                        put("posture", rec.posture.name)
                        put("phoneOrientation", rec.phoneOrientation.name)
                        put("timestampMs", rec.timestampMs)
                        put("exhaleTroughDeg", rec.exhaleTroughDeg.toDouble())
                        put("inhalePeakDeg", rec.inhalePeakDeg.toDouble())
                        put("calibratedAmplitudeDeg", rec.calibratedAmplitudeDeg.toDouble())
                        put("workingAmplitudeDeg", rec.workingAmplitudeDeg.toDouble())
                        put("targetCycleSec", rec.targetCycleSec.toDouble())
                        put("measuredCycleSec", rec.measuredCycleSec.toDouble())
                        put("durationSec", rec.durationSec)
                        put("remindersTriggered", rec.remindersTriggered)
                        put("qualityScore", rec.qualityScore)
                        put("cyclesCompleted", rec.cyclesCompleted)
                        put("isWorkingResult", rec.isWorkingResult)
                        put("sensorSummary", rec.sensorSummary)
                    }
                )
            }
            root.put("${guide.name}_${posture.name}", arr)
        }
    }
    return root.toString()
}

internal fun deserializeBellyHistoryJson(json: String?): Map<BellyProfileKey, List<BellyPracticeRecord>> {
    if (json.isNullOrBlank()) return emptyMap()
    return try {
        val root = JSONObject(json)
        val map = mutableMapOf<BellyProfileKey, MutableList<BellyPracticeRecord>>()
        val keysIter = root.keys()
        while (keysIter.hasNext()) {
            val rawKey = keysIter.next()
            val arr = root.optJSONArray(rawKey) ?: continue
            val guideMatch = MeditationGuide.values().firstOrNull { rawKey == it.name || rawKey.startsWith("${it.name}_") } ?: continue
            val keyPosture = BellyPosture.values().firstOrNull { rawKey.endsWith("_${it.name}") } ?: BellyPosture.LYING
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val postureStr = obj.optString("posture", keyPosture.name)
                val posture = BellyPosture.values().firstOrNull { it.name == postureStr } ?: keyPosture
                val orientStr = obj.optString("phoneOrientation", BellyPhoneOrientation.VERTICAL.name)
                val orientation = BellyPhoneOrientation.values().firstOrNull { it.name == orientStr } ?: BellyPhoneOrientation.VERTICAL
                val calAmp = obj.optDouble("calibratedAmplitudeDeg", posture.defaultAmplitudeDeg.toDouble()).toFloat().coerceAtLeast(posture.minMotionDeg * 0.8f)
                val workAmp = obj.optDouble("workingAmplitudeDeg", posture.defaultAmplitudeDeg.toDouble()).toFloat().coerceAtLeast(0f)
                val durSec = obj.optInt("durationSec", 60).coerceAtLeast(1)
                val qual = obj.optInt("qualityScore", 85).coerceIn(0, 100)
                val cycles = obj.optInt("cyclesCompleted", -1)
                val isWorking = if (obj.has("isWorkingResult")) {
                    obj.optBoolean("isWorkingResult", true)
                } else {
                    computeIsBellyRecordWorking(calAmp, workAmp, durSec, qual, cycles, posture)
                }
                val profileKey = BellyProfileKey(guideMatch, posture)
                val list = map.getOrPut(profileKey) { ArrayList(arr.length()) }
                list.add(
                    BellyPracticeRecord(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        guide = guideMatch,
                        posture = posture,
                        phoneOrientation = orientation,
                        timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
                        exhaleTroughDeg = obj.optDouble("exhaleTroughDeg", 0.0).toFloat(),
                        inhalePeakDeg = obj.optDouble("inhalePeakDeg", posture.defaultAmplitudeDeg.toDouble()).toFloat(),
                        calibratedAmplitudeDeg = calAmp,
                        workingAmplitudeDeg = workAmp,
                        targetCycleSec = obj.optDouble("targetCycleSec", 8.0).toFloat().coerceIn(2f, 45f),
                        measuredCycleSec = obj.optDouble("measuredCycleSec", 8.0).toFloat().coerceIn(2f, 45f),
                        durationSec = durSec,
                        remindersTriggered = obj.optInt("remindersTriggered", 0).coerceAtLeast(0),
                        qualityScore = qual,
                        cyclesCompleted = cycles,
                        isWorkingResult = isWorking,
                        sensorSummary = obj.optString("sensorSummary", "Гироскоп")
                    )
                )
            }
        }
        map.mapValues { (_, list) -> sortBellyRecordsForDisplay(list) }.filterValues { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyMap()
    }
}

internal fun serializeBellyAlertSettingsJson(settings: BellyAlertSettings): String {
    return JSONObject().apply {
        put("voiceGuidanceEnabled", settings.voiceGuidanceEnabled)
        put("chimeSoundEnabled", settings.chimeSoundEnabled)
        put("vibrationEnabled", settings.vibrationEnabled)
        put("amplitudeSensitivityPct", settings.amplitudeSensitivityPct)
        put("rhythmTolerancePct", settings.rhythmTolerancePct)
        put("reminderCooldownSec", settings.reminderCooldownSec)
        put("autoSkipIfHistoryReady", settings.autoSkipIfHistoryReady)
    }.toString()
}

internal fun deserializeBellyAlertSettingsJson(json: String?): BellyAlertSettings {
    if (json.isNullOrBlank()) return BellyAlertSettings()
    return try {
        val obj = JSONObject(json)
        BellyAlertSettings(
            voiceGuidanceEnabled = obj.optBoolean("voiceGuidanceEnabled", true),
            chimeSoundEnabled = obj.optBoolean("chimeSoundEnabled", true),
            vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
            amplitudeSensitivityPct = obj.optInt("amplitudeSensitivityPct", 50).coerceIn(30, 80),
            rhythmTolerancePct = obj.optInt("rhythmTolerancePct", 30).coerceIn(15, 55),
            reminderCooldownSec = obj.optInt("reminderCooldownSec", 30).coerceIn(15, 120),
            autoSkipIfHistoryReady = obj.optBoolean("autoSkipIfHistoryReady", false)
        )
    } catch (_: Exception) {
        BellyAlertSettings()
    }
}

internal fun isBellyVoicePauseElapsed(
    lastSpokenOrDoneAtMs: Long,
    isSpeakingNow: Boolean,
    nowMs: Long,
    minPauseMs: Long,
    maxSpeechHoldMs: Long = 10_000L
): Boolean {
    if (isSpeakingNow && lastSpokenOrDoneAtMs > 0L && (nowMs - lastSpokenOrDoneAtMs) < maxSpeechHoldMs) {
        return false
    }
    if (lastSpokenOrDoneAtMs <= 0L) return true
    return (nowMs - lastSpokenOrDoneAtMs) >= minPauseMs.coerceAtLeast(0L)
}

internal class BellyVoiceCoach(private val context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false
    private var pendingUtterance: String? = null
    @Volatile
    private var isGuidanceSpeaking: Boolean = false
    @Volatile
    private var lastGuidanceAtMs: Long = 0L

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        val ruLocale = Locale("ru", "RU")
                        val res = tts?.setLanguage(ruLocale)
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            tts?.setLanguage(Locale.getDefault())
                        }
                        tts?.setSpeechRate(0.95f)
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                if (utteranceId?.startsWith("belly_guide_") == true) {
                                    isGuidanceSpeaking = true
                                    lastGuidanceAtMs = System.currentTimeMillis()
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                if (utteranceId?.startsWith("belly_guide_") == true) {
                                    isGuidanceSpeaking = false
                                    lastGuidanceAtMs = System.currentTimeMillis()
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                if (utteranceId?.startsWith("belly_guide_") == true) {
                                    isGuidanceSpeaking = false
                                    lastGuidanceAtMs = System.currentTimeMillis()
                                }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                if (utteranceId?.startsWith("belly_guide_") == true) {
                                    isGuidanceSpeaking = false
                                    lastGuidanceAtMs = System.currentTimeMillis()
                                }
                            }

                            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                                if (utteranceId?.startsWith("belly_guide_") == true) {
                                    isGuidanceSpeaking = false
                                    lastGuidanceAtMs = System.currentTimeMillis()
                                }
                            }
                        })
                        isReady = true
                        pendingUtterance?.let { queued ->
                            pendingUtterance = null
                            speak(queued)
                        }
                    } catch (_: Exception) {
                        isReady = false
                    }
                }
            }
        } catch (_: Exception) {
            tts = null
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (!isReady) {
            pendingUtterance = text
            return
        }
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "belly_${System.nanoTime()}")
        } catch (_: Exception) {}
    }

    fun speakGuidance(text: String, minPauseMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (text.isBlank()) return false
        if (!isBellyVoicePauseElapsed(lastGuidanceAtMs, isGuidanceSpeaking, nowMs, minPauseMs)) {
            return false
        }
        lastGuidanceAtMs = nowMs
        if (!isReady) {
            pendingUtterance = text
            return true
        }
        isGuidanceSpeaking = true
        return try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "belly_guide_${System.nanoTime()}")
            true
        } catch (_: Exception) {
            isGuidanceSpeaking = false
            false
        }
    }

    fun markGuidanceTimestamp(nowMs: Long = System.currentTimeMillis()) {
        lastGuidanceAtMs = nowMs
    }

    fun shiftGuidanceTimestamp(deltaMs: Long) {
        if (lastGuidanceAtMs > 0L && deltaMs > 0L) {
            lastGuidanceAtMs += deltaMs
        }
    }

    fun resetGuidancePause() {
        isGuidanceSpeaking = false
        lastGuidanceAtMs = 0L
    }

    fun lastGuidanceTimestamp(): Long = lastGuidanceAtMs

    fun stop() {
        pendingUtterance = null
        isGuidanceSpeaking = false
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun shutdown() {
        stop()
        resetGuidancePause()
        try {
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isReady = false
    }
}

private fun triggerBellyHaptic(context: Context, durationMs: Long = 140L) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    } catch (_: Exception) {}
}

@Composable
fun ChronosBellyBreathingDialog(
    viewModel: ChronosViewModel,
    onClose: () -> Unit,
    isInPipMode: Boolean = false
) {
    val context = LocalContext.current
    val synth = remember { ZenSynthesizer.getInstance() }

    LaunchedEffect(Unit) {
        viewModel.initBellyBreathing(context)
    }

    val globalGuide by viewModel.meditationGuide.collectAsStateWithLifecycle()
    val falconInhaleSec by viewModel.falconInhaleSec.collectAsStateWithLifecycle()
    val falconExhaleSec by viewModel.falconExhaleSec.collectAsStateWithLifecycle()
    val bearInhaleSec by viewModel.bearInhaleSec.collectAsStateWithLifecycle()
    val bearExhaleSec by viewModel.bearExhaleSec.collectAsStateWithLifecycle()
    val chakraPhase1Sec by viewModel.chakraFirstPhaseSec.collectAsStateWithLifecycle()
    val chakraMicroPauseSec by viewModel.chakraMicroPauseSec.collectAsStateWithLifecycle()
    val chakraPhase2Sec by viewModel.chakraSecondPhaseSec.collectAsStateWithLifecycle()
    val chakraLongPhaseSec by viewModel.chakraLongPhaseSec.collectAsStateWithLifecycle()
    val chakraMirrorMode by viewModel.chakraMirrorMode.collectAsStateWithLifecycle()

    val historyByGuide by viewModel.bellyHistoryByGuide.collectAsStateWithLifecycle()
    val settings by viewModel.bellyAlertSettings.collectAsStateWithLifecycle()

    val bellyPrefs = remember(context) { context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE) }
    val promptVolume = remember(bellyPrefs, synth.promptVolume) {
        bellyPrefs.getFloat("meditation_prompt_volume", synth.promptVolume.coerceIn(0.25f, 0.9f))
    }
    val turtleAvgPhaseSec = remember(globalGuide) {
        val start = bellyPrefs.getFloat("turtle_smooth_start_sec", 3.0f)
        val target = bellyPrefs.getFloat("turtle_smooth_target_sec", 7.0f)
        ((start + target) * 0.5f).coerceIn(2f, 20f)
    }

    var selectedGuide by rememberSaveable { mutableStateOf(globalGuide) }
    var selectedPosture by rememberSaveable {
        val saved = bellyPrefs.getString("belly_last_posture", BellyPosture.LYING.name)
        mutableStateOf(
            BellyPosture.values().firstOrNull { it.name == saved } ?: BellyPosture.LYING
        )
    }
    var selectedPhoneOrientation by rememberSaveable {
        val savedOrient = bellyPrefs.getString("belly_last_orientation", BellyPhoneOrientation.AUTO.name)
        val parsed = BellyPhoneOrientation.values().firstOrNull { it.name == savedOrient } ?: BellyPhoneOrientation.AUTO
        mutableStateOf(
            if (parsed == BellyPhoneOrientation.DIAGONAL) BellyPhoneOrientation.AUTO else parsed
        )
    }
    val targetCycleSec = remember(
        selectedGuide,
        falconInhaleSec,
        falconExhaleSec,
        bearInhaleSec,
        bearExhaleSec,
        turtleAvgPhaseSec,
        chakraPhase1Sec,
        chakraMicroPauseSec,
        chakraPhase2Sec,
        chakraLongPhaseSec
    ) {
        computeBellyTargetCycleSec(
            guide = selectedGuide,
            falconInhaleSec = falconInhaleSec,
            falconExhaleSec = falconExhaleSec,
            bearInhaleSec = bearInhaleSec,
            bearExhaleSec = bearExhaleSec,
            turtleAvgPhaseSec = turtleAvgPhaseSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraLongPhaseSec = chakraLongPhaseSec
        )
    }

    val targetPhasePair = remember(
        selectedGuide,
        falconInhaleSec,
        falconExhaleSec,
        bearInhaleSec,
        bearExhaleSec,
        turtleAvgPhaseSec,
        chakraPhase1Sec,
        chakraMicroPauseSec,
        chakraPhase2Sec,
        chakraLongPhaseSec,
        chakraMirrorMode
    ) {
        computeBellyTargetPhaseSecs(
            guide = selectedGuide,
            falconInhaleSec = falconInhaleSec,
            falconExhaleSec = falconExhaleSec,
            bearInhaleSec = bearInhaleSec,
            bearExhaleSec = bearExhaleSec,
            turtleAvgPhaseSec = turtleAvgPhaseSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraLongPhaseSec = chakraLongPhaseSec,
            chakraMirrorMode = chakraMirrorMode
        )
    }
    val targetInhaleSec = targetPhasePair.first
    val targetExhaleSec = targetPhasePair.second

    val activeProfileKey = remember(selectedGuide, selectedPosture) {
        BellyProfileKey(selectedGuide, selectedPosture)
    }
    val guideRecords = remember(historyByGuide, activeProfileKey) {
        sortBellyRecordsForDisplay(historyByGuide[activeProfileKey].orEmpty())
    }
    val individualBaseline = remember(selectedGuide, selectedPosture, guideRecords, targetCycleSec) {
        computeBellyIndividualBaseline(selectedGuide, guideRecords, targetCycleSec, selectedPosture)
    }

    var stage by remember { mutableStateOf(BellyCalibrationStage.IDLE) }
    var stageRunToken by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var pauseStartedAtMs by remember { mutableLongStateOf(0L) }
    var calibrationProgress by remember { mutableFloatStateOf(0f) }
    var calibrationPromptText by remember {
        mutableStateOf(buildBellyPrepPrompt(selectedPosture, selectedPhoneOrientation).first)
    }
    var calibrationCountdownSec by remember { mutableIntStateOf(0) }

    // Keep device screen awake only when user setting is enabled (power button always turns screen off)
    val keepScreenOnEnabled by viewModel.keepScreenOnEnabled.collectAsStateWithLifecycle()
    val dialogView = LocalView.current
    DisposableEffect(dialogView, keepScreenOnEnabled) {
        val dialogWindow = (dialogView.parent as? DialogWindowProvider)?.window
        dialogView.keepScreenOn = keepScreenOnEnabled
        if (keepScreenOnEnabled) {
            dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            dialogView.keepScreenOn = false
            dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Live sensor processing state
    val integrator = remember { BellyGyroIntegrator() }
    val cycleTracker = remember { BellyBreathCycleTracker() }
    val autoAxisTracker = remember { BellyAutoAxisTracker() }
    val heartRateTracker = remember { BellyHeartRateTracker() }
    val waveformHistory = remember { mutableStateListOf<BellyWaveSample>() }
    var heartRateEstimate by remember { mutableStateOf(BellyHeartRateEstimate(null, 0f, false, 0f)) }
    val exhaleCaptureBuffer = remember { mutableListOf<Triple<Float, Float, Float>>() }
    val inhaleCaptureBuffer = remember { mutableListOf<Triple<Float, Float, Float>>() }
    val rhythmCaptureCycles = remember { mutableListOf<BellyBreathCycle>() }
    val sessionCycles = remember { mutableListOf<BellyBreathCycle>() }

    var xWindowSec by rememberSaveable {
        mutableIntStateOf(bellyPrefs.getInt("belly_x_window_sec", 20).coerceIn(5, 120))
    }
    var showFullscreenControls by rememberSaveable {
        mutableStateOf(bellyPrefs.getBoolean("belly_fs_controls_visible", true))
    }
    var showExpectedTrajectory by rememberSaveable {
        mutableStateOf(bellyPrefs.getBoolean("belly_show_expected_wave", true))
    }
    fun toggleExpectedTrajectory() {
        val next = !showExpectedTrajectory
        showExpectedTrajectory = next
        bellyPrefs.edit().putBoolean("belly_show_expected_wave", next).apply()
    }

    var activeAxisX by remember { mutableFloatStateOf(selectedPhoneOrientation.defaultAxisX) }
    var activeAxisY by remember { mutableFloatStateOf(selectedPhoneOrientation.defaultAxisY) }
    var activeAxisZ by remember { mutableFloatStateOf(selectedPhoneOrientation.defaultAxisZ) }
    var autoDetectAxisPending by remember { mutableStateOf(selectedPhoneOrientation == BellyPhoneOrientation.AUTO) }
    var polarityInverted by rememberSaveable {
        mutableStateOf(
            if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) false
            else bellyPrefs.getBoolean("belly_axis_inverted", false)
        )
    }
    var manualPolarityOverridden by rememberSaveable { mutableStateOf(false) }
    var lastAutoInvertAtMs by remember { mutableLongStateOf(0L) }
    var lastJoltSettledMs by remember { mutableLongStateOf(0L) }
    var detectedAxisInfo by remember {
        mutableStateOf(
            BellyAxisDetectionResult(
                axisX = selectedPhoneOrientation.defaultAxisX,
                axisY = selectedPhoneOrientation.defaultAxisY,
                axisZ = selectedPhoneOrientation.defaultAxisZ,
                detectedPlacement = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) BellyPhoneOrientation.VERTICAL else selectedPhoneOrientation,
                tiltAngleDeg = if (selectedPhoneOrientation == BellyPhoneOrientation.HORIZONTAL) 90 else 0,
                peakToPeakAmpDeg = 0f,
                isConfident = false
            )
        )
    }
    var activeExhaleOriginDeg by remember { mutableFloatStateOf(0f) }
    var activeCalibratedAmpDeg by remember { mutableFloatStateOf(selectedPosture.defaultAmplitudeDeg) }
    var minBoundDeg by remember { mutableFloatStateOf(0f) }
    var maxBoundDeg by remember { mutableFloatStateOf(selectedPosture.defaultAmplitudeDeg) }
    var zeroLineDeg by remember { mutableFloatStateOf(0f) }
    var boundsManuallyTuned by remember { mutableStateOf(false) }
    var isFullscreenViz by rememberSaveable { mutableStateOf(false) }
    var liveDisplacementDeg by remember { mutableFloatStateOf(0f) }
    var sensorSource by remember { mutableStateOf(BellySensorSource.UNAVAILABLE) }

    val minCorridorSpanDeg = max(selectedPosture.minMotionDeg * 0.6f, 0.25f)

    LaunchedEffect(individualBaseline.amplitudeDeg, selectedPosture, stage, boundsManuallyTuned) {
        if (!boundsManuallyTuned && stage == BellyCalibrationStage.IDLE) {
            zeroLineDeg = 0f
            minBoundDeg = 0f
            maxBoundDeg = individualBaseline.amplitudeDeg.coerceIn(minCorridorSpanDeg, 35.0f)
            activeCalibratedAmpDeg = maxBoundDeg
        }
    }

    var monitoringStartedAtMs by remember { mutableLongStateOf(0L) }
    var lastBreathActivityAtMs by remember { mutableLongStateOf(0L) }
    var lastAlertAtMs by remember { mutableLongStateOf(0L) }
    var remindersInSession by remember { mutableIntStateOf(0) }
    var currentEval by remember {
        mutableStateOf(
            BellyDriftEvaluation(
                alertType = BellyAlertType.NONE,
                shouldEmitReminder = false,
                statusLabel = "Готов к практике",
                spokenPrompt = "",
                detailText = "Ожидаем запуска автонастройки или основного режима",
                amplitudeRatio = 1f,
                measuredCycleSec = null
            )
        )
    }
    var lastSavedBanner by remember { mutableStateOf<String?>(null) }
    var isSettingsExpanded by rememberSaveable { mutableStateOf(false) }

    val voiceCoach = remember(context) { BellyVoiceCoach(context) }
    DisposableEffect(voiceCoach) {
        onDispose { voiceCoach.shutdown() }
    }

    val isLifecycleStarted = rememberIsLifecycleStarted()
    // Stop gyro when paused OR when dialog is idle in background (not PiP); keep running during active monitoring/calibration
    val isSensorPaused = (isPaused && stage != BellyCalibrationStage.IDLE) ||
        (!isLifecycleStarted && !isInPipMode && stage == BellyCalibrationStage.IDLE)
    // Real SensorManager registration (3-axis Gyroscope primary for lying & sitting, Accelerometer tilt fallback)
    DisposableEffect(isSensorPaused) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val accelSensor = if (gyroSensor == null) sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null

        sensorSource = when {
            gyroSensor != null -> BellySensorSource.GYROSCOPE
            accelSensor != null -> BellySensorSource.ACCELEROMETER_FALLBACK
            else -> BellySensorSource.UNAVAILABLE
        }

        if (isSensorPaused) {
            return@DisposableEffect onDispose {}
        }

        var prevTsNs = 0L
        var prevPitchDeg: Float? = null
        var prevRollDeg: Float? = null
        var lastUiWaveformPushMs = 0L
        var lastHrEstimateMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val ts = event.timestamp
                val dtSec = if (prevTsNs > 0L) ((ts - prevTsNs) * 1e-9f).coerceIn(0.001f, 0.1f) else 0.025f
                prevTsNs = ts

                // When paused during active practice/calibration, freeze cycle tracking & sample buffers
                if (isPaused && stage != BellyCalibrationStage.IDLE) {
                    return
                }

                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    val leakTau = when (stage) {
                        BellyCalibrationStage.EXHALE_HOLD,
                        BellyCalibrationStage.PAUSE_AFTER_EXHALE,
                        BellyCalibrationStage.INHALE_HOLD -> 0f
                        else -> 24f
                    }
                    integrator.feedGyroSample(
                        gxRadPerSec = event.values.getOrElse(0) { 0f },
                        gyRadPerSec = event.values.getOrElse(1) { 0f },
                        dtSec = dtSec,
                        leakTauSec = leakTau,
                        gzRadPerSec = event.values.getOrElse(2) { 0f }
                    )
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    val ax = event.values.getOrElse(0) { 0f }
                    val ay = event.values.getOrElse(1) { 0f }
                    val az = event.values.getOrElse(2) { 9.81f }
                    val pitch = Math.toDegrees(kotlin.math.atan2(ay.toDouble(), hypot(ax.toDouble(), az.toDouble()))).toFloat()
                    val roll = Math.toDegrees(kotlin.math.atan2(ax.toDouble(), az.toDouble())).toFloat()
                    integrator.feedTiltAngleSample(pitch, roll, prevPitchDeg, prevRollDeg, dtSec)
                    prevPitchDeg = pitch
                    prevRollDeg = roll
                }

                val nowMs = System.currentTimeMillis()
                if (integrator.lastAngularRateDegPerSec > 40f) {
                    lastJoltSettledMs = nowMs + 600L
                }
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    heartRateTracker.feed(
                        timestampMs = nowMs,
                        gxRadPerSec = event.values.getOrElse(0) { 0f },
                        gyRadPerSec = event.values.getOrElse(1) { 0f },
                        gzRadPerSec = event.values.getOrElse(2) { 0f },
                        dtSec = dtSec
                    )
                }
                val sampleTriple = Triple(integrator.angleXDeg, integrator.angleYDeg, integrator.angleZDeg)
                if (stage == BellyCalibrationStage.EXHALE_HOLD) {
                    exhaleCaptureBuffer.add(sampleTriple)
                } else if (stage == BellyCalibrationStage.INHALE_HOLD) {
                    inhaleCaptureBuffer.add(sampleTriple)
                }

                // In AUTO orientation mode, continuously orient along the 3D axis with the highest oscillation amplitude
                var latestAutoRes: BellyAxisDetectionResult? = null
                val shouldRunAutoAxis = (selectedPhoneOrientation == BellyPhoneOrientation.AUTO || autoDetectAxisPending) &&
                    (stage == BellyCalibrationStage.IDLE || stage == BellyCalibrationStage.RHYTHM_TEST || stage == BellyCalibrationStage.MONITORING)
                if (shouldRunAutoAxis) {
                    val res = autoAxisTracker.feed(
                        timestampMs = nowMs,
                        angleXDeg = integrator.angleXDeg,
                        angleYDeg = integrator.angleYDeg,
                        angleZDeg = integrator.angleZDeg,
                        minMotionDeg = selectedPosture.minMotionDeg
                    )
                    if (res.isConfident) {
                        activeAxisX = res.axisX
                        activeAxisY = res.axisY
                        activeAxisZ = res.axisZ
                        latestAutoRes = res
                        if (selectedPhoneOrientation != BellyPhoneOrientation.AUTO) {
                            autoDetectAxisPending = false
                        }
                    }
                }

                val polaritySign = if (polarityInverted) -1f else 1f
                val projected = (
                    integrator.angleXDeg * activeAxisX +
                        integrator.angleYDeg * activeAxisY +
                        integrator.angleZDeg * activeAxisZ
                    ) * polaritySign - activeExhaleOriginDeg

                if (stage == BellyCalibrationStage.RHYTHM_TEST || stage == BellyCalibrationStage.MONITORING) {
                    val completedCycle = cycleTracker.feed(
                        timestampMs = nowMs,
                        rawDisplacementDeg = projected,
                        expectedAmplitudeDeg = activeCalibratedAmpDeg,
                        minMotionDeg = selectedPosture.minMotionDeg
                    )
                    if (completedCycle != null) {
                        if (stage == BellyCalibrationStage.RHYTHM_TEST) {
                            rhythmCaptureCycles.add(completedCycle)
                        } else if (stage == BellyCalibrationStage.MONITORING) {
                            sessionCycles.add(completedCycle)
                            val thresholdDeg = activeCalibratedAmpDeg * (settings.amplitudeSensitivityPct / 100f)
                            if (completedCycle.amplitudeDeg >= thresholdDeg) {
                                lastBreathActivityAtMs = nowMs
                            }
                        }
                    }
                }

                if (nowMs - lastUiWaveformPushMs >= 80L) {
                    lastUiWaveformPushMs = nowMs
                    liveDisplacementDeg = projected
                    if (latestAutoRes != null) {
                        detectedAxisInfo = latestAutoRes
                    }
                    if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                        if (nowMs - lastHrEstimateMs >= 1000L) {
                            lastHrEstimateMs = nowMs
                            heartRateEstimate = heartRateTracker.estimate()
                        } else if (heartRateEstimate.hasEnoughData &&
                            (heartRateEstimate.beatCount != heartRateTracker.beatCount ||
                                heartRateEstimate.lastBeatTimestampMs != heartRateTracker.lastBeatTimestampMs)
                        ) {
                            heartRateEstimate = heartRateEstimate.copy(
                                lastBeatTimestampMs = heartRateTracker.lastBeatTimestampMs,
                                beatCount = heartRateTracker.beatCount
                            )
                        }
                    }
                    waveformHistory.add(BellyWaveSample(timestampMs = nowMs, deg = projected))
                    if (waveformHistory.size > 1600) {
                        waveformHistory.subList(0, waveformHistory.size - 1600).clear()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val activeSensor = gyroSensor ?: accelSensor
        if (sensorManager != null && activeSensor != null) {
            sensorManager.registerListener(listener, activeSensor, 25_000, 50_000)
        }

        onDispose {
            try {
                sensorManager?.unregisterListener(listener)
            } catch (_: Exception) {}
        }
    }

    fun speakAndCue(
        spoken: String,
        playChime: Boolean = settings.chimeSoundEnabled,
        vibrate: Boolean = settings.vibrationEnabled,
        enforceGuidancePause: Boolean = false
    ): Boolean {
        if (enforceGuidancePause && settings.voiceGuidanceEnabled && spoken.isNotBlank()) {
            val minPauseMs = settings.reminderCooldownSec.coerceIn(15, 120) * 1000L
            val spokenStarted = voiceCoach.speakGuidance(spoken, minPauseMs = minPauseMs)
            if (!spokenStarted) return false
        } else if (settings.voiceGuidanceEnabled && spoken.isNotBlank()) {
            voiceCoach.speak(spoken)
        }
        if (playChime) {
            synth.playChime(context, TransitionSound.BELL_CHIME, promptVolume.coerceIn(0.25f, 0.9f))
        }
        if (vibrate) {
            triggerBellyHaptic(context, 130L)
        }
        return true
    }

    fun adjustTimeWindowSec(deltaSec: Int) {
        val next = adjustBellyTimeWindowSec(xWindowSec, deltaSec)
        xWindowSec = next
        bellyPrefs.edit().putInt("belly_x_window_sec", next).apply()
    }

    fun toggleFullscreenControls() {
        val next = !showFullscreenControls
        showFullscreenControls = next
        bellyPrefs.edit().putBoolean("belly_fs_controls_visible", next).apply()
    }

    fun invertAxisPolarity(manual: Boolean) {
        val next = !polarityInverted
        polarityInverted = next
        if (manual) {
            manualPolarityOverridden = true
            bellyPrefs.edit().putBoolean("belly_axis_inverted", next).apply()
        }

        val flip = flipBellyWaveInPlace(
            samples = waveformHistory.toList(),
            liveDeg = liveDisplacementDeg,
            originDeg = activeExhaleOriginDeg
        )
        val minDeg = waveformHistory.minOfOrNull { it.deg }
        val maxDeg = waveformHistory.maxOfOrNull { it.deg }
        val doubledMid = if (minDeg != null && maxDeg != null) minDeg + maxDeg else 2f * liveDisplacementDeg

        activeExhaleOriginDeg = flip.newOriginDeg
        liveDisplacementDeg = flip.flippedLiveDeg
        waveformHistory.clear()
        waveformHistory.addAll(flip.flippedSamples)

        val prevMin = minBoundDeg
        val prevMax = maxBoundDeg
        minBoundDeg = doubledMid - prevMax
        maxBoundDeg = doubledMid - prevMin
        zeroLineDeg = doubledMid - zeroLineDeg
        cycleTracker.reset()
    }

    fun recenterZeroHere() {
        val currentSpan = (maxBoundDeg - minBoundDeg).coerceIn(minCorridorSpanDeg, 35.0f)
        val shift = liveDisplacementDeg
        activeExhaleOriginDeg += shift
        for (i in waveformHistory.indices) {
            val s = waveformHistory[i]
            waveformHistory[i] = s.copy(deg = s.deg - shift)
        }
        liveDisplacementDeg = 0f
        zeroLineDeg = 0f
        minBoundDeg = 0f
        maxBoundDeg = currentSpan
        activeCalibratedAmpDeg = currentSpan
        boundsManuallyTuned = true
    }

    fun resetBoundsToBaseline() {
        boundsManuallyTuned = false
        zeroLineDeg = 0f
        minBoundDeg = 0f
        maxBoundDeg = individualBaseline.amplitudeDeg.coerceIn(minCorridorSpanDeg, 35.0f)
        activeCalibratedAmpDeg = maxBoundDeg
    }

    fun toggleVoiceGuidance() {
        val nextEnabled = !settings.voiceGuidanceEnabled
        viewModel.updateBellyAlertSettings(context, settings.copy(voiceGuidanceEnabled = nextEnabled))
        if (!nextEnabled) {
            voiceCoach.stop()
        }
    }

    fun selectPhoneOrientation(orientation: BellyPhoneOrientation) {
        val mode = if (orientation == BellyPhoneOrientation.DIAGONAL) BellyPhoneOrientation.AUTO else orientation
        selectedPhoneOrientation = mode
        activeAxisX = mode.defaultAxisX
        activeAxisY = mode.defaultAxisY
        activeAxisZ = mode.defaultAxisZ
        autoAxisTracker.reset(mode)
        autoDetectAxisPending = (mode == BellyPhoneOrientation.AUTO)
        if (mode == BellyPhoneOrientation.AUTO) {
            polarityInverted = false
            manualPolarityOverridden = false
            lastAutoInvertAtMs = 0L
        }
        detectedAxisInfo = BellyAxisDetectionResult(
            axisX = mode.defaultAxisX,
            axisY = mode.defaultAxisY,
            axisZ = mode.defaultAxisZ,
            detectedPlacement = if (mode == BellyPhoneOrientation.AUTO) BellyPhoneOrientation.VERTICAL else mode,
            tiltAngleDeg = if (mode == BellyPhoneOrientation.HORIZONTAL) 90 else 0,
            peakToPeakAmpDeg = 0f,
            isConfident = false
        )
        bellyPrefs.edit().putString("belly_last_orientation", mode.name).apply()
    }

    fun startVoiceAutoCalibration() {
        lastSavedBanner = null
        isPaused = false
        pauseStartedAtMs = 0L
        integrator.reset()
        cycleTracker.reset()
        autoAxisTracker.reset(selectedPhoneOrientation)
        waveformHistory.clear()
        exhaleCaptureBuffer.clear()
        inhaleCaptureBuffer.clear()
        rhythmCaptureCycles.clear()
        sessionCycles.clear()
        activeAxisX = selectedPhoneOrientation.defaultAxisX
        activeAxisY = selectedPhoneOrientation.defaultAxisY
        activeAxisZ = selectedPhoneOrientation.defaultAxisZ
        autoDetectAxisPending = (selectedPhoneOrientation == BellyPhoneOrientation.AUTO)
        polarityInverted = false
        manualPolarityOverridden = false
        bellyPrefs.edit().putBoolean("belly_axis_inverted", false).apply()
        activeExhaleOriginDeg = 0f
        zeroLineDeg = 0f
        minBoundDeg = 0f
        maxBoundDeg = individualBaseline.amplitudeDeg.coerceIn(minCorridorSpanDeg, 35.0f)
        activeCalibratedAmpDeg = maxBoundDeg
        boundsManuallyTuned = false
        remindersInSession = 0
        stage = BellyCalibrationStage.PREP_PLACE_PHONE
        stageRunToken += 1
    }

    fun startMainMonitoringWithBaseline(
        axisX: Float,
        axisY: Float,
        axisZ: Float = 0f,
        exhaleOriginDeg: Float,
        calibratedAmpDeg: Float,
        announcedText: String,
        autoDetectAxis: Boolean = (selectedPhoneOrientation == BellyPhoneOrientation.AUTO)
    ) {
        lastSavedBanner = null
        isPaused = false
        pauseStartedAtMs = 0L
        activeAxisX = axisX
        activeAxisY = axisY
        activeAxisZ = axisZ
        autoDetectAxisPending = autoDetectAxis
        activeExhaleOriginDeg = exhaleOriginDeg
        val safeAmp = calibratedAmpDeg.coerceIn(minCorridorSpanDeg, 35.0f)
        if (!boundsManuallyTuned) {
            zeroLineDeg = 0f
            minBoundDeg = 0f
            maxBoundDeg = safeAmp
            activeCalibratedAmpDeg = safeAmp
        } else {
            activeCalibratedAmpDeg = (maxBoundDeg - minBoundDeg).coerceIn(minCorridorSpanDeg, 35.0f)
        }
        cycleTracker.reset()
        sessionCycles.clear()
        remindersInSession = 0
        val now = System.currentTimeMillis()
        monitoringStartedAtMs = now
        lastBreathActivityAtMs = now
        lastAlertAtMs = now
        voiceCoach.resetGuidancePause()
        val orientDesc = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
            "авто: ${detectedAxisInfo.detectedPlacement.label.lowercase()} ${detectedAxisInfo.tiltAngleDeg}°"
        } else {
            selectedPhoneOrientation.label.lowercase()
        }
        currentEval = BellyDriftEvaluation(
            alertType = BellyAlertType.NONE,
            shouldEmitReminder = false,
            statusLabel = "Основной режим активен",
            spokenPrompt = "",
            detailText = "Отслеживаем амплитуду живота ($orientDesc) и ритм «${bellyGuideDisplayLabel(selectedGuide)}».",
            amplitudeRatio = 1f,
            measuredCycleSec = null
        )
        stage = BellyCalibrationStage.MONITORING
        stageRunToken += 1
        speakAndCue(announcedText)
        if (settings.voiceGuidanceEnabled && announcedText.isNotBlank()) {
            voiceCoach.markGuidanceTimestamp(now)
        }
    }

    fun startMonitoringFromHistory(useTunedBounds: Boolean = false) {
        integrator.reset()
        waveformHistory.clear()
        if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) {
            autoAxisTracker.reset(BellyPhoneOrientation.AUTO)
            polarityInverted = false
            manualPolarityOverridden = false
            lastAutoInvertAtMs = 0L
            lastJoltSettledMs = 0L
            detectedAxisInfo = BellyAxisDetectionResult(
                axisX = BellyPhoneOrientation.AUTO.defaultAxisX,
                axisY = BellyPhoneOrientation.AUTO.defaultAxisY,
                axisZ = BellyPhoneOrientation.AUTO.defaultAxisZ,
                detectedPlacement = BellyPhoneOrientation.VERTICAL,
                tiltAngleDeg = 0,
                peakToPeakAmpDeg = 0f,
                isConfident = false
            )
        }
        val cycleTarget = if (individualBaseline.isPersonalizedReady) {
            (targetCycleSec * 0.5f + individualBaseline.workingCycleSec * 0.5f)
        } else {
            targetCycleSec
        }
        val amp = if (useTunedBounds) {
            (maxBoundDeg - minBoundDeg).coerceIn(minCorridorSpanDeg, 35.0f)
        } else {
            individualBaseline.amplitudeDeg
        }
        startMainMonitoringWithBaseline(
            axisX = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                detectedAxisInfo.axisX
            } else {
                selectedPhoneOrientation.defaultAxisX
            },
            axisY = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                detectedAxisInfo.axisY
            } else {
                selectedPhoneOrientation.defaultAxisY
            },
            axisZ = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                detectedAxisInfo.axisZ
            } else {
                selectedPhoneOrientation.defaultAxisZ
            },
            exhaleOriginDeg = 0f,
            calibratedAmpDeg = amp,
            announcedText = "Старт.",
            autoDetectAxis = (selectedPhoneOrientation == BellyPhoneOrientation.AUTO)
        )
    }

    fun togglePlayPause(useTunedBoundsWhenStarting: Boolean = false) {
        if (stage == BellyCalibrationStage.IDLE) {
            if (individualBaseline.canSkipAutoCalibration) {
                startMonitoringFromHistory(useTunedBounds = useTunedBoundsWhenStarting)
            } else {
                startVoiceAutoCalibration()
            }
            return
        }
        if (!isPaused) {
            isPaused = true
            pauseStartedAtMs = System.currentTimeMillis()
            voiceCoach.stop()
        } else {
            val now = System.currentTimeMillis()
            if (pauseStartedAtMs > 0L) {
                val pausedDelta = (now - pauseStartedAtMs).coerceAtLeast(0L)
                val shifted = shiftBellyMonitoringTimestampsForPause(
                    pausedDeltaMs = pausedDelta,
                    monitoringStartedAtMs = monitoringStartedAtMs,
                    lastBreathActivityAtMs = lastBreathActivityAtMs,
                    lastAlertAtMs = lastAlertAtMs
                )
                monitoringStartedAtMs = shifted.monitoringStartedAtMs
                lastBreathActivityAtMs = shifted.lastBreathActivityAtMs
                lastAlertAtMs = shifted.lastAlertAtMs
                voiceCoach.shiftGuidanceTimestamp(pausedDelta)
            }
            pauseStartedAtMs = 0L
            isPaused = false
        }
    }

    fun finishAndSavePractice() {
        val now = System.currentTimeMillis()
        val unresumedPauseMs = if (isPaused && pauseStartedAtMs > 0L) (now - pauseStartedAtMs).coerceAtLeast(0L) else 0L
        val effectiveStartMs = if (monitoringStartedAtMs > 0L) monitoringStartedAtMs + unresumedPauseMs else 0L
        val durationSec = if (effectiveStartMs > 0L) ((now - effectiveStartMs) / 1000L).toInt().coerceAtLeast(1) else 1
        val detectedCount = sessionCycles.size
        val avgWorkAmp = if (detectedCount > 0) {
            sessionCycles.map { it.amplitudeDeg }.average().toFloat()
        } else {
            0f
        }
        val avgMeasuredCycle = if (detectedCount > 0) {
            sessionCycles.map { it.durationSec }.average().toFloat()
        } else {
            targetCycleSec
        }
        val quality = if (detectedCount == 0) {
            25
        } else {
            val ampScore = ((avgWorkAmp / activeCalibratedAmpDeg.coerceAtLeast(0.4f)).coerceIn(0f, 1.15f) * 60f)
            val rhythmError = abs(avgMeasuredCycle - targetCycleSec) / max(1f, targetCycleSec)
            val rhythmScore = ((1f - rhythmError).coerceIn(0f, 1f) * 40f)
            val alertPenalty = minOf(30, remindersInSession * 8)
            (ampScore + rhythmScore - alertPenalty).roundToInt().coerceIn(20, 100)
        }
        val isWorking = computeIsBellyRecordWorking(
            calibratedAmplitudeDeg = activeCalibratedAmpDeg,
            workingAmplitudeDeg = avgWorkAmp,
            durationSec = durationSec,
            qualityScore = quality,
            cyclesCompleted = detectedCount,
            posture = selectedPosture
        )
        val recordedOrientation = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
            detectedAxisInfo.detectedPlacement
        } else {
            selectedPhoneOrientation
        }
        val orientSummary = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
            "Авто→${detectedAxisInfo.detectedPlacement.shortLabel} (${detectedAxisInfo.tiltAngleDeg}°)"
        } else {
            selectedPhoneOrientation.shortLabel
        }

        val record = BellyPracticeRecord(
            guide = selectedGuide,
            posture = selectedPosture,
            phoneOrientation = recordedOrientation,
            timestampMs = now,
            exhaleTroughDeg = activeExhaleOriginDeg + minBoundDeg,
            inhalePeakDeg = activeExhaleOriginDeg + maxBoundDeg,
            calibratedAmplitudeDeg = activeCalibratedAmpDeg,
            workingAmplitudeDeg = avgWorkAmp,
            targetCycleSec = targetCycleSec,
            measuredCycleSec = avgMeasuredCycle,
            durationSec = durationSec,
            remindersTriggered = remindersInSession,
            qualityScore = quality,
            cyclesCompleted = detectedCount,
            isWorkingResult = isWorking,
            sensorSummary = "${sensorSource.label} • ${selectedPosture.label} • $orientSummary • $detectedCount цикл."
        )
        val existingForGuide = guideRecords
        val had10Working = existingForGuide.count { it.isWorkingResult } >= MAX_BELLY_HISTORY_PER_GUIDE
        viewModel.saveBellyPracticeRecord(context, record)
        voiceCoach.stop()
        isPaused = false
        pauseStartedAtMs = 0L
        stage = BellyCalibrationStage.IDLE
        stageRunToken += 1
        lastSavedBanner = when {
            isWorking -> "Рабочий эталон сохранён («${bellyGuideDisplayLabel(selectedGuide)} • ${selectedPosture.label}») • Качество $quality%"
            had10Working -> "Замер слабый ($quality%, $detectedCount цикл.) — все 10 эталонов (${selectedPosture.label}) сохранены без перезаписи"
            else -> "Нерабочий / короткий замер ($quality%, $detectedCount цикл.) — в заменяемом слоте (${selectedPosture.label}), базу не меняет"
        }
    }

    // Voice-guided auto-calibration state machine & live monitoring tick
    LaunchedEffect(stageRunToken) {
        if (stage == BellyCalibrationStage.PREP_PLACE_PHONE) {
            suspend fun runTimedStage(
                nextStage: BellyCalibrationStage,
                prompt: String,
                spokenStart: String,
                totalSec: Int,
                chimeStart: Boolean = true,
                captureClear: (() -> Unit)? = null
            ): Boolean {
                if (stage == BellyCalibrationStage.IDLE) return false
                stage = nextStage
                calibrationPromptText = prompt
                if (spokenStart.isNotBlank()) {
                    speakAndCue(spokenStart, playChime = chimeStart, vibrate = chimeStart)
                }
                val steps = totalSec * 5
                for (s in 0 until steps) {
                    while (isPaused && stage == nextStage) {
                        delay(120L)
                    }
                    if (stage != nextStage) return false
                    // Ignore initial transient 800ms after cue so handling movement settles
                    if (s == 4) captureClear?.invoke()
                    calibrationProgress = (s + 1).toFloat() / steps.toFloat()
                    calibrationCountdownSec = ((steps - s) / 5) + 1
                    delay(200L)
                }
                return stage == nextStage
            }

            val (prepUiText, prepVoiceText) = buildBellyPrepPrompt(selectedPosture, selectedPhoneOrientation)
            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.PREP_PLACE_PHONE,
                    prompt = prepUiText,
                    spokenStart = prepVoiceText,
                    totalSec = 5,
                    chimeStart = true
                )
            ) return@LaunchedEffect

            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.EXHALE_HOLD,
                    prompt = "Начали! Сделайте спокойный выдох (нижняя точка)",
                    spokenStart = "Начали. Сделайте выдох.",
                    totalSec = 5,
                    chimeStart = true,
                    captureClear = { exhaleCaptureBuffer.clear() }
                )
            ) return@LaunchedEffect

            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.PAUSE_AFTER_EXHALE,
                    prompt = "Закончили. Пауза перед вдохом...",
                    spokenStart = "Закончили. Пауза.",
                    totalSec = 3,
                    chimeStart = false
                )
            ) return@LaunchedEffect

            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.INHALE_HOLD,
                    prompt = "Начали! Сделайте глубокий вдох (верхняя точка)",
                    spokenStart = "Сделайте глубокий вдох.",
                    totalSec = 5,
                    chimeStart = true,
                    captureClear = { inhaleCaptureBuffer.clear() }
                )
            ) return@LaunchedEffect

            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.PAUSE_AFTER_INHALE,
                    prompt = "Закончили. Пауза перед тестом ритма...",
                    spokenStart = "Закончили. Пауза.",
                    totalSec = 3,
                    chimeStart = false
                )
            ) return@LaunchedEffect

            // Compute initial 3D axis so rhythm test cycles track live breath wave across vertical, horizontal & diagonal angles
            val interimCalib = calibrateBellyBaseline3D(
                exhaleSamples = exhaleCaptureBuffer,
                inhaleSamples = inhaleCaptureBuffer,
                posture = selectedPosture,
                fallbackOrientation = selectedPhoneOrientation
            )
            activeAxisX = interimCalib.axisX
            activeAxisY = interimCalib.axisY
            activeAxisZ = interimCalib.axisZ
            if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) {
                autoAxisTracker.reset(BellyPhoneOrientation.AUTO)
                autoAxisTracker.seedAxis(interimCalib.axisX, interimCalib.axisY, interimCalib.axisZ)
                detectedAxisInfo = autoAxisTracker.currentResult()
            }
            activeExhaleOriginDeg = interimCalib.exhaleTroughDeg
            zeroLineDeg = 0f
            minBoundDeg = 0f
            maxBoundDeg = interimCalib.calibratedAmplitudeDeg
            activeCalibratedAmpDeg = interimCalib.calibratedAmplitudeDeg
            cycleTracker.reset()
            rhythmCaptureCycles.clear()

            val rhythmSec = targetCycleSec.times(2.4f).roundToInt().coerceIn(12, 22)
            val guideName = bellyGuideDisplayLabel(selectedGuide)
            if (!runTimedStage(
                    nextStage = BellyCalibrationStage.RHYTHM_TEST,
                    prompt = "Дышите в ритме «$guideName»",
                    spokenStart = "Дышите в рабочем ритме.",
                    totalSec = rhythmSec,
                    chimeStart = true
                )
            ) return@LaunchedEffect

            val finalCalib = calibrateBellyBaseline3D(
                exhaleSamples = exhaleCaptureBuffer,
                inhaleSamples = inhaleCaptureBuffer,
                rhythmCycles = rhythmCaptureCycles,
                posture = selectedPosture,
                fallbackOrientation = selectedPhoneOrientation
            )
            val autoDet = autoAxisTracker.currentResult()
            val resolvedX = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && autoDet.isConfident) autoDet.axisX else finalCalib.axisX
            val resolvedY = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && autoDet.isConfident) autoDet.axisY else finalCalib.axisY
            val resolvedZ = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && autoDet.isConfident) autoDet.axisZ else finalCalib.axisZ
            if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) {
                val (clsPlace, clsDeg) = classifyBellyAxisPlacement(resolvedX, resolvedY, resolvedZ)
                detectedAxisInfo = BellyAxisDetectionResult(
                    axisX = resolvedX,
                    axisY = resolvedY,
                    axisZ = resolvedZ,
                    detectedPlacement = clsPlace,
                    tiltAngleDeg = clsDeg,
                    peakToPeakAmpDeg = finalCalib.calibratedAmplitudeDeg,
                    isConfident = true
                )
            }
            calibrationProgress = 1f
            boundsManuallyTuned = false
            zeroLineDeg = 0f
            minBoundDeg = 0f
            maxBoundDeg = finalCalib.calibratedAmplitudeDeg
            startMainMonitoringWithBaseline(
                axisX = resolvedX,
                axisY = resolvedY,
                axisZ = resolvedZ,
                exhaleOriginDeg = finalCalib.exhaleTroughDeg,
                calibratedAmpDeg = finalCalib.calibratedAmplitudeDeg,
                announcedText = "Настройка готова. Начинаем."
            )
        } else if (stage == BellyCalibrationStage.MONITORING) {
            while (stage == BellyCalibrationStage.MONITORING) {
                delay(1000L)
                if (isPaused) continue
                val now = System.currentTimeMillis()
                val effectiveLastAlertMs = maxOf(lastAlertAtMs, voiceCoach.lastGuidanceTimestamp())
                val eval = evaluateBellyPracticeAlert(
                    recentCycles = cycleTracker.recentCycles(4),
                    calibratedAmplitudeDeg = activeCalibratedAmpDeg,
                    targetCycleSec = targetCycleSec,
                    monitoringStartedAtMs = monitoringStartedAtMs,
                    lastBreathActivityAtMs = lastBreathActivityAtMs,
                    lastAlertAtMs = effectiveLastAlertMs,
                    nowMs = now,
                    settings = settings,
                    guide = selectedGuide,
                    posture = selectedPosture,
                    targetInhaleSec = targetInhaleSec,
                    targetExhaleSec = targetExhaleSec
                )
                currentEval = eval
                if (eval.shouldEmitReminder && eval.alertType != BellyAlertType.NONE) {
                    val emitted = speakAndCue(eval.spokenPrompt, enforceGuidancePause = true)
                    if (emitted) {
                        lastAlertAtMs = now
                        remindersInSession += 1
                    }
                }
            }
        }
    }

    if (isInPipMode) {
        val fullWaveSnapshot = waveformHistory.toList()
        val visibleWave = sliceBellyWaveWindow(fullWaveSnapshot, xWindowSec)
        val reversalSummary = extractBellyReversals(
            samples = visibleWave,
            minMotionDeg = selectedPosture.minMotionDeg,
            expectedSpanDeg = activeCalibratedAmpDeg.coerceAtLeast(minCorridorSpanDeg)
        )
        val (viewMin, viewMax) = computeBellyAutoWaveRange(
            waveSamples = visibleWave.map { it.deg },
            liveDeg = liveDisplacementDeg,
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            minSpanDeg = max(minCorridorSpanDeg, 0.50f)
        )
        val guideTint = if (stage == BellyCalibrationStage.MONITORING && currentEval.alertType != BellyAlertType.NONE) {
            BellyAccentCoral
        } else {
            selectedGuide.color
        }
        val windowMsLong = xWindowSec.coerceIn(5, 120) * 1000L
        val plotEndTs = visibleWave.lastOrNull()?.timestampMs ?: 0L
        val plotStartTs = plotEndTs - windowMsLong
        val (expectedLowDeg, expectedHighDeg) = computeBellyExpectedEnvelope(
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            visibleWave = visibleWave,
            liveDeg = liveDisplacementDeg,
            expectedSpanDeg = activeCalibratedAmpDeg.coerceAtLeast(minCorridorSpanDeg),
            minMotionDeg = selectedPosture.minMotionDeg
        )
        val phaseAnchorTs = selectBellyExpectedPhaseAnchorMs(
            reversalPoints = reversalSummary.points,
            monitoringStartedAtMs = monitoringStartedAtMs,
            fallbackStartTsMs = plotStartTs
        )
        val expectedWave = buildBellyExpectedTrajectory(
            startTsMs = plotStartTs,
            endTsMs = plotEndTs,
            anchorTsMs = phaseAnchorTs,
            lowDeg = expectedLowDeg,
            highDeg = expectedHighDeg,
            guide = selectedGuide,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraMirrorMode = chakraMirrorMode,
            sampleCount = 84
        )
        PipBellyBreathingScreen(
            visibleWave = visibleWave,
            reversalSummary = reversalSummary,
            expectedWave = expectedWave,
            showExpectedTrajectory = showExpectedTrajectory,
            viewMin = viewMin,
            viewMax = viewMax,
            plotStartTs = plotStartTs,
            windowMsLong = windowMsLong,
            guideTint = guideTint,
            heartRateEstimate = heartRateEstimate
        )
        return
    }

    Dialog(
        onDismissRequest = {
            voiceCoach.stop()
            onClose()
        },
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF132229), SpaceDarkBg)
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
                                    .background(BellyAccentTeal.copy(alpha = 0.16f))
                                    .border(1.dp, BellyAccentTeal.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sensors,
                                    contentDescription = "Живот • Датчик дыхания",
                                    tint = BellyAccentTeal,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Живот • Дыхание",
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = 0.3.sp
                                    )
                                )
                                val orientDisplayBadge = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                                    "Авто→${detectedAxisInfo.detectedPlacement.shortLabel}"
                                } else {
                                    selectedPhoneOrientation.shortLabel
                                }
                                val subtitle = when {
                                    isPaused && stage != BellyCalibrationStage.IDLE ->
                                        "Пауза • ${selectedPosture.label} • $orientDisplayBadge"
                                    stage == BellyCalibrationStage.IDLE ->
                                        "${sensorSource.label} • ${selectedPosture.emoji} ${selectedPosture.label} • $orientDisplayBadge • ${bellyGuideDisplayLabel(selectedGuide)}"
                                    stage == BellyCalibrationStage.MONITORING ->
                                        "Основной (${selectedPosture.label}) • ${currentEval.statusLabel}"
                                    else ->
                                        "Автонастройка (${selectedPosture.label} • $orientDisplayBadge)..."
                                }
                                Text(
                                    text = subtitle,
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = when {
                                            isPaused && stage != BellyCalibrationStage.IDLE -> BellyAccentGold
                                            stage == BellyCalibrationStage.MONITORING && currentEval.alertType != BellyAlertType.NONE -> BellyAccentCoral
                                            stage == BellyCalibrationStage.MONITORING -> BellyAccentEmerald
                                            else -> BellyAccentTeal
                                        }
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (settings.voiceGuidanceEnabled) BellyAccentTeal.copy(alpha = 0.16f) else Color(0xFF1F2430),
                                border = BorderStroke(
                                    1.dp,
                                    if (settings.voiceGuidanceEnabled) BellyAccentTeal.copy(alpha = 0.5f) else Color(0xFF394152)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { toggleVoiceGuidance() }
                                    .testTag("belly_voice_quick_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (settings.voiceGuidanceEnabled) {
                                            Icons.Default.RecordVoiceOver
                                        } else {
                                            Icons.AutoMirrored.Filled.VolumeOff
                                        },
                                        contentDescription = if (settings.voiceGuidanceEnabled) {
                                            "Голосовые подсказки включены"
                                        } else {
                                            "Голосовые подсказки выключены"
                                        },
                                        tint = if (settings.voiceGuidanceEnabled) BellyAccentTeal else Color(0xFF9EA2AC),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (settings.voiceGuidanceEnabled) "Голос вкл" else "Голос выкл",
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (settings.voiceGuidanceEnabled) BellyAccentTeal else Color(0xFF9EA2AC)
                                        )
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    voiceCoach.stop()
                                    onClose()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("belly_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color(0xFFB5B8C2)
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("belly_lazy_column"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Posture & Orientation & Guide Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ПОЛОЖЕНИЕ ТЕЛА (ОТДЕЛЬНЫЕ ПОКАЗАТЕЛИ ДАТЧИКА)",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8F9194),
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BellyPosture.values().forEach { posture ->
                                    val isSelected = posture == selectedPosture
                                    val postureKey = BellyProfileKey(selectedGuide, posture)
                                    val pRecords = historyByGuide[postureKey].orEmpty()
                                    val pWorking = pRecords.count { it.isWorkingResult }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) BellyAccentTeal.copy(alpha = 0.18f) else SpaceCardBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) BellyAccentTeal else Color(0xFF2B2F3A)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = stage == BellyCalibrationStage.IDLE) {
                                                selectedPosture = posture
                                                boundsManuallyTuned = false
                                                bellyPrefs.edit().putString("belly_last_posture", posture.name).apply()
                                            }
                                            .testTag("belly_posture_${posture.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(posture.emoji, fontSize = 17.sp)
                                            Column {
                                                Text(
                                                    text = posture.label,
                                                    style = TextStyle(
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) BellyAccentTeal else Color.White
                                                    )
                                                )
                                                Text(
                                                    text = "Эталонов: $pWorking (${pRecords.size}/10)",
                                                    style = TextStyle(
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = Color(0xFF9EA2AC)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "ОРИЕНТАЦИЯ ТЕЛЕФОНА НА ЖИВОТЕ",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8F9194),
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BellyPhoneOrientation.selectableModes.forEach { orientation ->
                                    val isSelected = orientation == selectedPhoneOrientation
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) BellyAccentSky.copy(alpha = 0.16f) else SpaceCardBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) BellyAccentSky else Color(0xFF2B2F3A)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = stage == BellyCalibrationStage.IDLE) {
                                                selectPhoneOrientation(orientation)
                                            }
                                            .testTag("belly_orient_${orientation.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ScreenRotation,
                                                    contentDescription = null,
                                                    tint = if (isSelected) BellyAccentSky else Color(0xFF7D8594),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = orientation.label,
                                                    style = TextStyle(
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) BellyAccentSky else Color.White
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = orientation.axisDescription,
                                                style = TextStyle(
                                                    fontSize = 9.sp,
                                                    color = Color(0xFF9EA2AC)
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF0E1826),
                                    border = BorderStroke(
                                        1.dp,
                                        if (detectedAxisInfo.isConfident) BellyAccentTeal.copy(alpha = 0.45f) else Color(0xFF253247)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("belly_orient_detected_badge")
                                ) {
                                    Text(
                                        text = if (detectedAxisInfo.isConfident) {
                                            String.format(
                                                Locale.US,
                                                "Автоось 3D: %s (~%d°) • ход %.1f° (выбирается макс. амплитуда)",
                                                detectedAxisInfo.detectedPlacement.label,
                                                detectedAxisInfo.tiltAngleDeg,
                                                detectedAxisInfo.peakToPeakAmpDeg
                                            )
                                        } else {
                                            "Автоось 3D: положите вдоль, поперёк или наискосок — подстроится под макс. амплитуду"
                                        },
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (detectedAxisInfo.isConfident) BellyAccentTeal else Color(0xFF95A3B8)
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            Text(
                                text = "РИТМ ПРАКТИКИ",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8F9194),
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                bellyGuideOrders().forEach { guide ->
                                    val isSelected = guide == selectedGuide
                                    val count = historyByGuide[BellyProfileKey(guide, selectedPosture)].orEmpty().size
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) guide.color.copy(alpha = 0.20f) else SpaceCardBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) guide.color else Color(0xFF2B2F3A)
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = stage == BellyCalibrationStage.IDLE) {
                                                selectedGuide = guide
                                                boundsManuallyTuned = false
                                                viewModel.setMeditationGuide(guide)
                                            }
                                            .testTag("belly_guide_${guide.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(guide.emoji, fontSize = 16.sp)
                                            Column {
                                                Text(
                                                    text = bellyGuideDisplayLabel(guide),
                                                    style = TextStyle(
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) guide.color else Color.White
                                                    )
                                                )
                                                Text(
                                                    text = "$count/$MAX_BELLY_HISTORY_PER_GUIDE (${selectedPosture.label})",
                                                    style = TextStyle(
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = Color(0xFF9EA2AC)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Saved session feedback banner
                    if (lastSavedBanner != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BellyAccentEmerald.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, BellyAccentEmerald.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = BellyAccentEmerald, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = lastSavedBanner!!,
                                        style = TextStyle(fontSize = 12.sp, color = BellyAccentEmerald, fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                        }
                    }

                    // Live Gyroscope Breath Waveform Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    stage == BellyCalibrationStage.MONITORING && currentEval.alertType != BellyAlertType.NONE -> BellyAccentCoral.copy(alpha = 0.65f)
                                    stage != BellyCalibrationStage.IDLE -> BellyAccentTeal.copy(alpha = 0.55f)
                                    else -> Color(0xFF282D38)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Air,
                                            contentDescription = null,
                                            tint = selectedGuide.color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Волна дыхания животом",
                                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%+.2f°", liveDisplacementDeg),
                                            style = TextStyle(
                                                fontSize = 12.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = BellyAccentTeal,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = BellyAccentTeal.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, BellyAccentTeal.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { isFullscreenViz = true }
                                                .testTag("belly_fullscreen_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Fullscreen,
                                                    contentDescription = "Визуализация на весь экран",
                                                    tint = BellyAccentTeal,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Экран",
                                                    style = TextStyle(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BellyAccentTeal
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                val fullWaveSnapshot = waveformHistory.toList()
                                val visibleWave = sliceBellyWaveWindow(fullWaveSnapshot, xWindowSec)
                                val reversalSummary = extractBellyReversals(
                                    samples = visibleWave,
                                    minMotionDeg = selectedPosture.minMotionDeg,
                                    expectedSpanDeg = activeCalibratedAmpDeg.coerceAtLeast(minCorridorSpanDeg)
                                )
                                val phaseTiming = extractBellyPhaseTiming(
                                    reversalPoints = reversalSummary.points,
                                    targetInhaleSec = targetInhaleSec,
                                    targetExhaleSec = targetExhaleSec,
                                    rhythmTolerancePct = settings.rhythmTolerancePct
                                )

                                LaunchedEffect(
                                    reversalSummary.points,
                                    targetInhaleSec,
                                    targetExhaleSec,
                                    selectedGuide,
                                    chakraMirrorMode,
                                    isPaused,
                                    manualPolarityOverridden,
                                    stage
                                ) {
                                    if (manualPolarityOverridden || isPaused) return@LaunchedEffect
                                    if (stage == BellyCalibrationStage.PREP_PLACE_PHONE ||
                                        stage == BellyCalibrationStage.EXHALE_HOLD ||
                                        stage == BellyCalibrationStage.INHALE_HOLD
                                    ) {
                                        return@LaunchedEffect
                                    }
                                    val nowMs = System.currentTimeMillis()
                                    if ((nowMs - lastAutoInvertAtMs) < 8000L || nowMs < lastJoltSettledMs) return@LaunchedEffect
                                    val cleanCutoffMs = if (stage == BellyCalibrationStage.MONITORING) {
                                        maxOf(monitoringStartedAtMs, lastJoltSettledMs)
                                    } else {
                                        lastJoltSettledMs
                                    }
                                    val cleanReversals = if (cleanCutoffMs > 0L) {
                                        reversalSummary.points.filter { it.timestampMs >= cleanCutoffMs }
                                    } else {
                                        reversalSummary.points
                                    }
                                    if (shouldInvertBellyPolarityForAsymmetry(
                                            reversalPoints = cleanReversals,
                                            targetInhaleSec = targetInhaleSec,
                                            targetExhaleSec = targetExhaleSec
                                        )
                                    ) {
                                        lastAutoInvertAtMs = nowMs
                                        invertAxisPolarity(manual = false)
                                    }
                                }

                                // Top-of-graph telemetry HUD: heart rate + inhale/exhale timings + pace status
                                BellyGraphTelemetryBar(
                                    heartRate = heartRateEstimate,
                                    phaseTiming = phaseTiming,
                                    tagPrefix = "belly_compact"
                                )

                                // Real-time waveform Canvas showing breath curve + upper/lower turnaround bands & markers
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF0B0F17))
                                        .border(1.dp, Color(0xFF1F2633), RoundedCornerShape(12.dp))
                                ) {
                                    val (viewMin, viewMax) = computeBellyAutoWaveRange(
                                        waveSamples = visibleWave.map { it.deg },
                                        liveDeg = liveDisplacementDeg,
                                        upperExcursionDeg = reversalSummary.upperExcursionDeg,
                                        lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
                                        minSpanDeg = max(minCorridorSpanDeg, 0.50f)
                                    )
                                    val guideTint = if (stage == BellyCalibrationStage.MONITORING && currentEval.alertType != BellyAlertType.NONE) {
                                        BellyAccentCoral
                                    } else {
                                        selectedGuide.color
                                    }
                                    val windowMsLong = xWindowSec.coerceIn(5, 120) * 1000L
                                    val plotEndTs = visibleWave.lastOrNull()?.timestampMs ?: 0L
                                    val plotStartTs = plotEndTs - windowMsLong
                                    val (expectedLowDeg, expectedHighDeg) = computeBellyExpectedEnvelope(
                                        upperExcursionDeg = reversalSummary.upperExcursionDeg,
                                        lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
                                        visibleWave = visibleWave,
                                        liveDeg = liveDisplacementDeg,
                                        expectedSpanDeg = activeCalibratedAmpDeg.coerceAtLeast(minCorridorSpanDeg),
                                        minMotionDeg = selectedPosture.minMotionDeg
                                    )
                                    val phaseAnchorTs = selectBellyExpectedPhaseAnchorMs(
                                        reversalPoints = reversalSummary.points,
                                        monitoringStartedAtMs = monitoringStartedAtMs,
                                        fallbackStartTsMs = plotStartTs
                                    )
                                    val expectedWave = buildBellyExpectedTrajectory(
                                        startTsMs = plotStartTs,
                                        endTsMs = plotEndTs,
                                        anchorTsMs = phaseAnchorTs,
                                        lowDeg = expectedLowDeg,
                                        highDeg = expectedHighDeg,
                                        guide = selectedGuide,
                                        targetInhaleSec = targetInhaleSec,
                                        targetExhaleSec = targetExhaleSec,
                                        chakraPhase1Sec = chakraPhase1Sec,
                                        chakraMicroPauseSec = chakraMicroPauseSec,
                                        chakraPhase2Sec = chakraPhase2Sec,
                                        chakraMirrorMode = chakraMirrorMode,
                                        sampleCount = 84
                                    )
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("belly_gyro_waveform_canvas")
                                    ) {
                                        val w = size.width
                                        val h = size.height
                                        val vSpan = (viewMax - viewMin).coerceAtLeast(0.25f)
                                        fun yOf(deg: Float): Float =
                                            (h * (1f - (deg - viewMin) / vSpan)).coerceIn(8f, h - 8f)

                                        for (g in 1..3) {
                                            val gy = h * (g / 4f)
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.05f),
                                                start = Offset(0f, gy),
                                                end = Offset(w, gy),
                                                strokeWidth = 1f
                                            )
                                        }

                                        // Upper & lower actual turnaround limit bands
                                        reversalSummary.upperExcursionDeg?.let { uDeg ->
                                            val yu = yOf(uDeg)
                                            drawLine(
                                                color = BellyAccentInhaleTurn.copy(alpha = 0.90f),
                                                start = Offset(0f, yu),
                                                end = Offset(w, yu),
                                                strokeWidth = 2.2f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                                            )
                                        }
                                        reversalSummary.lowerExcursionDeg?.let { lDeg ->
                                            val yl = yOf(lDeg)
                                            drawLine(
                                                color = BellyAccentExhaleTurn.copy(alpha = 0.90f),
                                                start = Offset(0f, yl),
                                                end = Offset(w, yl),
                                                strokeWidth = 2.2f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                                            )
                                        }

                                        // Distinct contrasting expected trajectory curve behind the live waveform
                                        val windowMsFloat = windowMsLong.toFloat()
                                        fun xOfTs(ts: Long): Float =
                                            (((ts - plotStartTs).toFloat() / windowMsFloat).coerceIn(0f, 1f)) * w

                                        if (showExpectedTrajectory && expectedWave.size >= 2) {
                                            val expectedPath = Path()
                                            expectedWave.forEachIndexed { idx, pt ->
                                                val x = xOfTs(pt.timestampMs)
                                                val y = yOf(pt.deg)
                                                if (idx == 0) expectedPath.moveTo(x, y) else expectedPath.lineTo(x, y)
                                            }
                                            drawPath(
                                                path = expectedPath,
                                                color = BellyAccentExpected.copy(alpha = 0.24f),
                                                style = Stroke(
                                                    width = 6.2f,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )
                                            drawPath(
                                                path = expectedPath,
                                                color = BellyAccentExpected.copy(alpha = 0.88f),
                                                style = Stroke(
                                                    width = 2.8f,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                                                )
                                            )
                                        }

                                        if (visibleWave.size >= 2) {
                                            val path = Path()
                                            visibleWave.forEachIndexed { idx, sample ->
                                                val x = xOfTs(sample.timestampMs)
                                                val y = yOf(sample.deg)
                                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                            }
                                            drawPath(
                                                path = path,
                                                color = guideTint,
                                                style = Stroke(
                                                    width = 4.2f,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )

                                            // Turnaround point markers
                                            reversalSummary.points.forEach { pt ->
                                                val px = xOfTs(pt.timestampMs)
                                                val py = yOf(pt.deg)
                                                val ptColor = if (pt.kind == BellyReversalKind.INHALE_PEAK) {
                                                    BellyAccentInhaleTurn
                                                } else {
                                                    BellyAccentExhaleTurn
                                                }
                                                drawCircle(
                                                    color = ptColor.copy(alpha = 0.30f),
                                                    radius = 7.5f,
                                                    center = Offset(px, py)
                                                )
                                                drawCircle(
                                                    color = ptColor,
                                                    radius = 4.2f,
                                                    center = Offset(px, py)
                                                )
                                            }
                                        }
                                    }

                                    if (showExpectedTrajectory) {
                                        Text(
                                            text = "┄ ориентир",
                                            style = TextStyle(
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = BellyAccentExpected.copy(alpha = 0.92f)
                                            ),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .testTag("belly_compact_expected_hint")
                                        )
                                    }

                                    if (reversalSummary.upperExcursionDeg != null || reversalSummary.lowerExcursionDeg != null) {
                                        val upTxt = reversalSummary.upperExcursionDeg?.let {
                                            String.format(Locale.US, "↑ %+.1f°", it)
                                        } ?: "↑ —"
                                        val dnTxt = reversalSummary.lowerExcursionDeg?.let {
                                            String.format(Locale.US, "↓ %+.1f°", it)
                                        } ?: "↓ —"
                                        Text(
                                            text = "Разворот: $upTxt • $dnTxt",
                                            style = TextStyle(
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = BellyAccentInhaleTurn
                                            ),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Ось X: ${xWindowSec}с",
                                        style = TextStyle(
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = BellyAccentTeal.copy(alpha = 0.85f)
                                        ),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                // Compact Expected Trajectory On/Off + Polarity Inversion toggle row right below Canvas
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.16f) else Color(0xFF121722),
                                        border = BorderStroke(
                                            1.dp,
                                            if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.72f) else Color(0xFF2E3545)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { toggleExpectedTrajectory() }
                                            .testTag("belly_toggle_expected_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF60697A))
                                                )
                                                Text(
                                                    text = "┄ Ориентир",
                                                    style = TextStyle(
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (showExpectedTrajectory) Color.White else Color(0xFF8C94A4)
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = if (showExpectedTrajectory) "ВКЛ" else "ВЫКЛ",
                                                style = TextStyle(
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF7B8393)
                                                )
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (polarityInverted) BellyAccentGold.copy(alpha = 0.16f) else Color(0xFF121722),
                                        border = BorderStroke(
                                            1.dp,
                                            if (polarityInverted) BellyAccentGold.copy(alpha = 0.72f) else Color(0xFF2E3545)
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { invertAxisPolarity(manual = true) }
                                            .testTag("belly_invert_axis_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.SwapVert,
                                                contentDescription = "Инверсия оси графика",
                                                tint = if (polarityInverted) BellyAccentGold else Color(0xFFB5B8C2),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (polarityInverted) "Инверт ✓" else "Инверсия",
                                                style = TextStyle(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (polarityInverted) BellyAccentGold else Color(0xFFB5B8C2)
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                // Quick Play / Pause bar right below Waveform Canvas (works across Idle, Calibration & Monitoring)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val playPauseLabel = when {
                                        stage == BellyCalibrationStage.IDLE -> "Плэй"
                                        isPaused -> "Продолжить (Плэй)"
                                        else -> "Пауза"
                                    }
                                    val playPauseColor = when {
                                        stage == BellyCalibrationStage.IDLE -> BellyAccentTeal
                                        isPaused -> BellyAccentEmerald
                                        else -> BellyAccentGold
                                    }
                                    Button(
                                        onClick = { togglePlayPause(useTunedBoundsWhenStarting = false) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = playPauseColor,
                                            contentColor = Color(0xFF061311)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .testTag("belly_play_pause_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (stage != BellyCalibrationStage.IDLE && !isPaused) {
                                                Icons.Default.Pause
                                            } else {
                                                Icons.Default.PlayArrow
                                            },
                                            contentDescription = playPauseLabel,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = playPauseLabel,
                                            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF101521),
                                        border = BorderStroke(1.dp, Color(0xFF283042)),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when {
                                                    isPaused && stage != BellyCalibrationStage.IDLE -> "На паузе"
                                                    selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident ->
                                                        "Авто→${detectedAxisInfo.detectedPlacement.shortLabel}"
                                                    else -> selectedPhoneOrientation.shortLabel
                                                },
                                                style = TextStyle(
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isPaused && stage != BellyCalibrationStage.IDLE) BellyAccentGold else BellyAccentSky
                                                )
                                            )
                                        }
                                    }
                                }

                                // Stage-specific Controls & Live Feedback
                                when (stage) {
                                    BellyCalibrationStage.IDLE -> {
                                        val rhythmDesc = bellyGuideRhythmDescription(
                                            guide = selectedGuide,
                                            falconInhaleSec = falconInhaleSec,
                                            falconExhaleSec = falconExhaleSec,
                                            bearInhaleSec = bearInhaleSec,
                                            bearExhaleSec = bearExhaleSec,
                                            turtleAvgPhaseSec = turtleAvgPhaseSec,
                                            chakraPhase1Sec = chakraPhase1Sec,
                                            chakraMicroPauseSec = chakraMicroPauseSec,
                                            chakraPhase2Sec = chakraPhase2Sec,
                                            chakraLongPhaseSec = chakraLongPhaseSec
                                        )
                                        Text(
                                            text = if (selectedPosture == BellyPosture.LYING) {
                                                "Положение «Лёжа», ${selectedPhoneOrientation.placementPhrase}: телефон на животе экраном вверх. Целевой цикл «${bellyGuideDisplayLabel(selectedGuide)}»: ${String.format(Locale.US, "%.1f", targetCycleSec)} с ($rhythmDesc)."
                                            } else {
                                                "Положение «Сидя», ${selectedPhoneOrientation.placementPhrase}: телефон у живота. Целевой цикл «${bellyGuideDisplayLabel(selectedGuide)}»: ${String.format(Locale.US, "%.1f", targetCycleSec)} с ($rhythmDesc)."
                                            },
                                            style = TextStyle(fontSize = 12.sp, color = Color(0xFFBDC1CA), lineHeight = 17.sp)
                                        )

                                        // Per-type accumulated profile card (last 10 practices)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFF121722),
                                            border = BorderStroke(
                                                1.dp,
                                                if (individualBaseline.canSkipAutoCalibration) BellyAccentTeal.copy(alpha = 0.35f) else Color(0xFF252A36)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Профиль «${bellyGuideDisplayLabel(selectedGuide)} • ${selectedPosture.label}»",
                                                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    )
                                                    Text(
                                                        text = "Эталонов: ${individualBaseline.workingCount} • Слотов: ${individualBaseline.sampleCount}/$MAX_BELLY_HISTORY_PER_GUIDE",
                                                        style = TextStyle(
                                                            fontSize = 11.sp,
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (individualBaseline.isPersonalizedReady) BellyAccentEmerald else BellyAccentGold
                                                        )
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { individualBaseline.workingCount.toFloat() / MAX_BELLY_HISTORY_PER_GUIDE.toFloat() },
                                                    color = if (individualBaseline.isPersonalizedReady) BellyAccentEmerald else BellyAccentTeal,
                                                    trackColor = Color(0xFF232938),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                                Text(
                                                    text = if (individualBaseline.canSkipAutoCalibration) {
                                                        String.format(
                                                            Locale.US,
                                                            "Ориентир (%s) по %s: амплитуда %.1f° • цикл %.1f с • ср. качество %d%%.",
                                                            selectedPosture.label.lowercase(),
                                                            if (individualBaseline.workingCount > 0) "${individualBaseline.workingCount} рабочим эталонам" else "доступным замерам",
                                                            individualBaseline.amplitudeDeg,
                                                            individualBaseline.workingCycleSec,
                                                            individualBaseline.averageQualityScore
                                                        )
                                                    } else {
                                                        "Данных для «${bellyGuideDisplayLabel(selectedGuide)} (${selectedPosture.label})» пока нет. Запустите автонастройку — эталоны сохранятся отдельно от другого положения."
                                                    },
                                                    style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA2AC), lineHeight = 15.sp)
                                                )
                                            }
                                        }

                                        // Primary actions: Auto-calibration (voice) + Skip Calibration (when history available)
                                        Button(
                                            onClick = { startVoiceAutoCalibration() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BellyAccentTeal,
                                                contentColor = Color(0xFF071614)
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .height(52.dp)
                                                .testTag("belly_auto_calibrate_btn")
                                        ) {
                                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Автонастройка голосом",
                                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { startMonitoringFromHistory(useTunedBounds = false) },
                                            enabled = individualBaseline.canSkipAutoCalibration,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (individualBaseline.canSkipAutoCalibration) BellyAccentGold else Color(0xFF2D313D)
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = if (individualBaseline.canSkipAutoCalibration) BellyAccentGold else Color(0xFF666A74)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .height(50.dp)
                                                .testTag("belly_skip_calibrate_btn")
                                        ) {
                                            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (individualBaseline.canSkipAutoCalibration) {
                                                    "Основной режим (пропустить настройку)"
                                                } else {
                                                    "Пропуск настройки (появится после 1 практики)"
                                                },
                                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }

                                    BellyCalibrationStage.MONITORING -> {
                                        // Monitoring telemetry KPIs
                                        val ampPct = (currentEval.amplitudeRatio * 100f).roundToInt().coerceIn(0, 180)
                                        val statusColor = when (currentEval.alertType) {
                                            BellyAlertType.NONE -> BellyAccentEmerald
                                            BellyAlertType.SHALLOW_BELLY -> BellyAccentCoral
                                            BellyAlertType.RHYTHM_DRIFT -> BellyAccentGold
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = statusColor.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("belly_monitoring_status_card")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                                                    Text(
                                                        text = currentEval.statusLabel,
                                                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = statusColor)
                                                    )
                                                }
                                                Text(
                                                    text = currentEval.detailText,
                                                    style = TextStyle(fontSize = 12.sp, color = Color(0xFFE0E4EC))
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            BellyMetricPill(
                                                title = "АМПЛИТУДА",
                                                value = "$ampPct%",
                                                subtitle = String.format(Locale.US, "Норма %.1f°", activeCalibratedAmpDeg),
                                                accent = statusColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            BellyMetricPill(
                                                title = "РИТМ",
                                                value = currentEval.measuredCycleSec?.let { String.format(Locale.US, "%.1f с", it) } ?: "—",
                                                subtitle = String.format(Locale.US, "Цель %.1f с", targetCycleSec),
                                                accent = selectedGuide.color,
                                                modifier = Modifier.weight(1f)
                                            )
                                            BellyMetricPill(
                                                title = "НАПОМИНАНИЯ",
                                                value = "$remindersInSession",
                                                subtitle = "Циклов: ${sessionCycles.size}",
                                                accent = BellyAccentGold,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { finishAndSavePractice() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = BellyAccentEmerald,
                                                    contentColor = Color(0xFF06160D)
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .height(48.dp)
                                                    .testTag("belly_finish_save_btn")
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Завершить и сохранить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = { startVoiceAutoCalibration() },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, BellyAccentTeal.copy(alpha = 0.65f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BellyAccentTeal),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .height(48.dp)
                                                    .testTag("belly_recalibrate_btn")
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Повторить автонастройку", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }

                                    else -> {
                                        // Voice Calibration step UI
                                        val stepLabel = when (stage) {
                                            BellyCalibrationStage.PREP_PLACE_PHONE -> "Подготовка"
                                            BellyCalibrationStage.EXHALE_HOLD -> "Шаг 1/3 • Нижняя точка (выдох)"
                                            BellyCalibrationStage.PAUSE_AFTER_EXHALE -> "Пауза после выдоха"
                                            BellyCalibrationStage.INHALE_HOLD -> "Шаг 2/3 • Верхняя точка (вдох)"
                                            BellyCalibrationStage.PAUSE_AFTER_INHALE -> "Пауза перед тестом ритма"
                                            BellyCalibrationStage.RHYTHM_TEST -> "Шаг 3/3 • Рабочий ритм"
                                            else -> ""
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = BellyAccentTeal.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, BellyAccentTeal.copy(alpha = 0.55f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("belly_calibration_banner")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = stepLabel,
                                                        style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BellyAccentTeal)
                                                    )
                                                    Text(
                                                        text = "${calibrationCountdownSec} с",
                                                        style = TextStyle(fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                                    )
                                                }
                                                Text(
                                                    text = calibrationPromptText,
                                                    style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                )
                                                LinearProgressIndicator(
                                                    progress = { calibrationProgress },
                                                    color = BellyAccentTeal,
                                                    trackColor = Color(0xFF1F2736),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                voiceCoach.stop()
                                                isPaused = false
                                                pauseStartedAtMs = 0L
                                                stage = BellyCalibrationStage.IDLE
                                                stageRunToken += 1
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, BellyAccentCoral.copy(alpha = 0.65f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BellyAccentCoral),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .height(48.dp)
                                                .testTag("belly_stop_btn")
                                        ) {
                                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Остановить настройку", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Collapsible Sensory & Sensitivity Tuning Card
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                            border = BorderStroke(1.dp, Color(0xFF282D38)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable { isSettingsExpanded = !isSettingsExpanded }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("belly_settings_toggle"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Tune, contentDescription = null, tint = BellyAccentTeal, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Настройки голоса, порогов и напоминаний",
                                            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isSettingsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (isSettingsExpanded) "Свернуть" else "Развернуть",
                                        tint = Color(0xFF9EA2AC)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isSettingsExpanded,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HorizontalDivider(color = Color(0xFF252A36))

                                        BellySwitchRow(
                                            icon = Icons.Default.RecordVoiceOver,
                                            title = "Голосовые команды и напоминания",
                                            subtitle = "Команды фаз и голосовые наставления с паузой ${settings.reminderCooldownSec} с",
                                            checked = settings.voiceGuidanceEnabled,
                                            testTag = "belly_voice_switch",
                                            onCheckedChange = { enabled ->
                                                viewModel.updateBellyAlertSettings(context, settings.copy(voiceGuidanceEnabled = enabled))
                                                if (!enabled) voiceCoach.stop()
                                            }
                                        )
                                        BellySwitchRow(
                                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                                            title = "Звуковой колокольчик",
                                            subtitle = "Короткий сигнал при смене фаз и напоминаниях",
                                            checked = settings.chimeSoundEnabled,
                                            testTag = "belly_chime_switch",
                                            onCheckedChange = {
                                                viewModel.updateBellyAlertSettings(context, settings.copy(chimeSoundEnabled = it))
                                            }
                                        )
                                        BellySwitchRow(
                                            icon = Icons.Default.Vibration,
                                            title = "Вибрация",
                                            subtitle = "Мягкий тактильный отклик на животе",
                                            checked = settings.vibrationEnabled,
                                            testTag = "belly_vibration_switch",
                                            onCheckedChange = {
                                                viewModel.updateBellyAlertSettings(context, settings.copy(vibrationEnabled = it))
                                            }
                                        )

                                        BellyStepperRow(
                                            label = "Порог глубины живота",
                                            valueText = "${settings.amplitudeSensitivityPct}%",
                                            onMinus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(amplitudeSensitivityPct = (settings.amplitudeSensitivityPct - 5).coerceIn(30, 80))
                                                )
                                            },
                                            onPlus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(amplitudeSensitivityPct = (settings.amplitudeSensitivityPct + 5).coerceIn(30, 80))
                                                )
                                            },
                                            minusTag = "belly_amp_minus",
                                            plusTag = "belly_amp_plus"
                                        )
                                        BellyStepperRow(
                                            label = "Допуск сбоя ритма",
                                            valueText = "±${settings.rhythmTolerancePct}%",
                                            onMinus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(rhythmTolerancePct = (settings.rhythmTolerancePct - 5).coerceIn(15, 55))
                                                )
                                            },
                                            onPlus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(rhythmTolerancePct = (settings.rhythmTolerancePct + 5).coerceIn(15, 55))
                                                )
                                            },
                                            minusTag = "belly_rhythm_minus",
                                            plusTag = "belly_rhythm_plus"
                                        )
                                        BellyStepperRow(
                                            label = "Пауза между наставлениями",
                                            valueText = "${settings.reminderCooldownSec} с",
                                            onMinus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(reminderCooldownSec = (settings.reminderCooldownSec - 5).coerceIn(15, 120))
                                                )
                                            },
                                            onPlus = {
                                                viewModel.updateBellyAlertSettings(
                                                    context,
                                                    settings.copy(reminderCooldownSec = (settings.reminderCooldownSec + 5).coerceIn(15, 120))
                                                )
                                            },
                                            minusTag = "belly_cooldown_minus",
                                            plusTag = "belly_cooldown_plus"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Per-(Guide, Posture) Last 10 Practices History Section
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = selectedGuide.color, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "База 10 практик • ${bellyGuideDisplayLabel(selectedGuide)} (${selectedPosture.label})",
                                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                )
                            }
                            if (guideRecords.isNotEmpty()) {
                                TextButton(
                                    onClick = { viewModel.clearBellyHistoryForGuide(context, selectedGuide, selectedPosture) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("belly_clear_history_btn")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = BellyAccentCoral, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Очистить", style = TextStyle(fontSize = 12.sp, color = BellyAccentCoral))
                                }
                            }
                        }
                    }

                    if (guideRecords.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpaceCardBg,
                                border = BorderStroke(1.dp, Color(0xFF262B36)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Для «${bellyGuideDisplayLabel(selectedGuide)} • ${selectedPosture.label}» пока нет сохранённых сессий. Пройдите автонастройку в этом положении — база показателей хранится отдельно от режима «${if (selectedPosture == BellyPosture.LYING) BellyPosture.SITTING.label else BellyPosture.LYING.label}».",
                                    style = TextStyle(fontSize = 12.sp, color = Color(0xFF9EA2AC), lineHeight = 17.sp),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(guideRecords, key = { _, rec -> rec.id }) { idx, rec ->
                            val dateFmt = remember { SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()) }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SpaceCardBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (rec.isWorkingResult) BellyAccentEmerald.copy(alpha = 0.35f) else Color(0xFF282E3A)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("belly_history_item_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "#${idx + 1} • ${dateFmt.format(Date(rec.timestampMs))} • ${rec.durationSec} с",
                                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (rec.isWorkingResult) BellyAccentEmerald.copy(alpha = 0.16f) else Color(0xFF2B303C)
                                            ) {
                                                Text(
                                                    text = if (rec.isWorkingResult) "Эталон" else "Заменяемый",
                                                    style = TextStyle(
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (rec.isWorkingResult) BellyAccentEmerald else Color(0xFF9EA2AC)
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "Амплитуда: %.1f° (раб. %.1f°) • Цикл: %.1f / %.1f с • Напоминаний: %d",
                                                rec.calibratedAmplitudeDeg,
                                                rec.workingAmplitudeDeg,
                                                rec.measuredCycleSec,
                                                rec.targetCycleSec,
                                                rec.remindersTriggered
                                            ),
                                            style = TextStyle(fontSize = 11.sp, color = Color(0xFF9EA2AC), fontFamily = FontFamily.Monospace)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (rec.isWorkingResult) BellyAccentEmerald.copy(alpha = 0.16f) else BellyAccentGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${rec.qualityScore}%",
                                            style = TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (rec.isWorkingResult) BellyAccentEmerald else BellyAccentGold
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            AnimatedVisibility(
                visible = isFullscreenViz,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BellyFullscreenVisualizerOverlay(
                    stage = stage,
                    isPaused = isPaused,
                    selectedPosture = selectedPosture,
                    selectedPhoneOrientation = selectedPhoneOrientation,
                    detectedAxisInfo = detectedAxisInfo,
                    selectedGuide = selectedGuide,
                    sensorSource = sensorSource,
                    individualBaseline = individualBaseline,
                    settings = settings,
                    currentEval = currentEval,
                    calibrationPromptText = calibrationPromptText,
                    calibrationCountdownSec = calibrationCountdownSec,
                    waveSamples = waveformHistory.toList(),
                    liveDisplacementDeg = liveDisplacementDeg,
                    expectedSpanDeg = activeCalibratedAmpDeg.coerceAtLeast(minCorridorSpanDeg),
                    heartRateEstimate = heartRateEstimate,
                    targetInhaleSec = targetInhaleSec,
                    targetExhaleSec = targetExhaleSec,
                    chakraPhase1Sec = chakraPhase1Sec,
                    chakraMicroPauseSec = chakraMicroPauseSec,
                    chakraPhase2Sec = chakraPhase2Sec,
                    chakraMirrorMode = chakraMirrorMode,
                    monitoringStartedAtMs = monitoringStartedAtMs,
                    showExpectedTrajectory = showExpectedTrajectory,
                    polarityInverted = polarityInverted,
                    xWindowSec = xWindowSec,
                    showControlsDock = showFullscreenControls,
                    minCorridorSpanDeg = minCorridorSpanDeg,
                    targetCycleSec = targetCycleSec,
                    cyclesCompleted = sessionCycles.size,
                    onToggleVoice = { toggleVoiceGuidance() },
                    onToggleExpectedTrajectory = { toggleExpectedTrajectory() },
                    onInvertPolarity = { invertAxisPolarity(manual = true) },
                    onToggleOrientation = {
                        if (stage == BellyCalibrationStage.IDLE) {
                            val next = when (selectedPhoneOrientation) {
                                BellyPhoneOrientation.AUTO -> BellyPhoneOrientation.VERTICAL
                                BellyPhoneOrientation.VERTICAL -> BellyPhoneOrientation.HORIZONTAL
                                else -> BellyPhoneOrientation.AUTO
                            }
                            selectPhoneOrientation(next)
                        }
                    },
                    onTogglePlayPause = { togglePlayPause(useTunedBoundsWhenStarting = false) },
                    onAdjustTimeWindow = { adjustTimeWindowSec(it) },
                    onToggleControlsDock = { toggleFullscreenControls() },
                    onRecenterZero = { recenterZeroHere() },
                    onResetBounds = { resetBoundsToBaseline() },
                    onStartAutoCalibrate = { startVoiceAutoCalibration() },
                    onSkipCalibrate = { startMonitoringFromHistory(useTunedBounds = false) },
                    onStopCalibration = {
                        voiceCoach.stop()
                        isPaused = false
                        pauseStartedAtMs = 0L
                        stage = BellyCalibrationStage.IDLE
                        stageRunToken += 1
                    },
                    onFinishAndSave = { finishAndSavePractice() },
                    onExitFullscreen = { isFullscreenViz = false }
                )
            }
            }
        }
    }
}

@Composable
internal fun BellyFullscreenVisualizerOverlay(
    stage: BellyCalibrationStage,
    isPaused: Boolean,
    selectedPosture: BellyPosture,
    selectedPhoneOrientation: BellyPhoneOrientation,
    detectedAxisInfo: BellyAxisDetectionResult,
    selectedGuide: MeditationGuide,
    sensorSource: BellySensorSource,
    individualBaseline: BellyIndividualBaseline,
    settings: BellyAlertSettings,
    currentEval: BellyDriftEvaluation,
    calibrationPromptText: String,
    calibrationCountdownSec: Int,
    waveSamples: List<BellyWaveSample>,
    liveDisplacementDeg: Float,
    expectedSpanDeg: Float,
    heartRateEstimate: BellyHeartRateEstimate,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    chakraPhase1Sec: Float,
    chakraMicroPauseSec: Float,
    chakraPhase2Sec: Float,
    chakraMirrorMode: Boolean,
    monitoringStartedAtMs: Long,
    showExpectedTrajectory: Boolean,
    polarityInverted: Boolean,
    xWindowSec: Int,
    showControlsDock: Boolean,
    minCorridorSpanDeg: Float,
    targetCycleSec: Float,
    cyclesCompleted: Int,
    onToggleVoice: () -> Unit,
    onToggleExpectedTrajectory: () -> Unit,
    onInvertPolarity: () -> Unit,
    onToggleOrientation: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onAdjustTimeWindow: (Int) -> Unit,
    onToggleControlsDock: () -> Unit,
    onRecenterZero: () -> Unit,
    onResetBounds: () -> Unit,
    onStartAutoCalibrate: () -> Unit,
    onSkipCalibrate: () -> Unit,
    onStopCalibration: () -> Unit,
    onFinishAndSave: () -> Unit,
    onExitFullscreen: () -> Unit
) {
    BackHandler(enabled = true) {
        onExitFullscreen()
    }

    val visibleWave = remember(waveSamples, xWindowSec) {
        sliceBellyWaveWindow(waveSamples, xWindowSec)
    }
    val reversalSummary = remember(visibleWave, selectedPosture, expectedSpanDeg) {
        extractBellyReversals(
            samples = visibleWave,
            minMotionDeg = selectedPosture.minMotionDeg,
            expectedSpanDeg = expectedSpanDeg
        )
    }
    val phaseTiming = remember(reversalSummary, targetInhaleSec, targetExhaleSec, settings.rhythmTolerancePct) {
        extractBellyPhaseTiming(
            reversalPoints = reversalSummary.points,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            rhythmTolerancePct = settings.rhythmTolerancePct
        )
    }
    val fsWindowMsLong = xWindowSec.coerceIn(5, 120) * 1000L
    val fsEndTs = visibleWave.lastOrNull()?.timestampMs ?: 0L
    val fsStartTs = fsEndTs - fsWindowMsLong
    val expectedWave = remember(
        visibleWave,
        reversalSummary,
        liveDisplacementDeg,
        expectedSpanDeg,
        selectedPosture,
        selectedGuide,
        targetInhaleSec,
        targetExhaleSec,
        chakraPhase1Sec,
        chakraMicroPauseSec,
        chakraPhase2Sec,
        chakraMirrorMode,
        monitoringStartedAtMs,
        xWindowSec
    ) {
        val (lowDeg, highDeg) = computeBellyExpectedEnvelope(
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            visibleWave = visibleWave,
            liveDeg = liveDisplacementDeg,
            expectedSpanDeg = expectedSpanDeg,
            minMotionDeg = selectedPosture.minMotionDeg
        )
        val anchorTs = selectBellyExpectedPhaseAnchorMs(
            reversalPoints = reversalSummary.points,
            monitoringStartedAtMs = monitoringStartedAtMs,
            fallbackStartTsMs = fsStartTs
        )
        buildBellyExpectedTrajectory(
            startTsMs = fsStartTs,
            endTsMs = fsEndTs,
            anchorTsMs = anchorTs,
            lowDeg = lowDeg,
            highDeg = highDeg,
            guide = selectedGuide,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraMirrorMode = chakraMirrorMode,
            sampleCount = 108
        )
    }

    val (viewMin, viewMax) = remember(
        visibleWave,
        liveDisplacementDeg,
        minCorridorSpanDeg,
        reversalSummary
    ) {
        computeBellyAutoWaveRange(
            waveSamples = visibleWave.map { it.deg },
            liveDeg = liveDisplacementDeg,
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            minSpanDeg = max(minCorridorSpanDeg, 0.55f)
        )
    }

    val observedSpanDeg = if (reversalSummary.upperExcursionDeg != null && reversalSummary.lowerExcursionDeg != null) {
        (reversalSummary.upperExcursionDeg - reversalSummary.lowerExcursionDeg).coerceAtLeast(0f)
    } else {
        expectedSpanDeg
    }

    val statusColor = when {
        isPaused && stage != BellyCalibrationStage.IDLE -> BellyAccentGold
        stage == BellyCalibrationStage.MONITORING && currentEval.alertType == BellyAlertType.SHALLOW_BELLY -> BellyAccentCoral
        stage == BellyCalibrationStage.MONITORING && currentEval.alertType == BellyAlertType.RHYTHM_DRIFT -> BellyAccentGold
        stage == BellyCalibrationStage.MONITORING -> BellyAccentEmerald
        stage != BellyCalibrationStage.IDLE -> BellyAccentTeal
        else -> selectedGuide.color
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05080F))
            .testTag("belly_fullscreen_overlay"),
        color = Color(0xFF05080F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0B1320), Color(0xFF05080F), Color(0xFF080D17))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Fullscreen HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        val fsOrientBadge = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                            "Авто•${detectedAxisInfo.detectedPlacement.shortLabel}"
                        } else {
                            selectedPhoneOrientation.shortLabel
                        }
                        Text(
                            text = when {
                                isPaused && stage != BellyCalibrationStage.IDLE ->
                                    "Пауза • ${selectedPosture.label} • $fsOrientBadge"
                                stage == BellyCalibrationStage.IDLE ->
                                    "${selectedPosture.emoji} ${selectedPosture.label} • $fsOrientBadge • ${bellyGuideDisplayLabel(selectedGuide)}"
                                stage == BellyCalibrationStage.MONITORING ->
                                    currentEval.statusLabel
                                else ->
                                    "Калибровка (${calibrationCountdownSec} с): $calibrationPromptText"
                            },
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = String.format(
                            Locale.US,
                            "Живот %+.2f° • Размах %.2f° • Цель %.1f с • Циклов: %d",
                            liveDisplacementDeg,
                            observedSpanDeg,
                            targetCycleSec,
                            cyclesCompleted
                        ),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF9EA6B6)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val fsOrientPillText = if (selectedPhoneOrientation == BellyPhoneOrientation.AUTO && detectedAxisInfo.isConfident) {
                        "Авто•${detectedAxisInfo.detectedPlacement.shortLabel}"
                    } else {
                        selectedPhoneOrientation.shortLabel
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF141D2D),
                        border = BorderStroke(1.dp, BellyAccentSky.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = stage == BellyCalibrationStage.IDLE, onClick = onToggleOrientation)
                            .testTag("belly_fs_orient_btn")
                    ) {
                        Text(
                            text = fsOrientPillText,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (stage == BellyCalibrationStage.IDLE) BellyAccentSky else Color(0xFF8390A3)
                            ),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (settings.voiceGuidanceEnabled) BellyAccentTeal.copy(alpha = 0.18f) else Color(0xFF1C212D),
                        border = BorderStroke(
                            1.dp,
                            if (settings.voiceGuidanceEnabled) BellyAccentTeal.copy(alpha = 0.6f) else Color(0xFF394152)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleVoice)
                            .testTag("belly_fs_voice_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (settings.voiceGuidanceEnabled) {
                                    Icons.Default.RecordVoiceOver
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = if (settings.voiceGuidanceEnabled) {
                                    "Голосовые команды включены"
                                } else {
                                    "Голосовые команды выключены"
                                },
                                tint = if (settings.voiceGuidanceEnabled) BellyAccentTeal else Color(0xFF9EA2AC),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (settings.voiceGuidanceEnabled) "Голос" else "Выкл",
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (settings.voiceGuidanceEnabled) BellyAccentTeal else Color(0xFF9EA2AC)
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onExitFullscreen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color(0xFF161E2C))
                            .testTag("belly_fullscreen_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FullscreenExit,
                            contentDescription = "Свернуть визуализацию",
                            tint = Color.White
                        )
                    }
                }
            }

            // Top-of-graph Telemetry Bar: Heart Rate + Inhale/Exhale phase durations + Pace Guidance
            BellyGraphTelemetryBar(
                heartRate = heartRateEstimate,
                phaseTiming = phaseTiming,
                tagPrefix = "belly_fs"
            )

            // Clean Fullscreen Waveform Canvas with Turnaround Limit Bands & Turnaround Point Markers
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF070C15))
                    .border(
                        width = 1.5.dp,
                        color = Color(0xFF1E2839),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                val density = LocalDensity.current
                val canvasH = with(density) { maxHeight.toPx().coerceAtLeast(160f) }
                val vSpan = (viewMax - viewMin).coerceAtLeast(0.25f)
                val edgePadPx = with(density) { 18.dp.toPx() }
                val usableH = (canvasH - edgePadPx * 2f).coerceAtLeast(60f)

                fun yPxOf(deg: Float): Float {
                    val frac = ((deg - viewMin) / vSpan).coerceIn(0f, 1f)
                    return (edgePadPx + usableH * (1f - frac)).coerceIn(edgePadPx, canvasH - edgePadPx)
                }

                val yLivePx = yPxOf(liveDisplacementDeg)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("belly_fullscreen_canvas")
                ) {
                    val w = size.width
                    val h = size.height
                    val gaugeLeft = 18f
                    val gaugeWidth = 18f
                    val plotStartX = gaugeLeft + gaugeWidth + 16f
                    val plotTop = edgePadPx
                    val plotBottom = h - edgePadPx
                    val plotH = (plotBottom - plotTop).coerceAtLeast(40f)

                    // Subtle horizontal grid lines
                    for (g in 1..4) {
                        val gy = plotTop + plotH * (g / 5f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(plotStartX, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f
                        )
                    }

                    // Vertical time-grid ticks along X-axis (helps judge rhythm speed across cycles)
                    val waveWidth = (w - plotStartX - 18f).coerceAtLeast(40f)
                    val tickStepSec = when {
                        xWindowSec <= 12 -> 2
                        xWindowSec <= 30 -> 5
                        xWindowSec <= 60 -> 10
                        else -> 20
                    }
                    var tTick = tickStepSec
                    while (tTick < xWindowSec) {
                        val frac = 1f - (tTick.toFloat() / xWindowSec.toFloat())
                        val tx = plotStartX + waveWidth * frac
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(tx, plotTop),
                            end = Offset(tx, plotBottom),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                        )
                        tTick += tickStepSec
                    }

                    // Left live belly level gauge scaled across current waveform viewport
                    drawRect(
                        color = Color(0xFF141C2B),
                        topLeft = Offset(gaugeLeft, plotTop),
                        size = Size(gaugeWidth, plotH),
                        style = Fill
                    )
                    val levelTop = yLivePx.coerceIn(plotTop, plotBottom)
                    val levelH = (plotBottom - levelTop).coerceAtLeast(4f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BellyAccentInhaleTurn, BellyAccentTeal, BellyAccentExhaleTurn),
                            startY = plotTop,
                            endY = plotBottom
                        ),
                        topLeft = Offset(gaugeLeft, levelTop),
                        size = Size(gaugeWidth, levelH)
                    )
                    reversalSummary.upperExcursionDeg?.let { uDeg ->
                        val yu = yPxOf(uDeg)
                        drawLine(
                            color = BellyAccentInhaleTurn,
                            start = Offset(gaugeLeft - 3f, yu),
                            end = Offset(gaugeLeft + gaugeWidth + 3f, yu),
                            strokeWidth = 3f
                        )
                    }
                    reversalSummary.lowerExcursionDeg?.let { lDeg ->
                        val yl = yPxOf(lDeg)
                        drawLine(
                            color = BellyAccentExhaleTurn,
                            start = Offset(gaugeLeft - 3f, yl),
                            end = Offset(gaugeLeft + gaugeWidth + 3f, yl),
                            strokeWidth = 3f
                        )
                    }

                    // Actual breath reversal horizontal limit bands (upper inhale reach & lower working exhale reach)
                    reversalSummary.upperExcursionDeg?.let { upperDeg ->
                        val yUpper = yPxOf(upperDeg)
                        drawLine(
                            color = BellyAccentInhaleTurn.copy(alpha = 0.22f),
                            start = Offset(plotStartX, yUpper),
                            end = Offset(w, yUpper),
                            strokeWidth = 9f
                        )
                        drawLine(
                            color = BellyAccentInhaleTurn.copy(alpha = 0.94f),
                            start = Offset(plotStartX, yUpper),
                            end = Offset(w, yUpper),
                            strokeWidth = 2.8f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f),
                            cap = StrokeCap.Round
                        )
                    }
                    reversalSummary.lowerExcursionDeg?.let { lowerDeg ->
                        val yLower = yPxOf(lowerDeg)
                        drawLine(
                            color = BellyAccentExhaleTurn.copy(alpha = 0.22f),
                            start = Offset(plotStartX, yLower),
                            end = Offset(w, yLower),
                            strokeWidth = 9f
                        )
                        drawLine(
                            color = BellyAccentExhaleTurn.copy(alpha = 0.94f),
                            start = Offset(plotStartX, yLower),
                            end = Offset(w, yLower),
                            strokeWidth = 2.8f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f),
                            cap = StrokeCap.Round
                        )
                    }

                    // Distinct contrasting expected breathing guide curve behind the live waveform
                    val fsWindowMsFloat = fsWindowMsLong.toFloat()
                    fun xOfFsTs(ts: Long): Float =
                        plotStartX + (((ts - fsStartTs).toFloat() / fsWindowMsFloat).coerceIn(0f, 1f)) * waveWidth

                    if (showExpectedTrajectory && expectedWave.size >= 2) {
                        val expectedPath = Path()
                        expectedWave.forEachIndexed { idx, pt ->
                            val x = xOfFsTs(pt.timestampMs)
                            val y = yPxOf(pt.deg)
                            if (idx == 0) expectedPath.moveTo(x, y) else expectedPath.lineTo(x, y)
                        }
                        drawPath(
                            path = expectedPath,
                            color = BellyAccentExpected.copy(alpha = 0.24f),
                            style = Stroke(
                                width = 7.4f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        drawPath(
                            path = expectedPath,
                            color = BellyAccentExpected.copy(alpha = 0.90f),
                            style = Stroke(
                                width = 3.4f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 7f), 0f)
                            )
                        )
                    }

                    // Live breath waveform curve (mapped by elapsed timestamps inside xWindowSec) + turnaround markers
                    val waveColor = when {
                        stage == BellyCalibrationStage.MONITORING && currentEval.alertType != BellyAlertType.NONE -> BellyAccentCoral
                        stage == BellyCalibrationStage.MONITORING -> BellyAccentEmerald
                        else -> BellyAccentTeal
                    }

                    if (visibleWave.size >= 2) {
                        fun xOfTs(ts: Long): Float = xOfFsTs(ts)

                        val linePath = Path()
                        val fillPath = Path()
                        var lastX = plotStartX
                        var lastY = plotBottom
                        visibleWave.forEachIndexed { idx, sample ->
                            val x = xOfTs(sample.timestampMs)
                            val y = yPxOf(sample.deg)
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, plotBottom)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            lastX = x
                            lastY = y
                        }
                        fillPath.lineTo(lastX, plotBottom)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    waveColor.copy(alpha = 0.26f),
                                    waveColor.copy(alpha = 0.02f)
                                ),
                                startY = plotTop,
                                endY = plotBottom
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = waveColor,
                            style = Stroke(
                                width = 5.0f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // Reversal turnaround point markers directly on the waveform curve
                        reversalSummary.points.forEach { pt ->
                            val px = xOfTs(pt.timestampMs)
                            val py = yPxOf(pt.deg)
                            val ptColor = if (pt.kind == BellyReversalKind.INHALE_PEAK) {
                                BellyAccentInhaleTurn
                            } else {
                                BellyAccentExhaleTurn
                            }
                            drawCircle(
                                color = ptColor.copy(alpha = 0.30f),
                                radius = 12f,
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = ptColor,
                                radius = 6.5f,
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = Color(0xFF070C15),
                                radius = 2.4f,
                                center = Offset(px, py)
                            )
                        }

                        drawCircle(
                            color = waveColor.copy(alpha = 0.28f),
                            radius = 18f,
                            center = Offset(lastX, lastY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7.5f,
                            center = Offset(lastX, lastY)
                        )
                    } else {
                        val dotX = w - 28f
                        drawLine(
                            color = waveColor.copy(alpha = 0.45f),
                            start = Offset(plotStartX, yLivePx),
                            end = Offset(dotX, yLivePx),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                        drawCircle(
                            color = waveColor.copy(alpha = 0.30f),
                            radius = 18f,
                            center = Offset(dotX, yLivePx)
                        )
                        drawCircle(
                            color = waveColor,
                            radius = 8f,
                            center = Offset(dotX, yLivePx)
                        )
                    }
                }

                // Left-aligned labels pinned to upper/lower breath turnaround limit lines (keeps live right edge unobstructed)
                val pillHalfPx = with(density) { 14.dp.toPx() }
                val minBadgeTopPx = with(density) { 34.dp.toPx() }.roundToInt()
                val bottomAxisReservePx = with(density) { 16.dp.toPx() }
                val maxBadgeTopLimit = (canvasH - pillHalfPx * 2f - bottomAxisReservePx).roundToInt().coerceAtLeast(minBadgeTopPx)
                val upperOffsetY = reversalSummary.upperExcursionDeg?.let { upperDeg ->
                    (yPxOf(upperDeg) - pillHalfPx).roundToInt().coerceIn(minBadgeTopPx, maxBadgeTopLimit)
                }
                val lowerOffsetY = reversalSummary.lowerExcursionDeg?.let { lowerDeg ->
                    val rawY = (yPxOf(lowerDeg) - pillHalfPx).roundToInt().coerceIn(minBadgeTopPx, maxBadgeTopLimit)
                    if (upperOffsetY != null && abs(rawY - upperOffsetY) < pillHalfPx * 2.1f) {
                        (upperOffsetY + (pillHalfPx * 2.2f).roundToInt()).coerceAtMost(maxBadgeTopLimit)
                    } else {
                        rawY
                    }
                }

                reversalSummary.upperExcursionDeg?.let { upperDeg ->
                    if (upperOffsetY != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xE616220D),
                            border = BorderStroke(1.dp, BellyAccentInhaleTurn.copy(alpha = 0.9f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 26.dp)
                                .offset { IntOffset(0, upperOffsetY) }
                                .testTag("belly_fs_upper_turn_pill")
                        ) {
                            Text(
                                text = String.format(Locale.US, "Вдох ↑ %+.2f°", upperDeg),
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BellyAccentInhaleTurn
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                reversalSummary.lowerExcursionDeg?.let { lowerDeg ->
                    if (lowerOffsetY != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xE626170C),
                            border = BorderStroke(1.dp, BellyAccentExhaleTurn.copy(alpha = 0.9f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 26.dp)
                                .offset { IntOffset(0, lowerOffsetY) }
                                .testTag("belly_fs_lower_turn_pill")
                        ) {
                            Text(
                                text = String.format(Locale.US, "Выдох ↓ %+.2f°", lowerDeg),
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BellyAccentExhaleTurn
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Non-intrusive top-left reversal limits summary
                if (reversalSummary.upperExcursionDeg != null || reversalSummary.lowerExcursionDeg != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xCC0D131F),
                        border = BorderStroke(1.dp, Color(0xFF283347)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 10.dp, top = 6.dp)
                            .testTag("belly_fs_reversals_badge")
                    ) {
                        val upTxt = reversalSummary.upperExcursionDeg?.let {
                            String.format(Locale.US, "↑ %+.2f°", it)
                        } ?: "↑ —"
                        val dnTxt = reversalSummary.lowerExcursionDeg?.let {
                            String.format(Locale.US, "↓ %+.2f°", it)
                        } ?: "↓ —"
                        Text(
                            text = "Разворот: $upTxt  •  $dnTxt",
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = BellyAccentInhaleTurn
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // X-axis time scale labels along bottom edge
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 34.dp, end = 12.dp, bottom = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "-${xWindowSec}с",
                        style = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF7D889B))
                    )
                    if (showExpectedTrajectory) {
                        Text(
                            text = "┄ ориентир",
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = BellyAccentExpected.copy(alpha = 0.92f)
                            ),
                            modifier = Modifier.testTag("belly_fs_expected_hint")
                        )
                    }
                    Text(
                        text = "-${xWindowSec / 2}с",
                        style = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF7D889B))
                    )
                    Text(
                        text = "0с",
                        style = TextStyle(fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = BellyAccentTeal)
                    )
                }

                if (sensorSource == BellySensorSource.UNAVAILABLE) {
                    Text(
                        text = "Датчик гироскопа не найден на этом устройстве",
                        style = TextStyle(fontSize = 10.sp, color = Color(0xFF8C96A8)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    )
                }
            }

            // Always-accessible slim X-axis time scale (-1s / +1s) + Expected Trajectory toggle + Hide/Show controls bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpaceCardBg,
                    border = BorderStroke(1.dp, Color(0xFF252D3D)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1A2232),
                            border = BorderStroke(1.dp, Color(0xFF334059)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAdjustTimeWindow(-1) }
                                .testTag("belly_fs_x_minus")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "− 1с",
                                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Text(
                            text = "Ось X: ${xWindowSec} с",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = BellyAccentTeal
                            ),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.testTag("belly_fs_x_value")
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1A2232),
                            border = BorderStroke(1.dp, Color(0xFF334059)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAdjustTimeWindow(+1) }
                                .testTag("belly_fs_x_plus")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "+ 1с",
                                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.16f) else Color(0xFF141923),
                    border = BorderStroke(
                        1.dp,
                        if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.78f) else Color(0xFF30384A)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleExpectedTrajectory() }
                        .testTag("belly_fs_toggle_expected_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF60697A))
                        )
                        Text(
                            text = "Ориентир",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF8C94A4)
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleControlsDock,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (showControlsDock) Color(0xFF394356) else BellyAccentTeal.copy(alpha = 0.7f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (showControlsDock) Color(0xFFB5B8C2) else BellyAccentTeal
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("belly_fs_toggle_controls_btn")
                ) {
                    Icon(
                        imageVector = if (showControlsDock) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = if (showControlsDock) "Скрыть кнопки управления" else "Показать кнопки управления",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (showControlsDock) "Скрыть" else "Кнопки",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Collapsible Bottom Practice Controls Dock
            AnimatedVisibility(
                visible = showControlsDock,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
                    border = BorderStroke(1.dp, Color(0xFF252D3D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("belly_fs_controls_dock")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onTogglePlayPause,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    stage == BellyCalibrationStage.IDLE -> BellyAccentTeal.copy(alpha = 0.7f)
                                    isPaused -> BellyAccentEmerald.copy(alpha = 0.75f)
                                    else -> BellyAccentGold.copy(alpha = 0.75f)
                                }
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = when {
                                    stage == BellyCalibrationStage.IDLE -> BellyAccentTeal
                                    isPaused -> BellyAccentEmerald
                                    else -> BellyAccentGold
                                }
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("belly_fs_play_pause_btn")
                        ) {
                            Icon(
                                imageVector = if (stage != BellyCalibrationStage.IDLE && !isPaused) {
                                    Icons.Default.Pause
                                } else {
                                    Icons.Default.PlayArrow
                                },
                                contentDescription = when {
                                    stage == BellyCalibrationStage.IDLE -> "Плэй"
                                    isPaused -> "Плэй"
                                    else -> "Пауза"
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    stage == BellyCalibrationStage.IDLE -> "Плэй"
                                    isPaused -> "Плэй"
                                    else -> "Пауза"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onRecenterZero,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BellyAccentSky.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BellyAccentSky),
                            contentPadding = PaddingValues(horizontal = 7.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("belly_fs_zero_btn")
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = "Установить 0° здесь", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("0°", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onInvertPolarity,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (polarityInverted) BellyAccentGold.copy(alpha = 0.85f) else Color(0xFF394356)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (polarityInverted) BellyAccentGold.copy(alpha = 0.14f) else Color.Transparent,
                                contentColor = if (polarityInverted) BellyAccentGold else Color(0xFFD0D4DE)
                            ),
                            contentPadding = PaddingValues(horizontal = 7.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("belly_fs_invert_btn")
                        ) {
                            Icon(Icons.Default.SwapVert, contentDescription = "Инверсия оси графика", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Ось", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onResetBounds,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF394356)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB5B8C2)),
                            contentPadding = PaddingValues(horizontal = 7.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("belly_fs_reset_bounds_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Сброс", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        val (actionText, actionColor, onActionClick) = when {
                            stage == BellyCalibrationStage.MONITORING ->
                                Triple("Завершить", BellyAccentEmerald, onFinishAndSave)
                            stage != BellyCalibrationStage.IDLE ->
                                Triple("Стоп", BellyAccentCoral, onStopCalibration)
                            individualBaseline.canSkipAutoCalibration ->
                                Triple("Старт", BellyAccentTeal, onSkipCalibrate)
                            else ->
                                Triple("Автонастройка", BellyAccentTeal, onStartAutoCalibrate)
                        }
                        Button(
                            onClick = onActionClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = actionColor,
                                contentColor = Color(0xFF061311)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("belly_fs_action_btn")
                        ) {
                            Icon(
                                imageVector = when (stage) {
                                    BellyCalibrationStage.MONITORING -> Icons.Default.Check
                                    BellyCalibrationStage.IDLE -> Icons.Default.PlayArrow
                                    else -> Icons.Default.Stop
                                },
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(actionText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BellyGraphTelemetryBar(
    heartRate: BellyHeartRateEstimate,
    phaseTiming: BellyBreathPhaseTiming,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val paceColor = when (phaseTiming.paceStatus) {
        BellyPaceStatus.ON_PACE -> BellyAccentEmerald
        BellyPaceStatus.TOO_FAST -> BellyAccentCoral
        BellyPaceStatus.TOO_SLOW -> BellyAccentSky
        BellyPaceStatus.COLLECTING -> Color(0xFF9EA6B6)
    }
    val hrAvailable = heartRate.hasEnoughData && heartRate.bpm != null
    val hrColor = if (hrAvailable) BellyAccentCoral else Color(0xFF8C96A8)
    val hrText = when {
        hrAvailable -> "${heartRate.bpm}"
        heartRate.sampleDurationSec in 0.5f..5.4f -> "сбор..."
        else -> "—"
    }
    val inStr = phaseTiming.lastInhaleSec?.let { String.format(Locale.US, "%.1f с", it) } ?: "—"
    val exStr = phaseTiming.lastExhaleSec?.let { String.format(Locale.US, "%.1f с", it) } ?: "—"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0E1523),
        border = BorderStroke(1.dp, Color(0xFF232E42)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("${tagPrefix}_telemetry_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hrAvailable) BellyAccentCoral.copy(alpha = 0.14f) else Color(0xFF151E2E),
                    border = BorderStroke(1.dp, hrColor.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("${tagPrefix}_hr_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        PulsingHeartIcon(
                            bpm = if (hrAvailable) heartRate.bpm else null,
                            lastBeatTimestampMs = heartRate.lastBeatTimestampMs,
                            beatCount = heartRate.beatCount,
                            tint = hrColor,
                            iconSize = 13.dp,
                            contentDescription = "Частота сердца",
                            modifier = Modifier.testTag("${tagPrefix}_hr_heart_icon")
                        )
                        Text(
                            text = hrText,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hrAvailable) Color.White else hrColor
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = paceColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, paceColor.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("${tagPrefix}_pace_badge")
                ) {
                    Text(
                        text = phaseTiming.paceLabel,
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = paceColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_phases_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(
                        Locale.US,
                        "Вдох: %s (цель %.1f с)",
                        inStr,
                        phaseTiming.targetInhaleSec
                    ),
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = BellyAccentInhaleTurn
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "Выдох: %s (цель %.1f с)",
                        exStr,
                        phaseTiming.targetExhaleSec
                    ),
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = BellyAccentExhaleTurn
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BellyMetricPill(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF101520),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8F9194), letterSpacing = 0.6.sp)
            )
            Text(
                text = value,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = accent)
            )
            Text(
                text = subtitle,
                style = TextStyle(fontSize = 10.sp, color = Color(0xFFB5B8C2)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BellySwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (checked) BellyAccentTeal else Color(0xFF7B7F89), modifier = Modifier.size(18.dp))
            Column {
                Text(title, style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White))
                Text(subtitle, style = TextStyle(fontSize = 11.sp, color = Color(0xFF8F9194)))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = BellyAccentTeal.copy(alpha = 0.7f), checkedThumbColor = Color.White),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun BellyStepperRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusTag: String,
    plusTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1C2230),
                border = BorderStroke(1.dp, Color(0xFF343C4F)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMinus)
                    .testTag(minusTag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("-", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White))
                }
            }
            Text(
                text = valueText,
                style = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = BellyAccentTeal)
            )
            Surface(
                shape = CircleShape,
                color = Color(0xFF1C2230),
                border = BorderStroke(1.dp, Color(0xFF343C4F)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPlus)
                    .testTag(plusTag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White))
                }
            }
        }
    }
}

internal fun meditationGraphPrefKey(guide: MeditationGuide): String =
    "meditation_graph_enabled_${guide.name.lowercase()}"

@Composable
internal fun MeditationGraphGuideToggleBar(
    guide: MeditationGuide,
    enabled: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val label = "График дыхания • ${bellyGuideDisplayLabel(guide)}"
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) guide.color.copy(alpha = 0.16f) else Color(0xFF161920),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) guide.color.copy(alpha = 0.72f) else Color(0xFF2B303C)
        ),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Sensors,
                    contentDescription = label,
                    tint = if (enabled) guide.color else Color(0xFF8C94A4),
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (enabled) Color.White else Color(0xFFD0D4DE)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (enabled) {
                            "Гироскоп, пульс и ориентир показаны"
                        } else {
                            "Нажмите, чтобы включить живой график"
                        },
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = Color(0xFF8F96A6)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = if (enabled) guide.color.copy(alpha = 0.24f) else Color(0xFF222733),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (enabled) guide.color.copy(alpha = 0.8f) else Color(0xFF394050)
                )
            ) {
                Text(
                    text = if (enabled) "ВКЛ" else "ВЫКЛ",
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) guide.color else Color(0xFF8E96A6)
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
internal fun MeditationGyroBreathGraphSection(
    selectedGuide: MeditationGuide,
    isPlaying: Boolean,
    isPaused: Boolean,
    targetInhaleSec: Float,
    targetExhaleSec: Float,
    chakraPhase1Sec: Float,
    chakraMicroPauseSec: Float,
    chakraPhase2Sec: Float,
    chakraMirrorMode: Boolean,
    keepScreenOnEnabled: Boolean = true,
    sensorAllowed: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("chronos_settings", Context.MODE_PRIVATE) }

    var xWindowSec by rememberSaveable {
        mutableIntStateOf(prefs.getInt("belly_x_window_sec", 20).coerceIn(5, 120))
    }
    var showExpectedTrajectory by rememberSaveable {
        mutableStateOf(prefs.getBoolean("belly_show_expected_wave", true))
    }
    var showFullscreenControls by rememberSaveable {
        mutableStateOf(prefs.getBoolean("belly_fs_controls_visible", true))
    }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }

    val integrator = remember { BellyGyroIntegrator() }
    val autoAxisTracker = remember { BellyAutoAxisTracker() }
    val heartRateTracker = remember { BellyHeartRateTracker() }
    val waveformHistory = remember { mutableStateListOf<BellyWaveSample>() }

    var activeAxisX by remember { mutableFloatStateOf(BellyPhoneOrientation.AUTO.defaultAxisX) }
    var activeAxisY by remember { mutableFloatStateOf(BellyPhoneOrientation.AUTO.defaultAxisY) }
    var activeAxisZ by remember { mutableFloatStateOf(BellyPhoneOrientation.AUTO.defaultAxisZ) }
    var activeOriginDeg by remember { mutableFloatStateOf(0f) }
    var liveDisplacementDeg by remember { mutableFloatStateOf(0f) }
    var polarityInverted by rememberSaveable {
        mutableStateOf(false)
    }
    var manualPolarityOverridden by rememberSaveable { mutableStateOf(false) }
    var lastAutoInvertAtMs by remember { mutableLongStateOf(0L) }
    var lastJoltSettledMs by remember { mutableLongStateOf(0L) }
    var earlyGuideCheckDoneForOriginMs by remember { mutableLongStateOf(0L) }
    var detectedAxisInfo by remember {
        mutableStateOf(
            BellyAxisDetectionResult(
                axisX = 1f,
                axisY = 0f,
                axisZ = 0f,
                detectedPlacement = BellyPhoneOrientation.AUTO,
                tiltAngleDeg = 0,
                peakToPeakAmpDeg = 0f,
                isConfident = false
            )
        )
    }
    var heartRateEstimate by remember { mutableStateOf(BellyHeartRateEstimate(null, 0f, false, 0f)) }
    var sensorSource by remember { mutableStateOf(BellySensorSource.UNAVAILABLE) }
    var phaseOriginMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var pausedStartedMs by remember { mutableLongStateOf(0L) }

    val isLifecycleStarted = rememberIsLifecycleStarted()
    val currentPaused by rememberUpdatedState(isPlaying && isPaused)
    val shouldReadSensor = !currentPaused && sensorAllowed && isLifecycleStarted
    var waveUiTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(isPlaying, selectedGuide) {
        if (isPlaying) {
            phaseOriginMs = System.currentTimeMillis()
            pausedStartedMs = 0L
            earlyGuideCheckDoneForOriginMs = 0L
        }
    }

    LaunchedEffect(isPlaying, isPaused) {
        if (isPlaying && isPaused) {
            if (pausedStartedMs == 0L) {
                pausedStartedMs = System.currentTimeMillis()
            }
        } else if (pausedStartedMs > 0L) {
            val delta = (System.currentTimeMillis() - pausedStartedMs).coerceAtLeast(0L)
            phaseOriginMs += delta
            pausedStartedMs = 0L
        }
    }

    DisposableEffect(shouldReadSensor) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val accelSensor = if (gyroSensor == null) sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null

        sensorSource = when {
            gyroSensor != null -> BellySensorSource.GYROSCOPE
            accelSensor != null -> BellySensorSource.ACCELEROMETER_FALLBACK
            else -> BellySensorSource.UNAVAILABLE
        }

        if (!shouldReadSensor) {
            return@DisposableEffect onDispose {}
        }

        var prevTsNs = 0L
        var prevPitchDeg: Float? = null
        var prevRollDeg: Float? = null
        var lastUiPushMs = 0L
        var lastHrEstimateMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val ts = event.timestamp
                val dtSec = if (prevTsNs > 0L) ((ts - prevTsNs) * 1e-9f).coerceIn(0.001f, 0.1f) else 0.025f
                prevTsNs = ts

                if (!shouldReadSensor) return

                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    val gx = event.values.getOrElse(0) { 0f }
                    val gy = event.values.getOrElse(1) { 0f }
                    val gz = event.values.getOrElse(2) { 0f }
                    integrator.feedGyroSample(gxRadPerSec = gx, gyRadPerSec = gy, dtSec = dtSec, leakTauSec = 24f, gzRadPerSec = gz)
                    val nowMs = System.currentTimeMillis()
                    heartRateTracker.feed(timestampMs = nowMs, gxRadPerSec = gx, gyRadPerSec = gy, gzRadPerSec = gz, dtSec = dtSec)
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    val ax = event.values.getOrElse(0) { 0f }
                    val ay = event.values.getOrElse(1) { 0f }
                    val az = event.values.getOrElse(2) { 9.81f }
                    val pitch = Math.toDegrees(kotlin.math.atan2(ay.toDouble(), hypot(ax.toDouble(), az.toDouble()))).toFloat()
                    val roll = Math.toDegrees(kotlin.math.atan2(ax.toDouble(), az.toDouble())).toFloat()
                    integrator.feedTiltAngleSample(pitch, roll, prevPitchDeg, prevRollDeg, dtSec)
                    prevPitchDeg = pitch
                    prevRollDeg = roll
                }

                val nowMs = System.currentTimeMillis()
                if (integrator.lastAngularRateDegPerSec > 40f) {
                    lastJoltSettledMs = nowMs + 600L
                }
                val axisRes = autoAxisTracker.feed(
                    timestampMs = nowMs,
                    angleXDeg = integrator.angleXDeg,
                    angleYDeg = integrator.angleYDeg,
                    angleZDeg = integrator.angleZDeg,
                    minMotionDeg = BellyPosture.LYING.minMotionDeg
                )
                if (axisRes.isConfident) {
                    activeAxisX = axisRes.axisX
                    activeAxisY = axisRes.axisY
                    activeAxisZ = axisRes.axisZ
                }
                val polaritySign = if (polarityInverted) -1f else 1f
                val projected = (
                    integrator.angleXDeg * activeAxisX +
                        integrator.angleYDeg * activeAxisY +
                        integrator.angleZDeg * activeAxisZ
                    ) * polaritySign - activeOriginDeg

                if (nowMs - lastUiPushMs >= 80L) {
                    lastUiPushMs = nowMs
                    liveDisplacementDeg = projected
                    if (axisRes.isConfident) {
                        detectedAxisInfo = axisRes
                    }
                    if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                        if (nowMs - lastHrEstimateMs >= 1000L) {
                            lastHrEstimateMs = nowMs
                            heartRateEstimate = heartRateTracker.estimate()
                        } else if (heartRateEstimate.hasEnoughData &&
                            (heartRateEstimate.beatCount != heartRateTracker.beatCount ||
                                heartRateEstimate.lastBeatTimestampMs != heartRateTracker.lastBeatTimestampMs)
                        ) {
                            heartRateEstimate = heartRateEstimate.copy(
                                lastBeatTimestampMs = heartRateTracker.lastBeatTimestampMs,
                                beatCount = heartRateTracker.beatCount
                            )
                        }
                    }
                    waveformHistory.add(BellyWaveSample(timestampMs = nowMs, deg = projected))
                    if (waveformHistory.size > 1600) {
                        waveformHistory.subList(0, waveformHistory.size - 1600).clear()
                    }
                    waveUiTick += 1
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        val activeSensor = gyroSensor ?: accelSensor
        if (sensorManager != null && activeSensor != null) {
            sensorManager.registerListener(listener, activeSensor, 25_000, 75_000)
        }
        onDispose {
            try {
                sensorManager?.unregisterListener(listener)
            } catch (_: Exception) {}
        }
    }

    fun adjustWindow(deltaSec: Int) {
        val next = adjustBellyTimeWindowSec(xWindowSec, deltaSec)
        xWindowSec = next
        prefs.edit().putInt("belly_x_window_sec", next).apply()
    }

    fun toggleExpected() {
        val next = !showExpectedTrajectory
        showExpectedTrajectory = next
        prefs.edit().putBoolean("belly_show_expected_wave", next).apply()
    }

    fun recenterZero() {
        val shift = liveDisplacementDeg
        activeOriginDeg += shift
        for (i in waveformHistory.indices) {
            val s = waveformHistory[i]
            waveformHistory[i] = s.copy(deg = s.deg - shift)
        }
        liveDisplacementDeg = 0f
        waveUiTick += 1
    }

    fun invertPolarity(manual: Boolean) {
        val next = !polarityInverted
        polarityInverted = next
        if (manual) {
            manualPolarityOverridden = true
            prefs.edit().putBoolean("belly_axis_inverted", next).apply()
        }
        val flip = flipBellyWaveInPlace(
            samples = waveformHistory.toList(),
            liveDeg = liveDisplacementDeg,
            originDeg = activeOriginDeg
        )
        activeOriginDeg = flip.newOriginDeg
        liveDisplacementDeg = flip.flippedLiveDeg
        waveformHistory.clear()
        waveformHistory.addAll(flip.flippedSamples)
        waveUiTick += 1
    }

    val visibleWave = remember(waveUiTick, xWindowSec) {
        sliceBellyWaveWindow(waveformHistory.toList(), xWindowSec)
    }
    val expectedSpanDeg = detectedAxisInfo.peakToPeakAmpDeg.coerceIn(0.6f, 12.0f)
    val reversalSummary = remember(visibleWave, expectedSpanDeg) {
        extractBellyReversals(
            samples = visibleWave,
            minMotionDeg = BellyPosture.LYING.minMotionDeg,
            expectedSpanDeg = expectedSpanDeg
        )
    }
    val phaseTiming = remember(reversalSummary, targetInhaleSec, targetExhaleSec) {
        extractBellyPhaseTiming(
            reversalPoints = reversalSummary.points,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            rhythmTolerancePct = 28
        )
    }

    LaunchedEffect(
        isPlaying,
        currentPaused,
        selectedGuide,
        chakraMirrorMode,
        manualPolarityOverridden
    ) {
        if (!isPlaying || currentPaused || manualPolarityOverridden) return@LaunchedEffect
        val originAtStart = phaseOriginMs
        while (isActive && isPlaying && !currentPaused && !manualPolarityOverridden && earlyGuideCheckDoneForOriginMs != originAtStart) {
            delay(1000L)
            val nowMs = System.currentTimeMillis()
            if ((nowMs - originAtStart) > 22_000L) {
                earlyGuideCheckDoneForOriginMs = originAtStart
                break
            }
            if ((nowMs - lastAutoInvertAtMs) < 8000L || nowMs < lastJoltSettledMs) continue
            val cleanStartMs = max(originAtStart + 400L, lastJoltSettledMs)
            if (shouldInvertBellyPolarityAgainstGuide(
                    samples = waveformHistory.toList(),
                    phaseOriginMs = originAtStart,
                    guide = selectedGuide,
                    targetInhaleSec = targetInhaleSec,
                    targetExhaleSec = targetExhaleSec,
                    chakraPhase1Sec = chakraPhase1Sec,
                    chakraMicroPauseSec = chakraMicroPauseSec,
                    chakraPhase2Sec = chakraPhase2Sec,
                    chakraMirrorMode = chakraMirrorMode,
                    minMotionDeg = BellyPosture.LYING.minMotionDeg,
                    minCleanStartMs = cleanStartMs
                )
            ) {
                lastAutoInvertAtMs = nowMs
                earlyGuideCheckDoneForOriginMs = originAtStart
                invertPolarity(manual = false)
                break
            }
        }
    }

    LaunchedEffect(
        reversalSummary.points,
        targetInhaleSec,
        targetExhaleSec,
        selectedGuide,
        chakraMirrorMode,
        isPaused,
        manualPolarityOverridden
    ) {
        if (manualPolarityOverridden || currentPaused) return@LaunchedEffect
        val nowMs = System.currentTimeMillis()
        if ((nowMs - lastAutoInvertAtMs) < 8000L || nowMs < lastJoltSettledMs) return@LaunchedEffect
        val cleanReversals = if (lastJoltSettledMs > 0L) {
            reversalSummary.points.filter { it.timestampMs >= lastJoltSettledMs }
        } else {
            reversalSummary.points
        }
        if (shouldInvertBellyPolarityForAsymmetry(
                reversalPoints = cleanReversals,
                targetInhaleSec = targetInhaleSec,
                targetExhaleSec = targetExhaleSec
            )
        ) {
            lastAutoInvertAtMs = nowMs
            invertPolarity(manual = false)
        }
    }

    val windowMsLong = xWindowSec.coerceIn(5, 120) * 1000L
    val plotEndTs = visibleWave.lastOrNull()?.timestampMs ?: System.currentTimeMillis()
    val plotStartTs = plotEndTs - windowMsLong
    val expectedWave = remember(
        visibleWave,
        reversalSummary,
        liveDisplacementDeg,
        expectedSpanDeg,
        selectedGuide,
        targetInhaleSec,
        targetExhaleSec,
        chakraPhase1Sec,
        chakraMicroPauseSec,
        chakraPhase2Sec,
        chakraMirrorMode,
        phaseOriginMs,
        isPlaying,
        xWindowSec
    ) {
        val (expectedLowDeg, expectedHighDeg) = computeBellyExpectedEnvelope(
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            visibleWave = visibleWave,
            liveDeg = liveDisplacementDeg,
            expectedSpanDeg = expectedSpanDeg,
            minMotionDeg = BellyPosture.LYING.minMotionDeg
        )
        val phaseAnchorTs = if (isPlaying) {
            phaseOriginMs
        } else {
            selectBellyExpectedPhaseAnchorMs(
                reversalPoints = reversalSummary.points,
                monitoringStartedAtMs = phaseOriginMs,
                fallbackStartTsMs = plotStartTs
            )
        }
        buildBellyExpectedTrajectory(
            startTsMs = plotStartTs,
            endTsMs = plotEndTs,
            anchorTsMs = phaseAnchorTs,
            lowDeg = expectedLowDeg,
            highDeg = expectedHighDeg,
            guide = selectedGuide,
            targetInhaleSec = targetInhaleSec,
            targetExhaleSec = targetExhaleSec,
            chakraPhase1Sec = chakraPhase1Sec,
            chakraMicroPauseSec = chakraMicroPauseSec,
            chakraPhase2Sec = chakraPhase2Sec,
            chakraMirrorMode = chakraMirrorMode,
            sampleCount = 88
        )
    }
    val (viewMin, viewMax) = remember(visibleWave, liveDisplacementDeg, reversalSummary) {
        computeBellyAutoWaveRange(
            waveSamples = visibleWave.map { it.deg },
            liveDeg = liveDisplacementDeg,
            upperExcursionDeg = reversalSummary.upperExcursionDeg,
            lowerExcursionDeg = reversalSummary.lowerExcursionDeg,
            minSpanDeg = 0.55f
        )
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SpaceCardBg),
        border = BorderStroke(1.dp, selectedGuide.color.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("meditation_gyro_graph_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: title + live angle + zero recenter + fullscreen expand
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = null,
                        tint = selectedGuide.color,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "График • ${bellyGuideDisplayLabel(selectedGuide)}",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format(Locale.US, "%+.2f°", liveDisplacementDeg),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = BellyAccentTeal
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (polarityInverted) BellyAccentGold.copy(alpha = 0.16f) else Color(0xFF141A26),
                        border = BorderStroke(
                            1.dp,
                            if (polarityInverted) BellyAccentGold.copy(alpha = 0.72f) else Color(0xFF313A4D)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { invertPolarity(manual = true) }
                            .testTag("meditation_graph_invert_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Инверсия оси графика",
                                tint = if (polarityInverted) BellyAccentGold else Color(0xFFD0D4DE),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = BellyAccentSky.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BellyAccentSky.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { recenterZero() }
                            .testTag("meditation_graph_zero_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Установить 0° здесь",
                                tint = BellyAccentSky,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "0°",
                                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BellyAccentSky)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = BellyAccentTeal.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BellyAccentTeal.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { isFullscreen = true }
                            .testTag("meditation_graph_fullscreen_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "На весь экран",
                                tint = BellyAccentTeal,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Экран",
                                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BellyAccentTeal)
                            )
                        }
                    }
                }
            }

            // Telemetry HUD: Heart Rate + Inhale/Exhale phase durations + Pace status
            BellyGraphTelemetryBar(
                heartRate = heartRateEstimate,
                phaseTiming = phaseTiming,
                tagPrefix = "meditation_graph"
            )

            // Real-time gyro waveform canvas with upper/lower turnaround bands & vivid expected guide curve
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0B0F17))
                    .border(1.dp, Color(0xFF1F2633), RoundedCornerShape(12.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("meditation_gyro_waveform_canvas")
                ) {
                    val w = size.width
                    val h = size.height
                    val vSpan = (viewMax - viewMin).coerceAtLeast(0.25f)
                    fun yOf(deg: Float): Float =
                        (h * (1f - (deg - viewMin) / vSpan)).coerceIn(8f, h - 8f)

                    for (g in 1..3) {
                        val gy = h * (g / 4f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f
                        )
                    }

                    reversalSummary.upperExcursionDeg?.let { uDeg ->
                        val yu = yOf(uDeg)
                        drawLine(
                            color = BellyAccentInhaleTurn.copy(alpha = 0.90f),
                            start = Offset(0f, yu),
                            end = Offset(w, yu),
                            strokeWidth = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                        )
                    }
                    reversalSummary.lowerExcursionDeg?.let { lDeg ->
                        val yl = yOf(lDeg)
                        drawLine(
                            color = BellyAccentExhaleTurn.copy(alpha = 0.90f),
                            start = Offset(0f, yl),
                            end = Offset(w, yl),
                            strokeWidth = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 5f), 0f)
                        )
                    }

                    val windowMsFloat = windowMsLong.toFloat()
                    fun xOfTs(ts: Long): Float =
                        (((ts - plotStartTs).toFloat() / windowMsFloat).coerceIn(0f, 1f)) * w

                    if (showExpectedTrajectory && expectedWave.size >= 2) {
                        val expectedPath = Path()
                        expectedWave.forEachIndexed { idx, pt ->
                            val x = xOfTs(pt.timestampMs)
                            val y = yOf(pt.deg)
                            if (idx == 0) expectedPath.moveTo(x, y) else expectedPath.lineTo(x, y)
                        }
                        drawPath(
                            path = expectedPath,
                            color = BellyAccentExpected.copy(alpha = 0.24f),
                            style = Stroke(width = 6.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = expectedPath,
                            color = BellyAccentExpected.copy(alpha = 0.88f),
                            style = Stroke(
                                width = 2.8f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                            )
                        )
                    }

                    if (visibleWave.size >= 2) {
                        val path = Path()
                        visibleWave.forEachIndexed { idx, sample ->
                            val x = xOfTs(sample.timestampMs)
                            val y = yOf(sample.deg)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = selectedGuide.color,
                            style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        reversalSummary.points.forEach { pt ->
                            val px = xOfTs(pt.timestampMs)
                            val py = yOf(pt.deg)
                            val ptColor = if (pt.kind == BellyReversalKind.INHALE_PEAK) {
                                BellyAccentInhaleTurn
                            } else {
                                BellyAccentExhaleTurn
                            }
                            drawCircle(color = ptColor.copy(alpha = 0.30f), radius = 7.5f, center = Offset(px, py))
                            drawCircle(color = ptColor, radius = 4.2f, center = Offset(px, py))
                        }
                    } else {
                        val yLive = yOf(liveDisplacementDeg)
                        drawLine(
                            color = selectedGuide.color.copy(alpha = 0.45f),
                            start = Offset(0f, yLive),
                            end = Offset(w - 14f, yLive),
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                        drawCircle(color = selectedGuide.color, radius = 5.5f, center = Offset(w - 14f, yLive))
                    }
                }

                if (showExpectedTrajectory) {
                    Text(
                        text = "┄ ориентир",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = BellyAccentExpected.copy(alpha = 0.92f)
                        ),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("meditation_graph_expected_hint")
                    )
                }

                if (reversalSummary.upperExcursionDeg != null || reversalSummary.lowerExcursionDeg != null) {
                    val upTxt = reversalSummary.upperExcursionDeg?.let { String.format(Locale.US, "↑ %+.1f°", it) } ?: "↑ —"
                    val dnTxt = reversalSummary.lowerExcursionDeg?.let { String.format(Locale.US, "↓ %+.1f°", it) } ?: "↓ —"
                    Text(
                        text = "Разворот: $upTxt • $dnTxt",
                        style = TextStyle(
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = BellyAccentInhaleTurn
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                } else if (sensorSource == BellySensorSource.UNAVAILABLE) {
                    Text(
                        text = "Ожидание гироскопа",
                        style = TextStyle(fontSize = 9.sp, color = Color(0xFF8C96A8)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Ось X: ${xWindowSec}с",
                    style = TextStyle(
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = BellyAccentTeal.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Compact bottom controls: X-axis -1s/+1s + Expected Trajectory On/Off
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF121722),
                    border = BorderStroke(1.dp, Color(0xFF283244)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1A2232),
                            border = BorderStroke(1.dp, Color(0xFF334059)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { adjustWindow(-1) }
                                .testTag("meditation_graph_x_minus")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text("− 1с", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        }

                        Text(
                            text = "${xWindowSec} с",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = BellyAccentTeal
                            ),
                            modifier = Modifier.testTag("meditation_graph_x_value")
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1A2232),
                            border = BorderStroke(1.dp, Color(0xFF334059)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { adjustWindow(+1) }
                                .testTag("meditation_graph_x_plus")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text("+ 1с", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.16f) else Color(0xFF121722),
                    border = BorderStroke(
                        1.dp,
                        if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.72f) else Color(0xFF2E3545)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { toggleExpected() }
                        .testTag("meditation_graph_toggle_expected_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF60697A))
                        )
                        Text(
                            text = if (showExpectedTrajectory) "Ориентир ВКЛ" else "Ориентир ВЫКЛ",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showExpectedTrajectory) Color.White else Color(0xFF8C94A4)
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val fsView = LocalView.current
            DisposableEffect(fsView, keepScreenOnEnabled) {
                val dlgWindow = (fsView.parent as? DialogWindowProvider)?.window
                fsView.keepScreenOn = keepScreenOnEnabled
                if (keepScreenOnEnabled) {
                    dlgWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    dlgWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {
                    fsView.keepScreenOn = false
                    dlgWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            BackHandler(enabled = true) { isFullscreen = false }

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05080F))
                    .testTag("meditation_graph_fullscreen_overlay"),
                color = Color(0xFF05080F)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "График дыхания • ${bellyGuideDisplayLabel(selectedGuide)}",
                                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Угол %+.2f° • Цель: вдох %.1fс / выдох %.1fс",
                                    liveDisplacementDeg,
                                    targetInhaleSec,
                                    targetExhaleSec
                                ),
                                style = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = BellyAccentTeal),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { isFullscreen = false },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color(0xFF161E2C))
                                .testTag("meditation_graph_fullscreen_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FullscreenExit,
                                contentDescription = "Свернуть график",
                                tint = Color.White
                            )
                        }
                    }

                    BellyGraphTelemetryBar(
                        heartRate = heartRateEstimate,
                        phaseTiming = phaseTiming,
                        tagPrefix = "meditation_graph_fs"
                    )

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF070C15))
                            .border(1.5.dp, Color(0xFF1E2839), RoundedCornerShape(20.dp))
                    ) {
                        val density = LocalDensity.current
                        val canvasH = with(density) { maxHeight.toPx().coerceAtLeast(160f) }
                        val vSpan = (viewMax - viewMin).coerceAtLeast(0.25f)
                        val edgePadPx = with(density) { 18.dp.toPx() }
                        val usableH = (canvasH - edgePadPx * 2f).coerceAtLeast(60f)
                        fun yPxOf(deg: Float): Float {
                            val frac = ((deg - viewMin) / vSpan).coerceIn(0f, 1f)
                            return (edgePadPx + usableH * (1f - frac)).coerceIn(edgePadPx, canvasH - edgePadPx)
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val plotTop = edgePadPx
                            val plotBottom = h - edgePadPx
                            val plotH = (plotBottom - plotTop).coerceAtLeast(40f)
                            for (g in 1..4) {
                                val gy = plotTop + plotH * (g / 5f)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.05f),
                                    start = Offset(0f, gy),
                                    end = Offset(w, gy),
                                    strokeWidth = 1f
                                )
                            }
                            reversalSummary.upperExcursionDeg?.let { uDeg ->
                                val yu = yPxOf(uDeg)
                                drawLine(
                                    color = BellyAccentInhaleTurn.copy(alpha = 0.92f),
                                    start = Offset(0f, yu),
                                    end = Offset(w, yu),
                                    strokeWidth = 2.8f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                                )
                            }
                            reversalSummary.lowerExcursionDeg?.let { lDeg ->
                                val yl = yPxOf(lDeg)
                                drawLine(
                                    color = BellyAccentExhaleTurn.copy(alpha = 0.92f),
                                    start = Offset(0f, yl),
                                    end = Offset(w, yl),
                                    strokeWidth = 2.8f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                                )
                            }

                            val windowMsFloat = windowMsLong.toFloat()
                            fun xOfTs(ts: Long): Float =
                                (((ts - plotStartTs).toFloat() / windowMsFloat).coerceIn(0f, 1f)) * w

                            if (showExpectedTrajectory && expectedWave.size >= 2) {
                                val expectedPath = Path()
                                expectedWave.forEachIndexed { idx, pt ->
                                    val x = xOfTs(pt.timestampMs)
                                    val y = yPxOf(pt.deg)
                                    if (idx == 0) expectedPath.moveTo(x, y) else expectedPath.lineTo(x, y)
                                }
                                drawPath(
                                    path = expectedPath,
                                    color = BellyAccentExpected.copy(alpha = 0.24f),
                                    style = Stroke(width = 7.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = expectedPath,
                                    color = BellyAccentExpected.copy(alpha = 0.90f),
                                    style = Stroke(
                                        width = 3.4f,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 7f), 0f)
                                    )
                                )
                            }

                            if (visibleWave.size >= 2) {
                                val linePath = Path()
                                var lastX = 0f
                                var lastY = plotBottom
                                visibleWave.forEachIndexed { idx, s ->
                                    val x = xOfTs(s.timestampMs)
                                    val y = yPxOf(s.deg)
                                    if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                                    lastX = x
                                    lastY = y
                                }
                                drawPath(
                                    path = linePath,
                                    color = selectedGuide.color,
                                    style = Stroke(width = 5.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                reversalSummary.points.forEach { pt ->
                                    val px = xOfTs(pt.timestampMs)
                                    val py = yPxOf(pt.deg)
                                    val ptColor = if (pt.kind == BellyReversalKind.INHALE_PEAK) BellyAccentInhaleTurn else BellyAccentExhaleTurn
                                    drawCircle(color = ptColor.copy(alpha = 0.30f), radius = 12f, center = Offset(px, py))
                                    drawCircle(color = ptColor, radius = 6.5f, center = Offset(px, py))
                                }
                                drawCircle(color = Color.White, radius = 7f, center = Offset(lastX, lastY))
                            }
                        }

                        if (showExpectedTrajectory) {
                            Text(
                                text = "┄ ориентир",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = BellyAccentExpected
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpaceCardBg,
                            border = BorderStroke(1.dp, Color(0xFF252D3D)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF1A2232),
                                    border = BorderStroke(1.dp, Color(0xFF334059)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { adjustWindow(-1) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text("− 1с", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White))
                                    }
                                }
                                Text(
                                    text = "Ось X: ${xWindowSec} с",
                                    style = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = BellyAccentTeal)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF1A2232),
                                    border = BorderStroke(1.dp, Color(0xFF334059)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { adjustWindow(+1) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Text("+ 1с", style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White))
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showExpectedTrajectory) BellyAccentExpected.copy(alpha = 0.16f) else Color(0xFF141923),
                            border = BorderStroke(1.dp, if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF30384A)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { toggleExpected() }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(
                                    text = "Ориентир",
                                    style = TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (showExpectedTrajectory) BellyAccentExpected else Color(0xFF8C94A4)
                                    )
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                showFullscreenControls = !showFullscreenControls
                                prefs.edit().putBoolean("belly_fs_controls_visible", showFullscreenControls).apply()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (showFullscreenControls) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                contentDescription = if (showFullscreenControls) "Скрыть кнопки" else "Показать кнопки",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showFullscreenControls,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { recenterZero() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BellyAccentSky.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BellyAccentSky),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Установить 0° здесь", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("0° здесь", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { invertPolarity(manual = true) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (polarityInverted) BellyAccentGold.copy(alpha = 0.85f) else Color(0xFF394356)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (polarityInverted) BellyAccentGold.copy(alpha = 0.14f) else Color.Transparent,
                                    contentColor = if (polarityInverted) BellyAccentGold else Color(0xFFD0D4DE)
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .testTag("meditation_graph_fs_invert_btn")
                            ) {
                                Icon(Icons.Default.SwapVert, contentDescription = "Инверсия оси графика", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (polarityInverted) "Инверт ✓" else "Инверсия",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Button(
                                onClick = { isFullscreen = false },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BellyAccentTeal, contentColor = Color(0xFF061311)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Text("К медитации", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class StopwatchPulseState(
    val bpm: Int? = null,
    val lastBeatTimestampMs: Long = 0L,
    val beatCount: Long = 0L
)

@Composable
internal fun PulsingHeartIcon(
    bpm: Int?,
    lastBeatTimestampMs: Long = 0L,
    beatCount: Long = 0L,
    tint: Color,
    iconSize: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember { Animatable(1f) }
    val latestBpm by rememberUpdatedState(bpm)
    val latestBeatCount by rememberUpdatedState(beatCount)
    val latestBeatTimestampMs by rememberUpdatedState(lastBeatTimestampMs)
    val active = bpm != null

    LaunchedEffect(active) {
        if (!active) {
            scaleAnim.animateTo(1f, animationSpec = tween(durationMillis = 140))
            return@LaunchedEffect
        }

        var consumedBeatCount = latestBeatCount
        var lastConsumedBeatTsMs = latestBeatTimestampMs
        var lastVisualBeatMs = 0L
        var lastLiveBeatAtMs = if (consumedBeatCount > 0L) System.currentTimeMillis() else 0L

        while (isActive) {
            val currentBpm = latestBpm ?: break
            val safeBpm = currentBpm.coerceIn(40, 160)
            val periodMs = (60_000L / safeBpm).coerceIn(375L, 1500L)
            val minRefractoryMs = (periodMs * 0.56f).toLong().coerceAtLeast(320L)

            if (lastVisualBeatMs > 0L) {
                while (isActive) {
                    val now = System.currentTimeMillis()
                    val incomingBeats = latestBeatCount
                    val incomingBeatTs = latestBeatTimestampMs
                    if (incomingBeats > consumedBeatCount || incomingBeatTs > lastConsumedBeatTsMs) {
                        consumedBeatCount = incomingBeats
                        lastConsumedBeatTsMs = incomingBeatTs
                        lastLiveBeatAtMs = now
                        if ((now - lastVisualBeatMs) >= minRefractoryMs) {
                            break
                        }
                    }
                    val hasRecentLiveBeats = lastLiveBeatAtMs > 0L && (now - lastLiveBeatAtMs) <= (periodMs * 2.2f).toLong()
                    val fallbackMultiplier = if (hasRecentLiveBeats) 1.25f else 1.0f
                    val nextFallbackMs = lastVisualBeatMs + (periodMs * fallbackMultiplier).toLong()
                    if (now >= nextFallbackMs) {
                        break
                    }
                    delay(40L)
                }
            }

            val activeBpm = (latestBpm ?: break).coerceIn(40, 160)
            val activePeriodMs = (60_000L / activeBpm).coerceIn(375L, 1500L)
            val timeScale = (activePeriodMs / 460f).coerceIn(0.62f, 1.0f)
            lastVisualBeatMs = System.currentTimeMillis()

            // Physiological double-phase "lub-dub" cardiac contraction curve
            scaleAnim.animateTo(
                targetValue = 1.28f,
                animationSpec = tween(
                    durationMillis = (65f * timeScale).roundToInt().coerceAtLeast(35),
                    easing = FastOutLinearInEasing
                )
            )
            scaleAnim.animateTo(
                targetValue = 0.96f,
                animationSpec = tween(
                    durationMillis = (85f * timeScale).roundToInt().coerceAtLeast(45),
                    easing = FastOutSlowInEasing
                )
            )
            scaleAnim.animateTo(
                targetValue = 1.14f,
                animationSpec = tween(
                    durationMillis = (65f * timeScale).roundToInt().coerceAtLeast(35),
                    easing = FastOutSlowInEasing
                )
            )
            scaleAnim.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(
                    durationMillis = (115f * timeScale).roundToInt().coerceAtLeast(55),
                    easing = LinearOutSlowInEasing
                )
            )
        }
    }

    Icon(
        imageVector = Icons.Default.Favorite,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(iconSize)
            .graphicsLayer {
                val s = scaleAnim.value
                scaleX = s
                scaleY = s
            }
    )
}

@Composable
internal fun rememberIsLifecycleStarted(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isStarted by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        isStarted = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> isStarted = true
                Lifecycle.Event.ON_STOP -> isStarted = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    return isStarted
}

@Composable
internal fun rememberStopwatchVerifiedHeartRateState(enabled: Boolean = true): StopwatchPulseState {
    val context = LocalContext.current
    val isLifecycleStarted = rememberIsLifecycleStarted()
    val isActivelyReading = enabled && isLifecycleStarted
    val tracker = remember { BellyHeartRateTracker() }
    val gate = remember { StopwatchPulseGate() }
    var pulseState by remember { mutableStateOf(StopwatchPulseState()) }
    var hasGyro by remember { mutableStateOf(false) }

    DisposableEffect(context, isActivelyReading) {
        if (!isActivelyReading) {
            hasGyro = false
            tracker.reset()
            gate.reset()
            pulseState = StopwatchPulseState()
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        hasGyro = gyroSensor != null

        var prevTsNs = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null || event.sensor.type != Sensor.TYPE_GYROSCOPE) return
                val ts = event.timestamp
                val dtSec = if (prevTsNs > 0L) ((ts - prevTsNs) * 1e-9f).coerceIn(0.001f, 0.1f) else 0.025f
                prevTsNs = ts
                val gx = event.values.getOrElse(0) { 0f }
                val gy = event.values.getOrElse(1) { 0f }
                val gz = event.values.getOrElse(2) { 0f }
                tracker.feed(
                    timestampMs = System.currentTimeMillis(),
                    gxRadPerSec = gx,
                    gyRadPerSec = gy,
                    gzRadPerSec = gz,
                    dtSec = dtSec
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensorManager != null && gyroSensor != null) {
            sensorManager.registerListener(listener, gyroSensor, 25_000, 100_000)
        }
        onDispose {
            try {
                sensorManager?.unregisterListener(listener)
            } catch (_: Exception) {}
            tracker.reset()
            gate.reset()
            pulseState = StopwatchPulseState()
        }
    }

    LaunchedEffect(hasGyro, isActivelyReading) {
        if (!isActivelyReading || !hasGyro) {
            pulseState = StopwatchPulseState()
            return@LaunchedEffect
        }
        var ticksSinceEstimate = 3
        while (true) {
            delay(250L)
            ticksSinceEstimate++
            val activeBpm = if (ticksSinceEstimate >= 4) {
                ticksSinceEstimate = 0
                val est = tracker.estimateStrictPulse(System.currentTimeMillis())
                gate.update(est)
            } else {
                gate.confirmedBpm
            }
            if (activeBpm != null) {
                val beatTs = tracker.lastBeatTimestampMs
                val beats = tracker.beatCount
                if (pulseState.bpm != activeBpm || pulseState.beatCount != beats || pulseState.lastBeatTimestampMs != beatTs) {
                    pulseState = StopwatchPulseState(
                        bpm = activeBpm,
                        lastBeatTimestampMs = beatTs,
                        beatCount = beats
                    )
                }
            } else if (pulseState.bpm != null) {
                pulseState = StopwatchPulseState()
            }
        }
    }

    return pulseState
}

@Composable
internal fun rememberStopwatchVerifiedHeartRateBpm(): Int? =
    rememberStopwatchVerifiedHeartRateState().bpm

@Composable
internal fun CenteredWithFloatingTopSlot(
    topContent: @Composable () -> Unit,
    gap: Dp = 6.dp,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit
) {
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    Layout(
        modifier = modifier,
        content = {
            Box(contentAlignment = Alignment.Center) { topContent() }
            Box(contentAlignment = Alignment.Center) { centerContent() }
        }
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val topPlaceable = measurables[0].measure(looseConstraints)
        val centerPlaceable = measurables[1].measure(looseConstraints)
        val layoutWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else maxOf(topPlaceable.width, centerPlaceable.width)
        val layoutHeight = if (constraints.hasBoundedHeight) {
            constraints.maxHeight
        } else {
            centerPlaceable.height + (topPlaceable.height + gapPx) * 2
        }
        layout(layoutWidth, layoutHeight) {
            val centerX = (layoutWidth - centerPlaceable.width) / 2
            val centerY = (layoutHeight - centerPlaceable.height) / 2
            centerPlaceable.placeRelative(centerX, centerY)

            val topX = (layoutWidth - topPlaceable.width) / 2
            val topY = (centerY - gapPx - topPlaceable.height).coerceAtLeast(0)
            topPlaceable.placeRelative(topX, topY)
        }
    }
}

@Composable
internal fun StopwatchHeartRateBadge(
    bpm: Int?,
    compact: Boolean = false,
    lastBeatTimestampMs: Long = 0L,
    beatCount: Long = 0L,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = bpm != null,
        enter = fadeIn(animationSpec = tween(durationMillis = 220)),
        exit = fadeOut(animationSpec = tween(durationMillis = 220)),
        modifier = modifier
    ) {
        val safeBpm = bpm ?: return@AnimatedVisibility

        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A1016),
            border = BorderStroke(1.dp, BellyAccentCoral.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("stopwatch_heart_rate_badge")
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (compact) 9.dp else 12.dp,
                    vertical = if (compact) 3.dp else 5.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                PulsingHeartIcon(
                    bpm = safeBpm,
                    lastBeatTimestampMs = lastBeatTimestampMs,
                    beatCount = beatCount,
                    tint = BellyAccentCoral,
                    iconSize = if (compact) 13.dp else 15.dp,
                    contentDescription = "Пульс",
                    modifier = Modifier.testTag("stopwatch_hr_heart_icon")
                )
                Text(
                    text = "$safeBpm",
                    style = TextStyle(
                        fontSize = if (compact) 12.sp else 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD8DF)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
internal fun PipBellyBreathingScreen(
    visibleWave: List<BellyWaveSample>,
    reversalSummary: BellyReversalSummary,
    expectedWave: List<BellyExpectedWavePoint>,
    showExpectedTrajectory: Boolean,
    viewMin: Float,
    viewMax: Float,
    plotStartTs: Long,
    windowMsLong: Long,
    guideTint: Color,
    heartRateEstimate: BellyHeartRateEstimate,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F17))
            .testTag("pip_belly_container")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pip_belly_waveform_canvas")
        ) {
            val w = size.width
            val h = size.height
            val vSpan = (viewMax - viewMin).coerceAtLeast(0.25f)
            val padY = (h * 0.12f).coerceIn(6f, 24f)
            val usableH = (h - padY * 2f).coerceAtLeast(12f)
            fun yOf(deg: Float): Float =
                (padY + usableH * (1f - (deg - viewMin) / vSpan)).coerceIn(6f, h - 6f)

            for (g in 1..3) {
                val gy = h * (g / 4f)
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f
                )
            }

            reversalSummary.upperExcursionDeg?.let { uDeg ->
                val yu = yOf(uDeg)
                drawLine(
                    color = BellyAccentInhaleTurn.copy(alpha = 0.72f),
                    start = Offset(0f, yu),
                    end = Offset(w, yu),
                    strokeWidth = 1.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f)
                )
            }
            reversalSummary.lowerExcursionDeg?.let { lDeg ->
                val yl = yOf(lDeg)
                drawLine(
                    color = BellyAccentExhaleTurn.copy(alpha = 0.72f),
                    start = Offset(0f, yl),
                    end = Offset(w, yl),
                    strokeWidth = 1.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f)
                )
            }

            val windowMsFloat = windowMsLong.coerceAtLeast(1_000L).toFloat()
            fun xOfTs(ts: Long): Float =
                (((ts - plotStartTs).toFloat() / windowMsFloat).coerceIn(0f, 1f)) * w

            if (showExpectedTrajectory && expectedWave.size >= 2) {
                val expectedPath = Path()
                expectedWave.forEachIndexed { idx, pt ->
                    val x = xOfTs(pt.timestampMs)
                    val y = yOf(pt.deg)
                    if (idx == 0) expectedPath.moveTo(x, y) else expectedPath.lineTo(x, y)
                }
                drawPath(
                    path = expectedPath,
                    color = BellyAccentExpected.copy(alpha = 0.18f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = expectedPath,
                    color = BellyAccentExpected.copy(alpha = 0.68f),
                    style = Stroke(
                        width = 2.0f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 5f), 0f)
                    )
                )
            }

            if (visibleWave.size >= 2) {
                val linePath = Path()
                val fillPath = Path()
                var firstX = 0f
                var lastX = 0f
                var lastY = h * 0.5f
                visibleWave.forEachIndexed { idx, sample ->
                    val x = xOfTs(sample.timestampMs)
                    val y = yOf(sample.deg)
                    if (idx == 0) {
                        firstX = x
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    lastX = x
                    lastY = y
                }
                fillPath.lineTo(lastX, h)
                fillPath.lineTo(firstX, h)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(guideTint.copy(alpha = 0.22f), Color.Transparent),
                        startY = 0f,
                        endY = h
                    )
                )
                drawPath(
                    path = linePath,
                    color = guideTint,
                    style = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                reversalSummary.points.forEach { pt ->
                    val px = xOfTs(pt.timestampMs)
                    val py = yOf(pt.deg)
                    val ptColor = if (pt.kind == BellyReversalKind.INHALE_PEAK) {
                        BellyAccentInhaleTurn
                    } else {
                        BellyAccentExhaleTurn
                    }
                    drawCircle(color = ptColor.copy(alpha = 0.28f), radius = 5.5f, center = Offset(px, py))
                    drawCircle(color = ptColor, radius = 3.0f, center = Offset(px, py))
                }

                drawCircle(color = guideTint.copy(alpha = 0.35f), radius = 7.5f, center = Offset(lastX, lastY))
                drawCircle(color = Color.White, radius = 3.6f, center = Offset(lastX, lastY))
            }
        }

        if (heartRateEstimate.hasEnoughData && heartRateEstimate.bpm != null) {
            StopwatchHeartRateBadge(
                bpm = heartRateEstimate.bpm,
                compact = true,
                lastBeatTimestampMs = heartRateEstimate.lastBeatTimestampMs,
                beatCount = heartRateEstimate.beatCount,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .testTag("pip_belly_hr_badge")
            )
        }
    }
}




