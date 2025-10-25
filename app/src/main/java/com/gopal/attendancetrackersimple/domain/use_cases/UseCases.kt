package com.gopal.attendancetrackersimple.domain.use_cases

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

data class UseCases (
    val getAllAttendanceRecords: GetAllAttendanceRecordsUseCase,
    val getRecordsByYear: GetRecordsByYearUseCase,
    val getRecordsByMonth: GetRecordsByMonthUseCase,
    val getRecordByExactDate: GetRecodeByExactDateUseCase,
    val addAttendanceRecord: AddAttendanceRecordUseCase,
    val updateAttendanceRecord: UpdateAttendanceRecordUseCase,
    val updateAttendanceStatusByDate: UpdateAttendanceStatusByDate,
    val deleteAllAttendanceRecords: DeleteAllAttendanceRecordsUseCase,
    val deleteRecordsByYear: DeleteRecordsByYearUseCase,
    val deleteRecord: DeleteRecordUseCase,
    val getCurrentDate: GetCurrentDateUseCase,
    val getYearCountUseCase: GetYearCountUseCase,
    val getAllYearsListUseCase: GetAllYearsListUseCase,
)