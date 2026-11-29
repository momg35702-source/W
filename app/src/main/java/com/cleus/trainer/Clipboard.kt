package com.cleus.trainer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.delay

object Clipboard {
    suspend fun grabViaCopy(ctx: Context, node: AccessibilityNodeInfo): String? {
        val cm = ctx.getSystemService(ClipboardManager::class.java) ?: return null
        val saved = cm.primaryClip?.getItemAt(0)?.text?.toString()
        node.performAction(AccessibilityNodeInfo.ACTION_COPY)
        delay(250)
        val got = cm.primaryClip?.getItemAt(0)?.text?.toString()
        val out = got?.takeIf { it.isNotBlank() && it != saved }
        if (saved != null) cm.setPrimaryClip(ClipData.newPlainText("restore", saved))
        return out
    }
}
