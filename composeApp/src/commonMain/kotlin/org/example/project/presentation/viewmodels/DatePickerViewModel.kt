package org.example.project.presentation.viewmodels

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
import kotlin.time.Clock

enum class DateType(val label: String, val columns: Int) {
    Month("Месяц", 7),
    TwoWeeks("2 недели", 7),
    OneWeek("1 неделя", 7),
    FourDays("4 дня", 4),
    OneDay("1 день", 1),
}

data class DatesUiState(
    val todayDay: LocalDate,
    val selectedDay: LocalDate,
    val dateType: DateType,
    val calendarDates: List<CalendarDate> = emptyList(),
    val selectedDates: List<CalendarDate> = emptyList()
)

data class CalendarDate(
    val date: LocalDate,
    val dayOfWeek: DayOfWeek,
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    var isSelected: Boolean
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
    val formater: DateTimeFormat<LocalDate> = LocalDate.Format {
        dayOfWeek(dayOfWeekNames)
        chars(", ")
        date(LocalDate.Format {
            day()
            chars(" ")
            monthName(monthNames)
        })
    },
    val colors: DateTimePickerColors
)

data class DateTimePickerColors(
    val todayDateTextColor: Color,
    val todayDateBorderColor: Color,
    val selectedDateTextColor: Color,
    val selectedDateBackgroundColor: Color,
    val textSelectedSurface: Color,
    val textOtherSurface: Color,
)

class DatePickerViewModel(
    val defaults: DateTimePickerDefaults
) : ViewModel() {
    private val today: LocalDate = Clock.System.now().toLocalDateTime(defaults.timeZone).date
    private val _uiState = MutableStateFlow(
        DatesUiState(
            todayDay = today,
            selectedDay = today,
            dateType = DateType.TwoWeeks,
            calendarDates = emptyList(),
            selectedDates = emptyList()
        )
    )

    val uiState: StateFlow<DatesUiState> = _uiState.asStateFlow()

    init {
        updateCalendarDates()
    }

    fun getMonthName(): String {
        val selectedDay = _uiState.value.selectedDay
        return "${defaults.monthNames.names[selectedDay.month.ordinal]} ${selectedDay.year}"
    }

    fun getSelectedDateText(): String {
        return defaults.formater.format(_uiState.value.selectedDay)
    }

    fun selectDateType(type: DateType) {
        _uiState.update { state ->
            state.copy(dateType = type)
        }
        updateCalendarDates()
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { state ->
            state.copy(selectedDay = date)
        }
        updateCalendarDates()
    }

    fun addMonth() {
        _uiState.update { state ->
            state.copy(selectedDay = state.selectedDay.plus(1, DateTimeUnit.MONTH).toFirstDay())
        }
        updateCalendarDates()
    }

    fun subtractMonth() {
        _uiState.update { state ->
            state.copy(selectedDay = state.selectedDay.minus(1, DateTimeUnit.MONTH).toFirstDay())
        }
        updateCalendarDates()
    }

    fun updateCalendarDates() {
        val selectedDay = _uiState.value.selectedDay
        val selectedType = _uiState.value.dateType

        val firstOfMonth = selectedDay.toFirstDay()
        val startOffset = firstOfMonth.dayOfWeek.ordinal
        val startDate = firstOfMonth.minus(startOffset, DateTimeUnit.DAY)

        val firstDay = when (selectedType) {
            DateType.Month -> startDate
            DateType.TwoWeeks, DateType.OneWeek -> selectedDay.minus(selectedDay.dayOfWeek.ordinal, DateTimeUnit.DAY)
            DateType.FourDays, DateType.OneDay -> selectedDay
        }

        _uiState.update { state ->
            state.copy(
                calendarDates = List(42) { index ->
                    val date = startDate.plus(index, DateTimeUnit.DAY)
                    CalendarDate(
                        date = date,
                        dayOfWeek = date.dayOfWeek,
                        day = date.day,
                        isCurrentMonth = date.month == selectedDay.month,
                        isToday = date == today,
                        isSelected = date == selectedDay
                    )
                },
                selectedDates = List(
                    when (selectedType) {
                        DateType.Month -> 42
                        DateType.TwoWeeks -> 14
                        DateType.OneWeek -> 7
                        DateType.FourDays -> 4
                        DateType.OneDay -> 1
                    }
                ) { index ->
                    val date = firstDay.plus(index, DateTimeUnit.DAY)
                    CalendarDate(
                        date = date,
                        dayOfWeek = date.dayOfWeek,
                        day = date.day,
                        isCurrentMonth = date.month == selectedDay.month,
                        isToday = date == today,
                        isSelected = date == selectedDay
                    )
                }
            )
        }
    }

    private fun LocalDate.toFirstDay(): LocalDate {
        return LocalDate(year, month, 1)
    }
}
