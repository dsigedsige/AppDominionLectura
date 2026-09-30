package com.dsige.dominion.lectura.di

import com.dsige.dominion.lectura.BuildConfig
import com.dsige.dominion.lectura.data.local.AppDataBase
import com.dsige.dominion.lectura.data.remote.api.ApiError
import com.dsige.dominion.lectura.data.remote.api.ApiService
import com.dsige.dominion.lectura.data.repository.AppRepoImpl
import com.dsige.dominion.lectura.domain.repository.AppRepository
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object RetrofitModule {

    @Provides
    fun providesRetrofit(
        gsonFactory: GsonConverterFactory,
        rxJava: RxJava3CallAdapterFactory,
        client: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder().baseUrl(BuildConfig.BASE_URL)
            .addCallAdapterFactory(rxJava)
            .addConverterFactory(gsonFactory)
            .client(client)
            .build()
    }

    @Provides
    fun providesOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .writeTimeout(5, TimeUnit.MINUTES)
            .addInterceptor { chain ->
                try {
                    val response = chain.proceed(chain.request())
                    response
                } catch (e: SocketTimeoutException) {
                    // Aquí puedes personalizar el mensaje de error de timeout
                    throw IOException("La solicitud ha excedido el tiempo máximo permitido de espera. Por favor, verifica tu conexión de red e inténtalo nuevamente.")
                }
            }
            .build()
    }

    @Provides
    fun providesGsonConverterFactory(): GsonConverterFactory {
        return GsonConverterFactory.create(GsonBuilder().setLenient().create())
    }

    @Provides
    fun providesRxJavaCallAdapterFactory(): RxJava3CallAdapterFactory {
        return RxJava3CallAdapterFactory.create()
    }

    @Provides
    fun provideService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    fun provideError(retrofit: Retrofit): ApiError {
        return ApiError(retrofit)
    }
}