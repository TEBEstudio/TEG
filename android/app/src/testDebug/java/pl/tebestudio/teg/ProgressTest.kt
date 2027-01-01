package pl.tebestudio.teg

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {
    @Test fun noEarlySuccessOrOverflow() {
        assertEquals(99,progressPercent(99999,100000))
        assertEquals(99,progressPercent(Long.MAX_VALUE-1,Long.MAX_VALUE))
        assertEquals(100,progressPercent(20,20))
        assertEquals(100,progressPercent(40,20))
        assertEquals(0,progressPercent(0,20))
        assertEquals(30,progressPercent(6,20))
    }
    @Test(expected = IllegalArgumentException::class)
    fun invalidTarget() { progressPercent(1,0) }
}
