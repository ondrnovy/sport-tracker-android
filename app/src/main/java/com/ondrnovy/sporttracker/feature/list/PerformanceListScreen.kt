package com.ondrnovy.sporttracker.feature.list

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ondrnovy.sporttracker.core.ui.theme.SportTrackerTheme
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlin.time.Duration.Companion.minutes

@Composable
fun PerformanceListRoute(
    onAddPerformance: () -> Unit,
    viewModel: PerformanceListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PerformanceListEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    PerformanceListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onAddPerformance = onAddPerformance,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceListScreen(
    state: PerformanceListState,
    snackbarHostState: SnackbarHostState,
    onEvent: (PerformanceListEvent) -> Unit,
    onAddPerformance: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Sport Tracker") })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPerformance,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            FilterRow(
                selected = state.filter,
                onSelect = { onEvent(PerformanceListEvent.FilterSelected(it)) },
            )

            if (!state.isRemoteAvailable) {
                RemoteUnavailableBanner()
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState()
                    state.isEmpty -> EmptyState(filter = state.filter)
                    else -> PerformanceList(
                        items = state.performances,
                        onDelete = { onEvent(PerformanceListEvent.DeleteRequested(it)) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterRow(
    selected: StorageFilter,
    onSelect: (StorageFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StorageFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(filter.displayName) },
            )
        }
    }
}

@Composable
private fun PerformanceList(
    items: List<Performance>,
    onDelete: (Performance) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(items = items, key = { it.id }) { performance ->
            PerformanceCard(
                performance = performance,
                onDelete = { onDelete(performance) },
            )
        }
    }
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
            text = when (filter) {
                StorageFilter.ALL -> "No performances yet"
                StorageFilter.LOCAL -> "No local performances"
                StorageFilter.REMOTE -> "No remote performances"
            },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = "Tap Add to record your first activity.",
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
                text = "Remote backend isn't configured – records save locally only.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val StorageFilter.displayName: String
    get() = when (this) {
        StorageFilter.ALL -> "All"
        StorageFilter.LOCAL -> "Local"
        StorageFilter.REMOTE -> "Remote"
    }

@Preview(showBackground = true)
@Composable
private fun PerformanceListPreview() {
    SportTrackerTheme {
        PerformanceListScreen(
            state = PerformanceListState(
                isLoading = false,
                performances = listOf(
                    Performance("1", "Morning run", "Stromovka", 42.minutes, StorageType.LOCAL, 0),
                    Performance("2", "Swim", "Podolí", 35.minutes, StorageType.REMOTE, 0),
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onAddPerformance = {},
        )
    }
}
