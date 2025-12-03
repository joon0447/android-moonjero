package studio.daily.moonjero.core.util

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import studio.daily.moonjero.feature.home.model.FileInfo

object FileUtils {
    fun getFIleInfo(context: Context, uri: Uri): FileInfo? {
        return try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            var name = "unknown"
            var size = 0L

            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)

                    if (nameIndex != -1) {
                        name = it.getString(nameIndex)
                    }

                    if (sizeIndex != -1) {
                        size = it.getLong(sizeIndex)
                    }
                }
            }

            val mimeType = context.contentResolver.getType(uri) ?: ""
            val pageCount = if (mimeType == "application/pdf") {
                getPdfPageCount(context, uri)
            } else null

            FileInfo(
                uri = uri,
                name = name,
                size = size,
                mimeType = mimeType,
                pageCount = pageCount
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun getPdfPageCount(context: Context, uri: Uri): Int? {
        return try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                val pdfRenderer = PdfRenderer(pfd)
                val count = pdfRenderer.pageCount
                pdfRenderer.close()
                count
            }
        } catch (e: Exception) {
            null
        }
    }

    fun isValidFileType(mimeType: String): Boolean {
        val validType = listOf(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
        )

        return mimeType in validType || mimeType.startsWith("image/")
    }

    fun formatFileSize(size: Long): String {
        val kb = size / 1024.0
        val mb = kb / 1024.0

        return when {
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$size Bytes"
        }
    }

}