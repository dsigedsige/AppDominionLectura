package com.dsige.lectura.dominion.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.lectura.dominion.data.local.entity.SuministroLectura

@Dao
interface LecturaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSuministroLecturaListTask(c: List<SuministroLectura>)

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1")
    fun getSuministroLecturaSize(): Int

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 2 AND activo = 1")
    fun getSuministroRelecturaSize(): Int

    @Query("DELETE FROM SuministroLectura")
    fun deleteAll()

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1 AND flagObservada = 0  AND suministro_TipoProceso = '1' ")
    fun getSuministroLecturaNormalSize(): Int

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1 AND flagObservada = 1 AND suministro_TipoProceso = '1' ")
    fun getSuministroObservadaSize(): Int

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1  AND suministro_TipoProceso = '9' ")
    fun getSuministroTapasSize(): Int

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1  AND suministro_TipoProceso = '10' ")
    fun getSuministroRecuperosSize(): Int

    @Query("SELECT COUNT(*) FROM SuministroLectura WHERE estado= 1 AND activo = 1  AND suministro_TipoProceso = '11' ")
    fun getSuministroAvisosSize(): Int


    @Query("SELECT * FROM SuministroLectura WHERE suministro_TipoProceso=:t AND estado=:e AND activo =:a AND flagObservada =:o ORDER BY orden ASC")
    fun getSuministroLectura(t: String, e: Int, a: Int, o: Int): LiveData<List<SuministroLectura>>

    @Query("SELECT * FROM SuministroLectura WHERE suministro_TipoProceso=:e AND activo =:a ORDER BY orden ASC")
    fun getSuministroTapas(e: String, a: Int): LiveData<List<SuministroLectura>>

    @Query("SELECT * FROM SuministroLectura WHERE suministro_TipoProceso=:e AND activo =:a ORDER BY orden ASC")
    fun getSuministroRecuperos(e: String, a: Int): LiveData<List<SuministroLectura>>

    @Query("SELECT * FROM SuministroLectura WHERE suministro_TipoProceso=:e AND activo =:a ORDER BY orden ASC")
    fun getSuministroAvisos(e: String, a: Int): LiveData<List<SuministroLectura>>

    @Query("SELECT * FROM SuministroLectura WHERE orden=:orden")
    fun suministroLecturaByOrden(orden: Int): SuministroLectura

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso=:tipo AND estado =:e AND flagObservada=:f AND activo = 1  ORDER BY orden DESC")
    fun getSuministroUltimo(tipo: String, e: Int, f: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso=:tipo AND estado =:e AND flagObservada=:f AND activo = 1 ORDER BY orden ASC")
    fun getSuministroPrimeroActivo(tipo: String, e: Int, f: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE  suministro_TipoProceso=:tipo AND estado =:e AND flagObservada=:f AND activo = 1 AND orden >:orden  ORDER BY orden ASC")
    fun getSuministroRightTask(tipo: String, e: Int, f: Int, orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso=:tipo AND estado =:e AND flagObservada=:f AND activo = 1  ORDER BY orden ASC")
    fun getSuministroPrimero(tipo: String, e: Int, f: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso=:tipo AND estado =:e AND flagObservada=:f AND activo = 1 AND orden <:orden ORDER BY orden DESC")
    fun getSuministroLeftTask(tipo: String, e: Int, f: Int, orden: Int): Int

    @Query("UPDATE SuministroLectura SET activo =:i WHERE iD_Suministro =:id")
    fun updateActivoSuministroLectura(id: Int, i: Int)

    @Query("SELECT * FROM SuministroLectura WHERE iD_Suministro =:id")
    fun getSuministroLecturaById(id: Int): LiveData<SuministroLectura>

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '9' AND estado = 1 AND activo = 1  ORDER BY orden ASC")
    fun getFirstTapas(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '9' AND estado = 1 AND activo = 1 ORDER BY orden DESC")
    fun getLastActiveTapas(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '9' AND estado = 1  AND orden <:orden AND activo = 1 ORDER BY orden DESC")
    fun getLeftTapas(orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '9' AND estado = 1 AND orden >:orden AND activo = 1 ORDER BY orden ASC")
    fun getRightTapas(orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '10' AND estado = 1 AND activo = 1  ORDER BY orden ASC")
    fun getFirstRecuperos(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '10' AND estado = 1 AND activo = 1 ORDER BY orden DESC")
    fun getLastActiveRecuperos(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '10' AND estado = 1 AND orden <:orden AND activo = 1 ORDER BY orden DESC")
    fun getLeftRecuperos(orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '10' AND estado = 1 AND orden >:orden AND activo = 1 ORDER BY orden ASC")
    fun getRightRecuperos(orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '11' AND estado = 1 AND activo = 1  ORDER BY orden ASC")
    fun getFirstAvisos(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '11' AND estado = 1 AND activo = 1 ORDER BY orden DESC")
    fun getLastActiveAvisos(): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '11' AND estado = 1 AND orden <:orden AND activo = 1 ORDER BY orden DESC")
    fun getLeftAvisos(orden: Int): Int

    @Query("SELECT orden FROM SuministroLectura WHERE suministro_TipoProceso = '11' AND estado = 1 AND orden >:orden AND activo = 1 ORDER BY orden ASC")
    fun getRightAvisos(orden: Int): Int

    @Query("UPDATE SuministroLectura SET estadoBloqueo = 3 WHERE iD_Suministro =:id")
    fun updateRegisterBlocked(id: Int)

}