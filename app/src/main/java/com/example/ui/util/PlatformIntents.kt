package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast

object PlatformIntents {
    fun openWhatsApp(context: Context, phoneOrWhatsApp: String, message: String) {
        val digits = phoneOrWhatsApp.filter { it.isDigit() }
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$digits?text=$encoded")
        launchSafe(context, Intent(Intent.ACTION_VIEW, uri), "No browser or WhatsApp app found.")
    }

    fun openEmail(context: Context, recipient: String, subject: String, body: String) {
        val uri = Uri.parse(
            "mailto:${Uri.encode(recipient)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
        )
        launchSafe(context, Intent(Intent.ACTION_SENDTO, uri), "No email app found on this device.")
    }

    private fun launchSafe(context: Context, intent: Intent, fallbackMsg: String) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
        }
    }

    fun queryDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                } ?: (uri.lastPathSegment?.substringAfterLast('/') ?: "document_upload")
        } catch (_: Exception) {
            uri.lastPathSegment?.substringAfterLast('/') ?: "document_upload"
        }
    }
}
