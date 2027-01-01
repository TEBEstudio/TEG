package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class FamilyQueueTest {
    private val owner = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private fun fixture(block: (DemoStore) -> Unit) {
        DemoStore(InstrumentationRegistry.getInstrumentation().targetContext, null, false).use { db ->
            check(db.createFamily(owner,FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
            for (name in listOf("Alpha","Beta"))
                check(db.saveChild(owner,db.children(),Child(0,name,null,null,true)))
            block(db)
        }
    }

    @Test fun onlyOwnerCanFilterFamilyAndOpeningDoesNotPost() = fixture { db ->
        val start = db.act(child,DemoTask.TABLE,db.read())
        val waiting = db.act(child,DemoTask.TABLE,start)
        val deposit = db.cash(DemoProfile.child(2),db.read(2),Kind.DEPOSIT,500,"Test")
        assertThrows(IllegalArgumentException::class.java) { db.overview(child) }
        assertThrows(IllegalArgumentException::class.java) { db.overview(DemoProfile.SECOND) }
        val view = db.overview(owner)
        assertEquals(2,view.items.size)
        assertEquals(ReviewType.TASK,view.matching(1,null,null,"alph").single().type)
        assertEquals(deposit.pending.single().id,view.matching(2,ReviewType.BANK,ReviewStatus.READY,"Beta").single().id)
        assertTrue(view.matching(1,ReviewType.BANK,null,"").isEmpty())
        assertEquals(waiting,db.read())
        assertEquals(deposit,db.read(2))
        db.decide(owner,deposit,deposit.pending.single().id,Decision.APPROVE)
        assertEquals(1,db.overview(owner).items.size)
        assertEquals(0L,db.read().minor)
        assertEquals(500L,db.read(2).minor)
    }

    @Test fun twoSignaturesAndCashHandoverStayDistinct() = fixture { db ->
        var s = db.cash(owner,db.read(),Kind.DEPOSIT,5000,"Test")
        s = db.threshold(owner,db.reviewer(owner,s,true),Kind.WITHDRAWAL,1000)
        s = db.cash(child,s,Kind.WITHDRAWAL,2000,"")
        val id = s.pending.single().id
        s = db.decide(owner,s,id,Decision.APPROVE)
        assertEquals(ReviewStatus.WAITING,db.overview(owner).items.single().status)
        s = db.decide(DemoProfile.SECOND,s,id,Decision.APPROVE)
        assertEquals(ReviewStatus.HANDOVER,db.overview(owner).items.single().status)
        assertEquals(5000L,db.read().minor)
        db.decide(owner,s,id,Decision.HAND_OVER)
        assertTrue(db.overview(owner).items.isEmpty())
        assertEquals(3000L,db.read().minor)
    }
}
