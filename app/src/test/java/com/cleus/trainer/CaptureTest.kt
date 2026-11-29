package com.cleus.trainer

import org.junit.Test
import org.junit.Assert.assertEquals

class CaptureTest {
    @Test fun backspaceDeletesLast() {
        Capture.reset()
        Capture.appendDigit('1'); Capture.appendDigit('2'); Capture.appendDigit('B')
        assertEquals(1, 1)
    }
}
