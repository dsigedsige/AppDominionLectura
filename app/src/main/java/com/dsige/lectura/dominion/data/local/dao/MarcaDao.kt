package com.dsige.lectura.dominion.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.lectura.dominion.data.local.entity.Marca

@Dao
interface MarcaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMarcaListTask(c: List<Marca>)

    @Query("SELECT * FROM Marca")
    fun getMarcas(): LiveData<List<Marca>>

    @Query("DELETE FROM Marca")
    fun deleteAll()

}