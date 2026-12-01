package com.dsige.dominion.lectura.data.remote.api

import com.dsige.dominion.lectura.data.local.entity.Sync
import com.dsige.dominion.lectura.data.local.entity.Usuario
import com.dsige.dominion.lectura.data.remote.model.FotoRecibida
import com.dsige.dominion.lectura.data.remote.model.RespuestaFoto
import com.dsige.dominion.lectura.helper.Mensaje
import io.reactivex.rxjava3.core.Observable
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    @Headers(
        "Cache-Control: no-cache",
        "Content-Type: application/json"
    )
    @GET("Migration/GetLogin")
    fun getLogin(
        @Query("user") user: String,
        @Query("password") password: String,
        @Query("imei") imei: String,
        @Query("version") version: String,
        @Query("token") token: String
    ): Observable<Usuario>

    @Headers(
        "Cache-Control: no-cache",
        "Content-Type: application/json"
    )
    @GET("Migration/MigracionAll")
    fun getSync(
        @Query("operarioId") operarioId: Int,
        @Query("version") version: String
    ): Observable<Sync>

    @Headers("Cache-Control: no-cache")
    @POST("Migration/SaveRegistro")
    fun sendRegistro(@Body query: RequestBody): Observable<Mensaje>

    @POST("Migration/SaveOperarioBattery")
    fun saveOperarioBattery(@Body movil: RequestBody): Observable<Mensaje>

    @POST("Migration/SaveOperarioGps")
    fun saveOperarioGps(@Body gps: RequestBody): Observable<Mensaje>

    @Headers("Cache-Control: no-cache")
    @POST("Migration/SaveFile")
    fun sendPhotos(@Body body: RequestBody): Observable<String>

    @Headers("Cache-Control: no-cache")
    @POST("Migration/SaveFileV2")
    fun sendPhotoV2(@Body body: RequestBody): Observable<RespuestaFoto>

    @Headers("Cache-Control: no-cache", "Content-Type: application/json")
    @GET("Migration/FotosRecibidas")
    fun getFotosRecibidas(
        @Query("suministroId") suministroId: Int
    ): Observable<List<FotoRecibida>>

    @Headers("Cache-Control: no-cache")
    @POST("Migration/SaveCliente")
    fun sendClientes(@Body body: RequestBody): Observable<Mensaje>

    @Headers("Cache-Control: no-cache",
        "Content-Type: application/json")
    @GET("Migration/VerificateFileClienteNew")
    fun getVerificateFile(
        @Query("id") file: Int,
        @Query("fecha") fecha: String
    ): Observable<Mensaje>

    @Headers("Cache-Control: no-cache",
        "Content-Type: application/json")
    @GET("Migration/VerificarCorte")
    fun getVerificateCorte(@Query("suministro") s: String): Observable<Mensaje>

}