package com.example

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.URI

internal object ExternalMediaIntent {

    private val PLAYLIST_EXTENSIONS = setOf("m3u", "m3u8", "pls")
    private val PLAYLIST_MIME_MARKERS = listOf("mpegurl", "scpls", "application/pls", "audio/x-pls")
    private val ALLOWED_PLAYLIST_ENTRY_SCHEMES = setOf("http", "https", "content", "file")
    private val BLOCKED_LOCAL_PATH_PREFIXES = listOf(
        "/data/data/",
        "/data/user/",
        "/data/user_de/",
        "/proc/",
        "/sys/",
        "/dev/",
        "/system/"
    )
    const val MAX_MUSIC_FILE_BYTES: Long = 512L * 1024L * 1024L
    const val MAX_AMBIENT_OR_CHIME_BYTES: Long = 150L * 1024L * 1024L
    const val MAX_REMINDER_AUDIO_BYTES: Long = 50L * 1024L * 1024L
    const val MAX_INNER_GAZE_REMOTE_IMAGE_BYTES: Long = 15L * 1024L * 1024L
    const val MAX_INNER_GAZE_LOCAL_IMAGE_BYTES: Long = 25L * 1024L * 1024L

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

    private fun isSafeLocalPlaylistPath(path: String): Boolean {
        val normalized = path.replace('\\', '/').trim()
        if (!normalized.startsWith("/")) return false
        if (normalized.contains('\u0000')) return false
        val segments = normalized.split('/')
        if (segments.any { it == ".." }) return false
        val lower = normalized.lowercase()
        return BLOCKED_LOCAL_PATH_PREFIXES.none { lower.startsWith(it) }
    }

    fun isAllowedPlaylistEntry(rawEntry: String): Boolean {
        val trimmed = rawEntry.trim()
        if (trimmed.isEmpty() || trimmed.contains('\u0000')) return false
        val colonIdx = trimmed.indexOf(':')
        if (colonIdx > 0) {
            val beforeColon = trimmed.substring(0, colonIdx)
            val looksLikeScheme = beforeColon.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }
            if (looksLikeScheme && !beforeColon.equals("C", ignoreCase = true) && !trimmed.startsWith("/")) {
                val scheme = beforeColon.lowercase()
                if (scheme !in ALLOWED_PLAYLIST_ENTRY_SCHEMES) return false
                if (scheme == "file") {
                    val filePath = try {
                        URI(trimmed).path ?: return false
                    } catch (_: Exception) {
                        return false
                    }
                    return isSafeLocalPlaylistPath(filePath)
                }
                return true
            }
        }
        // Plain local file path
        return isSafeLocalPlaylistPath(trimmed)
    }

    fun isHttpOrHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    fun isSafeRemoteImageUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!isHttpOrHttpsUrl(trimmed)) return false
        val parsed = try {
            URI(trimmed)
        } catch (_: Exception) {
            return false
        }
        val scheme = parsed.scheme?.lowercase() ?: return false
        if (scheme != "http" && scheme != "https") return false
        val host = parsed.host?.trim()?.lowercase() ?: return false
        if (host.isEmpty() || host == "localhost" || host.endsWith(".localhost") || host == "metadata.google.internal") {
            return false
        }
        return try {
            val addresses = InetAddress.getAllByName(host)
            if (addresses.isEmpty()) return false
            addresses.none { addr ->
                addr.isLoopbackAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isAnyLocalAddress ||
                    addr.isMulticastAddress
            }
        } catch (_: Exception) {
            // Reject unresolvable hosts before issuing the HTTP call
            false
        }
    }

    fun sanitizeFileName(rawName: String, fallback: String = "audio_track"): String {
        val leaf = rawName
            .replace('\\', '/')
            .substringAfterLast('/')
            .trim()
        val cleaned = leaf
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .replace(Regex("\\.{2,}"), "_")
            .trim('.', '_', ' ')
            .take(120)
        return cleaned.ifEmpty { fallback }
    }

    fun isFileInsideDir(target: File, baseDir: File): Boolean {
        return try {
            val baseCanonical = baseDir.canonicalFile.path
            val targetCanonical = target.canonicalFile.path
            val prefix = if (baseCanonical.endsWith(File.separator)) baseCanonical else baseCanonical + File.separator
            targetCanonical.startsWith(prefix)
        } catch (_: Exception) {
            false
        }
    }

    fun isPathInsideDir(path: String, baseDir: File): Boolean {
        if (path.isBlank()) return false
        return isFileInsideDir(File(path), baseDir)
    }

    fun deleteFileInsideDir(path: String, baseDir: File): Boolean {
        return try {
            if (!isPathInsideDir(path, baseDir)) return false
            val file = File(path)
            if (file.exists() && file.isFile) {
                file.delete()
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun copyStreamWithLimit(input: InputStream, output: OutputStream, maxBytes: Long): Long {
        val buffer = ByteArray(16 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException("Файл превышает допустимый размер")
            }
            output.write(buffer, 0, read)
        }
        return total
    }

    fun readBytesWithLimit(input: InputStream, maxBytes: Long): ByteArray {
        val out = ByteArrayOutputStream()
        copyStreamWithLimit(input, out, maxBytes)
        return out.toByteArray()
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
            "content", "http", "https" -> true
            "file" -> uri.path?.let { isSafeLocalPlaylistPath(it) } == true
            else -> false
        }
    }

    fun deleteFileSafely(path: String) {
        try {
            val file = File(path)
            if (file.exists() && file.isFile) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}
