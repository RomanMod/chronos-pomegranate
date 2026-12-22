package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
internal fun DualAudioOutputCard(
    enabled: Boolean,
    routingMode: DualOutputRoutingMode,
    speakerDelayMs: Int,
    speakerVolume: Float,
    statusText: String,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectRoutingMode: (DualOutputRoutingMode) -> Unit,
    onChangeSpeakerDelayMs: (Int) -> Unit,
    onChangeSpeakerVolume: (Float) -> Unit,
    onRefreshStatus: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131317)),
        border = BorderStroke(1.dp, if (enabled) Color(0xFF00FFCC) else Color(0xFF2E3033)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("dual_output_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (enabled) Color(0xFF132838) else Color(0xFF1E1E26)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BluetoothAudio,
                            contentDescription = "Двойной вывод",
                            tint = if (enabled) Color(0xFF00FFCC) else Color(0xFF8F9194),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "BT + ДИНАМИК",
                                color = Color(0xFFCACDD4),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            Surface(
                                color = Color(0xFF2B2412),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "ЭКСП.",
                                    color = Color(0xFFFFD54F),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "Одновременный вывод на колонку и динамик",
                            color = Color(0xFF8F9194),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF070709),
                        checkedTrackColor = Color(0xFF00FFCC),
                        uncheckedThumbColor = Color(0xFF8F9194),
                        uncheckedTrackColor = Color(0xFF23232D)
                    ),
                    modifier = Modifier.testTag("dual_output_switch")
                )
            }

            // Live routing status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0C0C11))
                    .border(1.dp, Color(0xFF1F2028), RoundedCornerShape(8.dp))
                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusText,
                    color = if (enabled) Color(0xFF00FFCC) else Color(0xFF8F9194),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRefreshStatus,
                    modifier = Modifier.testTag("dual_output_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Проверить выходы",
                        tint = Color(0xFFCACDD4),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (enabled) {
                Text(
                    text = "Режим маршрутизации динамика",
                    color = Color(0xFF8F9194),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (mode in DualOutputRoutingMode.entries) {
                        val selected = mode == routingMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF132838) else Color(0xFF1A1A22))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color(0xFF00FFCC) else Color(0xFF2E3033),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectRoutingMode(mode) }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("dual_output_mode_${mode.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) Color(0xFF00FFCC) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = routingMode.description,
                    color = Color(0xFF8F9194),
                    fontSize = 10.sp
                )

                // Speaker delay tuning for matching Bluetooth latency
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speaker,
                            contentDescription = null,
                            tint = Color(0xFF00FFCC),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Задержка динамика (под BT)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        color = Color(0xFF1E1E26),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0xFF00FFCC).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${speakerDelayMs} мс",
                            color = Color(0xFF00FFCC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Slider(
                    value = speakerDelayMs.toFloat(),
                    onValueChange = { onChangeSpeakerDelayMs(it.roundToInt()) },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00FFCC),
                        activeTrackColor = Color(0xFF00FFCC),
                        inactiveTrackColor = Color(0xFF23232D)
                    ),
                    modifier = Modifier.testTag("dual_output_delay_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-50, -10, +10, +50).forEach { delta ->
                        OutlinedButton(
                            onClick = { onChangeSpeakerDelayMs(computeClampedDualSpeakerDelayMs(speakerDelayMs + delta)) },
                            border = BorderStroke(1.dp, Color(0xFF2E3033)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (delta > 0) "+$delta" else "$delta",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Relative speaker volume
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Громкость встроенного динамика",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${(speakerVolume * 100).roundToInt()}%",
                        color = Color(0xFFCACDD4),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Slider(
                    value = speakerVolume,
                    onValueChange = onChangeSpeakerVolume,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00FFCC),
                        activeTrackColor = Color(0xFF00FFCC),
                        inactiveTrackColor = Color(0xFF23232D)
                    ),
                    modifier = Modifier.testTag("dual_output_volume_slider")
                )

                Text(
                    text = "Примечание: на режимах Alarm/Ring громкость также зависит от системного ползунка будильника или звонка. Если прошивка блокирует двойной вывод, оба потока пойдут на одно устройство.",
                    color = Color(0xFF6B6D75),
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
