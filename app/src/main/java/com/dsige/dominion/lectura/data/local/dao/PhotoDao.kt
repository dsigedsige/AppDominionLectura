package com.dsige.dominion.lectura.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dsige.dominion.lectura.data.local.entity.Photo
import com.dsige.dominion.lectura.data.local.entity.EstadoEnvioFoto

@Dao
interface PhotoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPhotoTask(c: Photo)

    @Delete
    fun deletePhotoTask(c: Photo)

    @Query("SELECT * FROM Photo WHERE iD_Suministro=:id AND estado= 1 ")
    fun getPhotoTask(id:Int): List<Photo>

    @Query("SELECT * FROM Photo WHERE estado= 1 ")
    fun getPhotosTask(): List<Photo>

    @Query("SELECT * FROM Photo WHERE fecha =:f")
    fun getPhotosTask(f:String): List<Photo>

    @Query("SELECT * FROM Photo WHERE estado= 1 ")
    fun getPhotos(): LiveData<List<Photo>>

    @Query("UPDATE Photo set estado = 0")
    fun deleteAll()

    @Query("SELECT * FROM Photo WHERE iD_Suministro=:id AND tipo=:t AND conformidad=:i AND estado != 2 ORDER BY iD_Foto ASC")
    fun getPhotoAllBySuministro(id: Int, t: Int, i: Int): LiveData<List<Photo>>

    @Query("UPDATE Photo SET estado = 0 WHERE iD_Suministro=:id")
    fun updateEnablePhotos(id: Int)

    @Query("SELECT * FROM Photo WHERE iD_Suministro=:id AND firm = 1 ")
    fun getPhotoFirm(id: Int): LiveData<List<Photo>>

    @Query("SELECT COUNT(*) FROM Photo WHERE rutaFoto=:r ")
    fun getExistePhoto(r: String): Int

    // Fase 1: envío confiable
    @Query("SELECT * FROM Photo WHERE estadoEnvio IN ('PENDIENTE','ERROR') AND estado = 1")
    fun getPhotosPendientesTask(): List<Photo>

    @Query("SELECT COUNT(*) FROM Photo WHERE estadoEnvio IN ('PENDIENTE','ERROR') AND estado = 1")
    fun countPendientes(): Int

    @Query("SELECT COUNT(*) FROM Photo WHERE estadoEnvio IN ('PENDIENTE','ERROR') AND estado = 1")
    fun countPendientesLiveData(): LiveData<Int>

    @Query("UPDATE Photo SET estadoEnvio = :estado WHERE iD_Foto = :id")
    fun updateEstadoEnvio(id: Int, estado: String)

    @Query("UPDATE Photo SET estadoEnvio = 'CONFIRMADA', fechaConfirmacion = :fecha WHERE iD_Foto = :id")
    fun updateConfirmada(id: Int, fecha: String)

    @Query("UPDATE Photo SET estadoEnvio = 'ERROR', ultimoError = :error, intentos = intentos + 1 WHERE iD_Foto = :id")
    fun updateError(id: Int, error: String)

    @Query("UPDATE Photo SET estadoEnvio = 'BLOQUEADA', ultimoError = :error, intentos = intentos + 1 WHERE iD_Foto = :id")
    fun updateBloqueada(id: Int, error: String)

    @Query("UPDATE Photo SET hash = :hash, tamanoBytes = :tamano WHERE iD_Foto = :id")
    fun updateHashYTamano(id: Int, hash: String, tamano: Long)

    // Conciliación
    @Query("UPDATE Photo SET estadoEnvio = 'PENDIENTE' WHERE estadoEnvio = 'ENVIANDO'")
    fun resetEnviandoAPendiente()

    @Query("SELECT DISTINCT iD_Suministro FROM Photo WHERE estadoEnvio = 'CONFIRMADA' AND estado = 1")
    fun getSuministrosConFotosConfirmadas(): List<Int>

    @Query("SELECT * FROM Photo WHERE iD_Suministro = :id AND estadoEnvio = 'CONFIRMADA' AND estado = 1")
    fun getPhotosConfirmadasBySuministro(id: Int): List<Photo>

    @Query("UPDATE Photo SET estadoEnvio = 'PENDIENTE', ultimoError = 'No confirmada en servidor', intentos = intentos + 1 WHERE iD_Foto = :id")
    fun remarcarComoPendiente(id: Int)

    // Tarea 8: limpieza de archivos confirmados
    @Query("SELECT * FROM Photo WHERE estadoEnvio = 'CONFIRMADA' AND estado = 1")
    fun getPhotosConfirmadasTask(): List<Photo>

    @Query("UPDATE Photo SET estado = 0 WHERE iD_Foto = :id")
    fun deactivarFoto(id: Int)
}