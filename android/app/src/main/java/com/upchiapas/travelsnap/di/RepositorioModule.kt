package com.upchiapas.travelsnap.di

import com.upchiapas.travelsnap.data.repository.AuthRepositoryImpl
import com.upchiapas.travelsnap.data.repository.ContactoRepositoryImpl
import com.upchiapas.travelsnap.data.repository.InteraccionRepositoryImpl
import com.upchiapas.travelsnap.data.repository.LugarRepositoryImpl
import com.upchiapas.travelsnap.data.repository.DispositivoRepositoryImpl
import com.upchiapas.travelsnap.data.repository.UbicacionRepositoryImpl
import com.upchiapas.travelsnap.data.repository.VisitaRepositoryImpl
import com.upchiapas.travelsnap.domain.repository.AuthRepository
import com.upchiapas.travelsnap.domain.repository.DispositivoRepository
import com.upchiapas.travelsnap.domain.repository.UbicacionRepository
import com.upchiapas.travelsnap.domain.repository.VisitaRepository
import com.upchiapas.travelsnap.domain.repository.ContactoRepository
import com.upchiapas.travelsnap.domain.repository.InteraccionRepository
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

    @Binds
    @Singleton
    abstract fun bindVisitaRepository(impl: VisitaRepositoryImpl): VisitaRepository

    @Binds
    @Singleton
    abstract fun bindUbicacionRepository(impl: UbicacionRepositoryImpl): UbicacionRepository

    @Binds
    @Singleton
    abstract fun bindDispositivoRepository(impl: DispositivoRepositoryImpl): DispositivoRepository

    @Binds
    @Singleton
    abstract fun bindInteraccionRepository(impl: InteraccionRepositoryImpl): InteraccionRepository
}
