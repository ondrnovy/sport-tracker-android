package com.ondrnovy.sporttracker.domain.usecase

import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.repository.PerformanceRepository
import javax.inject.Inject

class DeletePerformanceUseCase @Inject constructor(
    private val repository: PerformanceRepository,
) {
    suspend operator fun invoke(performance: Performance): Result<Unit> =
        repository.deletePerformance(performance)
}
