package com.mayad7474.data.di

import com.mayad7474.data.repository.NoteLocalDSImpl
import com.mayad7474.data.repository.NoteRepositoryImpl
import com.mayad7474.domain.repository.INotesLocalDS
import com.mayad7474.domain.repository.INotesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataBindings {

    @Binds
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): INotesRepository

    @Binds
    abstract fun bindNoteLocalDataSource(impl: NoteLocalDSImpl): INotesLocalDS
}