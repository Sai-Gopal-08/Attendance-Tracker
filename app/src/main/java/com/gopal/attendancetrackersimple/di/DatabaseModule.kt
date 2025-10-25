package com.gopal.attendancetrackersimple.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.gopal.attendancetrackersimple.data.local.AttendanceDatabase
import com.gopal.attendancetrackersimple.data.repository.LocalDataSourceImpl
import com.gopal.attendancetrackersimple.data.repository.SystemLocalDateTimeSource
import com.gopal.attendancetrackersimple.domain.repository.LocalDataSource
import com.gopal.attendancetrackersimple.domain.repository.LocalDateTimeSource
import com.gopal.attendancetrackersimple.util.ATTENDANCE_DATABASE
import com.gopal.attendancetrackersimple.util.StringResolver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AttendanceDatabase {
        return Room.databaseBuilder(
            context = context,
            AttendanceDatabase::class.java,
            name = ATTENDANCE_DATABASE
        ).build()
    }

    @Provides
    @Singleton
    fun provideLocalDateTimeSource(): LocalDateTimeSource {
        return SystemLocalDateTimeSource()
    }

    @Provides
    @Singleton
    fun provideLocalDataSource(
        database: AttendanceDatabase
    ): LocalDataSource {
        return LocalDataSourceImpl(
            attendanceDatabase = database
        )
    }

    @Provides
    fun provideStringResolver(
        application: Application
    ) = StringResolver(
        context = application.applicationContext
    )
}