/*
    Arquivo: LoginViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pelo estado, validações, consumo da API de login
               e persistência do token JWT na sessão do estudante.
*/

package com.bloom.mobile.viewModel.autenticacao

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.ErroApiResponse
import com.bloom.mobile.model.autenticacao.LoginRequest
import com.bloom.mobile.model.autenticacao.LoginSocialRequest
import com.bloom.mobile.model.autenticacao.LoginUiState
import com.bloom.mobile.routerExpress.RetrofitClient
import com.bloom.mobile.routerExpress.SessionManager
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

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
       CHAMADA DA API: POST /autenticacao/login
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
                val emailLimpo = estadoAtual.email.trim()
                val request = LoginRequest(
                    email = emailLimpo,
                    senha = estadoAtual.senha
                )

                val response = apiService.login(request)

                if (response.isSuccessful) {
                    val corpo = response.body()
                    val tokenJwt = corpo?.extrairTokenAcesso()

                    if (!tokenJwt.isNullOrBlank()) {
                        SessionManager.salvarSessao(
                            accessToken = tokenJwt,
                            refreshToken = corpo.extrairRefreshToken(),
                            estudante = corpo.extrairEstudante(),
                            emailFallback = emailLimpo
                        )

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                loginSucesso = true,
                                erroApi = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                erroApi = "Resposta de autenticação inválida: token não recebido."
                            )
                        }
                    }
                } else {
                    val erroBody = response.errorBody()?.string()
                    val respostaErro = try {
                        Gson().fromJson(erroBody, ErroApiResponse::class.java)
                    } catch (_: Exception) {
                        null
                    }

                    val mensagemApi = respostaErro?.message
                    val campoErro = respostaErro?.field

                    val mensagemFinal = when {
                        response.code() == 429 -> "Muitas tentativas. Aguarde 15 minutos e tente novamente."
                        response.code() == 401 -> mensagemApi ?: "E-mail ou senha incorretos."
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível realizar o login (${response.code()})."
                    }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            erroApi = mensagemFinal,
                            emailErro = state.emailErro || campoErro == "email",
                            senhaErro = state.senhaErro || campoErro == "senha"
                        )
                    }
                }
            } catch (e: IOException) {
                Log.e("BloomLogin", "Erro de rede ao conectar na API", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Falha de conexão com o servidor. Verifique se a API está ativa."
                    )
                }
            } catch (e: Exception) {
                Log.e("BloomLogin", "Erro ao processar resposta do login", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Erro ao ler resposta da API (${e.javaClass.simpleName}): ${e.localizedMessage ?: "verifique o retorno"}"
                    )
                }
            }
        }
    }

    /* =====================================================
       CHAMADA DA API: POST /autenticacao/login/social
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
                    val corpo = response.body()
                    val tokenJwt = corpo?.extrairTokenAcesso()

                    if (!tokenJwt.isNullOrBlank()) {
                        SessionManager.salvarSessao(
                            accessToken = tokenJwt,
                            refreshToken = corpo.extrairRefreshToken(),
                            estudante = corpo.extrairEstudante()
                        )
                        _uiState.update {
                            it.copy(isLoading = false, loginSucesso = true)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                erroApi = "Resposta de autenticação social sem token."
                            )
                        }
                    }
                } else {
                    val erroBody = response.errorBody()?.string()
                    val mensagemApi = try {
                        Gson().fromJson(erroBody, ErroApiResponse::class.java)?.message
                    } catch (_: Exception) {
                        null
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            erroApi = mensagemApi ?: "Erro ao autenticar com $provedor."
                        )
                    }
                }
            } catch (e: IOException) {
                Log.e("BloomLogin", "Erro de rede no login social", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Falha de conexão com o servidor."
                    )
                }
            } catch (e: Exception) {
                Log.e("BloomLogin", "Erro ao processar login social", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erroApi = "Erro ao ler resposta da API (${e.javaClass.simpleName})."
                    )
                }
            }
        }
    }

    fun consumirSucessoNavegacao() {
        _uiState.update { it.copy(loginSucesso = false) }
    }
}