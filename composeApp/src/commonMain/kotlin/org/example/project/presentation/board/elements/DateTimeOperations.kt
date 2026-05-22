/*
package org.example.project.presentation.board.elements

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.until
import kotlin.time.Clock

enum class DateType(val label: String, val columns: Int) {
    Month("Месяц", 7),
    TwoWeeks("2 Недели",  7),

    OneWeek("1 Неделя",  7),
    FourDays("4 Дня",  4),
    OneDay("1 День", 1),
}

object DateTimeOperations {
    private var dateTimePickerDefaults = DateTimePickerDefaults()

    fun setDateTimePickerDefaults(dateTimePickerDefaults: DateTimePickerDefaults) {
        DateTimeOperations.dateTimePickerDefaults = dateTimePickerDefaults
    }

    fun getLocalDate(): LocalDate {
        return Clock.System.now().toLocalDateTime(dateTimePickerDefaults.timeZone).date
    }

    fun LocalDate.addMonth(): LocalDate {
        return this.plus(1, DateTimeUnit.MONTH)
    }

    fun LocalDate.subtractMonth(): LocalDate {
        return this.minus(1, DateTimeUnit.MONTH)
    }

    fun LocalDate.getMonthName(): String {
        return dateTimePickerDefaults.monthNames.names[this.month.ordinal] + " " + this.year
    }

    private fun getNumberOfDaysInMonth(localDate: LocalDate): Int {
        val start = LocalDate(localDate.year, localDate.month, 1)
        val end = start.plus(1, DateTimeUnit.MONTH)
        return start.until(end, DateTimeUnit.DAY).toInt()
    }

    fun getCalendarDates(localDate: LocalDate): List<CalendarDate> {
        val firstDayOfTheMonth = LocalDate(localDate.year, localDate.month, 1)
        val numberOfDaysInMonth = getNumberOfDaysInMonth(localDate)
        val today = getLocalDate()
        val selectedMonth = localDate.month
        val selectedYear = localDate.year

        val calendarDates = mutableListOf<CalendarDate>()

        val firstDayOfWeek = firstDayOfTheMonth.dayOfWeek.ordinal
        val daysFromPreviousMonth = if (firstDayOfWeek == 0) 0 else firstDayOfWeek

        val previousMonth = localDate.minus(1, DateTimeUnit.MONTH)
        val numberOfDaysInPreviousMonth = getNumberOfDaysInMonth(previousMonth)
        for (i in daysFromPreviousMonth downTo 1) {
            val date = LocalDate(previousMonth.year, previousMonth.month, numberOfDaysInPreviousMonth - i + 1)
            calendarDates.add(CalendarDate(date, date.dayOfWeek,
                date.day, false, date == today, false, isDisabled = date in dateTimePickerDefaults.disabledLocalDates || (dateTimePickerDefaults.disablePastDates && date < today)))
        }

        for (day in 1..numberOfDaysInMonth) {
            val date = LocalDate(selectedYear, selectedMonth, day)
            calendarDates.add(CalendarDate(date, date.dayOfWeek, day, true, date == today, false, isDisabled = date in dateTimePickerDefaults.disabledLocalDates || (dateTimePickerDefaults.disablePastDates && date < today)))
        }
        // rn it works but it fills until end of line month
        // can we fill until 42 days(6 by 7 grid)
        val nextMonth = localDate.plus(1, DateTimeUnit.MONTH)
        var day = 1

        while (calendarDates.size < 42) {
            val date = LocalDate(nextMonth.year, nextMonth.month, day)
            calendarDates.add(
                CalendarDate(
                    date,
                    date.dayOfWeek,
                    day,
                    false,
                    date == today,
                    false,
                    isDisabled = date in dateTimePickerDefaults.disabledLocalDates ||
                            (dateTimePickerDefaults.disablePastDates && date < today)
                )
            )
            day++
        }
        return calendarDates
    }
}

data class DateTimePickerColors(
    val selectedDateColor: Color,
    val disabledDateColor: Color,
    val todayDateBorderColor: Color,
    val textDisabledDateColor: Color,
    val textSelectedDateColor: Color,
    val textTodayDateColor: Color,
    val textCurrentMonthDateColor: Color,
    val textOtherColor: Color,
)

data class CalendarDate(
    val date: LocalDate,
    val dayOfWeek: DayOfWeek,
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    var isSelected: Boolean,
    var isDisabled: Boolean = false
)

data class DateTimePickerDefaults(
    val monthNames: MonthNames = MonthNames(
        january = "Январь",
        february = "Февраль",
        march = "Март",
        april = "Апрель",
        may = "Май",
        june = "Июнь",
        july = "Июль",
        august = "Август",
        september = "Сентябрь",
        october = "Октябрь",
        november = "Ноябрь",
        december = "Декабрь"
    ),
    val dayOfWeekNames: DayOfWeekNames = DayOfWeekNames(
        monday = "Понедельник",
        tuesday = "Вторник",
        wednesday = "Среда",
        thursday = "Четверг",
        friday = "Пятница",
        saturday = "Суббота",
        sunday = "Воскресенье"
    ),
    val timeZone: TimeZone = TimeZone.currentSystemDefault(),
    var disabledDates: List<String> = emptyList(),
    var disablePastDates: Boolean = false,
    val formater: DateTimeFormat<LocalDate> = LocalDate.Format {
        dayOfWeek(dayOfWeekNames)
        chars(", ")
        date(LocalDate.Format {
            monthName(monthNames)
            chars(" ")
            day()
        })
    }
)*/
