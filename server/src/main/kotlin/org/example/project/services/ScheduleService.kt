package org.example.project.services

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders.ContentEncoding
import io.ktor.serialization.kotlinx.json.json
import io.netty.handler.codec.compression.StandardCompressionOptions.gzip
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.example.project.common.Resource
import org.example.project.model.Day
import org.example.project.model.Group
import org.example.project.model.Lesson
import org.example.project.model.Schedule
import org.example.project.model.WeekInfo
import org.example.project.model.localTimeJson
import java.io.File
import kotlin.time.Clock

class ScheduleService {
    val storage = File("storage.json")

    suspend fun getSchedule(): Resource<Schedule> {
        val instant = Clock.System.now().toEpochMilliseconds()

        return Resource.Success(
        data = if (storage.exists()){
                val stored = localTimeJson.decodeFromString<Schedule>(storage.readText())
                if (stored.storedAt - instant < 0) updateSchedule()
                else stored
            } else updateSchedule()
        )
    }

    private suspend fun updateSchedule() : Schedule {
        val instant = Clock.System.now().toEpochMilliseconds()

        val client = HttpClient(OkHttp) {
            install(ContentEncoding) { gzip() }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 30_000
            }
        }
        val response = client.get("https://conference.aumsu.ru/rasp/rasp_max/rasp.json")
        val content = Json.parseToJsonElement(response.bodyAsText()).jsonArray

        val schedule = Schedule(
            storedAt = instant + 86_400_000L, // Adding 1 day
            weeks = content.map { obj ->
                val timetable = obj.jsonObject["timetable"]!!.jsonArray.first()
                WeekInfo(
                    number = timetable.jsonObject["week_number"]!!.jsonPrimitive.int,
                    start = timetable.jsonObject["date_start"]!!.jsonPrimitive.content,
                    end = timetable.jsonObject["date_end"]!!.jsonPrimitive.content,
                    groups = timetable.jsonObject["groups"]!!.jsonArray.map { groupObj ->
                        Group(
                            name = groupObj.jsonObject["group_name"]!!.jsonPrimitive.content,
                            days = groupObj.jsonObject["days"]!!.jsonArray.map { dayObj ->
                                Day(
                                    number = dayObj.jsonObject["weekday"]!!.jsonPrimitive.int,
                                    lessons = dayObj.jsonObject["lessons"]?.jsonArray?.mapNotNull { lessonObj ->
                                        try {
                                            Lesson(
                                                subject = lessonObj.jsonObject["subject"]!!.jsonPrimitive.content,
                                                type = lessonObj.jsonObject["type"]!!.jsonPrimitive.content,
                                                subGroup = lessonObj.jsonObject["subgroup"]!!.jsonPrimitive.int,
                                                timeStart = LocalTime.parse(lessonObj.jsonObject["time_start"]!!.jsonPrimitive.content),
                                                timeEnd = LocalTime.parse(lessonObj.jsonObject["time_end"]!!.jsonPrimitive.content),
                                                auditories = lessonObj.jsonObject["auditories"]!!.jsonArray.map { it.jsonObject["auditory_name"]!!.jsonPrimitive.content },
                                                teachers = lessonObj.jsonObject["teachers"]!!.jsonArray.map { it.jsonObject["teacher_name"]!!.jsonPrimitive.content }
                                            )
                                        } catch (_: Exception) {
                                            null
                                        }
                                    } ?: emptyList()
                                )
                            }
                        )
                    }
                )
            }
        )
        storage.writeText(localTimeJson.encodeToString(schedule))
        return schedule
    }
}