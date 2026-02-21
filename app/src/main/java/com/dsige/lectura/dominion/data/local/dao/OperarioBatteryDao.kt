package com.dsige.lectura.dominion.data.local.dao

import androidx.room.*
import com.dsige.lectura.dominion.data.local.entity.OperarioBattery

@Dao
interface OperarioBatteryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOperarioBatteryTask(c: OperarioBattery)

    @Query("SELECT * FROM OperarioBattery WHERE estado= 1 ")
    fun getOperarioBatteryTask(): List<OperarioBattery>

    @Query("UPDATE OperarioBattery SET estado = 0 WHERE id=:i ")
    fun updateEnabledBattery(i: Int)
}