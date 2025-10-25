package com.gopal.attendancetrackersimple.di

import androidx.lifecycle.ViewModelProvider
import com.gopal.attendancetrackersimple.MyViewModelFactory
import com.gopal.attendancetrackersimple.domain.use_cases.UseCases
import com.gopal.attendancetrackersimple.util.AttendanceDateUtil
import com.gopal.attendancetrackersimple.util.StringResolver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ViewModelFactoryModule {

    @Provides
    @Singleton
    fun provideViewModelFactory(
        useCases: UseCases,
        stringResolver: StringResolver,
        attendanceDateUtil: AttendanceDateUtil
    ): ViewModelProvider.Factory {
        return MyViewModelFactory(useCases, stringResolver, attendanceDateUtil)
    }
}