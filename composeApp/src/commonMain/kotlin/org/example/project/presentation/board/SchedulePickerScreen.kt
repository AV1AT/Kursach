package org.example.project.presentation.board

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.example.project.presentation.board.elements.CustomDatePicker
import org.example.project.presentation.viewmodels.DatePickerViewModel
import org.example.project.presentation.viewmodels.ScheduleViewModel
import org.example.project.presentation.viewmodels.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulePickerScreen(scheduleViewModel: ScheduleViewModel, datePickerViewModel: DatePickerViewModel) {
    val state = scheduleViewModel.groupsUiState.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        CustomDatePicker(
            modifier = Modifier.fillMaxWidth(),
            viewModel = datePickerViewModel
        )

        when (state) {
            UiState.Loading -> LoadingTextField(
                modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                label = "Loading groups",
            )
            is UiState.Error -> Text("Error loading groups")
            is UiState.Success<List<String>> -> {
                StringDropdownTextField(
                    //modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                    options = state.data,
                    label = "Group",
                    selected = "",
                    onSelectedChange = { scheduleViewModel.setSelectedGroup(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadingTextField(
    label: String,
    modifier: Modifier = Modifier
){
    TextField(
        modifier = modifier,
        state = rememberTextFieldState(),
        readOnly = true,
        lineLimits = TextFieldLineLimits.SingleLine,
        label = { Text(label) },
        trailingIcon = {
            CircularProgressIndicator()
        },
        colors = ExposedDropdownMenuDefaults.textFieldColors(),
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StringDropdownTextField(
    options: List<String>,
    label: String,
    selected: String,
    onSelectedChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val textFieldState = rememberTextFieldState(selected)

    val filteredOptions = options.filter { it.contains(textFieldState.text.toString(), ignoreCase = true) }

    val (allowExpanded, setExpanded) = remember { mutableStateOf(false) }
    val expanded = allowExpanded && filteredOptions.isNotEmpty()

    LaunchedEffect(textFieldState.text) {
        options.firstOrNull { it == textFieldState.text.toString() }?.let {
            onSelectedChange(it)
        }
    }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = setExpanded) {
        TextField(
            modifier = modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            state = textFieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded,
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.SecondaryEditable),
                )
            },
            isError = !options.any { it == textFieldState.text.toString() } && textFieldState.text.isNotEmpty(),
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(
            modifier = Modifier.heightIn(max = 280.dp),
            expanded = expanded,
            onDismissRequest = { setExpanded(false) },
        ) {
            filteredOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        textFieldState.setTextAndPlaceCursorAtEnd(option)
                        setExpanded(false)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}