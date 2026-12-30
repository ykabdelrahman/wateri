package com.wateri.feature.achievements.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** The module's own provider class, so it never clashes with another module's `FileProvider` entry. */
class BadgeFileProvider : FileProvider()

/** Opens the system share sheet with the badge image (PNG via [BadgeFileProvider]) and a caption; text-only on failure. */
internal object BadgeSharer {
    fun share(context: Context, badge: Bitmap?, text: String) {
        val uri = badge?.let { runCatching { write(context, it) }.getOrNull() }
        val send = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, text)
        if (uri != null) {
            send.setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            send.clipData = ClipData.newRawUri(null, uri)
        } else {
            send.setType("text/plain")
        }
        context.startActivity(Intent.createChooser(send, null))
    }

    private fun write(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, "shared_badges").apply { mkdirs() }
        val file = File(dir, "badge.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.achievements.share", file)
    }
}
