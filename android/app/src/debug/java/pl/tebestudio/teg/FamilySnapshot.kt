package pl.tebestudio.teg

enum class DemoProfile { PARENT, CHILD }
enum class TaskState { AVAILABLE, ACTIVE, SUBMITTED, APPROVED }
enum class DemoTask(val points: Long) { PLANTS(10), TABLE(5) }

data class FamilySnapshot(
    val states: Map<DemoTask, TaskState> = emptyMap(),
    val awards: Map<DemoTask, Long> = emptyMap()
) {
    fun state(task: DemoTask) = states[task] ?: TaskState.AVAILABLE
    val points: Long get() = awards.values.fold(0L, Math::addExact)

    fun advance(profile: DemoProfile, task: DemoTask): FamilySnapshot {
        val next = when (state(task)) {
            TaskState.AVAILABLE -> {
                if (profile != DemoProfile.CHILD || TaskState.ACTIVE in states.values) return this
                TaskState.ACTIVE
            }
            TaskState.ACTIVE -> {
                if (profile != DemoProfile.CHILD) return this
                TaskState.SUBMITTED
            }
            TaskState.SUBMITTED -> {
                if (profile != DemoProfile.PARENT) return this
                TaskState.APPROVED
            }
            TaskState.APPROVED -> return this
        }
        return copy(
            states = states + (task to next),
            awards = if (next == TaskState.APPROVED) awards + (task to task.points) else awards
        )
    }
}
