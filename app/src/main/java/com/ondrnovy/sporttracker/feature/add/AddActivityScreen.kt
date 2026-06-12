package com.ondrnovy.sporttracker.feature.add

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ondrnovy.sporttracker.R
import com.ondrnovy.sporttracker.core.ui.components.icon
import com.ondrnovy.sporttracker.core.ui.components.label
import com.ondrnovy.sporttracker.core.ui.util.formatAsDate
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.validation.FieldError

@Composable
fun AddActivityRoute(
    onNavigateBack: () -> Unit,
    viewModel: AddActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AddActivityEffect.Saved -> onNavigateBack()
                is AddActivityEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(context.getString(effect.messageResId))
            }
        }
    }

    AddActivityScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActivityScreen(
    state: AddActivityState,
    snackbarHostState: SnackbarHostState,
    onEvent: (AddActivityEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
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
                onValueChange = { onEvent(AddActivityEvent.NameChanged(it)) },
                label = { Text(stringResource(R.string.field_name_label)) },
                placeholder = { FieldPlaceholder(stringResource(R.string.field_name_hint)) },
                singleLine = true,
                isError = state.errors.name != null,
                supportingText = state.errors.name?.let { { Text(stringResource(it.messageRes)) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.place,
                onValueChange = { onEvent(AddActivityEvent.PlaceChanged(it)) },
                label = { Text(stringResource(R.string.field_location_label)) },
                placeholder = { FieldPlaceholder(stringResource(R.string.field_location_hint)) },
                singleLine = true,
                isError = state.errors.place != null,
                supportingText = state.errors.place?.let { { Text(stringResource(it.messageRes)) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            DateField(
                date = state.date,
                onDateChange = { onEvent(AddActivityEvent.DateChanged(it)) },
            )

            DurationField(
                hours = state.hours,
                minutes = state.minutes,
                error = state.errors.duration,
                onHoursChange = { onEvent(AddActivityEvent.HoursChanged(it)) },
                onMinutesChange = { onEvent(AddActivityEvent.MinutesChanged(it)) },
            )

            StorageSelector(
                selected = state.storageType,
                remoteAvailable = state.isRemoteAvailable,
                onSelect = { onEvent(AddActivityEvent.StorageTypeChanged(it)) },
            )

            Button(
                onClick = { onEvent(AddActivityEvent.SaveClicked) },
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
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

/** Faint hint text shared by every form field, so placeholders read clearly as hints. */
@Composable
private fun FieldPlaceholder(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    date: Long,
    onDateChange: (Long) -> Unit,
) {
    var showPicker by remember { mutableStateOf(false) }

    // A read-only text field with a transparent tap overlay: it keeps the Material
    // text-field look of the other inputs while opening the picker instead of the keyboard.
    Box {
        OutlinedTextField(
            value = date.formatAsDate(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.field_date_label)) },
            trailingIcon = {
                Icon(Icons.Filled.CalendarToday, contentDescription = null)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showPicker = true },
        )
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let(onDateChange)
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState)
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
            text = stringResource(R.string.field_duration_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = hours,
                onValueChange = onHoursChange,
                label = { Text(stringResource(R.string.field_hours_label)) },
                placeholder = { FieldPlaceholder(stringResource(R.string.hint_hours)) },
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
                label = { Text(stringResource(R.string.field_minutes_label)) },
                placeholder = { FieldPlaceholder(stringResource(R.string.hint_minutes)) },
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
                text = stringResource(error.messageRes),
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
            text = stringResource(R.string.field_storage_label),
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
                    label = { Text(type.label()) },
                )
            }
        }
        if (!remoteAvailable) {
            Text(
                text = stringResource(R.string.storage_remote_requires),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

@get:StringRes
private val FieldError.messageRes: Int
    get() = when (this) {
        FieldError.REQUIRED -> R.string.error_field_required
        FieldError.MUST_BE_POSITIVE -> R.string.error_duration_positive
    }
