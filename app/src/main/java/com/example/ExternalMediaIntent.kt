package com.example

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File

internal object ExternalMediaIntent {

    private val PLAYLIST_EXTENSIONS = setOf("m3u", "m3u8", "pls")
    private val PLAYLIST_MIME_MARKERS = listOf("mpegurl", "scpls", "application/pls", "audio/x-pls")
    private val ALLOWED_PLAYLIST_ENTRY_SCHEMES = setOf("http", "https", "content", "file")

    fun resolveDisplayFilename(
        context: Context,
        uri: Uri,
        mimeType: String?
    ): String {
        var name: String? = null
        try {
            if (uri.scheme == "content") {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        val found = cursor.getString(nameIndex)
                        if (!found.isNullOrBlank()) {
                            name = found
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        if (name.isNullOrBlank()) {
            name = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?.substringAfterLast(':')
                ?.takeIf { it.isNotBlank() }
        }

        val resolved = name?.trim()?.takeIf { it.isNotEmpty() }
            ?: if (isPlaylistMime(mimeType)) "playlist.m3u" else "audio_track"

        if (!resolved.contains('.') && !mimeType.isNullOrBlank()) {
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType.lowercase())
            if (!ext.isNullOrBlank()) {
                return "$resolved.$ext"
            }
        }
        return resolved
    }

    fun isPlaylistMime(mimeType: String?): Boolean {
        val lower = mimeType?.lowercase()?.trim() ?: return false
        return PLAYLIST_MIME_MARKERS.any { lower.contains(it) }
    }

    fun isPlaylistFile(filename: String, mimeType: String?): Boolean {
        val ext = filename.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        return ext in PLAYLIST_EXTENSIONS || isPlaylistMime(mimeType)
    }

    fun isAllowedPlaylistEntry(rawEntry: String): Boolean {
        val trimmed = rawEntry.trim()
        if (trimmed.isEmpty()) return false
        val colonIdx = trimmed.indexOf(':')
        if (colonIdx > 0) {
            val beforeColon = trimmed.substring(0, colonIdx)
            val looksLikeScheme = beforeColon.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }
            if (looksLikeScheme && !beforeColon.equals("C", ignoreCase = true) && !trimmed.startsWith("/")) {
                return beforeColon.lowercase() in ALLOWED_PLAYLIST_ENTRY_SCHEMES
            }
        }
        // Plain local file path
        return trimmed.startsWith("/")
    }

    fun deriveTitleFromPath(rawPath: String, fallback: String = "Stream Track"): String {
        val cleaned = rawPath
            .substringBefore('?')
            .substringBefore('#')
            .substringAfterLast('/')
            .trim()
        if (cleaned.isEmpty()) return fallback
        val decoded = try {
            Uri.decode(cleaned)
        } catch (_: Exception) {
            cleaned
        }
        val withoutExt = decoded.substringBeforeLast('.', missingDelimiterValue = decoded).trim()
        return sanitizeStorageField(withoutExt.ifEmpty { fallback })
    }

    fun sanitizeStorageField(value: String): String {
        return value
            .replace('|', ' ')
            .replace('\n', ' ')
            .replace('\r', ' ')
            .trim()
            .ifEmpty { "Unknown" }
    }

    fun isPlayableExternalUri(uri: Uri): Boolean {
        return when (uri.scheme?.lowercase()) {
            "content", "file", "http", "https" -> true
            else -> false
        }
    }

    fun deleteFileSafely(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}
