package com.ondrnovy.sporttracker.feature.list

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ondrnovy.sporttracker.R
import com.ondrnovy.sporttracker.core.ui.theme.SportTrackerTheme
import com.ondrnovy.sporttracker.core.ui.util.formatMedium
import com.ondrnovy.sporttracker.core.ui.util.toActivityLocalDate
import com.ondrnovy.sporttracker.core.ui.util.todayUtcMillis
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes

@Composable
fun ActivityListRoute(
    onAddActivity: () -> Unit,
    viewModel: ActivityListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ActivityListEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(context.getString(effect.messageResId))
            }
        }
    }

    ActivityListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onAddActivity = onAddActivity,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityListScreen(
    state: ActivityListState,
    snackbarHostState: SnackbarHostState,
    onEvent: (ActivityListEvent) -> Unit,
    onAddActivity: () -> Unit,
) {
    // In landscape, vertical space is scarce, so the filter chips move up into the app
    // bar's actions slot (title left, filters right on one row) instead of taking their
    // own row below it.
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    if (isLandscape) {
                        FilterChips(
                            selected = state.filter,
                            onSelect = { onEvent(ActivityListEvent.FilterSelected(it)) },
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddActivity,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.action_add)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            if (!isLandscape) {
                FilterRow(
                    selected = state.filter,
                    onSelect = { onEvent(ActivityListEvent.FilterSelected(it)) },
                )
            }

            if (!state.isRemoteAvailable) {
                RemoteUnavailableBanner()
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState()
                    state.isEmpty -> EmptyState(filter = state.filter)
                    else -> ActivityList(
                        items = state.activities,
                        onDelete = { onEvent(ActivityListEvent.DeleteRequested(it)) },
                    )
                }
            }
        }
    }
}

/** Portrait: chips on their own row below the app bar. */
@Composable
private fun FilterRow(
    selected: StorageFilter,
    onSelect: (StorageFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChips(
        selected = selected,
        onSelect = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChips(
    selected: StorageFilter,
    onSelect: (StorageFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StorageFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(stringResource(filter.labelRes)) },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ActivityList(
    items: List<Activity>,
    onDelete: (Activity) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Group by the chosen day, newest day first. Within a day the items keep their source
    // order (createdAt-descending), so the most recently logged activity sits on top.
    val groups = remember(items) {
        items.groupBy { it.date.toActivityLocalDate() }
            .entries
            .sortedByDescending { it.key }
    }
    // Resolved once per composition rather than per header, and stable for "Today"/"Yesterday".
    val today = remember { LocalDate.now() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        groups.forEach { (date, dayItems) ->
            stickyHeader(key = "header-$date") {
                DateHeader(date = date, today = today)
            }
            items(items = dayItems, key = { it.id }) { activity ->
                ActivityCard(
                    activity = activity,
                    onDelete = { onDelete(activity) },
                )
            }
        }
    }
}

@Composable
private fun DateHeader(date: LocalDate, today: LocalDate) {
    val label = when (date) {
        today -> stringResource(R.string.date_today)
        today.minusDays(1) -> stringResource(R.string.date_yesterday)
        else -> date.formatMedium()
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp, bottom = 6.dp, start = 4.dp),
    )
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(
    filter: StorageFilter,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.FitnessCenter,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(
                when (filter) {
                    StorageFilter.ALL -> R.string.empty_all_title
                    StorageFilter.LOCAL -> R.string.empty_local_title
                    StorageFilter.REMOTE -> R.string.empty_remote_title
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(R.string.empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun RemoteUnavailableBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.remote_unavailable),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@get:StringRes
private val StorageFilter.labelRes: Int
    get() = when (this) {
        StorageFilter.ALL -> R.string.filter_all
        StorageFilter.LOCAL -> R.string.storage_local
        StorageFilter.REMOTE -> R.string.storage_remote
    }

@Preview(name = "Portrait", showBackground = true)
@Preview(name = "Landscape", showBackground = true, widthDp = 720, heightDp = 360)
@Composable
private fun ActivityListPreview() {
    SportTrackerTheme {
        ActivityListScreen(
            state = ActivityListState(
                isLoading = false,
                activities = listOf(
                    Activity("1", "Morning run", "Stromovka", 42.minutes, todayUtcMillis(), StorageType.LOCAL, 2),
                    Activity("2", "Swim", "Podolí", 35.minutes, todayUtcMillis(), StorageType.REMOTE, 1),
                    Activity("3", "Cycling", "Říčany", 95.minutes, todayUtcMillis() - 86_400_000L, StorageType.LOCAL, 0),
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddActivity = {},
        )
    }
}
