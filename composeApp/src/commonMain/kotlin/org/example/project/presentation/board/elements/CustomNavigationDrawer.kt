package org.example.project.presentation.board.elements

import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.example.project.presentation.board.ScheduleBoardScreen
import org.example.project.presentation.board.SchedulePickerScreen
import org.example.project.presentation.viewmodels.DatePickerViewModel
import org.example.project.presentation.viewmodels.DateTimePickerColors
import org.example.project.presentation.viewmodels.DateTimePickerDefaults
import org.example.project.presentation.viewmodels.ScheduleViewModel

@Composable
@Suppress("Deprecation")
fun rememberCustomDrawerState(
    initialValue: DrawerValue,
    drawerWidth: Dp,
    confirmStateChange: (DrawerValue) -> Boolean = { true }
): AnchoredDraggableState<DrawerValue> {
    val density = LocalDensity.current

    return remember {
        AnchoredDraggableState(
            initialValue = initialValue,
            snapAnimationSpec = TweenSpec(durationMillis = 256),
            decayAnimationSpec = exponentialDecay(),
            confirmValueChange = confirmStateChange,
            positionalThreshold = { distance -> distance * 0.5f },
            velocityThreshold = {
                with(density) { 400.dp.toPx() }
            }
        )
    }.apply {
        updateAnchors(
            DraggableAnchors {
                DrawerValue.Closed at 0f
                DrawerValue.Open at with(density) { drawerWidth.toPx() }
            }
        )
    }
}

suspend fun AnchoredDraggableState<DrawerValue>.open() {
    animateTo(DrawerValue.Open)
}

suspend fun AnchoredDraggableState<DrawerValue>.close() {
    animateTo(DrawerValue.Closed)
}

@Composable
fun CustomNavigationDrawer(
    scheduleViewModel: ScheduleViewModel,
    datePickerViewModel: DatePickerViewModel,


    modifier: Modifier = Modifier,

    drawerWidth: Dp,
    state: AnchoredDraggableState<DrawerValue>
) {

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val drawerWidthPx = remember(drawerWidth, density) {
        with(density) { drawerWidth.toPx() }
    }

    val visibleDrawerWidthDp by remember {
        derivedStateOf {
            val visiblePx = state.offset.coerceIn(0f, drawerWidthPx)
            with(density) { visiblePx.toDp() }
        }
    }

    val drawerTranslationPx by remember {
        derivedStateOf {
            state.offset - drawerWidthPx
        }
    }

    Box(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.width(visibleDrawerWidthDp - 8.dp).fillMaxHeight()) //8dp of padding to start
            Box(modifier = Modifier.fillMaxHeight().weight(1f)){
                ScheduleBoardScreen(scheduleViewModel, datePickerViewModel)
            }
        }

        PermanentDrawerSheet(
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    translationX =
                        if (layoutDirection == LayoutDirection.Rtl) -drawerTranslationPx
                        else drawerTranslationPx
                },
//                .anchoredDraggable(
//                    state = state,
//                    orientation = Orientation.Horizontal,
//                    reverseDirection = layoutDirection == LayoutDirection.Rtl
//                ),
            content = { SchedulePickerScreen(scheduleViewModel, datePickerViewModel) }
        )
    }
}