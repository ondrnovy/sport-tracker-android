package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.repository.PerformanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePerformancesUseCase @Inject constructor(
    private val repository: PerformanceRepository,
) {
    operator fun invoke(filter: StorageFilter): Flow<List<Performance>> =
        repository.observePerformances(filter)
}
