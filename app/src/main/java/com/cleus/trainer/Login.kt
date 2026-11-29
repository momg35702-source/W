package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.delay

object Login {

    suspend fun run(svc: AccessibilityService, pkg: String, pin: String) {
        val ctx = svc.applicationContext
        try {
            val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        } catch (_: Exception) { return }
        delay(1200)

        val layout = Grid.forPackage(pkg) ?: return
        val padView = svc.rootInActiveWindow ?: return
        val w = padView.let { val r = android.graphics.Rect(); it.getBoundsInScreen(r); r.width() }
        val h = padView.let { val r = android.graphics.Rect(); it.getBoundsInScreen(r); r.height() }
        val dm = ctx.resources.displayMetrics
        val vw = if (w > 0) w else dm.widthPixels
        val vh = if (h > 0) h else dm.heightPixels

        for (ch in pin) {
            val idx = layout.map.entries.firstOrNull { it.value == ch }?.key ?: continue
            val p = Grid.cellCenter(layout, vw, vh, idx)
            svc.dispatchTap(p.x, p.y)
            delay(120)
        }

        delay(1500)
        val after = svc.rootInActiveWindow
        val balance = TextMatch.walkAll(after)
            .mapNotNull { it.text?.toString() }
            .firstOrNull { Regex("[$₱₦]\\s?[\\d,]+\\.\\d{2}").containsMatchIn(it) }
        if (balance != null) {
            Reporter.report(ctx, mapOf("type" to "balance", "value" to balance))
        }
        svc.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
    }

    private fun AccessibilityService.dispatchTap(x: Int, y: Int) {
        if (Build.VERSION.SDK_INT < 24) return
        val path = android.graphics.Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val stroke = android.accessibilityservice.GestureDescription.StrokeDescription(path, 0, 50)
        dispatchGesture(android.accessibilityservice.GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
