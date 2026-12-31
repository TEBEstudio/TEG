package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class RateTest {
    @Test fun wholePackagesOnly() {
        val rate = Rate(1000, 20_000)
        assertNull(rate.quote(2, 1111, 0))
        val q = requireNotNull(rate.quote(2, 2111, 0))
        assertEquals(111L, 2111 - q.points)
        assertEquals(40_000L, q.minor)
        assertNull(rate.quote(0, 2111, 0))
        assertNull(rate.quote(Long.MAX_VALUE, Long.MAX_VALUE, 0))
    }

    @Test fun operationAndBalanceLimits() {
        assertNull(Rate(0, 1).quote(1, 1, 0))
        assertNull(Rate(1_000_001, 1).quote(1, 2_000_000, 0))
        assertNull(Rate(1, 1001).quote(10000, 10000, 0))
        assertNull(Rate(1, 1).quote(10001, 10001, 0))
        assertNull(Rate(1, 1).quote(1, 1, MAX_BALANCE))
        assertNotNull(Rate(1, 1000).quote(10000, 10000, MAX_BALANCE - MAX_OPERATION))
    }

    @Test fun exactInput() {
        assertEquals(1L, parseMoney("0,01"))
        assertEquals(MAX_OPERATION, parseMoney("100000.00"))
        for (invalid in listOf("0", "-1", "1.001", "1e2", "100000.01", "1,2.3")) assertNull(parseMoney(invalid))
    }
}
