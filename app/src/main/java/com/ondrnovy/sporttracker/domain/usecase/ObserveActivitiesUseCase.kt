package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveActivitiesUseCase @Inject constructor(
    private val repository: ActivityRepository,
) {
    operator fun invoke(filter: StorageFilter): Flow<List<Activity>> =
        repository.observeActivities(filter)
}
