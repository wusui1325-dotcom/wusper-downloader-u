package com.wusper.downloader.u.storage

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.wusper.downloader.u.model.LocalDownloadRecord
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream

data class SavedFileResult(
    val contentUri: String,
    val displayName: String,
    val mimeType: String,
    val bytesWritten: Long
)

object MediaSaver {

    fun guessMimeType(filename: String): String {
        val ext = filename.substringAfterLast('.', "").lowercase()
        if (ext.isBlank()) return "application/octet-stream"
        return when (ext) {
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "mov" -> "video/quicktime"
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            "opus" -> "audio/opus"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "ass", "srt", "vtt" -> "text/plain"
            "xml" -> "application/xml"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
        }
    }

    fun saveLocalFile(
        context: Context,
        sourceFile: File,
        displayFilename: String,
        customTreeUri: String,
        onProgress: (Float) -> Unit = {},
    ): SavedFileResult {
        val mimeType = guessMimeType(displayFilename)
        val totalLength = sourceFile.length().coerceAtLeast(1L)
        FileInputStream(sourceFile).use { input ->
            if (customTreeUri.isNotBlank()) {
                val safResult = runCatching {
                    saveStreamToSafTree(
                        context = context,
                        treeUriString = customTreeUri,
                        filename = displayFilename,
                        mimeType = mimeType,
                        contentLength = totalLength,
                        inputStream = input,
                        onProgress = onProgress,
                    )
                }.getOrNull()
                if (safResult != null) return safResult
            }
        }

        // Fallback or default: Downloads/WusperDownloaderU
        FileInputStream(sourceFile).use { input ->
            return saveStreamToDownloads(
                context = context,
                filename = displayFilename,
                mimeType = mimeType,
                contentLength = totalLength,
                inputStream = input,
                onProgress = onProgress,
            )
        }
    }

    private fun saveStreamToSafTree(
        context: Context,
        treeUriString: String,
        filename: String,
        mimeType: String,
        contentLength: Long,
        inputStream: InputStream,
        onProgress: (Float) -> Unit,
    ): SavedFileResult {
        val treeUri = Uri.parse(treeUriString)
        val rootDir = DocumentFile.fromTreeUri(context, treeUri)
            ?: throw IllegalStateException("無法存取自訂資料夾")

        // Ensure unique name in SAF folder
        var candidateName = filename
        val dot = filename.lastIndexOf('.')
        val base = if (dot > 0) filename.substring(0, dot) else filename
        val ext = if (dot > 0) filename.substring(dot) else ""
        var idx = 1
        while (rootDir.findFile(candidateName) != null && idx < 100) {
            candidateName = "${base}_$idx$ext"
            idx++
        }

        val docFile = rootDir.createFile(mimeType, candidateName)
            ?: throw IllegalStateException("無法在自訂資料夾建立檔案")

        val buffer = ByteArray(64 * 1024)
        var totalRead = 0L
        context.contentResolver.openOutputStream(docFile.uri)?.use { out ->
            while (true) {
                val n = inputStream.read(buffer)
                if (n <= 0) break
                out.write(buffer, 0, n)
                totalRead += n
                if (contentLength > 0L) {
                    onProgress((totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f))
                }
            }
            out.flush()
        } ?: throw IllegalStateException("無法開啟自訂資料夾輸出串流")

        onProgress(1f)
        return SavedFileResult(
            contentUri = docFile.uri.toString(),
            displayName = docFile.name ?: candidateName,
            mimeType = mimeType,
            bytesWritten = totalRead
        )
    }

    fun saveStreamToDownloads(
        context: Context,
        filename: String,
        mimeType: String,
        contentLength: Long,
        inputStream: InputStream,
        onProgress: (Float) -> Unit
    ): SavedFileResult {
        val buffer = ByteArray(64 * 1024)
        var totalRead = 0L

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, filename)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/WusperDownloaderU")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("無法在系統下載資料夾建立檔案")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    while (true) {
                        val n = inputStream.read(buffer)
                        if (n <= 0) break
                        out.write(buffer, 0, n)
                        totalRead += n
                        if (contentLength > 0L) {
                            onProgress((totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    out.flush()
                } ?: throw IllegalStateException("無法開啟檔案輸出串流")

                val doneValues = ContentValues().apply {
                    put(MediaStore.Downloads.IS_PENDING, 0)
                }
                resolver.update(uri, doneValues, null, null)
                onProgress(1f)
                return SavedFileResult(
                    contentUri = uri.toString(),
                    displayName = filename,
                    mimeType = mimeType,
                    bytesWritten = totalRead
                )
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                throw t
            }
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "WusperDownloaderU"
            )
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val outFile = uniqueFile(downloadsDir, filename)
            FileOutputStream(outFile).use { out ->
                while (true) {
                    val n = inputStream.read(buffer)
                    if (n <= 0) break
                    out.write(buffer, 0, n)
                    totalRead += n
                    if (contentLength > 0L) {
                        onProgress((totalRead.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f))
                    }
                }
                out.flush()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            onProgress(1f)
            return SavedFileResult(
                contentUri = uri.toString(),
                displayName = outFile.name,
                mimeType = mimeType,
                bytesWritten = totalRead
            )
        }
    }

    private fun uniqueFile(dir: File, filename: String): File {
        var candidate = File(dir, filename)
        if (!candidate.exists()) return candidate
        val dot = filename.lastIndexOf('.')
        val base = if (dot > 0) filename.substring(0, dot) else filename
        val ext = if (dot > 0) filename.substring(dot) else ""
        var idx = 1
        while (candidate.exists()) {
            candidate = File(dir, "${base}_$idx$ext")
            idx++
        }
        return candidate
    }

    fun openFileLocationOrFile(context: Context, record: LocalDownloadRecord): Result<Unit> {
        if (record.contentUri.isBlank()) {
            return Result.failure(IllegalStateException("找不到此下載紀錄的檔案路徑"))
        }
        val uri = try {
            Uri.parse(record.contentUri)
        } catch (_: Throwable) {
            return Result.failure(IllegalStateException("檔案路徑格式無效"))
        }

        val exists = try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
        } catch (_: Throwable) {
            false
        }
        if (!exists) {
            return Result.failure(
                IllegalStateException("檔案已不存在、被移動或已被刪除：${record.filename}")
            )
        }

        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, record.mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(viewIntent)
            Result.success(Unit)
        } catch (_: Throwable) {
            try {
                val dirUri = Uri.parse("content://com.android.externalstorage.documents/document/primary:Download%2FWusperDownloaderU")
                val folderIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(dirUri, "vnd.android.document/directory")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(folderIntent)
                Result.success(Unit)
            } catch (_: Throwable) {
                Result.failure(
                    IllegalStateException("系統上找不到可開啟此檔案或資料夾的應用程式：${record.filename}")
                )
            }
        }
    }
}

class DownloadHistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("wusper_downloader_u_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun loadHistory(): List<LocalDownloadRecord> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            json.decodeFromString(raw)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun addRecord(record: LocalDownloadRecord): List<LocalDownloadRecord> {
        val updated = listOf(record) + loadHistory().filterNot { it.id == record.id }
        val trimmed = updated.take(100)
        prefs.edit().putString(KEY_HISTORY, json.encodeToString(trimmed)).apply()
        return trimmed
    }

    fun removeRecord(id: String): List<LocalDownloadRecord> {
        val updated = loadHistory().filterNot { it.id == id }
        prefs.edit().putString(KEY_HISTORY, json.encodeToString(updated)).apply()
        return updated
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    companion object {
        private const val KEY_HISTORY = "download_history_u_v1"
    }
}
