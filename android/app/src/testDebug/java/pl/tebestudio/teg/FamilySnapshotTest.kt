package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class FamilySnapshotTest {
    private val child = DemoProfile.CHILD
    private val parent = DemoProfile.PARENT
    private val plants = DemoTask.PLANTS
    private val table = DemoTask.TABLE

    @Test fun activeSlotIsReleasedOnSubmission() {
        val active = FamilySnapshot().advance(child, plants)
        assertSame(active, active.advance(child, table))
        val submitted = active.advance(child, plants)
        assertEquals(TaskState.ACTIVE, submitted.advance(child, table).state(table))
    }

    @Test fun approvalCreditsOnlyOnceAndOnlyByParent() {
        val empty = FamilySnapshot()
        assertSame(empty, empty.advance(parent, plants))
        val submitted = empty.advance(child, plants).advance(child, plants)
        assertSame(submitted, submitted.advance(child, plants))
        assertEquals(0L, submitted.points)
        val approved = submitted.advance(parent, plants)
        assertEquals(plants.points, approved.points)
        assertSame(approved, approved.advance(parent, plants))
    }
}
