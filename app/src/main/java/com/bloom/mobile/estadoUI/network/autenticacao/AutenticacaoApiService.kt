package com.bloom.mobile.estadoUI.network.autenticacao

import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.CadastroAlunoRequest
import com.bloom.mobile.model.autenticacao.CadastroSocialRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface AutenticacaoApiService {

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("cadastro/aluno")
    suspend fun cadastrarAluno(
        @Body request: CadastroAlunoRequest
    ): Response<AutenticacaoResponse>

    @Headers("Content-Type: application/json", "Accept: application/json")
    @POST("cadastro/social")
    suspend fun cadastrarSocial(
        @Body request: CadastroSocialRequest
    ): Response<AutenticacaoResponse>
}