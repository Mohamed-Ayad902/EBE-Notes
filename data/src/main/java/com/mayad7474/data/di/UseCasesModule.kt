package com.mayad7474.data.di

import com.mayad7474.domain.interactors.CreateNoteUseCase
import com.mayad7474.domain.interactors.DeleteNoteUseCase
import com.mayad7474.domain.interactors.GetAllNotesUseCase
import com.mayad7474.domain.interactors.GetImageUriUseCase
import com.mayad7474.domain.interactors.GetNoteByIdUseCase
import com.mayad7474.domain.interactors.UpdateNoteUseCase
import com.mayad7474.domain.repository.INotesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetAllNotesUseCase(repo: INotesRepository): GetAllNotesUseCase =
        GetAllNotesUseCase(repo)

    @Provides
    @Singleton
    fun provideGetNoteByIdUseCase(repo: INotesRepository): GetNoteByIdUseCase =
        GetNoteByIdUseCase(repo)

    @Provides
    @Singleton
    fun provideCreateNoteUseCase(repo: INotesRepository): CreateNoteUseCase =
        CreateNoteUseCase(repo)

    @Provides
    @Singleton
    fun provideUpdateNoteUseCase(repo: INotesRepository): UpdateNoteUseCase =
        UpdateNoteUseCase(repo)

    @Provides
    @Singleton
    fun provideDeleteNoteUseCase(repo: INotesRepository): DeleteNoteUseCase =
        DeleteNoteUseCase(repo)

    @Provides
    @Singleton
    fun provideGetImageUriUseCase(repo: INotesRepository): GetImageUriUseCase =
        GetImageUriUseCase(repo)
}
