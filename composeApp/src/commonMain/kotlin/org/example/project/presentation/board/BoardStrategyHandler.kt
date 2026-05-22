package org.example.project.presentation.board

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import aumsuschedule.composeapp.generated.resources.Res
import aumsuschedule.composeapp.generated.resources.menu
import kotlinx.coroutines.launch
import org.example.project.presentation.board.elements.CustomNavigationDrawer
import org.example.project.presentation.board.elements.close
import org.example.project.presentation.board.elements.open
import org.example.project.presentation.board.elements.rememberCustomDrawerState
import org.example.project.presentation.viewmodels.DatePickerViewModel
import org.example.project.presentation.viewmodels.DateType
import org.example.project.presentation.viewmodels.ScheduleViewModel
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardStrategyHandler(scheduleViewModel: ScheduleViewModel, datePickerViewModel: DatePickerViewModel) {
    val state = datePickerViewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    val drawerWidth = 320.dp
    val drawerState = rememberCustomDrawerState(
        initialValue = DrawerValue.Open,
        drawerWidth = drawerWidth
    )

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (drawerState.currentValue != DrawerValue.Open) scope.launch { drawerState.open() }
                            else scope.launch { drawerState.close() }
                        }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.menu),
                            contentDescription = "Открыть меню"
                        )
                    }
                },
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Расписание",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = datePickerViewModel.getSelectedDateText(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    AssistChip(
                        onClick = { datePickerViewModel.selectDate(state.value.todayDay) },
                        label = { Text("Сегодня") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DateType.entries.forEach { option ->
                        val selected = state.value.dateType == option
                        AssistChip(
                            onClick = { datePickerViewModel.selectDateType(option) },
                            label = { Text(option.label) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                labelColor = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        )
                    }
                }
            }

            CustomNavigationDrawer(
                scheduleViewModel = scheduleViewModel,
                datePickerViewModel = datePickerViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                drawerWidth = drawerWidth,
                state = drawerState,
            )
        }
    }
}
