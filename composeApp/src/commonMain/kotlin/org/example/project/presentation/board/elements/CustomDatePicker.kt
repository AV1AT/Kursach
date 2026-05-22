package org.example.project.presentation.board.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import aumsuschedule.composeapp.generated.resources.Res
import aumsuschedule.composeapp.generated.resources.arrow_left
import aumsuschedule.composeapp.generated.resources.arrow_right
import org.example.project.presentation.viewmodels.CalendarDate
import org.example.project.presentation.viewmodels.DatePickerViewModel
import org.example.project.presentation.viewmodels.DateTimePickerColors
import org.jetbrains.compose.resources.painterResource

@Composable
fun CustomDatePicker(
    viewModel: DatePickerViewModel,
    modifier: Modifier = Modifier,
) {
    val state = viewModel.uiState.collectAsState()

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Календарь",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = viewModel.getMonthName(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledIconButton(onClick = { viewModel.subtractMonth() }) {
                        Icon(
                            painter = painterResource(Res.drawable.arrow_left),
                            contentDescription = "Предыдущий месяц"
                        )
                    }
                    FilledIconButton(onClick = { viewModel.addMonth() }) {
                        Icon(
                            painter = painterResource(Res.drawable.arrow_right),
                            contentDescription = "Следующий месяц"
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                for (day in viewModel.defaults.dayOfWeekNames.names) {
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.take(2),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }

            val calendarDates = state.value.calendarDates
            for (i in calendarDates.indices step 7) {
                Row(
                    modifier = Modifier.padding(vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (j in i until i + 7) {
                        val calendarDate = calendarDates[j]
                        val colors = viewModel.defaults.colors
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                                .aspectRatio(1f)
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .datePickerBoxToday(calendarDate, colors)
                                .datePickerBoxSelected(calendarDate, colors)
                                .clickable { viewModel.selectDate(calendarDate.date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = calendarDate.day.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (calendarDate.isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                color = when {
                                    calendarDate.isSelected -> colors.selectedDateTextColor
                                    calendarDate.isToday -> colors.todayDateTextColor
                                    calendarDate.isCurrentMonth -> colors.textSelectedSurface
                                    else -> colors.textOtherSurface
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.datePickerBoxToday(
    date: CalendarDate,
    dateTimePickerColors: DateTimePickerColors
): Modifier {
    return if (date.isToday) {
        border(1.dp, dateTimePickerColors.todayDateBorderColor, shape = RoundedCornerShape(16.dp))
    } else {
        this
    }
}

private fun Modifier.datePickerBoxSelected(
    date: CalendarDate,
    dateTimePickerColors: DateTimePickerColors
): Modifier {
    return if (date.isSelected) {
        background(dateTimePickerColors.selectedDateBackgroundColor, shape = RoundedCornerShape(16.dp))
    } else {
        this
    }
}
