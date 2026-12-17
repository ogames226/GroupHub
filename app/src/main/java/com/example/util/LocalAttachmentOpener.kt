package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object LocalAttachmentOpener {
  fun openLocalAttachment(context: Context, localPath: String?, mimeType: String?): Boolean {
    if (localPath.isNullOrBlank()) return false
    val file = File(localPath)
    if (!file.exists()) return false
    return runCatching {
      val authority = "${context.packageName}.fileprovider"
      val uri = FileProvider.getUriForFile(context, authority, file)
      val intent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(uri, mimeType?.takeIf { it.isNotBlank() } ?: "*/*")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}
