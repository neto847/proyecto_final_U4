package com.upchiapas.travelsnap.di

import android.content.Context
import androidx.room.Room
import com.upchiapas.travelsnap.data.local.AppDatabase
import com.upchiapas.travelsnap.data.local.LugarDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BaseDatosModule {

    @Provides
    @Singleton
    fun provideBaseDatos(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "travelsnap.db")
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideLugarDao(db: AppDatabase): LugarDao = db.lugarDao()
}
