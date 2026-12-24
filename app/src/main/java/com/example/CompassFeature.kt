package com.example

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal fun normalizeAzimuthDeg(deg: Float): Float {
    val mod = deg % 360f
    return if (mod < 0f) mod + 360f else mod
}

internal fun smoothAzimuthDeg(currentDeg: Float, targetDeg: Float, alpha: Float = 0.22f): Float {
    val current = normalizeAzimuthDeg(currentDeg)
    val target = normalizeAzimuthDeg(targetDeg)
    var diff = target - current
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return normalizeAzimuthDeg(current + diff * alpha.coerceIn(0.01f, 1f))
}

internal fun azimuthToRussianCardinal(deg: Float): String {
    val normalized = normalizeAzimuthDeg(deg)
    return when (((normalized + 22.5f) / 45f).toInt() % 8) {
        0 -> "С"
        1 -> "СВ"
        2 -> "В"
        3 -> "ЮВ"
        4 -> "Ю"
        5 -> "ЮЗ"
        6 -> "З"
        else -> "СЗ"
    }
}

internal fun azimuthToRussianFullCardinal(deg: Float): String {
    val normalized = normalizeAzimuthDeg(deg)
    return when (((normalized + 22.5f) / 45f).toInt() % 8) {
        0 -> "Север"
        1 -> "Северо-восток"
        2 -> "Восток"
        3 -> "Юго-восток"
        4 -> "Юг"
        5 -> "Юго-запад"
        6 -> "Запад"
        else -> "Северо-запад"
    }
}

internal fun formatCompassAccuracy(sensorStatus: Int): Pair<String, Boolean> {
    return when (sensorStatus) {
        3 -> "Высокая" to false // SENSOR_STATUS_ACCURACY_HIGH
        2 -> "Средняя" to false // SENSOR_STATUS_ACCURACY_MEDIUM
        1 -> "Низкая (сделайте ∞)" to true // SENSOR_STATUS_ACCURACY_LOW
        else -> "Калибровка..." to true // SENSOR_STATUS_UNRELIABLE / NO_CONTACT
    }
}

internal data class CompassReading(
    val azimuthDeg: Float,
    val accuracy: Int,
    val fieldMicroTesla: Float?,
    val isSensorAvailable: Boolean
)

@Composable
private fun rememberCompassReading(active: Boolean): CompassReading {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var fieldUt by remember { mutableStateOf<Float?>(null) }
    var hasSample by remember { mutableStateOf(false) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context, active) {
        if (!active) {
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val canComputeAzimuth = rotationSensor != null || (accelSensor != null && magSensor != null)
        if (sensorManager == null || !canComputeAzimuth) {
            sensorAvailable = false
            return@DisposableEffect onDispose {}
        }
        sensorAvailable = true

        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val lastAccel = FloatArray(3)
        val lastMag = FloatArray(3)
        var hasAccel = false
        var hasMag = false

        fun updateAzimuthFromMatrix() {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            val ok = SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
            val targetMatrix = if (ok) remappedMatrix else rotationMatrix
            SensorManager.getOrientation(targetMatrix, orientationAngles)
            val rawDeg = normalizeAzimuthDeg(Math.toDegrees(orientationAngles[0].toDouble()).toFloat())
            azimuthDeg = if (!hasSample) {
                hasSample = true
                rawDeg
            } else {
                smoothAzimuthDeg(azimuthDeg, rawDeg, alpha = 0.22f)
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        updateAzimuthFromMatrix()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccel, 0, 3)
                        hasAccel = true
                        if (rotationSensor == null && hasMag) {
                            if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                                updateAzimuthFromMatrix()
                            }
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        fieldUt = sqrt(x * x + y * y + z * z)
                        System.arraycopy(event.values, 0, lastMag, 0, 3)
                        hasMag = true
                        if (rotationSensor == null && hasAccel) {
                            if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag)) {
                                updateAzimuthFromMatrix()
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, newAccuracy: Int) {
                if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    accuracy = newAccuracy
                }
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }
        magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return CompassReading(
        azimuthDeg = azimuthDeg,
        accuracy = accuracy,
        fieldMicroTesla = fieldUt,
        isSensorAvailable = sensorAvailable
    )
}

@Composable
internal fun ChronosCompassDialog(
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val reading = rememberCompassReading(active = true)

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070709))
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .testTag("compass_fullscreen_screen")
        ) {
            val screenW = maxWidth
            val screenH = maxHeight
            val isWide = screenW >= 600.dp && screenW > screenH
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = Color(0xFF00FFCC),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "КОМПАС",
                            color = Color(0xFF00FFCC),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.5.sp
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("compass_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть компас",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!reading.isSensorAvailable) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1C1414))
                                .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "На этом устройстве не найден магнитный датчик (компас).",
                                color = Color(0xFFFF8A80),
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (isWide) {
                    // Landscape tablet / wide layout: dial on left, telemetry on right
                    val dialDp = minOf(screenH * 0.78f, screenW * 0.46f, 400.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompassDial(
                            azimuthDeg = reading.azimuthDeg,
                            modifier = Modifier
                                .size(dialDp)
                                .aspectRatio(1f)
                        )
                        CompassTelemetryPanel(
                            reading = reading,
                            modifier = Modifier.widthIn(max = 320.dp)
                        )
                    }
                } else {
                    // Portrait phone layout
                    val dialDp = minOf(screenW * 0.86f, screenH * 0.52f, 360.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CompassDial(
                            azimuthDeg = reading.azimuthDeg,
                            modifier = Modifier
                                .size(dialDp)
                                .aspectRatio(1f)
                        )
                        CompassTelemetryPanel(
                            reading = reading,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassTelemetryPanel(
    reading: CompassReading,
    modifier: Modifier = Modifier
) {
    val azimuthInt = reading.azimuthDeg.roundToInt() % 360
    val cardinalShort = azimuthToRussianCardinal(reading.azimuthDeg)
    val cardinalFull = azimuthToRussianFullCardinal(reading.azimuthDeg)
    val (accuracyLabel, needsCalibration) = formatCompassAccuracy(reading.accuracy)
    val highMagneticInterference = (reading.fieldMicroTesla ?: 0f) > 65f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${azimuthInt}°",
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = cardinalShort,
                color = when (cardinalShort) {
                    "С" -> Color(0xFFFF5252)
                    "Ю" -> Color(0xFF4FC3F7)
                    else -> Color(0xFF00FFCC)
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Text(
            text = cardinalFull,
            color = Color(0xFFCACDD4),
            fontSize = 16.sp
        )

        // Quick legend for North / South
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color(0xFF231315),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "С — Север",
                    color = Color(0xFFFF5252),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                )
            }
            Surface(
                color = Color(0xFF101D26),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF4FC3F7).copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Ю — Юг",
                    color = Color(0xFF4FC3F7),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (needsCalibration) Color(0xFF2B2212) else Color(0xFF131317),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (needsCalibration) Color(0xFFFFD54F).copy(alpha = 0.55f) else Color(0xFF232530)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Точность: $accuracyLabel",
                    color = if (needsCalibration) Color(0xFFFFD54F) else Color(0xFFCACDD4),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
            }
            Surface(
                color = if (highMagneticInterference) Color(0xFF2B1C12) else Color(0xFF131317),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (highMagneticInterference) Color(0xFFFFAB40).copy(alpha = 0.6f) else Color(0xFF232530)
                ),
                modifier = Modifier.weight(1f)
            ) {
                val fieldStr = reading.fieldMicroTesla?.let { "${it.roundToInt()} мкТл" } ?: "—"
                Text(
                    text = if (highMagneticInterference) "Поле: $fieldStr (!)" else "Поле: $fieldStr",
                    color = if (highMagneticInterference) Color(0xFFFFAB40) else Color(0xFFCACDD4),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
            }
        }

        if (highMagneticInterference) {
            Text(
                text = "Рядом магнит или колонка — отойдите подальше для точного направления.",
                color = Color(0xFFFFAB40),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CompassDial(
    azimuthDeg: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }
    val degreePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            color = Color(0xFF7B7F8C).toArgb()
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f
        val outerR = radius * 0.94f
        val tickOuterR = outerR * 0.93f

        // Base dark instrument dial
        drawCircle(
            color = Color(0xFF0B0C10),
            radius = outerR,
            center = center
        )
        drawCircle(
            color = Color(0xFF232530),
            radius = outerR,
            center = center,
            style = Stroke(width = radius * 0.022f)
        )
        drawCircle(
            color = Color(0xFF1A1C24),
            radius = outerR * 0.62f,
            center = center,
            style = Stroke(width = radius * 0.01f)
        )

        // Subtle crosshair
        val crossLen = outerR * 0.14f
        drawLine(
            color = Color(0xFF2E3140),
            start = Offset(center.x - crossLen, center.y),
            end = Offset(center.x + crossLen, center.y),
            strokeWidth = 2f
        )
        drawLine(
            color = Color(0xFF2E3140),
            start = Offset(center.x, center.y - crossLen),
            end = Offset(center.x, center.y + crossLen),
            strokeWidth = 2f
        )

        // Rotating rose (turns opposite to device heading so С always points toward magnetic North)
        rotate(degrees = -azimuthDeg, pivot = center) {
            for (deg in 0 until 360 step 5) {
                val isCardinal = deg % 90 == 0
                val isMajor = deg % 30 == 0
                val isMedium = deg % 15 == 0
                val len = when {
                    isCardinal -> outerR * 0.11f
                    isMajor -> outerR * 0.085f
                    isMedium -> outerR * 0.06f
                    else -> outerR * 0.036f
                }
                val rad = (deg - 90.0) * PI / 180.0
                val start = Offset(
                    x = center.x + ((tickOuterR - len) * cos(rad)).toFloat(),
                    y = center.y + ((tickOuterR - len) * sin(rad)).toFloat()
                )
                val end = Offset(
                    x = center.x + (tickOuterR * cos(rad)).toFloat(),
                    y = center.y + (tickOuterR * sin(rad)).toFloat()
                )
                val tickColor = when (deg) {
                    0 -> Color(0xFFFF5252)
                    180 -> Color(0xFF4FC3F7)
                    90, 270 -> Color(0xFF00FFCC)
                    else -> if (isMajor) Color(0xFF9EA2AF) else Color(0xFF3E414E)
                }
                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = if (isCardinal) radius * 0.025f else if (isMajor) radius * 0.014f else radius * 0.008f,
                    cap = StrokeCap.Round
                )
            }

            // Cardinal letters: С (North), В (East), Ю (South), З (West)
            val cardinals = listOf(
                0 to ("С" to Color(0xFFFF5252)),
                90 to ("В" to Color(0xFFECEFF4)),
                180 to ("Ю" to Color(0xFF4FC3F7)),
                270 to ("З" to Color(0xFFECEFF4))
            )
            labelPaint.textSize = outerR * 0.19f
            val labelR = outerR * 0.69f
            for ((deg, spec) in cardinals) {
                val (text, color) = spec
                val rad = (deg - 90.0) * PI / 180.0
                val lx = center.x + (labelR * cos(rad)).toFloat()
                val ly = center.y + (labelR * sin(rad)).toFloat() - (labelPaint.descent() + labelPaint.ascent()) / 2f
                labelPaint.color = color.toArgb()
                drawContext.canvas.nativeCanvas.drawText(text, lx, ly, labelPaint)
            }

            // Intermediate degree markers (30, 60, 120, 150, ...)
            degreePaint.textSize = outerR * 0.088f
            val degR = outerR * 0.72f
            for (deg in 0 until 360 step 30) {
                if (deg % 90 == 0) continue
                val rad = (deg - 90.0) * PI / 180.0
                val dx = center.x + (degR * cos(rad)).toFloat()
                val dy = center.y + (degR * sin(rad)).toFloat() - (degreePaint.descent() + degreePaint.ascent()) / 2f
                drawContext.canvas.nativeCanvas.drawText("$deg", dx, dy, degreePaint)
            }

            // Crisp North/South compass needle
            val needleLen = outerR * 0.49f
            val needleHalfW = outerR * 0.075f
            val northPath = Path().apply {
                moveTo(center.x, center.y - needleLen)
                lineTo(center.x - needleHalfW, center.y)
                lineTo(center.x + needleHalfW, center.y)
                close()
            }
            val southPath = Path().apply {
                moveTo(center.x, center.y + needleLen)
                lineTo(center.x - needleHalfW, center.y)
                lineTo(center.x + needleHalfW, center.y)
                close()
            }
            drawPath(northPath, color = Color(0xFFFF5252))
            drawPath(southPath, color = Color(0xFF4FC3F7))
        }

        // Fixed top lubber triangle indicating where the top of the device points
        val markerTipY = center.y - outerR * 0.91f
        val markerBaseY = center.y - outerR * 1.03f
        val markerHalfW = radius * 0.055f
        val lubberPath = Path().apply {
            moveTo(center.x, markerTipY)
            lineTo(center.x - markerHalfW, markerBaseY)
            lineTo(center.x + markerHalfW, markerBaseY)
            close()
        }
        drawPath(lubberPath, color = Color(0xFF00FFCC))

        // Center pivot cap
        drawCircle(color = Color(0xFF0B0C10), radius = radius * 0.055f, center = center)
        drawCircle(color = Color(0xFF00FFCC), radius = radius * 0.032f, center = center)
    }
}
