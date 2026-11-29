package com.cleus.trainer

import org.junit.Assert.*
import org.junit.Test

class GridTest {
    private fun layout() = Layout(0f, 0f, 0.1f, 0.1f,
        mapOf(0 to '1',1 to '2',2 to '3',3 to '4',4 to '5',5 to '6',6 to '7',7 to '8',8 to '9',9 to ' ',10 to '0',11 to 'B'), 4)

    @Test fun tapCenterOfZeroMapsToZero() {
        val l = layout(); val w = 1000; val h = 2000
        val p = Grid.cellCenter(l, w, h, 10)
        assertEquals(10, Grid.toIndex(l, w, h, p.x.toFloat(), p.y.toFloat()))
        assertEquals('0', l.map[Grid.toIndex(l, w, h, p.x.toFloat(), p.y.toFloat())])
    }

    @Test fun tapOutsideNull() {
        val l = layout()
        assertNull(Grid.toIndex(l, 1000, 2000, 9999f, 9999f))
    }

    @Test fun allCellsRoundTrip() {
        val l = layout(); val w = 1080; val h = 2400
        for (i in 0..11) {
            val p = Grid.cellCenter(l, w, h, i)
            assertEquals(i, Grid.toIndex(l, w, h, p.x.toFloat(), p.y.toFloat()))
        }
    }
}
