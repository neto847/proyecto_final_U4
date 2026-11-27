package com.upchiapas.travelsnap.di

import com.upchiapas.travelsnap.data.repository.AuthRepositoryImpl
import com.upchiapas.travelsnap.data.repository.ContactoRepositoryImpl
import com.upchiapas.travelsnap.data.repository.LugarRepositoryImpl
import com.upchiapas.travelsnap.domain.repository.AuthRepository
import com.upchiapas.travelsnap.domain.repository.ContactoRepository
import com.upchiapas.travelsnap.domain.repository.LugarRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositorioModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindContactoRepository(impl: ContactoRepositoryImpl): ContactoRepository

    @Binds
    @Singleton
    abstract fun bindLugarRepository(impl: LugarRepositoryImpl): LugarRepository
}
