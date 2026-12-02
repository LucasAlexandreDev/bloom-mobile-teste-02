package com.bloom.mobile.routerExpress

/*
    Arquivo: SessionManager.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Gerenciador de sessão e armazenamento do token JWT do estudante no dispositivo.
*/

import android.content.Context
import android.content.SharedPreferences
import com.bloom.mobile.model.autenticacao.EstudanteAutenticadoDto

object SessionManager {

    private const val PREFS_NAME = "bloom_sessao_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_ESTUDANTE_ID = "estudante_id"
    private const val KEY_ESTUDANTE_NOME = "estudante_nome"
    private const val KEY_ESTUDANTE_EMAIL = "estudante_email"

    private var prefs: SharedPreferences? = null

    @Volatile
    private var tokenEmMemoria: String? = null

    @Volatile
    private var refreshTokenEmMemoria: String? = null

    @Volatile
    private var estudanteIdEmMemoria: Int = 0

    @Volatile
    private var estudanteNomeEmMemoria: String? = null

    @Volatile
    private var estudanteEmailEmMemoria: String? = null

    /**
     * Inicializa o SharedPreferences usando o applicationContext (chamar no onCreate da MainActivity).
     */
    fun init(context: Context) {
        if (prefs == null) {
            val sharedPrefs = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sharedPrefs

            tokenEmMemoria = sharedPrefs.getString(KEY_ACCESS_TOKEN, null)
            refreshTokenEmMemoria = sharedPrefs.getString(KEY_REFRESH_TOKEN, null)
            estudanteIdEmMemoria = sharedPrefs.getInt(KEY_ESTUDANTE_ID, 0)
            estudanteNomeEmMemoria = sharedPrefs.getString(KEY_ESTUDANTE_NOME, null)
            estudanteEmailEmMemoria = sharedPrefs.getString(KEY_ESTUDANTE_EMAIL, null)
        }
    }

    fun salvarSessao(
        accessToken: String,
        refreshToken: String? = null,
        estudante: EstudanteAutenticadoDto? = null,
        emailFallback: String? = null
    ) {
        val tokenLimpo = accessToken.trim()
        val refreshLimpo = refreshToken?.trim()
        val id = estudante?.resolverId() ?: estudanteIdEmMemoria
        val nome = estudante?.nome ?: estudanteNomeEmMemoria
        val email = estudante?.email ?: emailFallback ?: estudanteEmailEmMemoria

        tokenEmMemoria = tokenLimpo
        if (!refreshLimpo.isNullOrBlank()) {
            refreshTokenEmMemoria = refreshLimpo
        }
        estudanteIdEmMemoria = id
        estudanteNomeEmMemoria = nome
        estudanteEmailEmMemoria = email

        prefs?.edit()?.apply {
            putString(KEY_ACCESS_TOKEN, tokenLimpo)
            if (!refreshLimpo.isNullOrBlank()) {
                putString(KEY_REFRESH_TOKEN, refreshLimpo)
            }
            putInt(KEY_ESTUDANTE_ID, id)
            putString(KEY_ESTUDANTE_NOME, nome)
            putString(KEY_ESTUDANTE_EMAIL, email)
            apply()
        }
    }

    fun obterToken(): String? = tokenEmMemoria

    fun obterRefreshToken(): String? = refreshTokenEmMemoria

    fun obterEstudanteId(): Int = estudanteIdEmMemoria

    fun obterEstudanteNome(): String? = estudanteNomeEmMemoria

    fun obterEstudanteEmail(): String? = estudanteEmailEmMemoria

    fun estaAutenticado(): Boolean = !tokenEmMemoria.isNullOrBlank()

    fun limparSessao() {
        tokenEmMemoria = null
        refreshTokenEmMemoria = null
        estudanteIdEmMemoria = 0
        estudanteNomeEmMemoria = null
        estudanteEmailEmMemoria = null

        prefs?.edit()?.clear()?.apply()
    }
}