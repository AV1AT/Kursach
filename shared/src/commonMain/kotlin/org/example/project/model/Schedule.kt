package org.example.project.model

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import org.example.project.serializers.LocalDateTimeSerializer
import org.example.project.serializers.LocalTimeSerializer

@Serializable
data class Schedule(
    val weeks: List<WeekInfo>,
    val storedAt: Long
)
@Serializable
data class WeekInfo(
    val number: Int,
    val start: String,
    val end: String,
    val groups: List<Group>,
)
@Serializable
data class Group(
    val name: String,
    val days: List<Day>,
)
@Serializable
data class Day(
    val number: Int,
    val lessons: List<Lesson>,
)
@Serializable
data class Lesson(
    val subject: String,
    val type: String,
    val subGroup: Int,
    @Serializable(with = LocalTimeSerializer::class) val timeStart: LocalTime,
    @Serializable(with = LocalTimeSerializer::class) val timeEnd: LocalTime,
    val auditories: List<String>,
    val teachers: List<String>
)


val localTimeJson = Json {
    serializersModule = SerializersModule {
        contextual(LocalTime::class, LocalTimeSerializer)
        contextual(LocalDateTime::class, LocalDateTimeSerializer)
    }
}