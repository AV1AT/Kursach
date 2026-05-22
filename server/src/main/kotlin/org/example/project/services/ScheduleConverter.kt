package org.example.project.services

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.plus
import org.example.project.common.AppError
import org.example.project.common.Resource
import org.example.project.model.DaysDbo
import org.example.project.model.GroupDbo
import org.example.project.model.Schedule
import org.example.project.model.ScheduleDbo

fun Schedule.filterSchedule(group: String): Schedule {
    return this.copy(
        weeks = this.weeks.mapNotNull { week ->
            val filteredGroups = week.groups.filter { it.name == group }
            if (filteredGroups.isNotEmpty()) week.copy(groups = filteredGroups)
            else null
        }
    )
}

fun Schedule.getGroups(): List<String> {
    return this.weeks.flatMap { it.groups }.map { it.name }.distinct()
}

fun Schedule.convertSchedule(): ScheduleDbo {
    return ScheduleDbo(
        storedAt = this.storedAt,
        groups = this.weeks.flatMap { week ->
            val formatter = LocalDate.Format {
                day(padding = Padding.NONE)
                char('-')
                monthNumber()
                char('-')
                year()
            }
            val startDateTime = LocalDate.parse(week.start, formatter)

            week.groups.map { group ->
                GroupDbo(
                    name = group.name,
                    days = group.days.map { day ->
                        val date = startDateTime.plus(day.number - 1, DateTimeUnit.DAY)

                        DaysDbo(
                            date = date,
                            lessons = day.lessons
                        )
                    }
                )
            }
        }
    )
}
