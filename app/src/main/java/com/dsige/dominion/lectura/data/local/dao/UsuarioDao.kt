package com.dsige.dominion.lectura.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.dominion.lectura.data.local.entity.Usuario

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUsuarioTask(c: Usuario)

    @Delete
    fun deleteUsuarioTask(c: Usuario)

    @Query("SELECT * FROM Usuario")
    fun getUsuario(): LiveData<Usuario>

    @Query("DELETE FROM Usuario")
    fun deleteAll()

    @Query("SELECT iD_Operario FROM Usuario")
    fun getUsuarioIdTask(): Int

    @Query("SELECT operario_Nombre FROM Usuario")
    suspend fun getUserName() : String
}