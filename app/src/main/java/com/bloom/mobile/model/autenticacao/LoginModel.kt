/*
    Arquivo: LoginModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Modelos de dados (Request/Response) e estado da UI para o login de estudantes.
*/


package com.bloom.mobile.model.autenticacao

import com.google.gson.annotations.SerializedName

/**
 * Payload enviado para POST /login
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("senha")
    val senha: String
)

/**
 * Payload enviado para POST /login/social
 */
data class LoginSocialRequest(
    @SerializedName("provedor")
    val provedor: String, // "google" ou "facebook"

    @SerializedName("token")
    val token: String = ""
)

/**
 * Estado imutável da tela de Login observado pela View
 */
data class LoginUiState(
    val email: String = "",
    val senha: String = "",
    val tentouEntrar: Boolean = false,

    // Flags de erro por campo
    val emailErro: Boolean = false,
    val senhaErro: Boolean = false,

    // Estados de comunicação com a API
    val isLoading: Boolean = false,
    val erroApi: String? = null,
    val loginSucesso: Boolean = false
)