package com.example.printmate.data.local

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object LocalImageStorage {
    private const val DIR_NAME = "desain_pesanan"

    fun copyToInternalStorage(context: Context, sourceUri: Uri): String? {
        return try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(sourceUri)
            val ext = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType)
                ?.takeIf { it.isNotBlank() }
                ?: "jpg"

            val dir = File(context.filesDir, DIR_NAME)
            if (!dir.exists()) dir.mkdirs()

            val fileName = "desain_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$ext"
            val destFile = File(dir, fileName)

            val inputStream = resolver.openInputStream(sourceUri) ?: return null
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun existingFile(path: String?): File? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        return if (file.exists() && file.isFile && file.canRead()) file else null
    }

    fun deleteIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists() && file.absolutePath.contains(DIR_NAME)) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}
