/*
    Arquivo: CalendarioApiService.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Interface Retrofit mapeando todas as rotas do módulo de calendário,
               compromissos (com upload multipart do campo 'icone') e etapas.
*/

package com.bloom.mobile.estadoUI.network.calendario

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

// --- DTOs de Request e Response ---
data class CompromissoDto(
    val id: String,
    val titulo: String,
    val data: String,
    val atual: Int = 0,
    val meta: Int = 1,
    val iconeUrl: String? = null,
    val concluido: Boolean = false
)

data class EtapaDto(
    val id: String,
    val titulo: String? = null,
    val concluida: Boolean = false
)

data class CriarEtapaRequest(
    val titulo: String
)

data class AtualizarEtapaRequest(
    val concluida: Boolean
)

data class ApiListaResponse<T>(
    val status: Boolean = true,
    val dados: List<T> = emptyList()
)

data class ApiItemResponse<T>(
    val status: Boolean = true,
    val dados: T? = null,
    val mensagem: String? = null
)

interface CalendarioApiService {

    // --- Rotas de Compromissos ---
    @GET("compromissos")
    suspend fun listarCompromissos(
        @Query("data") data: String? = null
    ): Response<ApiListaResponse<CompromissoDto>>

    @GET("compromissos/{id}")
    suspend fun buscarCompromissoPorId(
        @Path("id") id: String
    ): Response<ApiItemResponse<CompromissoDto>>

    @Multipart
    @POST("compromissos")
    suspend fun criarCompromisso(
        @Part("titulo") titulo: RequestBody,
        @Part("data") data: RequestBody,
        @Part("meta") meta: RequestBody,
        @Part icone: MultipartBody.Part? = null
    ): Response<ApiItemResponse<CompromissoDto>>

    @Multipart
    @PATCH("compromissos/{id}")
    suspend fun atualizarCompromisso(
        @Path("id") id: String,
        @Part("titulo") titulo: RequestBody? = null,
        @Part("atual") atual: RequestBody? = null,
        @Part("meta") meta: RequestBody? = null,
        @Part icone: MultipartBody.Part? = null
    ): Response<ApiItemResponse<CompromissoDto>>

    @DELETE("compromissos/{id}")
    suspend fun removerCompromisso(
        @Path("id") id: String
    ): Response<ApiItemResponse<Unit>>

    @POST("compromissos/{id}/concluir")
    suspend fun concluirCompromisso(
        @Path("id") id: String
    ): Response<ApiItemResponse<CompromissoDto>>

    // --- Rotas de Etapas dos Compromissos ---
    @GET("compromissos/{id}/etapas")
    suspend fun listarEtapas(
        @Path("id") idCompromisso: String
    ): Response<ApiListaResponse<EtapaDto>>

    @POST("compromissos/{id}/etapas")
    suspend fun criarEtapa(
        @Path("id") idCompromisso: String,
        @Body body: CriarEtapaRequest
    ): Response<ApiItemResponse<EtapaDto>>

    @PATCH("compromissos/{id}/etapas/{idEtapa}")
    suspend fun atualizarEtapa(
        @Path("id") idCompromisso: String,
        @Path("idEtapa") idEtapa: String,
        @Body body: AtualizarEtapaRequest
    ): Response<ApiItemResponse<EtapaDto>>

    @DELETE("compromissos/{id}/etapas/{idEtapa}")
    suspend fun removerEtapa(
        @Path("id") idCompromisso: String,
        @Path("idEtapa") idEtapa: String
    ): Response<ApiItemResponse<Unit>>
}