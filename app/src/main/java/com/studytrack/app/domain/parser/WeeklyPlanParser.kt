package com.studytrack.app.domain.parser

import com.studytrack.app.domain.model.ParsedDay
import com.studytrack.app.domain.model.ParsedWeekPlan
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeeklyPlanParser @Inject constructor() {

    // Ordered list of weekday names we recognise
    private val dayNames = listOf(
        "monday", "tuesday", "wednesday", "thursday",
        "friday", "saturday", "sunday"
    )

    private val dayOfWeekMap = mapOf(
        "monday" to DayOfWeek.MONDAY,
        "tuesday" to DayOfWeek.TUESDAY,
        "wednesday" to DayOfWeek.WEDNESDAY,
        "thursday" to DayOfWeek.THURSDAY,
        "friday" to DayOfWeek.FRIDAY,
        "saturday" to DayOfWeek.SATURDAY,
        "sunday" to DayOfWeek.SUNDAY
    )

    /**
     * Returns true if [line] is a day heading.
     * Handles: "Friday", "FRIDAY", "### Friday", "**Friday**", "Friday:", etc.
     */
    private fun extractDayName(line: String): String? {
        // Strip markdown decorators: #, *, _, spaces, colons
        val stripped = line.trim()
            .trimStart('#', '*', '_', ' ')
            .trimEnd(':', '*', '_', ' ')
            .trim()
        val lower = stripped.lowercase()
        return if (lower in dayNames) stripped.replaceFirstChar { it.uppercase() } else null
    }

    /**
     * Returns task text if [line] is a task bullet, null otherwise.
     * Handles: "- task", "* task", "• task", plain text lines, numbered "1. task"
     */
    private fun extractTaskText(line: String): String? {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return null

        return when {
            trimmed.startsWith("- ") -> trimmed.removePrefix("- ").trim()
            trimmed.startsWith("* ") -> trimmed.removePrefix("* ").trim()
            trimmed.startsWith("• ") -> trimmed.removePrefix("• ").trim()
            trimmed.matches(Regex("^\\d+\\.\\s+.*")) -> trimmed.replace(Regex("^\\d+\\.\\s+"), "").trim()
            trimmed.startsWith("[ ] ") -> trimmed.removePrefix("[ ] ").trim()
            trimmed.startsWith("[x] ") -> trimmed.removePrefix("[x] ").trim()
            trimmed.startsWith("[X] ") -> trimmed.removePrefix("[X] ").trim()
            else -> trimmed  // treat plain text under a day heading as a task
        }.takeIf { it.isNotEmpty() }
    }

    /**
     * Assigns calendar dates to an ordered list of day names.
     * Starts from [referenceDate] (today) and assigns each day to the
     * next upcoming occurrence of that weekday, ensuring dates are always
     * moving forward (handles cross-week plans like Fri → Mon).
     */
    fun assignDates(dayNames: List<String>, referenceDate: LocalDate = LocalDate.now()): Map<String, LocalDate> {
        val result = mutableMapOf<String, LocalDate>()
        var searchFrom = referenceDate

        for (name in dayNames) {
            val targetDow = dayOfWeekMap[name.lowercase()] ?: continue
            var candidate = searchFrom
            // Advance until we reach the target day of week
            while (candidate.dayOfWeek != targetDow) {
                candidate = candidate.plusDays(1)
            }
            result[name] = candidate
            searchFrom = candidate.plusDays(1)  // next day starts search from here
        }
        return result
    }

    /**
     * Main parse function. Returns a [ParsedWeekPlan] or null if no days found.
     */
    fun parse(text: String, referenceDate: LocalDate = LocalDate.now()): ParsedWeekPlan? {
        val lines = text.lines()

        data class RawDay(val name: String, val tasks: MutableList<String> = mutableListOf())

        val rawDays = mutableListOf<RawDay>()
        var currentDay: RawDay? = null

        for (line in lines) {
            val dayName = extractDayName(line)
            if (dayName != null) {
                currentDay = RawDay(dayName)
                rawDays.add(currentDay)
                continue
            }

            if (currentDay != null) {
                val task = extractTaskText(line)
                if (task != null) {
                    currentDay.tasks.add(task)
                }
            }
        }

        if (rawDays.isEmpty()) return null

        val dateMap = assignDates(rawDays.map { it.name }, referenceDate)

        val parsedDays = rawDays.mapIndexedNotNull { _, raw ->
            val date = dateMap[raw.name] ?: return@mapIndexedNotNull null
            ParsedDay(
                dayName = raw.name,
                date = date,
                tasks = raw.tasks.filter { it.isNotBlank() }
            )
        }

        return ParsedWeekPlan(days = parsedDays)
    }
}
