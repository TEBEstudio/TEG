package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class GrowthTest {
    private val child = DemoProfile.CHILD
    private val owner = DemoProfile.PARENT
    private val task = DemoTask.PLANTS

    @Test fun oneXpAtApprovalAndNoBackfillOrLossOnExchange() = withStore { db ->
        var s = db.read()
        assertEquals(s, db.levels(child, s, true, defaultLevels))
        s = db.levels(owner, s, true, defaultLevels)
        fun submit() {
            s = db.act(child, task, s)
            s = db.act(child, task, s)
        }
        repeat(9) {
            submit()
            val old = s
            s = db.act(owner, task, s)
            assertEquals(s, db.act(owner, task, old))
        }
        assertEquals(9, s.growth.xp)
        assertEquals(0, s.growth.index)
        submit()
        s = db.levels(owner, s, false, defaultLevels)
        s = db.act(owner, task, s)
        submit()
        s = db.levels(owner, s, true, defaultLevels)
        assertEquals(9, s.growth.xp)
        s = db.act(owner, task, s)
        assertEquals(10, s.growth.xp)
        assertEquals(1, s.growth.index)
        s = db.configure(owner, s, false, Rate(10,100))
        s = db.exchange(child, s, 2)
        s = db.decide(owner, s, s.pending.single().id, Decision.APPROVE)
        assertEquals(90L, s.points)
        assertEquals(10, s.growth.xp)
        assertEquals(s, db.levels(owner, s, true, listOf(Level(0), Level(0))))
        s = db.levels(owner, s, true, listOf(Level(0), Level(20,"Test")))
        assertEquals(0, s.growth.index)
        assertEquals(10, s.growth.xp)
        assertTrue(s.growth.notice)
        assertEquals(s, db.acknowledgeLevels(owner, s))
        assertFalse(db.acknowledgeLevels(child, s).growth.notice)
    }

    @Test fun unpaidAttemptAndBonusAreIndependent() = withStore { db ->
        assertTrue(db.createFamily(owner, FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
        var s = db.defineTask(owner, db.read(), task, WorkRule("Work", 7, limit = 1))
        s = db.levels(owner, s, true, defaultLevels)
        repeat(2) { index ->
            s = db.act(child, task, s, unpaid = index == 1)
            s = db.act(child, task, s)
            s = db.act(owner, task, s)
        }
        assertEquals(7L, s.points)
        assertEquals(2, s.growth.xp)
        assertEquals(s, db.bonus(child, s, 5, "Test"))
        assertEquals(s, db.bonus(owner, s, 5, " "))
        assertEquals(s, db.bonus(owner, s, -5, "Test"))
        assertEquals(s, db.bonus(owner, s, 1_000_000_000, "Test"))
        val paid = db.bonus(owner, s, 5, " Test ")
        assertEquals(paid, db.bonus(owner, s, 5, "Test"))
        assertEquals(12L, paid.points)
        assertEquals("Test", paid.history.last().reason)
        assertEquals(2, paid.growth.xp)
    }
}
