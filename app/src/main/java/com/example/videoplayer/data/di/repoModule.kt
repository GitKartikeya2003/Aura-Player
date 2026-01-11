package com.example.videoplayer.data.di

import com.example.videoplayer.data.repoImpl
import com.example.videoplayer.domain.repo.repo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DataModel {

    @Provides
    @Singleton
    fun providerepo() : repo{

        return repoImpl()
    }


}


