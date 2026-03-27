package com.studytrack.app.di

import android.content.Context
import androidx.room.Room
import com.studytrack.app.data.database.StudyTrackDatabase
import com.studytrack.app.data.database.dao.DayPlanDao
import com.studytrack.app.data.database.dao.TaskItemDao
import com.studytrack.app.data.database.dao.WeekPlanDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StudyTrackDatabase =
        Room.databaseBuilder(context, StudyTrackDatabase::class.java, "study_track.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideWeekPlanDao(db: StudyTrackDatabase): WeekPlanDao = db.weekPlanDao()

    @Provides
    fun provideDayPlanDao(db: StudyTrackDatabase): DayPlanDao = db.dayPlanDao()

    @Provides
    fun provideTaskItemDao(db: StudyTrackDatabase): TaskItemDao = db.taskItemDao()
}
