package com.dsige.dominion.lectura.data.local.dao

import androidx.room.*
import com.dsige.dominion.lectura.data.local.entity.OperarioGps

@Dao
interface OperarioGpsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOperarioGpsTask(c: OperarioGps)

    @Delete
    fun deleteOperarioGpsTask(c: OperarioGps)

    @Query("SELECT * FROM OperarioGps WHERE estado= 1 ")
    fun getOperarioGpsTask(): List<OperarioGps>

    @Query("UPDATE OperarioGps SET estado = 0 WHERE id=:i ")
    fun updateEnabledGps(i: Int)
}