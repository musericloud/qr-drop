package com.musericloud.qrdrop.services

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

object ClipboardService {
    fun read(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context).toString()
    }

    fun write(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("QR Drop", text)
        clipboard.setPrimaryClip(clip)
    }
}
