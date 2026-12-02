/*
    Arquivo: AutenticacaoApiService.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Interface Retrofit com os endpoints de autenticação do Bloom.
*/

package com.bloom.mobile.estadoUI.network.autenticacao

import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.CadastroAlunoRequest
import com.bloom.mobile.model.autenticacao.CadastroSocialRequest
import com.bloom.mobile.model.autenticacao.LoginRequest
import com.bloom.mobile.model.autenticacao.LoginResponse
import com.bloom.mobile.model.autenticacao.LoginSocialRequest
import com.bloom.mobile.model.autenticacao.RedefinirSenhaRequest
import com.bloom.mobile.model.autenticacao.SolicitarRecuperacaoRequest
import com.bloom.mobile.model.autenticacao.ValidarCodigoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface AutenticacaoApiService {

    // --- Cadastro ---
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/cadastro/aluno")
    suspend fun cadastrarAluno(
        @Body request: CadastroAlunoRequest
    ): Response<AutenticacaoResponse>

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/cadastro/social")
    suspend fun cadastrarSocial(
        @Body request: CadastroSocialRequest
    ): Response<AutenticacaoResponse>

    // --- Login ---
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/login/social")
    suspend fun loginSocial(
        @Body request: LoginSocialRequest
    ): Response<LoginResponse>

    // --- Recuperação de Senha ---
    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/recuperar-senha")
    suspend fun solicitarRecuperacaoSenha(
        @Body request: SolicitarRecuperacaoRequest
    ): Response<AutenticacaoResponse>

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/recuperar-senha/validar-codigo")
    suspend fun validarCodigoRecuperacao(
        @Body request: ValidarCodigoRequest
    ): Response<AutenticacaoResponse>

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("autenticacao/recuperar-senha/redefinir")
    suspend fun redefinirSenha(
        @Body request: RedefinirSenhaRequest
    ): Response<AutenticacaoResponse>
}