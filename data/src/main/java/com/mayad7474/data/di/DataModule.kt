package com.mayad7474.data.di

import android.content.Context
import androidx.room.Room
import com.mayad7474.data.local.room.NotesDatabase
import com.mayad7474.data.repository.NoteLocalDSImpl
import com.mayad7474.data.repository.NoteRepositoryImpl
import com.mayad7474.domain.repository.INotesLocalDS
import com.mayad7474.domain.repository.INotesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataBindings {

    @Binds
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): INotesRepository

    @Binds
    abstract fun bindNoteLocalDataSource(impl: NoteLocalDSImpl): INotesLocalDS
}

@Module
@InstallIn(SingletonComponent::class)
internal object LocalDbModule {

    @Provides
    @Singleton
    fun provideNotesDatabase(@ApplicationContext appContext: Context): NotesDatabase =
        Room.databaseBuilder(appContext, NotesDatabase::class.java, "notes.db").build()

    @Provides
    fun provideNoteDao(db: NotesDatabase) = db.noteDao()
}