package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.repository.ActivityRepository
import javax.inject.Inject

class DeleteActivityUseCase @Inject constructor(
    private val repository: ActivityRepository,
) {
    suspend operator fun invoke(activity: Activity): Result<Unit> =
        repository.deleteActivity(activity)
}
