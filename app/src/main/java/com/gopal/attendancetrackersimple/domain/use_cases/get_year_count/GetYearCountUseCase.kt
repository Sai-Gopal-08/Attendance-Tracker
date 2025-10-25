package com.gopal.attendancetrackersimple.domain.use_cases.get_year_count

import com.gopal.attendancetrackersimple.data.repository.Repository

class GetYearCountUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(): Int {
        return repository.getYearCount()
    }
}