package com.dsige.lectura.dominion.data.local.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.dsige.lectura.dominion.data.local.model.*
import com.dsige.lectura.dominion.helper.Mensaje
import okhttp3.RequestBody

interface AppRepository {

    //usuario
    fun getUsuario(): LiveData<Usuario>
    suspend fun getUsuarioService(
        usuario: String, password: String, imei: String, version: String, token: String
    ): Usuario

    suspend fun getUsuarioId(): Int

    suspend fun insertUsuario(u: Usuario)
    suspend fun deleteSesion()
    suspend fun deleteSync()
    suspend fun getSync(u: Int, v: String): Sync
    suspend fun saveSync(s: Sync)


    //servicio
    suspend fun getServices(): List<Servicio>
    suspend fun getTipoLectura(): IntArray

    fun getSuministroLectura(
        estado: Int, activo: Int, observadas: Int
    ): LiveData<List<SuministroLectura>>


    fun getSuministroCortes(estado: Int, i: Int): LiveData<List<SuministroCortes>>
    fun getSuministroCortesMap(estado: Int, i: Int, n: Int): LiveData<List<SuministroCortes>>
    fun getSuministroReconexion(estado: Int, i: Int): LiveData<List<SuministroReconexion>>
    fun getSuministroTapas(e: String, i: Int): LiveData<List<SuministroLectura>>
    fun getSuministroRecuperos(e: String, i: Int): LiveData<List<SuministroLectura>>
    fun getSuministroAvisos(e: String, i: Int): LiveData<List<SuministroLectura>>

    fun getMotivos(): LiveData<List<Motivo>>
    fun getMotivoRelectura(id: Int): LiveData<List<DetalleGrupo>>
    fun getDetalleGrupoByLectura(estado: Int): LiveData<List<DetalleGrupo>>
    suspend fun getDetalleGrupoByFirstLectura(lecturaEstado: Int): DetalleGrupo
    fun getDetalleGrupoByMotivo(estado: Int, s: String): LiveData<List<DetalleGrupo>>
    suspend fun getDetalleGrupoByMotivoTask(estado: Int, s: String): DetalleGrupo
    fun getDetalleGrupoByParentId(i: Int): LiveData<List<DetalleGrupo>>
    suspend fun getDetalleGrupoById(id: Int): DetalleGrupo

    //gps
    suspend fun insertGps(e: OperarioGps)
    suspend fun getSendGps(): List<OperarioGps>
    suspend fun saveOperarioGps(e: OperarioGps): Mensaje
    suspend fun updateEnabledGps(t: Mensaje)

    //battery
    suspend fun insertBattery(e: OperarioBattery)
    suspend fun getSendBattery(): List<OperarioBattery>
    suspend fun saveOperarioBattery(e: OperarioBattery): Mensaje
    suspend fun updateEnabledBattery(t: Mensaje)

    //Grandes Clientes
    fun getClienteById(clienteId: Int): LiveData<GrandesClientes>
    suspend fun getClienteTaskById(clienteId: Int): GrandesClientes
    suspend fun updateClientes(c: GrandesClientes)
    fun getMarca(): LiveData<List<Marca>>
    suspend fun getClienteFiles(clienteId: Int): List<String>
    suspend fun sendPhotos(body: RequestBody): String
    suspend fun sendCliente(body: RequestBody): Mensaje
    suspend fun getVerificateFile(clienteId: Int, fecha: String): Mensaje
    suspend fun closeFileClienteById(id: Int)
    fun getGrandesClientes(): LiveData<List<GrandesClientes>>

    //Lectura
    suspend fun suministroLecturaByOrden(orden: Int): SuministroLectura
    suspend fun getRegistroBySuministroTask(id: Int): Registro
    suspend fun getSuministroLeft(estado: Int, orden: Int, suministroOrden: Int): Int
    suspend fun getSuministroRight(estado: Int, orden: Int, suministroOrden: Int): Int
    fun getRegistroBySuministro(id: Int): LiveData<Registro>
    suspend fun insertRegistro(r: Registro)
    suspend fun updateRegistro(id: Int, tipo: Int, estado: Int)


    //Photo
    fun getPhotoAllBySuministro(id: Int, tipo: Int, i: Int): LiveData<List<Photo>>
    suspend fun deletePhoto(p: Photo, context: Context)
    suspend fun insertPhoto(p: Photo)
    suspend fun getPhotoTaskFile(id: Int): List<Photo>

    //Corte y Reconexión
    suspend fun getVerificateCorte(s: String): Mensaje
    suspend fun getSuministroCorteByOrdenTask(orden: Int): SuministroCortes
    suspend fun getSuministroReconexionByOrdenTask(orden: Int): SuministroReconexion
    fun getPhotoFirm(id: Int): LiveData<List<Photo>>

    //Envio
    suspend fun getRegistroByIdTask(id: Int): Registro
    suspend fun sendRegistro(body: RequestBody): Mensaje
    suspend fun updateEnableRegistro(t: Mensaje)
    suspend fun getPhotoTaskFiles(context: Context): List<Photo>
    suspend fun getRegistrosTask(): List<Registro>
    suspend fun getRegistrosLecturasTask(): List<Registro>
    fun getRegistros(): LiveData<List<Registro>>
    fun getPhotos(): LiveData<List<Photo>>


    //Mapa
    fun getSuministroLecturaById(id: Int): LiveData<SuministroLectura>
    fun getSuministroCorteById(id: Int): LiveData<SuministroCortes>
    fun getSuministroReconexionById(id: Int): LiveData<SuministroReconexion>

    //Nuevo recuperación de fotos
    suspend fun getRecoveredPhotos(): List<Photo>
    suspend fun getAllPhotos(context: Context): ArrayList<String>
    suspend fun getAllBackupPhotos(context: Context): ArrayList<String>


}