package studio.daily.moonjero.feature.home.model

import android.net.Uri

data class FileInfo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val mimeType: String,
    val pageCount: Int? = null
)