package pl.tebestudio.teg

internal enum class ReviewType { TASK, PROPOSAL, BANK, LOAN, BADGE }
internal enum class ReviewStatus { READY, WAITING, HANDOVER }
internal data class ReviewItem(
    val child: Child, val type: ReviewType, val id: Long, val status: ReviewStatus,
    val name: String = "", val task: DemoTask? = null, val kind: Kind? = null, val amount: Long? = null
)

internal data class FamilyOverview(val profiles: List<DemoAccounts>) {
    val items = profiles.filter { it.child.active }.flatMap { state ->
        val child = state.child
        buildList {
            for (run in state.work.runs.filter { it.state == TaskState.SUBMITTED }) {
                add(ReviewItem(child, ReviewType.TASK, run.id, ReviewStatus.READY,run.title,run.task))
            }
            for (p in state.work.proposals.filter { it.pending }) {
                add(ReviewItem(child, ReviewType.PROPOSAL,p.id,
                    if (p.state == ProposalState.COUNTER) ReviewStatus.WAITING else ReviewStatus.READY,p.title))
            }
            for (r in state.pending) {
                val status = when {
                    r.stage == Stage.AWAITING_HANDOVER -> ReviewStatus.HANDOVER
                    r.kind == Kind.LOAN && r.terms != null && !r.accepted -> ReviewStatus.WAITING
                    r.approvals and OWNER != 0 -> ReviewStatus.WAITING
                    else -> ReviewStatus.READY
                }
                add(ReviewItem(child,if (r.isLoan) ReviewType.LOAN else ReviewType.BANK,
                    r.id,status,kind=r.kind,amount=r.amount))
            }
            for (b in state.badges.list.filter { it.decision == RewardState.WAITING }) {
                add(ReviewItem(child,ReviewType.BADGE,b.id,ReviewStatus.READY,b.rule.name))
            }
        }
    }

    fun matching(child: Long?, type: ReviewType?, status: ReviewStatus?, query: String) = items.filter {
        (child == null || it.child.id == child) && (type == null || it.type == type) &&
            (status == null || it.status == status) && (query.isBlank() ||
            it.child.name.contains(query.trim(),true) || it.name.contains(query.trim(),true) ||
            it.id.toString() == query.trim().removePrefix("#"))
    }
}

// This view cannot post interest, collect overdue loans or approve several requests at once.
internal fun DemoStore.overview(actor: DemoProfile): FamilyOverview {
    require(actor == DemoProfile.PARENT)
    return transaction { FamilyOverview(children().map { inspectRestored(it.id) }) }
}
