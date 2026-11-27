package com.upchiapas.travelsnap.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LugarDao {

    @Query("SELECT * FROM lugares ORDER BY id DESC")
    abstract fun observarTodos(): Flow<List<LugarEntity>>

    @Query("SELECT * FROM lugares WHERE id = :id")
    abstract fun observarUno(id: Int): Flow<LugarEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertar(lugar: LugarEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(lugares: List<LugarEntity>)

    @Query("DELETE FROM lugares WHERE id = :id")
    abstract suspend fun borrar(id: Int)

    @Query("DELETE FROM lugares")
    abstract suspend fun borrarTodos()

    // cambia todo lo guardado por la lista nueva de la API
    @Transaction
    open suspend fun reemplazar(lugares: List<LugarEntity>) {
        borrarTodos()
        insertarTodos(lugares)
    }
}
