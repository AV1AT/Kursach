package org.example.project.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.example.project.common.ClientError
import org.example.project.common.Resource
import org.example.project.model.Lesson
import org.example.project.model.ScheduleDbo

class ScheduleViewModel(
    val requestViewModel: RequestViewModel
) : ViewModel() {

    private val _groupsUiState = MutableStateFlow<UiState<List<String>>>(UiState.Loading)
    val groupsUiState = _groupsUiState.asStateFlow()

    private val _selectedGroup = MutableStateFlow<String?>(null)

    private val _scheduleUiState = MutableStateFlow<UiState<ScheduleDbo>>(UiState.Loading)
    val scheduleUiState = _scheduleUiState.asStateFlow()

    init {
        fetchGroups()

        viewModelScope.launch {
            _selectedGroup
                .filterNotNull()
                .distinctUntilChanged()
                .collect {
                    fetchSchedule()
                }
        }
    }

    fun setSelectedGroup(groupName: String) {
        _selectedGroup.value = groupName
    }

    fun fetchGroups() = fetch(_groupsUiState) {
        requestViewModel.getRequest("/api/groups")
    }

     fun fetchSchedule() =
        fetch(_scheduleUiState) {
            val group = _selectedGroup.value ?: return@fetch Resource.Error(ClientError("Group not selected"))
            requestViewModel.getRequest("/api/schedule?group=$group")
        }

    private fun <T> fetch(
        state: MutableStateFlow<UiState<T>>,
        block: suspend () -> Resource<T>
    ) {
        viewModelScope.launch {
            state.value = UiState.Loading
            when (val result = block()) {
                is Resource.Success -> state.value = UiState.Success(result.data)
                is Resource.Error -> state.value = UiState.Error(result.error.message)
            }
        }
    }


    fun getLessonsMarks(date: LocalDate): Map<Pair<LocalTime, LocalTime>, List<Lesson>> {
        return when (val state = _scheduleUiState.value) {
            is UiState.Success<ScheduleDbo> -> {
                val data = state.data

                val days = data.groups.flatMap { it.days }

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

                lessonMarks
                    .toList()
                    .dropLastWhile { (_, lessons) -> lessons.isEmpty() }
                    .toMap()
            }

            else -> emptyMap()
        }
    }

}