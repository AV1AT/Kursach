package org.example.project

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.SupportingPaneSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberSupportingPaneSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.example.project.presentation.board.BoardStrategyHandler
import org.example.project.presentation.details.ScheduleDetailsScreen
import org.example.project.presentation.ui.theme.AppTheme
import org.example.project.presentation.viewmodels.DatePickerViewModel
import org.example.project.presentation.viewmodels.DateTimePickerColors
import org.example.project.presentation.viewmodels.DateTimePickerDefaults
import org.example.project.presentation.viewmodels.RequestViewModel
import org.example.project.presentation.viewmodels.ScheduleViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun App() {
    AppTheme(false) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.systemBars.exclude(WindowInsets.navigationBars),
        ) { innerPadding ->
            MainScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            )
        }
    }
}

@Serializable
object ScheduleBoard : NavKey

@Serializable
data class ScheduleDetails(val data: Day) : NavKey

@Serializable
data class Day(val day: Int, val list: List<String>)

private val navigationConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ScheduleBoard::class, ScheduleBoard.serializer())
            subclass(ScheduleDetails::class, ScheduleDetails.serializer())
        }
    }
}
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun MainScreen(modifier: Modifier) {
    val windowAdaptiveInfo = currentWindowAdaptiveInfo()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp, verticalPartitionSpacerSize = 0.dp)
    }
    val supportingPaneStrategy = rememberSupportingPaneSceneStrategy<NavKey>(
        backNavigationBehavior = BackNavigationBehavior.PopUntilCurrentDestinationChange,
        directive = directive
    )

    val backStack = rememberNavBackStack(navigationConfig, ScheduleBoard)//, ScheduleDetails(Day(1, emptyList()))

    val dateTimePickerDefaults = DateTimePickerDefaults(
        colors = DateTimePickerColors(
            todayDateTextColor = MaterialTheme.colorScheme.primary,
            todayDateBorderColor = MaterialTheme.colorScheme.primary,

            selectedDateTextColor = MaterialTheme.colorScheme.primary,
            selectedDateBackgroundColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),

            textSelectedSurface = MaterialTheme.colorScheme.onSurface,
            textOtherSurface = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
        )
    )

    val requestViewModel = remember { RequestViewModel() }
    val scheduleViewModel = remember { ScheduleViewModel(requestViewModel) }
    val datePickerViewModel = remember { DatePickerViewModel(dateTimePickerDefaults) }

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategy = supportingPaneStrategy,
        entryProvider = entryProvider {
            entry<ScheduleBoard>(
                metadata = SupportingPaneSceneStrategy.mainPane()
            ) {
                BoardStrategyHandler(
                    scheduleViewModel = scheduleViewModel,
                    datePickerViewModel = datePickerViewModel,
                )
            }
            entry<ScheduleDetails>(
                metadata = SupportingPaneSceneStrategy.supportingPane()
            ) {
                ScheduleDetailsScreen(
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
