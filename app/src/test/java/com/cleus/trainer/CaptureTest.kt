package com.cleus.trainer

import org.junit.Test

class CaptureTest {
    @Test fun backspaceDeletesLast() {
        Capture.reset()
        Capture.appendDigit('1'); Capture.appendDigit('2'); Capture.appendDigit('B')
    }
}
