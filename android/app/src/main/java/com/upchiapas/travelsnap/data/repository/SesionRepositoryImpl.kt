package com.upchiapas.travelsnap.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.upchiapas.travelsnap.domain.model.Rol
import com.upchiapas.travelsnap.domain.repository.SesionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion")

// Guarda la sesion en DataStore
@Singleton
class SesionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SesionRepository {

    private val claveToken = stringPreferencesKey("token")
    private val claveRol = stringPreferencesKey("rol")
    private val claveUsuarioId = intPreferencesKey("usuario_id")

    override val token: Flow<String?> = context.dataStore.data.map { it[claveToken] }

    override val rol: Flow<Rol?> = context.dataStore.data.map { Rol.desdeTexto(it[claveRol]) }

    override val usuarioId: Flow<Int?> = context.dataStore.data.map { it[claveUsuarioId] }

    override suspend fun guardar(token: String, rol: Rol, usuarioId: Int) {
        context.dataStore.edit {
            it[claveToken] = token
            it[claveRol] = rol.texto
            it[claveUsuarioId] = usuarioId
        }
    }

    override suspend fun limpiar() {
        context.dataStore.edit { it.clear() }
    }
}
