package com.cleus.trainer

import android.graphics.Point

data class Layout(
    val padOriginFracX: Float,
    val padOriginFracY: Float,
    val cellFracW: Float,
    val cellFracH: Float,
    val map: Map<Int, Char>,
    val commitLen: Int
)

object Grid {
    private val gcash = Layout(
        0.10f, 0.55f, 0.2667f, 0.08f,
        mapOf(
            0 to '1', 1 to '2', 2 to '3',
            3 to '4', 4 to '5', 5 to '6',
            6 to '7', 7 to '8', 8 to '9',
            9 to ' ', 10 to '0', 11 to 'B'
        ),
        4
    )
    private val palmpay = Layout(
        0.10f, 0.55f, 0.2667f, 0.08f,
        mapOf(
            0 to '1', 1 to '2', 2 to '3',
            3 to '4', 4 to '5', 5 to '6',
            6 to '7', 7 to '8', 8 to '9',
            9 to '0', 10 to ' ', 11 to 'B'
        ),
        4
    )

    fun forPackage(pkg: String): Layout? = when (pkg) {
        Targets.GCASH -> gcash
        Targets.PALMPAY -> palmpay
        else -> null
    }

    fun toIndex(layout: Layout, viewW: Int, viewH: Int, x: Float, y: Float): Int? {
        val padX = layout.padOriginFracX * viewW
        val padY = layout.padOriginFracY * viewH
        val cw = layout.cellFracW * viewW
        val ch = layout.cellFracH * viewH
        if (x < padX || y < padY) return null
        val col = ((x - padX) / cw).toInt()
        val row = ((y - padY) / ch).toInt()
        if (col !in 0..2 || row !in 0..3) return null
        return row * 3 + col
    }

    fun cellCenter(layout: Layout, viewW: Int, viewH: Int, idx: Int): Point {
        val col = idx % 3
        val row = idx / 3
        val cx = (layout.padOriginFracX * viewW + (col + 0.5f) * layout.cellFracW * viewW).toInt()
        val cy = (layout.padOriginFracY * viewH + (row + 0.5f) * layout.cellFracH * viewH).toInt()
        return Point(cx, cy)
    }
}
