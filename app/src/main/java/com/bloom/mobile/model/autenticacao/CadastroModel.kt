/*
    Arquivo: CadastroModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Modelos de dados (Request/Response) e estado da UI para o cadastro de estudantes.
*/

package com.bloom.mobile.model.autenticacao

import com.google.gson.annotations.SerializedName

/**
 * Payload enviado para POST /cadastro/aluno
 */
data class CadastroAlunoRequest(
    @SerializedName("nome")
    val nome: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("telefone")
    val telefone: String,

    @SerializedName("senha")
    val senha: String
)

/**
 * Payload enviado para POST /cadastro/social
 */
data class CadastroSocialRequest(
    @SerializedName("provedor")
    val provedor: String, // "google" ou "facebook"

    @SerializedName("token")
    val token: String = ""
)

/**
 * Resposta padrão retornada pela API Bloom (configMessages)
 */
data class AutenticacaoResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("status_code")
    val statusCode: Int? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("token")
    val token: String? = null,

    @SerializedName("refresh_token")
    val refreshToken: String? = null
)

/**
 * Estado imutável da tela de Cadastro observado pela View
 */
data class CadastroUiState(
    val nomeCompleto: String = "",
    val email: String = "",
    val telefone: String = "",
    val senha: String = "",
    val confirmarSenha: String = "",
    val tentouCadastrar: Boolean = false,

    // Flags de erro por campo
    val nomeErro: Boolean = false,
    val emailErro: Boolean = false,
    val telefoneErro: Boolean = false,
    val senhaErro: Boolean = false,
    val confirmarSenhaErro: Boolean = false,

    // Estados de comunicação com a API
    val isLoading: Boolean = false,
    val erroApi: String? = null,
    val cadastroSucesso: Boolean = false
)