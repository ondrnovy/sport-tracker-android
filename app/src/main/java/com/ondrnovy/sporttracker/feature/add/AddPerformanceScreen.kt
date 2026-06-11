package com.ondrnovy.sporttracker.feature.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ondrnovy.sporttracker.core.ui.components.icon
import com.ondrnovy.sporttracker.core.ui.components.label
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.validation.FieldError

@Composable
fun AddPerformanceRoute(
    onNavigateBack: () -> Unit,
    viewModel: AddPerformanceViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AddPerformanceEffect.Saved -> onNavigateBack()
                is AddPerformanceEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    AddPerformanceScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPerformanceScreen(
    state: AddPerformanceState,
    snackbarHostState: SnackbarHostState,
    onEvent: (AddPerformanceEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New performance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onEvent(AddPerformanceEvent.NameChanged(it)) },
                label = { Text("Activity name") },
                placeholder = { Text("Morning run") },
                singleLine = true,
                isError = state.errors.name != null,
                supportingText = state.errors.name?.let { { Text(it.asText()) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.place,
                onValueChange = { onEvent(AddPerformanceEvent.PlaceChanged(it)) },
                label = { Text("Location") },
                placeholder = { Text("Stromovka park") },
                singleLine = true,
                isError = state.errors.place != null,
                supportingText = state.errors.place?.let { { Text(it.asText()) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            DurationField(
                hours = state.hours,
                minutes = state.minutes,
                error = state.errors.duration,
                onHoursChange = { onEvent(AddPerformanceEvent.HoursChanged(it)) },
                onMinutesChange = { onEvent(AddPerformanceEvent.MinutesChanged(it)) },
            )

            StorageSelector(
                selected = state.storageType,
                remoteAvailable = state.isRemoteAvailable,
                onSelect = { onEvent(AddPerformanceEvent.StorageTypeChanged(it)) },
            )

            Button(
                onClick = { onEvent(AddPerformanceEvent.SaveClicked) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("Save performance")
                }
            }
        }
    }
}

@Composable
private fun DurationField(
    hours: String,
    minutes: String,
    error: FieldError?,
    onHoursChange: (String) -> Unit,
    onMinutesChange: (String) -> Unit,
) {
    Column {
        Text(
            text = "Duration",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = hours,
                onValueChange = onHoursChange,
                label = { Text("Hours") },
                placeholder = {
                    Text(
                        text = "0–23",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                },
                singleLine = true,
                isError = error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = minutes,
                onValueChange = onMinutesChange,
                label = { Text("Minutes") },
                placeholder = {
                    Text(
                        text = "0–59",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                },
                singleLine = true,
                isError = error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        if (error != null) {
            Text(
                text = error.asText(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StorageSelector(
    selected: StorageType,
    remoteAvailable: Boolean,
    onSelect: (StorageType) -> Unit,
) {
    Column {
        Text(
            text = "Save to",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = StorageType.entries
            options.forEachIndexed { index, type ->
                val enabled = type != StorageType.REMOTE || remoteAvailable
                SegmentedButton(
                    selected = type == selected,
                    onClick = { onSelect(type) },
                    enabled = enabled,
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    icon = {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    label = { Text(type.label) },
                )
            }
        }
        if (!remoteAvailable) {
            Text(
                text = "Remote requires a Firebase configuration.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

private fun FieldError.asText(): String = when (this) {
    FieldError.REQUIRED -> "This field is required"
    FieldError.MUST_BE_POSITIVE -> "Enter a duration greater than zero"
}
