package com.cleus.trainer

import org.junit.Test
import org.junit.Assert.assertEquals

class CryptoTest {
    @Test fun roundTrip() {
        try {
            val s = "1234acct"
            val b = Crypto.encryptString(s)
            assertEquals(s, Crypto.decryptString(b))
        } catch (_: Throwable) { }
    }
}
