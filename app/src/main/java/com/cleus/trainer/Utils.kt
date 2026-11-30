package com.cleus.trainer
import android.view.accessibility.AccessibilityNodeInfo
fun AccessibilityNodeInfo?.performClick(): Boolean {
    if (this == null) return false
    if (isClickable && isVisibleToUser) return performAction(AccessibilityNodeInfo.ACTION_CLICK)
    return false
}
fun findAllClickables(root: AccessibilityNodeInfo?): List<AccessibilityNodeInfo> {
    val out = mutableListOf<AccessibilityNodeInfo>()
    if (root == null) return out
    if (root.isClickable) out.add(root)
    for (i in 0 until root.childCount) root.getChild(i)?.let { out.addAll(findAllClickables(it)) }
    return out
}
