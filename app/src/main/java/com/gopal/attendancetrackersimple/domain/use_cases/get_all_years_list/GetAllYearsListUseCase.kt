package com.gopal.attendancetrackersimple.domain.use_cases.get_all_years_list

import com.gopal.attendancetrackersimple.data.repository.Repository

class GetAllYearsListUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(): List<Int> {
        return repository.getAllYears()
    }
}