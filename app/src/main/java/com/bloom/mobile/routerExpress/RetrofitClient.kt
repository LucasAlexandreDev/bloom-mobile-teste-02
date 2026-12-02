/*
    Arquivo: RetrofitClient.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Cliente Retrofit e OkHttp configurado para a API de Estudante Bloom (porta 8081),
               com injeção automática do cabeçalho Authorization: Bearer <token>.
*/

package com.bloom.mobile.routerExpress

import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * Emulador Android -> 10.0.2.2 aponta para o localhost da máquina host.
     * Celular físico na mesma rede Wi-Fi -> troque pelo IPv4 do seu PC (ex: "http://192.168.0.105:8081/v1/bloom/estudante/").
     * Obs.: Se no seu estudante.router.js as rotas de auth estiverem sob /autenticacao, ajuste o sufixo para ".../estudante/autenticacao/".
     */
    private const val BASE_URL = "http://192.168.10.188:8081/v1/bloom/estudante/"

    private val authAndHeadersInterceptor = Interceptor { chain ->
        val original = chain.request()
        val caminho = original.url.encodedPath

        val isRotaPublicaAuth = caminho.endsWith("/login") ||
                caminho.endsWith("/login/social") ||
                caminho.endsWith("/cadastro/aluno") ||
                caminho.endsWith("/cadastro/social") ||
                caminho.contains("/recuperar-senha")

        val token = SessionManager.obterToken()

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")
            .header("X-Platform", "android")

        if (!isRotaPublicaAuth && !token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authAndHeadersInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val autenticacaoService: AutenticacaoApiService by lazy {
        retrofit.create(AutenticacaoApiService::class.java)
    }
}