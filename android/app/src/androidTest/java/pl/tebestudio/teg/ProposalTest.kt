package pl.tebestudio.teg

import org.junit.Assert.*
import org.junit.Test

class ProposalTest {
    private val child = DemoProfile.CHILD
    private val owner = DemoProfile.PARENT

    @Test fun onlyTheCurrentCounterofferCanBeAcceptedAndNoCreditUntilWorkApproval() = withStore { db ->
        assertTrue(db.saveChild(owner, db.children(), Child(0,"Test",null,null,true)))
        val empty = db.read()
        assertEquals(empty, db.propose(owner, empty, "Test", "", 7))
        var s = db.propose(child, empty, "Test", "Test", 7)
        val proposal = s.work.proposals.single()
        assertEquals(s, db.propose(child, empty, "Test", "Test", 7))
        assertEquals(s, db.act(child, proposal.task, s))
        val old = db.reviewProposal(owner, s, proposal.id, 8)
        s = db.reviewProposal(owner, old, proposal.id, 9)
        assertEquals(s, db.answerProposal(child, old, proposal.id, true))
        assertEquals(s, db.answerProposal(DemoProfile.child(2), s, proposal.id, true))
        assertEquals(s, db.act(child, proposal.task, s))
        s = db.answerProposal(child, s, proposal.id, true)
        assertTrue(db.read(2).work.proposals.isEmpty())
        assertFalse(proposal.task in db.read(2).work.rules)
        assertEquals(s, db.taskRate(owner, s, proposal.task, 12))
        assertTrue(s.work.runs.isEmpty())
        assertEquals(0L, s.points)
        s = db.act(child, proposal.task, s)
        assertEquals(9L, s.work.open(proposal.task)!!.rate)
        s = db.act(child, proposal.task, s)
        assertEquals(0L, s.points)
        s = db.act(owner, proposal.task, s)
        assertEquals(9L, s.points)
        assertEquals(ProposalState.COMPLETED, s.work.proposals.single().state)
        assertEquals(s, db.act(child, proposal.task, s))
    }

    @Test fun directAgreementWithdrawalAndJustifiedRejection() = withStore { db ->
        var s = db.propose(child, db.read(), "Test", "", 5)
        val first = s.work.proposals.single()
        assertEquals(s, db.reviewProposal(owner, s, first.id, null))
        assertEquals(s, db.answerProposal(child, s, first.id, true))
        s = db.reviewProposal(owner, s, first.id, null, "Reason")
        assertEquals("Reason", s.work.proposals.first().reason)
        assertEquals(s, db.reviewProposal(owner, s, first.id, 5))
        s = db.propose(child, s, "A", "", 5)
        s = db.answerProposal(child, s, s.work.proposals.last().id, false)
        assertEquals(ProposalState.WITHDRAWN, s.work.proposals.last().state)
        s = db.propose(child, s, "B", "", 5)
        s = db.reviewProposal(owner, s, s.work.proposals.last().id, 5)
        assertEquals(ProposalState.AGREED, s.work.proposals.last().state)
        assertEquals(0L, s.points)
    }
}
