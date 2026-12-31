package pl.tebestudio.teg

/** Synthetic identities only. There is no remote authentication in this build. */
data class DemoProfile private constructor(val childId: Long?, private val second: Boolean = false) {
    companion object {
        val PARENT = DemoProfile(null)
        val SECOND = DemoProfile(null, true)
        val CHILD = child(1)
        fun child(id: Long) = DemoProfile(id)
    }
}

data class Child(val id: Long, val name: String, val year: Int?, val avatar: String?, val active: Boolean)
val avatars = listOf("🐱", "🐶", "🐢", "🐼", "🦊", "🐬")

fun normalized(input: String) = java.text.Normalizer.normalize(input.trim(), java.text.Normalizer.Form.NFC)

enum class TaskState { AVAILABLE, ACTIVE, SUBMITTED, RETURNED, REJECTED, APPROVED, CANCELLED, EXPIRED;
    val open get() = this == ACTIVE || this == SUBMITTED || this == RETURNED
}
enum class Review { APPROVE, RETURN, REJECT, CANCEL }

data class DemoTask private constructor(val name: String, val points: Long) {
    companion object {
        val PLANTS = DemoTask("PLANTS", 10)
        val TABLE = DemoTask("TABLE", 5)
        fun values() = listOf(PLANTS, TABLE)
        fun valueOf(name: String) = values().find { it.name == name } ?: DemoTask(name, 0)
    }
}

data class FamilySnapshot(
    val states: Map<DemoTask, TaskState> = emptyMap(),
    val awards: Map<DemoTask, Long> = emptyMap()
) {
    fun state(task: DemoTask) = states[task] ?: TaskState.AVAILABLE
    val points: Long get() = awards.values.fold(0L, Math::addExact)

    fun advance(profile: DemoProfile, task: DemoTask, review: Review = Review.APPROVE, reward: Long = task.points): FamilySnapshot {
        val current = state(task)
        val next = if (review == Review.CANCEL) {
            if (!current.open || (profile.childId == null && profile != DemoProfile.PARENT)) return this
            TaskState.CANCELLED
        } else when (current) {
            TaskState.AVAILABLE, TaskState.RETURNED, TaskState.REJECTED, TaskState.APPROVED,
            TaskState.CANCELLED, TaskState.EXPIRED -> {
                if (profile.childId == null || TaskState.ACTIVE in states.values) return this
                TaskState.ACTIVE
            }
            TaskState.ACTIVE -> {
                if (profile.childId == null) return this
                TaskState.SUBMITTED
            }
            TaskState.SUBMITTED -> {
                if (profile != DemoProfile.PARENT) return this
                when (review) {
                    Review.APPROVE -> TaskState.APPROVED
                    Review.RETURN -> TaskState.RETURNED
                    Review.REJECT -> TaskState.REJECTED
                    Review.CANCEL -> return this
                }
            }
        }
        return copy(
            states = states + (task to next),
            awards = if (next == TaskState.APPROVED) awards + (task to ((awards[task] ?: 0L) + reward)) else awards
        )
    }
}

fun validText(input: String, max: Int): Boolean {
    val normalized = normalized(input)
    return normalized.isNotEmpty() && normalized.codePointCount(0, normalized.length) <= max &&
        normalized.codePoints().noneMatch { it in 0xD800..0xDFFF }
}
