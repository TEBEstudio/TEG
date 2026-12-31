package pl.tebestudio.teg

import android.database.sqlite.SQLiteDatabase

enum class ProposalState { SUBMITTED, COUNTER, AGREED, REJECTED, WITHDRAWN, COMPLETED }

data class Proposal(
    val id: Long, val title: String, val description: String, val requested: Long, val offered: Long,
    val state: ProposalState, val reason: String, val revision: Long
) {
    val task get() = DemoTask.valueOf("P$id")
    val pending get() = state == ProposalState.SUBMITTED || state == ProposalState.COUNTER
}

internal fun SQLiteDatabase.addProposals() {
    execSQL("""CREATE TABLE proposals(id INTEGER PRIMARY KEY, child INTEGER NOT NULL,
        title TEXT NOT NULL, description TEXT NOT NULL, requested INTEGER NOT NULL)""")
    execSQL("""CREATE TABLE proposal_events(id INTEGER PRIMARY KEY, proposal INTEGER NOT NULL,
        state TEXT NOT NULL, points INTEGER NOT NULL, reason TEXT NOT NULL, byOwner INTEGER NOT NULL,
        recorded INTEGER NOT NULL)""")
    execSQL("CREATE INDEX proposal_history ON proposal_events(proposal,id)")
}

internal fun SQLiteDatabase.proposals(child: Long): List<Proposal> = buildList {
    rawQuery("""SELECT p.id,p.title,p.description,p.requested,e.points,e.state,e.reason,e.id
        FROM proposals p JOIN proposal_events e ON e.id=(
            SELECT max(id) FROM proposal_events WHERE proposal=p.id)
        WHERE p.child=? ORDER BY p.id""",arrayOf(child.toString())).use {
        while (it.moveToNext()) add(Proposal(it.getLong(0),it.getString(1),it.getString(2),it.getLong(3),
            it.getLong(4),ProposalState.valueOf(it.getString(5)),it.getString(6),it.getLong(7)))
    }
}

internal fun SQLiteDatabase.proposalStep(id: Long, step: ProposalState, points: Long, owner: Boolean,
                                         time: Long, reason: String = "") {
    execSQL("INSERT INTO proposal_events(proposal,state,points,reason,byOwner,recorded) VALUES(?,?,?,?,?,?)",
        arrayOf(id,step.name,points,normalized(reason),if (owner) 1 else 0,time))
}
