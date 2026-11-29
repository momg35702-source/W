package com.cleus.trainer

data class NodeBox(val text: String, val clickable: Boolean, val cx: Int, val cy: Int, val w: Int, val h: Int)

object GrantPick {
    val LABELS = setOf(
        "start now", "start", "allow", "share",
        "démarrer", "autoriser", "partager",
        "comenzar", "permitir", "compartir"
    )

    fun pick(nodes: List<NodeBox>): NodeBox? {
        if (nodes.isEmpty()) return null
        nodes.firstOrNull { it.clickable && it.text.trim().lowercase() in LABELS }?.let { return it }
        val clickables = nodes.filter { it.clickable }
        if (clickables.isEmpty()) return null
        return clickables.sortedWith(compareByDescending<NodeBox> { it.cx }.thenByDescending { it.cy }).first()
    }

    fun secondRightmost(nodes: List<NodeBox>): NodeBox? {
        val c = nodes.filter { it.clickable }.sortedWith(compareByDescending<NodeBox> { it.cx }.thenByDescending { it.cy })
        return c.getOrNull(1)
    }
}
