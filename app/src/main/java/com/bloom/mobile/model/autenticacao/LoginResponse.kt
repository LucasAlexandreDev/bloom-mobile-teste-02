package com.bloom.mobile.model.autenticacao

/*
    Arquivo: LoginResponse.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Modelo de resposta dos endpoints de login (/login e /login/social)
               e extração segura do token JWT e dados do estudante autenticado.
*/

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("status_code")
    val statusCode: Int? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("field")
    val field: String? = null,

    @SerializedName("token")
    val token: String? = null,

    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("refresh_token")
    val refreshToken: String? = null,

    @SerializedName("estudante")
    val estudante: EstudanteAutenticadoDto? = null,

    @SerializedName("usuario")
    val usuario: EstudanteAutenticadoDto? = null,

    @SerializedName("response")
    val response: SessaoAutenticadaDto? = null,

    @SerializedName("data")
    val data: SessaoAutenticadaDto? = null
) {
    fun extrairTokenAcesso(): String? =
        token?.takeIf { it.isNotBlank() }
            ?: accessToken?.takeIf { it.isNotBlank() }
            ?: response?.token?.accessToken?.takeIf { it.isNotBlank() }
            ?: response?.accessToken?.takeIf { it.isNotBlank() }
            ?: data?.token?.accessToken?.takeIf { it.isNotBlank() }
            ?: data?.accessToken?.takeIf { it.isNotBlank() }

    fun extrairRefreshToken(): String? =
        refreshToken?.takeIf { it.isNotBlank() }
            ?: response?.token?.refreshToken?.takeIf { it.isNotBlank() }
            ?: response?.refreshToken?.takeIf { it.isNotBlank() }
            ?: data?.token?.refreshToken?.takeIf { it.isNotBlank() }
            ?: data?.refreshToken?.takeIf { it.isNotBlank() }

    fun extrairEstudante(): EstudanteAutenticadoDto? =
        estudante
            ?: usuario
            ?: response?.estudante
            ?: response?.usuario
            ?: data?.estudante
            ?: data?.usuario
}

data class SessaoAutenticadaDto(
    @SerializedName("token")
    val token: TokenAutenticadoDto? = null,

    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("refresh_token")
    val refreshToken: String? = null,

    @SerializedName("estudante")
    val estudante: EstudanteAutenticadoDto? = null,

    @SerializedName("usuario")
    val usuario: EstudanteAutenticadoDto? = null
)

data class TokenAutenticadoDto(
    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("refresh_token")
    val refreshToken: String? = null,

    @SerializedName("token_type")
    val tokenType: String? = null,

    @SerializedName("expires_in")
    val expiresIn: Long? = null,

    @SerializedName("refresh_expires_in")
    val refreshExpiresIn: Long? = null
)

data class EstudanteAutenticadoDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("id_estudante")
    val idEstudante: Int? = null,

    @SerializedName("nome")
    val nome: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("tipo_perfil")
    val tipoPerfil: String? = null,

    @SerializedName("ra")
    val ra: String? = null,

    @SerializedName("foto_url")
    val fotoUrl: String? = null
) {
    fun resolverId(): Int = idEstudante ?: id ?: 0
}

data class ErroApiResponse(
    @SerializedName("status")
    val status: Boolean? = null,

    @SerializedName("status_code")
    val statusCode: Int? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("field")
    val field: String? = null
)