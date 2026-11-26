/*
    Arquivo: RecuperarSenha3ViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pela validação e redefinição da nova senha na Etapa 3.
*/

package com.bloom.mobile.viewModel.autenticacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.RecuperarSenha3UiState
import com.bloom.mobile.model.autenticacao.RedefinirSenhaRequest
import com.bloom.mobile.routerExpress.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarSenha3ViewModel(
    private val apiService: AutenticacaoApiService = RetrofitClient.autenticacaoService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarSenha3UiState())
    val uiState: StateFlow<RecuperarSenha3UiState> = _uiState.asStateFlow()

    /* =====================================================
       ATUALIZAÇÃO DOS CAMPOS E REVALIDAÇÃO EM TEMPO REAL
       ===================================================== */

    fun onSenhaChange(novaSenha: String) {
        _uiState.update { state ->
            val atualizado = state.copy(senha = novaSenha, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    fun onConfirmarSenhaChange(novaConfirmacao: String) {
        _uiState.update { state ->
            val atualizado = state.copy(confirmarSenha = novaConfirmacao, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    /* =====================================================
       REGRAS DE VALIDAÇÃO (IDÊNTICAS À TELA ORIGINAL)
       ===================================================== */

    private fun isSenhaValida(senha: String): Boolean =
        senha.length >= 8 && senha.any { it.isLetter() } && senha.any { it.isDigit() }

    private fun isConfirmarSenhaValida(senha: String, confirmar: String): Boolean =
        confirmar.isNotBlank() && confirmar == senha

    private fun revalidarCampos(state: RecuperarSenha3UiState): RecuperarSenha3UiState {
        val senhaValida = isSenhaValida(state.senha)
        val confirmarValida = isConfirmarSenhaValida(state.senha, state.confirmarSenha)

        return state.copy(
            senhaErro = (state.senha.isNotBlank() || state.tentouConfirmar) && !senhaValida,
            confirmarSenhaErro = (state.confirmarSenha.isNotBlank() || state.tentouConfirmar) && !confirmarValida
        )
    }

    /* =====================================================
       CHAMADA DA API: POST /recuperar-senha/redefinir
       ===================================================== */

    fun redefinirSenha(email: String, codigo: String) {
        val estadoAtual = revalidarCampos(_uiState.value.copy(tentouConfirmar = true))
        _uiState.value = estadoAtual

        val formularioValido =
            isSenhaValida(estadoAtual.senha) &&
                    isConfirmarSenhaValida(estadoAtual.senha, estadoAtual.confirmarSenha)

        if (!formularioValido || estadoAtual.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val request = RedefinirSenhaRequest(
                    email = email.trim(),
                    codigo = codigo.trim(),
                    novaSenha = estadoAtual.senha
                )

                val response = apiService.redefinirSenha(request)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            senhaRedefinidaSucesso = true,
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
                        response.code() in listOf(400, 401) -> mensagemApi ?: "Não foi possível validar sua solicitação. Tente novamente."
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível redefinir a senha (${response.code()})."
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

    fun consumirSucessoNavegacao() {
        _uiState.update { it.copy(senhaRedefinidaSucesso = false) }
    }
}