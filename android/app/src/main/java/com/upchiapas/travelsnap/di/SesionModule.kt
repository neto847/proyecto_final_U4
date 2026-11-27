package com.upchiapas.travelsnap.di

import com.upchiapas.travelsnap.data.repository.SesionRepositoryImpl
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Le dice a Hilt que cuando pidan SesionRepository entregue SesionRepositoryImpl
@Module
@InstallIn(SingletonComponent::class)
abstract class SesionModule {

    @Binds
    @Singleton
    abstract fun bindSesionRepository(impl: SesionRepositoryImpl): SesionRepository
}
