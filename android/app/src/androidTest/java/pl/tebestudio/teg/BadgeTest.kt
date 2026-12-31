package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.Executors

class BadgeTest {
    private val child = DemoProfile.CHILD
    private val owner = DemoProfile.PARENT
    private val task = DemoTask.PLANTS

    private fun complete(db: DemoStore, s: DemoAccounts): DemoAccounts {
        val active = db.act(child, task, s)
        val submitted = db.act(child, task, active)
        return db.act(owner, task, submitted)
    }

    @Test fun noBackfillOneBadgeAndDeclinePreservesAward() = withStore { db ->
        var s = complete(db, db.read())
        assertEquals(s, db.enableBadges(child, s, true))
        s = db.enableBadges(owner, s, true)
        val first = s.badges.list.single().id
        assertNull(s.badges.list.single().earned)
        s = db.defineBadge(owner, s, first, BadgeRule("A", Criterion.FIRST, reward = 10))
        s = db.defineBadge(owner, s, null, BadgeRule("B", Criterion.COUNT, 2))
        s = db.defineBadge(owner, s, null, BadgeRule("C", Criterion.EARNED_POINTS, 15))
        s = complete(db, s)
        assertEquals(20L, s.points)
        assertEquals(1, s.badges.list.count { it.earned != null })
        s = db.enableBadges(owner, s, false)
        s = complete(db, s)
        assertEquals(RewardState.WAITING, s.badges.list.first().decision)
        s = db.badgeReward(owner, s, first, false)
        assertNotNull(s.badges.list.first().earned)
        assertEquals(30L, s.points)
        s = db.enableBadges(owner, s, true)
        assertEquals(1, s.badges.list.count { it.earned != null })
        s = db.defineBadge(owner, s, first, BadgeRule("New", Criterion.FIRST, reward = 100))
        s = complete(db, s)
        assertEquals(3, s.badges.list.count { it.earned != null })
        assertEquals(RewardState.DECLINED, s.badges.list.first().decision)
        assertEquals(s, db.badgeReward(owner, s, first, true))
        assertEquals(40L, s.points)
    }

    @Test fun manualAwardKeepsOriginalRewardAndPaysOnceEvenAfterDisable() = withStore { db ->
        var s = db.enableBadges(owner, db.read(), true)
        val rule = BadgeRule("Test", Criterion.MANUAL, reward = 8)
        assertEquals(s, db.defineBadge(child, s, null, rule))
        s = db.defineBadge(owner, s, null, rule)
        val id = s.badges.list.last().id
        assertEquals(s, db.manualBadge(child, s, id))
        s = db.manualBadge(owner, s, id)
        s = db.defineBadge(owner, s, id, rule.copy(reward = 100))
        s = db.enableBadges(owner, s, false)
        assertEquals(s, db.badgeReward(child, s, id, true))
        val pending = s
        val pool = Executors.newFixedThreadPool(2)
        try {
            val attempts = List(2) { pool.submit<Long> { db.badgeReward(owner, pending, id, true).points } }
            attempts.forEach { assertEquals(8L, it.get()) }
        } finally { pool.shutdownNow() }
        s = db.flagBadge(child, db.read(), id, true)
        assertTrue(s.badges.list.last().flagged)
        assertEquals(s, db.flagBadge(child, s, id, false))
        assertEquals(8L, db.flagBadge(owner, s, id, false).history.single().points)
    }

    @Test fun balanceGoalAndLoanRequirePostedEvents() = withStore { db ->
        assertTrue(db.createFamily(owner, FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
        var s = db.enableBadges(owner, db.read(), true)
        s = db.defineBadge(owner, s, null, BadgeRule("A", Criterion.BALANCE, 500))
        s = db.defineBadge(owner, s, null, BadgeRule("B", Criterion.GOAL))
        s = db.defineBadge(owner, s, null, BadgeRule("C", Criterion.PAID_OFF))
        s = db.createGoal(child, s, "Test", 500, true)
        s = db.cash(child, s, Kind.DEPOSIT, 500, "Test")
        assertTrue(s.badges.list.all { it.earned == null })
        s = db.decide(owner, s, s.pending.single().id, Decision.APPROVE)
        assertEquals(1, s.badges.list.count { it.earned != null })
        s = db.allocate(child, s, s.goals.single().id, 500)
        assertEquals(2, s.badges.list.count { it.earned != null })
        s = db.loanLimit(owner, s, 1000)
        s = db.borrow(child, s, 1000, "Test")
        val id = s.pending.single().id
        s = db.offer(owner, s, id, LoanTerms(2,0,ArrearsPolicy.MANUAL))
        s = db.acceptTerms(child, s, id)
        s = db.decide(owner, s, id, Decision.APPROVE)
        s = db.repay(child, s, id, 1000)
        assertNull(s.badges.list.last().earned)
        s = db.decide(owner, s, s.pending.single().id, Decision.APPROVE)
        assertNotNull(s.badges.list.last().earned)
    }
}
