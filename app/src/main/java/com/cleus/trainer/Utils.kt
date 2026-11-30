package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

fun AccessibilityNodeInfo?.performClick(): Boolean {
    if (this == null) return false
    if (this.isClickable && this.isVisibleToUser) {
        return this.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
    return false
}

fun findAllClickables(root: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
    val list = mutableListOf<AccessibilityNodeInfo>()
    if (root.isClickable) list.add(root)
    for (i in 0 until root.childCount) {
        root.getChild(i)?.let { child ->
            list.addAll(findAllClickables(child))
        }
    }
    return list
}