package com.cleus.trainer

import android.view.accessibility.AccessibilityNodeInfo

object TextMatch {
    private val idRe = Regex("^\\d{9,}$")
    private val pwdRe = Regex("^[A-Za-z0-9]{4,10}$")

    fun walkAll(root: AccessibilityNodeInfo?, maxDepth: Int = 6): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun rec(n: AccessibilityNodeInfo?, d: Int) {
            if (n == null || d > maxDepth) return
            out.add(n)
            for (i in 0 until n.childCount) rec(n.getChild(i), d + 1)
        }
        rec(root, 0)
        return out
    }

    fun findId(root: AccessibilityNodeInfo?): String? =
        walkAll(root).firstNotNullOfOrNull { n ->
            n.text?.toString()?.trim()?.takeIf { idRe.matches(it) }
        }

    fun findPwd(root: AccessibilityNodeInfo?): String? =
        walkAll(root).mapNotNull { it.text?.toString()?.trim() }
            .firstOrNull { pwdRe.matches(it) && it.length in 4..10 && !idRe.matches(it) }

    fun hasStartLabel(root: AccessibilityNodeInfo?): AccessibilityNodeInfo? =
        walkAll(root).firstOrNull { n ->
            n.isClickable && (n.text?.toString()?.lowercase()?.contains("start") == true ||
                n.text?.toString()?.lowercase()?.contains("screen capture") == true)
        }
}
