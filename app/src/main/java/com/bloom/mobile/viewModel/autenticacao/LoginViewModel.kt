/*
    Arquivo: LoginViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pelo estado, validações e consumo da API de login.
*/

package com.bloom.mobile.viewModel.autenticacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.LoginRequest
import com.bloom.mobile.model.autenticacao.LoginSocialRequest
import com.bloom.mobile.model.autenticacao.LoginUiState
import com.bloom.mobile.routerExpress.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val apiService: AutenticacaoApiService = RetrofitClient.autenticacaoService
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /* =====================================================
       ATUALIZAÇÃO DOS CAMPOS E REVALIDAÇÃO EM TEMPO REAL
       ===================================================== */

    fun onEmailChange(novoEmail: String) {
        _uiState.update { state ->
            val atualizado = state.copy(email = novoEmail, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    fun onSenhaChange(novaSenha: String) {
        _uiState.update { state ->
            val atualizado = state.copy(senha = novaSenha, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    /* =====================================================
       REGRAS DE VALIDAÇÃO (IDÊNTICAS À TELA ORIGINAL)
       ===================================================== */

    private fun isEmailValido(email: String): Boolean =
        email.trim().matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))

    private fun isSenhaValida(senha: String): Boolean =
        senha.length >= 8 && senha.any { it.isLetter() } && senha.any { it.isDigit() }

    private fun revalidarCampos(state: LoginUiState): LoginUiState {
        val emailValido = isEmailValido(state.email)
        val senhaValida = isSenhaValida(state.senha)

        return state.copy(
            emailErro = (state.email.isNotBlank() || state.tentouEntrar) && !emailValido,
            senhaErro = (state.senha.isNotBlank() || state.tentouEntrar) && !senhaValida
        )
    }

    /* =====================================================
       CHAMADA DA API: POST /login
       ===================================================== */

    fun entrar() {
        val estadoAtual = revalidarCampos(_uiState.value.copy(tentouEntrar = true))
        _uiState.value = estadoAtual

        val formularioValido =
            isEmailValido(estadoAtual.email) &&
                    isSenhaValida(estadoAtual.senha)

        if (!formularioValido || estadoAtual.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val request = LoginRequest(
                    email = estadoAtual.email.trim(),
                    senha = estadoAtual.senha
                )

                val response = apiService.login(request)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSucesso = true,
                            erroApi = null
                        )
                    }
                } else {
                    val erroBody = response.errorBody()?.string()
                    val mensagemApi = try {
                        Gson().fromJson(erroBody, AutenticacaoResponse::class.java)?.message
                    } catch (_: Exception) {
                        null
                    }

                    val mensagemFinal = when {
                        response.code() == 429 -> "Muitas tentativas. Aguarde 15 minutos e tente novamente."
                        response.code() == 401 -> mensagemApi ?: "E-mail ou senha incorretos."
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível realizar o login (${response.code()})."
                    }

                    _uiState.update {
                        it.copy(isLoading = false, erroApi = mensagemFinal)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Falha de conexão com o servidor. Verifique sua internet."
                    )
                }
            }
        }
    }

    /* =====================================================
       CHAMADA DA API: POST /login/social
       ===================================================== */

    fun entrarComRedeSocial(provedor: String, tokenSocial: String = "") {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val response = apiService.loginSocial(
                    LoginSocialRequest(provedor = provedor, token = tokenSocial)
                )

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(isLoading = false, loginSucesso = true)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            erroApi = "Erro ao autenticar com $provedor."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Falha de conexão com o servidor."
                    )
                }
            }
        }
    }

    fun consumirSucessoNavegacao() {
        _uiState.update { it.copy(loginSucesso = false) }
    }
}