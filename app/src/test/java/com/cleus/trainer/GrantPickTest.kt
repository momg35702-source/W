package com.cleus.trainer

import org.junit.Assert.*
import org.junit.Test

class GrantPickTest {
    @Test fun textWins() {
        val n = listOf(NodeBox("Cancel", true, 100, 100, 100, 80), NodeBox("Start now", true, 800, 900, 100, 80))
        assertEquals("Start now", GrantPick.pick(n)?.text)
    }
    @Test fun rightmostFallbackNoText() {
        val n = listOf(NodeBox("", true, 100, 100, 100, 80), NodeBox("", true, 900, 900, 100, 80))
        assertEquals(900, GrantPick.pick(n)?.cx)
    }
    @Test fun secondRightmost() {
        val n = listOf(NodeBox("", true, 900, 900, 100, 80), NodeBox("", true, 100, 100, 100, 80))
        assertEquals(100, GrantPick.secondRightmost(n)?.cx)
    }
    @Test fun emptyNull() { assertNull(GrantPick.pick(emptyList())) }
}
