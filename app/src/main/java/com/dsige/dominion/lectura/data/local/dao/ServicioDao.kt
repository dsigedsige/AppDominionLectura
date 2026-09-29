package com.dsige.dominion.lectura.data.local.dao

import androidx.room.*
import com.dsige.dominion.lectura.data.local.entity.Servicio

@Dao
interface ServicioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertServicioListTask(c: List<Servicio>)

    @Query("SELECT * FROM Servicio WHERE estado= 1 ")
    fun getServicioTask(): List<Servicio>

    @Query("DELETE FROM Servicio")
    fun deleteAll()

}