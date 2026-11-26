/*
    Arquivo: RecuperarSenha1ViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pelo estado, validação e envio do e-mail na Etapa 1 de recuperação.
*/
package com.bloom.mobile.viewModel.autenticacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.RecuperarSenha1UiState
import com.bloom.mobile.model.autenticacao.SolicitarRecuperacaoRequest
import com.bloom.mobile.routerExpress.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarSenha1ViewModel(
    private val apiService: AutenticacaoApiService = RetrofitClient.autenticacaoService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarSenha1UiState())
    val uiState: StateFlow<RecuperarSenha1UiState> = _uiState.asStateFlow()

    /* =====================================================
       ATUALIZAÇÃO DO CAMPO E VALIDAÇÃO
       ===================================================== */

    fun onEmailChange(novoEmail: String) {
        _uiState.update { state ->
            val emailValido = isEmailValido(novoEmail)
            state.copy(
                email = novoEmail,
                erroApi = null,
                emailErro = (novoEmail.isNotBlank() || state.tentouEnviar) && !emailValido
            )
        }
    }

    private fun isEmailValido(email: String): Boolean =
        email.trim().matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))

    /* =====================================================
       CHAMADA DA API: POST /recuperar-senha
       ===================================================== */

    fun solicitarCodigo() {
        val emailAtual = _uiState.value.email
        val emailValido = isEmailValido(emailAtual)

        _uiState.update {
            it.copy(
                tentouEnviar = true,
                emailErro = !emailValido
            )
        }

        if (!emailValido || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val request = SolicitarRecuperacaoRequest(
                    email = emailAtual.trim()
                )

                val response = apiService.solicitarRecuperacaoSenha(request)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            codigoEnviadoSucesso = true,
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
                        response.code() == 429 -> "Limite de solicitações atingido. Aguarde 15 minutos e tente novamente."
                        response.code() == 404 -> mensagemApi ?: "E-mail não encontrado."
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível enviar o código (${response.code()})."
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
        _uiState.update { it.copy(codigoEnviadoSucesso = false) }
    }
}