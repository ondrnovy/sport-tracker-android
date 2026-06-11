package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.repository.ActivityRepository
import javax.inject.Inject

class IsRemoteAvailableUseCase @Inject constructor(
    private val repository: ActivityRepository,
) {
    operator fun invoke(): Boolean = repository.isRemoteAvailable()
}
