package org.example.project.modules

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.example.project.common.InvalidParameters
import org.example.project.common.Resource
import org.example.project.common.ServerError
import org.example.project.extensions.respondError
import org.example.project.model.Lesson
import org.example.project.model.ScheduleDbo
import org.example.project.model.localTimeJson
import org.example.project.services.ScheduleService
import org.example.project.services.convertSchedule
import org.example.project.services.filterSchedule
import org.example.project.services.getGroups
import kotlin.collections.filter
import kotlin.collections.orEmpty

fun Application.apiModule() {
    val service = ScheduleService()

    install(CORS) {
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)

        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)

        allowCredentials = true

        anyHost()
    }
    install(ContentNegotiation){
        json(localTimeJson)
    }

    routing {
        route("/api") {
            get("/groups") {
                when (val globalSchedule = service.getSchedule()) {
                    is Resource.Success -> {
                        val groups = globalSchedule.data.getGroups()
                        call.respond(groups)
                    }
                    is Resource.Error -> call.respondError(ServerError)
                }
            }
            get("/schedule") {
                val group = call.request.queryParameters["group"] ?: return@get call.respondError(InvalidParameters)
                when (val globalSchedule = service.getSchedule()) {
                    is Resource.Success -> {
                        val localSchedule = globalSchedule.data.filterSchedule(group).convertSchedule()
                        printSchedule(localSchedule)
                        call.respond(localSchedule)
                    }
                    is Resource.Error -> call.respondError(ServerError)
                }
            }

        }
    }
}

private fun printSchedule(localSchedule: ScheduleDbo) {
    localSchedule.groups.forEach { groupDbo ->
        groupDbo.days.forEach { day ->
            println(day.date)
            getLessonsMarks(localSchedule, day.date).forEach { pair ->
                println("${pair.key.first} - ${pair.value.joinToString(" ") { it.subject }}")
            }
        }
    }
}

fun getLessonsMarks(localSchedule: ScheduleDbo, date: LocalDate): Map<Pair<LocalTime, LocalTime>, List<Lesson>> {
    val days = localSchedule.groups.flatMap { it.days }

    val scheduleTimeMarks: List<Pair<LocalTime, LocalTime>> =
        days.flatMap { it.lessons }
            .map { it.timeStart to it.timeEnd }
            .distinct()
            .sortedBy { it.first }

    val currentDateLessons =
        days.firstOrNull { it.date == date }?.lessons.orEmpty()

    val lessonMarks =
        scheduleTimeMarks.associateWith { time ->
            currentDateLessons.filter {
                it.timeStart == time.first && it.timeEnd == time.second
            }
        }

    return lessonMarks
        .toList()
        .dropLastWhile { (_, lessons) -> lessons.isEmpty() }
        .toMap()
}