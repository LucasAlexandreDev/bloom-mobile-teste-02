/*
    Arquivo: RecuperarSenha2ViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pelo estado e validação do código de 4 dígitos na Etapa 2.
*/

package com.bloom.mobile.viewModel.autenticacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.RecuperarSenha2UiState
import com.bloom.mobile.model.autenticacao.ValidarCodigoRequest
import com.bloom.mobile.routerExpress.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarSenha2ViewModel(
    private val apiService: AutenticacaoApiService = RetrofitClient.autenticacaoService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarSenha2UiState())
    val uiState: StateFlow<RecuperarSenha2UiState> = _uiState.asStateFlow()

    /* =====================================================
       ATUALIZAÇÃO DO CÓDIGO E VALIDAÇÃO
       ===================================================== */

    fun onCodigoChange(novoCodigo: String) {
        _uiState.update { state ->
            val codigoValido = novoCodigo.length == 4
            state.copy(
                codigo = novoCodigo,
                erroApi = null,
                codigoErro = state.tentouVerificar && !codigoValido
            )
        }
    }

    /* =====================================================
       CHAMADA DA API: POST /recuperar-senha/validar-codigo
       ===================================================== */

    fun validarCodigo(email: String) {
        val codigoAtual = _uiState.value.codigo
        val codigoValido = codigoAtual.length == 4

        _uiState.update {
            it.copy(
                tentouVerificar = true,
                codigoErro = !codigoValido
            )
        }

        if (!codigoValido || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val request = ValidarCodigoRequest(
                    email = email.trim(),
                    codigo = codigoAtual
                )

                val response = apiService.validarCodigoRecuperacao(request)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            codigoValidadoSucesso = true,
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
                        response.code() in listOf(400, 401) -> mensagemApi ?: "Código inválido ou expirado."
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível validar o código (${response.code()})."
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
        _uiState.update { it.copy(codigoValidadoSucesso = false) }
    }
}