package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@Composable
internal fun TrackInfoDialog(
    track: LocalTrack,
    addedAtMs: Long?,
    dateMs: Long?,
    sourceLocation: String?,
    playlistNames: List<String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isStream = remember(track.path) {
        track.path.startsWith("http://", ignoreCase = true) ||
            track.path.startsWith("https://", ignoreCase = true)
    }
    val fileInfo = remember(track.path, isStream) {
        if (isStream) {
            null
        } else {
            try {
                val f = File(track.path)
                if (f.exists()) f.length() to f.lastModified() else null
            } catch (_: Exception) {
                null
            }
        }
    }
    val parentFolder = remember(track.path) { resolveTrackParentFolder(track.path) }
    val effectiveDateMs = remember(dateMs, fileInfo) {
        dateMs?.takeIf { it > 0L } ?: fileInfo?.second?.takeIf { it > 0L }
    }
    val readableSource = remember(sourceLocation, track.path) {
        sourceLocation
            ?.takeIf { it.isNotBlank() && it != track.path }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131317),
        titleContentColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF132838))
                        .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isStream) Icons.Default.Radio else Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color(0xFF00FFCC),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFF23232D),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = track.format,
                                color = Color(0xFF00FFCC),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = track.artist,
                            color = Color(0xFF8F9194),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Technical metadata block
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0C11))
                        .border(1.dp, Color(0xFF1F2028), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TrackInfoKeyValueRow(
                        label = "Длительность",
                        value = if (isStream && track.durationMs <= 0L) "Прямой эфир" else formatMs(track.durationMs)
                    )
                    if (!isStream) {
                        TrackInfoKeyValueRow(
                            label = "Размер файла",
                            value = formatFileSizeBytes(fileInfo?.first ?: 0L)
                        )
                    }
                    if (addedAtMs != null && addedAtMs > 0L) {
                        TrackInfoKeyValueRow(
                            label = "Добавлен",
                            value = formatTrackInfoDate(addedAtMs)
                        )
                    }
                    if (effectiveDateMs != null && effectiveDateMs > 0L) {
                        TrackInfoKeyValueRow(
                            label = if (dateMs != null && dateMs > 0L) "Дата / релиз" else "Изменён",
                            value = formatTrackInfoDate(effectiveDateMs)
                        )
                    }
                    TrackInfoKeyValueRow(
                        label = "Плейлисты",
                        value = playlistNames.joinToString(", ").ifEmpty { "Все треки" }
                    )
                }

                // Location block
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0C0C11))
                        .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = Color(0xFF00FFCC),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Расположение",
                            color = Color(0xFF00FFCC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (readableSource != null) {
                        Text(
                            text = if (readableSource.startsWith("Плейлист:")) "Импортирован из:" else "Исходное расположение:",
                            color = Color(0xFF8F9194),
                            fontSize = 11.sp
                        )
                        SelectionContainer {
                            Text(
                                text = readableSource,
                                color = Color.White,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    if (parentFolder != null) {
                        Text(
                            text = if (isStream) "Сервер:" else "Папка:",
                            color = Color(0xFF8F9194),
                            fontSize = 11.sp
                        )
                        SelectionContainer {
                            Text(
                                text = parentFolder,
                                color = Color(0xFFCACDD4),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Text(
                        text = if (isStream) "Адрес потока:" else "Полный путь:",
                        color = Color(0xFF8F9194),
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF15161E))
                            .padding(8.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = track.path,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp,
                                modifier = Modifier.testTag("track_info_path_text")
                            )
                        }
                    }

                    if (!isStream && fileInfo == null && !track.path.startsWith("content://")) {
                        Text(
                            text = "Файл по этому пути не найден на устройстве.",
                            color = Color(0xFFFF8A80),
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Track path", track.path))
                                Toast.makeText(
                                    context,
                                    if (isStream) "Ссылка скопирована" else "Путь скопирован",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            border = BorderStroke(1.dp, Color(0xFF00FFCC).copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00FFCC)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_info_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isStream) "Копировать URL" else "Копировать путь",
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isStream) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        if (ExternalMediaIntent.isHttpOrHttpsUrl(track.path)) {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(track.path.trim()))
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Некорректная ссылка", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, Color(0xFF3E414C)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.testTag("track_info_open_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInBrowser,
                                    contentDescription = "Открыть ссылку",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("track_info_close_button")
            ) {
                Text("ЗАКРЫТЬ", color = Color(0xFF00FFCC), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TrackInfoKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color(0xFF8F9194),
            fontSize = 12.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}
