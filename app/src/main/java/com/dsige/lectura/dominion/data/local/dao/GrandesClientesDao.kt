package com.dsige.lectura.dominion.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.lectura.dominion.data.local.entity.GrandesClientes

@Dao
interface GrandesClientesDao {

@Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertGrandesClientesListTask(c: List<GrandesClientes>)

    @Update
    fun updateGrandesClientesTask(c: Array<GrandesClientes>)

    @Query("DELETE FROM GrandesClientes")
    fun deleteAll()

    @Query("SELECT * FROM GrandesClientes WHERE clienteId=:id ")
    fun getClienteById(id: Int): LiveData<GrandesClientes>

    @Query("SELECT * FROM GrandesClientes WHERE clienteId=:id ")
    fun getClienteByIdTask(id: Int): GrandesClientes

    @Query("UPDATE GrandesClientes SET estado = 7 WHERE clienteId=:id ")
    fun updateClienteEstado(id: Int)

    @Query("SELECT * FROM GrandesClientes WHERE estado != 7")
    fun getGrandesClientes(): LiveData<List<GrandesClientes>>

    @Query("SELECT COUNT(*) FROM GrandesClientes WHERE estado != 7")
    fun getGrandesClientesSize(): Int

}