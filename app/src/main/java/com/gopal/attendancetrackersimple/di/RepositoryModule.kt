package com.gopal.attendancetrackersimple.di

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.use_cases.UseCases
import com.gopal.attendancetrackersimple.domain.use_cases.add_attendance_record.AddAttendanceRecordUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.delete_all_records.DeleteAllAttendanceRecordsUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.delete_record.DeleteRecordUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.delete_records_by_year.DeleteRecordsByYearUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_all_records.GetAllAttendanceRecordsUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_all_years_list.GetAllYearsListUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_current_date.GetCurrentDateUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_record_by_exact_date.GetRecodeByExactDateUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_records_by_month.GetRecordsByMonthUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_records_by_year.GetRecordsByYearUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.get_year_count.GetYearCountUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.update_attendance_record.UpdateAttendanceRecordUseCase
import com.gopal.attendancetrackersimple.domain.use_cases.update_attendance_record.UpdateAttendanceStatusByDate
import com.gopal.attendancetrackersimple.util.AttendanceDateUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideUseCases(repository: Repository): UseCases {
        return UseCases(
            getAllAttendanceRecords = GetAllAttendanceRecordsUseCase(repository),
            getRecordsByYear = GetRecordsByYearUseCase(repository),
            getRecordsByMonth = GetRecordsByMonthUseCase(repository),
            getRecordByExactDate = GetRecodeByExactDateUseCase(repository),
            addAttendanceRecord = AddAttendanceRecordUseCase(repository),
            updateAttendanceRecord = UpdateAttendanceRecordUseCase(repository),
            updateAttendanceStatusByDate = UpdateAttendanceStatusByDate(repository),
            deleteAllAttendanceRecords = DeleteAllAttendanceRecordsUseCase(repository),
            deleteRecordsByYear = DeleteRecordsByYearUseCase(repository),
            deleteRecord = DeleteRecordUseCase(repository),
            getCurrentDate = GetCurrentDateUseCase(repository),
            getYearCountUseCase = GetYearCountUseCase(repository),
            getAllYearsListUseCase = GetAllYearsListUseCase(repository),
        )
    }

    @Provides
    fun provideMonthlyAttendanceGenerator(): AttendanceDateUtil {
        return AttendanceDateUtil()
    }

}