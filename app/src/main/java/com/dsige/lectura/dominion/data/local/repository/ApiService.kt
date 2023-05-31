package com.dsige.lectura.dominion.data.local.repository

import com.dsige.lectura.dominion.data.local.model.*
import com.dsige.lectura.dominion.helper.Mensaje
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    @Headers(
        "Cache-Control: no-cache",
        "Content-Type: application/json"
    )
    @GET("GetLogin")
    suspend fun getLogin(
        @Query("user") user: String,
        @Query("password") password: String,
        @Query("imei") imei: String,
        @Query("version") version: String,
        @Query("token") token: String
    ): Usuario

    @Headers(
        "Cache-Control: no-cache",
        "Content-Type: application/json"
    )
    @GET("MigracionAll")
    suspend fun getSync(
        @Query("operarioId") operarioId: Int,
        @Query("version") version: String
    ): Sync

    @Headers("Cache-Control: no-cache")
    @POST("SaveRegistro")
    suspend fun sendRegistro(@Body query: RequestBody): Mensaje

    @POST("SaveOperarioBattery")
    suspend fun saveOperarioBattery(@Body movil: RequestBody): Mensaje

    @POST("SaveOperarioGps")
    suspend fun saveOperarioGps(@Body gps: RequestBody): Mensaje

    @Headers("Cache-Control: no-cache")
    @POST("SaveFile")
    suspend fun sendPhotos(@Body body: RequestBody): String

    @Headers("Cache-Control: no-cache")
    @POST("SaveCliente")
    suspend fun sendClientes(@Body body: RequestBody): Mensaje

    @Headers("Cache-Control: no-cache",
        "Content-Type: application/json")
    @GET("VerificateFileClienteNew")
    suspend fun getVerificateFile(
        @Query("id") file: Int,
        @Query("fecha") fecha: String
    ): Mensaje

    @Headers("Cache-Control: no-cache",
        "Content-Type: application/json")
    @GET("VerificarCorte")
    suspend fun getVerificateCorte(@Query("suministro") s: String): Mensaje

}