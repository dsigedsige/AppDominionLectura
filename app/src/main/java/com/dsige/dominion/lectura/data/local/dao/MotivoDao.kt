package com.dsige.dominion.lectura.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.dominion.lectura.data.local.entity.Motivo

@Dao
interface MotivoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMotivoListTask(c: List<Motivo>)

    @Query("SELECT * FROM Motivo")
    fun getMotivos(): LiveData<List<Motivo>>

    @Query("DELETE FROM Motivo")
    fun deleteAll()

}