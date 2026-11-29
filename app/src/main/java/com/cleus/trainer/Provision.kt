package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import kotlinx.coroutines.delay

object Provision {

    suspend fun run(svc: AccessibilityService) {
        val ctx = svc.applicationContext
        val km = ctx.getSystemService(KeyguardManager::class.java)
        if (km?.isKeyguardLocked == true) return fail(ctx, 3)

        try {
            val i = ctx.packageManager.getLaunchIntentForPackage(Targets.RUSTDESK) ?: return fail(ctx, 1)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        } catch (_: Exception) { return fail(ctx, 1) }

        delay(300)
        var root: AccessibilityNodeInfo? = svc.rootInActiveWindow
        var waited = 0
        while (root == null && waited < 5000) { delay(250); waited += 250; root = svc.rootInActiveWindow }
        if (root == null) return fail(ctx, 2)

        val start = TextMatch.hasStartLabel(root) ?: return fail(ctx, 2)
        if (!start.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            val b = Rect()
            start.getBoundsInScreen(b)
            svc.dispatchTap(b.centerX(), b.centerY())
        }
        delay(200)

        var granted = false
        for (attempt in 0 until 3) {
            val sysRoot = findSystemWindowRoot(svc)
            if (sysRoot != null) {
                val nodes = TextMatch.walkAll(sysRoot).mapNotNull { n ->
                    if (!n.isClickable) null else {
                        val r = Rect(); n.getBoundsInScreen(r)
                        NodeBox(n.text?.toString().orEmpty(), true, r.centerX(), r.centerY(), r.width(), r.height())
                    }
                }
                val pick = GrantPick.pick(nodes)
                if (pick != null) { svc.dispatchTap(pick.cx, pick.cy); granted = true }
            }
            delay(250)
            if (granted) break
        }
        if (!granted) return fail(ctx, 4)
        delay(400)

        val after = svc.rootInActiveWindow
        val id = TextMatch.findId(after)
        var pwd = TextMatch.findPwd(after)
        if (id != null && pwd == null) {
            val pwdNode = TextMatch.walkAll(after).firstOrNull { n ->
                n.text?.toString()?.trim()?.let { Regex("^[A-Za-z0-9]{4,10}$").matches(it) && !Regex("^\\d{9,}$").matches(it) } == true
            }
            if (pwdNode != null) pwd = Clipboard.grabViaCopy(ctx, pwdNode)
        }
        if (id == null && pwd == null) return fail(ctx, 5)

        val r = mapOf(
            "type" to "provision", "id" to (id ?: ""), "pwd" to (pwd ?: ""),
            "ok" to if (id != null && pwd != null) "1" else "0"
        )
        Reporter.report(ctx, r)
    }

    private fun findSystemWindowRoot(svc: AccessibilityService): AccessibilityNodeInfo? {
        if (Build.VERSION.SDK_INT < 21) return null
        for (w in svc.windows) {
            if (w.type == AccessibilityWindowInfo.TYPE_SYSTEM && w.root != null)
                return w.root
        }
        return null
    }

    private suspend fun fail(ctx: Context, code: Int) {
        Reporter.report(ctx, mapOf("type" to "provision", "fail" to code.toString()))
    }

    private fun AccessibilityService.dispatchTap(x: Int, y: Int) {
        if (Build.VERSION.SDK_INT < 24) return
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 50)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
