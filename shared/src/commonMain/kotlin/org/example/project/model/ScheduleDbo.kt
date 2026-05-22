package org.example.project.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable



@Serializable
data class ScheduleDbo(
    val groups: List<GroupDbo>,
    val storedAt: Long
)
@Serializable
data class GroupDbo(
    val name: String,
    val days: List<DaysDbo>,
)
@Serializable
data class DaysDbo(
    val date: LocalDate,
    val lessons: List<Lesson>,
)