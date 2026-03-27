package com.studytrack.app.di

import com.studytrack.app.data.repository.StudyRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt entry point so widgets (which can't use @HiltViewModel) can
 * still access the repository from the application component.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun studyRepository(): StudyRepository
}
