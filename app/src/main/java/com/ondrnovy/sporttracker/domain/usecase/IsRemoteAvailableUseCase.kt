package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.repository.PerformanceRepository
import javax.inject.Inject

class IsRemoteAvailableUseCase @Inject constructor(
    private val repository: PerformanceRepository,
) {
    operator fun invoke(): Boolean = repository.isRemoteAvailable()
}
