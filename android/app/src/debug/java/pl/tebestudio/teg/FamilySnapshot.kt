package pl.tebestudio.teg

enum class DemoProfile { PARENT, CHILD }
enum class TaskState { AVAILABLE, ACTIVE, SUBMITTED, RETURNED, REJECTED, APPROVED }
enum class Review { APPROVE, RETURN, REJECT }
enum class DemoTask(val points: Long) { PLANTS(10), TABLE(5) }

data class FamilySnapshot(
    val states: Map<DemoTask, TaskState> = emptyMap(),
    val awards: Map<DemoTask, Long> = emptyMap()
) {
    fun state(task: DemoTask) = states[task] ?: TaskState.AVAILABLE
    val points: Long get() = awards.values.fold(0L, Math::addExact)

    fun advance(profile: DemoProfile, task: DemoTask, review: Review = Review.APPROVE, reward: Long = task.points): FamilySnapshot {
        val next = when (state(task)) {
            TaskState.AVAILABLE, TaskState.RETURNED -> {
                if (profile != DemoProfile.CHILD || TaskState.ACTIVE in states.values) return this
                TaskState.ACTIVE
            }
            TaskState.ACTIVE -> {
                if (profile != DemoProfile.CHILD) return this
                TaskState.SUBMITTED
            }
            TaskState.SUBMITTED -> {
                if (profile != DemoProfile.PARENT) return this
                when (review) {
                    Review.APPROVE -> TaskState.APPROVED
                    Review.RETURN -> TaskState.RETURNED
                    Review.REJECT -> TaskState.REJECTED
                }
            }
            TaskState.REJECTED, TaskState.APPROVED -> return this
        }
        return copy(
            states = states + (task to next),
            awards = if (next == TaskState.APPROVED) awards + (task to reward) else awards
        )
    }
}

fun validText(input: String, max: Int): Boolean {
    val normalized = java.text.Normalizer.normalize(input.trim(), java.text.Normalizer.Form.NFC)
    return normalized.isNotEmpty() && normalized.codePointCount(0, normalized.length) <= max &&
        normalized.codePoints().noneMatch { it in 0xD800..0xDFFF }
}
