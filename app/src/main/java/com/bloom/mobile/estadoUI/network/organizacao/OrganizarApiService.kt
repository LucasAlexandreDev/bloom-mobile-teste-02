package com.bloom.mobile.estadoUI.network.organizacao

/*
    Arquivo: OrganizarApiService.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Contratos Retrofit correspondentes às rotas Express de Anotações
               (router.get/post/patch/delete) e Diário (router.get/post/patch/delete).
*/

import com.bloom.mobile.model.organizacao.AnotacaoEstudanteItem
import com.bloom.mobile.model.organizacao.RegistroDiarioRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface OrganizarApiService {

    // ---| Rotas de Anotações do Estudante |---
    @GET("anotacao")
    suspend fun listarAnotacoes(): Response<List<AnotacaoEstudanteItem>>

    @GET("anotacao/{id}")
    suspend fun buscarAnotacaoPorId(
        @Path("id") id: String
    ): Response<AnotacaoEstudanteItem>

    @Multipart
    @POST("anotacao")
    suspend fun criarAnotacao(
        @Part("titulo") titulo: RequestBody,
        @Part("descricao") descricao: RequestBody,
        @Part icone: MultipartBody.Part? = null
    ): Response<AnotacaoEstudanteItem>

    @Multipart
    @PATCH("anotacao/{id}")
    suspend fun atualizarAnotacao(
        @Path("id") id: String,
        @Part("titulo") titulo: RequestBody?,
        @Part("descricao") descricao: RequestBody?,
        @Part icone: MultipartBody.Part? = null
    ): Response<AnotacaoEstudanteItem>

    @DELETE("anotacao/{id}")
    suspend fun removerAnotacao(
        @Path("id") id: String
    ): Response<Unit>

    // ---| Rotas de Diário do Estudante |---
    @GET("diario")
    suspend fun listarRegistrosDiario(): Response<List<RegistroDiarioRequest>>

    @GET("diario/{id}")
    suspend fun buscarRegistroDiarioPorId(
        @Path("id") id: String
    ): Response<RegistroDiarioRequest>

    @Multipart
    @POST("diario")
    suspend fun criarRegistroDiario(
        @Part("humor") humor: RequestBody,
        @Part("relato") relato: RequestBody,
        @Part fotos: List<MultipartBody.Part> = emptyList(),
        @Part audio: MultipartBody.Part? = null
    ): Response<Unit>

    @PATCH("diario/{id}")
    suspend fun atualizarRegistroDiario(
        @Path("id") id: String,
        @Body dados: RegistroDiarioRequest
    ): Response<Unit>

    @DELETE("diario/{id}")
    suspend fun removerRegistroDiario(
        @Path("id") id: String
    ): Response<Unit>
}