package com.cleus.trainer

import org.junit.Assert.*
import org.junit.Test

class TextMatchTest {
    private val idRe = Regex("^\\d{9,}$")
    private val pwdRe = Regex("^[A-Za-z0-9]{4,10}$")

    @Test fun idMatches9() { assertTrue(idRe.matches("123456789")) }
    @Test fun idRejects8() { assertFalse(idRe.matches("12345678")) }
    @Test fun pwdMatches6() { assertTrue(pwdRe.matches("abc123")) }
    @Test fun pwdRejectsTooLong() { assertFalse(pwdRe.matches("abcdefghijk")) }
}
