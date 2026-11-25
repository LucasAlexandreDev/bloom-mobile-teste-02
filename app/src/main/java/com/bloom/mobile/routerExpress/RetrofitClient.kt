/*
    Arquivo: RetrofitClient.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Configuração central do cliente HTTP Retrofit para consumo da API Bloom.
*/


package com.bloom.mobile.routerExpress

import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Ajuste para o IP da sua máquina no emulador (10.0.2.2) ou URL de produção/deploy
    private const val BASE_URL = "http://10.0.2.2:3000/v1/bloom/estudante/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val autenticacaoService: AutenticacaoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AutenticacaoApiService::class.java)
    }
}