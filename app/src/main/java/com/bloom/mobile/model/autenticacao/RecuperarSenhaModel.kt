/*
    Arquivo: RecuperarSenhaModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Modelos de dados (Request/Response) e estados da UI para recuperação de senha.
*/

package com.bloom.mobile.model.autenticacao

import com.google.gson.annotations.SerializedName

/**
 * Payload enviado para POST /recuperar-senha (Etapa 1)
 */
data class SolicitarRecuperacaoRequest(
    @SerializedName("email")
    val email: String
)

/**
 * Payload enviado para POST /recuperar-senha/validar-codigo (Etapa 2)
 */
data class ValidarCodigoRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("codigo")
    val codigo: String
)

/**
 * Payload enviado para POST /recuperar-senha/redefinir (Etapa 3)
 */
data class RedefinirSenhaRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("codigo")
    val codigo: String,

    @SerializedName("novaSenha")
    val novaSenha: String
)

/**
 * Estado imutável da Etapa 1 de Recuperação de Senha observado pela View
 */
data class RecuperarSenha1UiState(
    val email: String = "",
    val tentouEnviar: Boolean = false,
    val emailErro: Boolean = false,

    // Estados de comunicação com a API
    val isLoading: Boolean = false,
    val erroApi: String? = null,
    val codigoEnviadoSucesso: Boolean = false
)

/**
 * Estado imutável da Etapa 2 de Recuperação de Senha observado pela View
 */
data class RecuperarSenha2UiState(
    val codigo: String = "",
    val tentouVerificar: Boolean = false,
    val codigoErro: Boolean = false,

    // Estados de comunicação com a API
    val isLoading: Boolean = false,
    val erroApi: String? = null,
    val codigoValidadoSucesso: Boolean = false
)

/**
 * Estado imutável da Etapa 3 de Recuperação de Senha observado pela View
 */
data class RecuperarSenha3UiState(
    val senha: String = "",
    val confirmarSenha: String = "",
    val tentouConfirmar: Boolean = false,
    val senhaErro: Boolean = false,
    val confirmarSenhaErro: Boolean = false,

    // Estados de comunicação com a API
    val isLoading: Boolean = false,
    val erroApi: String? = null,
    val senhaRedefinidaSucesso: Boolean = false
)