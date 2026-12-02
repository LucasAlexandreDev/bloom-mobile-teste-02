/*
    Arquivo: DenunciaApiService.kt
    Autor: Lucas Alexandre da Silva
    Data: 01/12/2026
    Descrição: Interface Retrofit mapeando todas as rotas do módulo de denúncias
               e evidências do Bloom (/denuncia).
*/

package com.bloom.mobile.estadoUI.network.denuncia

import com.bloom.mobile.model.denuncia.BloomApiResponse
import com.bloom.mobile.model.denuncia.CatalogosDenunciaResponse
import com.bloom.mobile.model.denuncia.DenunciaItem
import com.bloom.mobile.model.denuncia.EncerrarDenunciaRequest
import com.bloom.mobile.model.denuncia.EnviarMensagemDenunciaRequest
import com.bloom.mobile.model.denuncia.IdentificarDenunciaRequest
import com.bloom.mobile.model.denuncia.MensagemDenunciaItem
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Streaming

interface DenunciaApiService {

    // GET /catalogos -> Lista os catálogos auxiliares de denúncia
    @GET("denuncia/catalogos")
    suspend fun listarCatalogosDenuncia(): Response<BloomApiResponse<CatalogosDenunciaResponse>>

    // POST / -> Registra uma nova denúncia com até 4 arquivos no campo "arquivos"
    @Multipart
    @POST("denuncia")
    suspend fun criarDenuncia(
        @PartMap campos: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part arquivos: List<MultipartBody.Part> = emptyList()
    ): Response<BloomApiResponse<DenunciaItem>>

    // GET / -> Lista as denúncias do estudante
    @GET("denuncia")
    suspend fun listarDenuncias(): Response<BloomApiResponse<List<DenunciaItem>>>

    // GET /:id -> Obtém os detalhes de uma denúncia pelo ID
    @GET("denuncia/{id}")
    suspend fun obterDenuncia(
        @Path("id") id: String
    ): Response<BloomApiResponse<DenunciaItem>>

    // GET /:id/evidencias/:idEvidencia -> Baixa ou visualiza uma evidência específica
    @Streaming
    @GET("denuncia/{id}/evidencias/{idEvidencia}")
    suspend fun obterEvidenciaDenunciaEstudante(
        @Path("id") id: String,
        @Path("idEvidencia") idEvidencia: String
    ): Response<ResponseBody>

    // PATCH /:id/identificar -> Identifica o autor de uma denúncia originalmente anônima
    @PATCH("denuncia/{id}/identificar")
    suspend fun identificarDenuncia(
        @Path("id") id: String,
        @Body body: IdentificarDenunciaRequest = IdentificarDenunciaRequest()
    ): Response<BloomApiResponse<DenunciaItem>>

    // PATCH /:id/encerrar -> Encerra uma denúncia
    @PATCH("denuncia/{id}/encerrar")
    suspend fun encerrarDenuncia(
        @Path("id") id: String,
        @Body body: EncerrarDenunciaRequest = EncerrarDenunciaRequest()
    ): Response<BloomApiResponse<DenunciaItem>>

    // GET /:id/mensagens -> Lista as mensagens de acompanhamento da denúncia
    @GET("denuncia/{id}/mensagens")
    suspend fun listarMensagensDenuncia(
        @Path("id") id: String
    ): Response<BloomApiResponse<List<MensagemDenunciaItem>>>

    // POST /:id/mensagens -> Envia uma nova mensagem na denúncia
    @POST("denuncia/{id}/mensagens")
    suspend fun enviarMensagemDenuncia(
        @Path("id") id: String,
        @Body body: EnviarMensagemDenunciaRequest
    ): Response<BloomApiResponse<MensagemDenunciaItem>>
}