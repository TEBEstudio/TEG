package pl.tebestudio.teg

import java.time.LocalDate

const val MAX_WORK_MINUTES = 7 * 24 * 60

enum class Window { DAY, WEEK, MONTH;
    fun start(day: LocalDate): LocalDate = when (this) {
        DAY -> day
        WEEK -> day.minusDays(day.dayOfWeek.value - 1L)
        MONTH -> day.withDayOfMonth(1)
    }
}

data class WorkRule(
    val title: String, val points: Long, val description: String = "",
    val limit: Int? = null, val window: Window = Window.DAY, val shared: Boolean = false,
    val exclusive: Boolean = false, val minutes: Int? = null,
    val photos: PhotoMode = PhotoMode.OFF, val photoLimit: Int = 3
) {
    val valid get() = photoLimit > 0 && validText(title, 100) && points in 0..1_000_000 &&
        (description.isBlank() || validText(description, 2000)) &&
        (limit == null || limit in 1..10000) && (minutes == null || minutes in 1..MAX_WORK_MINUTES)
}

enum class PhotoMode { OFF, OPTIONAL, REQUIRED }
data class PhotoRef(val id: Long, val submission: Long?, val available: Boolean)
data class WorkStep(val state: TaskState, val at: Long?, val note: String, val byParent: Boolean, val event: Long)

data class WorkRun(
    val id: Long, val task: DemoTask, val title: String, val description: String,
    val rate: Long, val startDay: LocalDate?, val free: Boolean, val maxMillis: Long?,
    val state: TaskState, val spent: Long, val since: Long?, val awarded: Long,
    val steps: List<WorkStep> = emptyList(),
    val mode: PhotoMode = PhotoMode.OFF, val photoLimit: Int = 3,
    val photos: List<PhotoRef> = emptyList()
) {
    val drafts get() = photos.filter { it.submission == null && it.available }
    val canSubmit get() = drafts.size <= photoLimit && when (mode) {
        PhotoMode.OFF -> drafts.isEmpty()
        PhotoMode.OPTIONAL -> true
        PhotoMode.REQUIRED -> drafts.isNotEmpty()
    }
    fun elapsed(at: Long): Long = spent + (since?.let { (at - it).coerceAtLeast(0) } ?: 0)
}

data class WorkBoard(
    val rules: Map<DemoTask, WorkRule> = emptyMap(),
    val overrides: Map<DemoTask, Long> = emptyMap(),
    val runs: List<WorkRun> = emptyList(),
    val blocked: Set<DemoTask> = emptySet(),
    val full: Set<DemoTask> = emptySet(),
    val proposals: List<Proposal> = emptyList(),
    val retentionDays: Int = 90
) {
    fun open(task: DemoTask) = runs.lastOrNull { it.task == task && it.state.open }
}

fun DemoAccounts.rateFor(task: DemoTask) =
    work.overrides[task] ?: work.rules[task]?.points ?: catalog[task]?.reward ?: task.points
