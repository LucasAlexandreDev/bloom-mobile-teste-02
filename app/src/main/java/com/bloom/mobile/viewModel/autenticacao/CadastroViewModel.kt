/*
    Arquivo: CadastroViewModel.kt
    Autor: Lucas Alexandre da Silva
    Descrição: ViewModel responsável pelo estado, validações e consumo da API de cadastro.
*/

package com.bloom.mobile.viewModel.autenticacao

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.estadoUI.network.autenticacao.AutenticacaoApiService
import com.bloom.mobile.model.autenticacao.AutenticacaoResponse
import com.bloom.mobile.model.autenticacao.CadastroAlunoRequest
import com.bloom.mobile.model.autenticacao.CadastroSocialRequest
import com.bloom.mobile.model.autenticacao.CadastroUiState
import com.bloom.mobile.routerExpress.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CadastroViewModel(
    private val apiService: AutenticacaoApiService = RetrofitClient.autenticacaoService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CadastroUiState())
    val uiState: StateFlow<CadastroUiState> = _uiState.asStateFlow()

    /* =====================================================
       ATUALIZAÇÃO DOS CAMPOS E REVALIDAÇÃO EM TEMPO REAL
       ===================================================== */

    fun onNomeChange(novoNome: String) {
        _uiState.update { state ->
            val atualizado = state.copy(nomeCompleto = novoNome, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    fun onEmailChange(novoEmail: String) {
        _uiState.update { state ->
            val atualizado = state.copy(email = novoEmail, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

    fun onTelefoneChange(novoTelefone: String) {
        _uiState.update { state ->
            val atualizado = state.copy(telefone = novoTelefone, erroApi = null)
            revalidarCampos(atualizado)
        }
    }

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

    private fun isNomeValido(nome: String): Boolean =
        nome.trim().split(Regex("\\s+")).count { it.isNotBlank() } >= 2

    private fun isEmailValido(email: String): Boolean =
        email.trim().matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))

    private fun extrairNumerosTelefone(telefone: String): String =
        telefone.filter { it.isDigit() }

    private fun isTelefoneValido(telefone: String): Boolean {
        val numeros = extrairNumerosTelefone(telefone)
        return numeros.length == 10 || numeros.length == 11
    }

    private fun isSenhaValida(senha: String): Boolean =
        senha.length >= 8 && senha.any { it.isLetter() } && senha.any { it.isDigit() }

    private fun isConfirmarSenhaValida(senha: String, confirmar: String): Boolean =
        confirmar.isNotBlank() && confirmar == senha

    private fun revalidarCampos(state: CadastroUiState): CadastroUiState {
        val nomeValido = isNomeValido(state.nomeCompleto)
        val emailValido = isEmailValido(state.email)
        val telefoneValido = isTelefoneValido(state.telefone)
        val senhaValida = isSenhaValida(state.senha)
        val confirmarValida = isConfirmarSenhaValida(state.senha, state.confirmarSenha)

        return state.copy(
            nomeErro = (state.nomeCompleto.isNotBlank() || state.tentouCadastrar) && !nomeValido,
            emailErro = (state.email.isNotBlank() || state.tentouCadastrar) && !emailValido,
            telefoneErro = (state.telefone.isNotBlank() || state.tentouCadastrar) && !telefoneValido,
            senhaErro = (state.senha.isNotBlank() || state.tentouCadastrar) && !senhaValida,
            confirmarSenhaErro = (state.confirmarSenha.isNotBlank() || state.tentouCadastrar) && !confirmarValida
        )
    }

    /* =====================================================
       CHAMADA DA API: POST /cadastro/aluno
       ===================================================== */

    fun cadastrarAluno() {
        val estadoAtual = revalidarCampos(_uiState.value.copy(tentouCadastrar = true))
        _uiState.value = estadoAtual

        val formularioValido =
            isNomeValido(estadoAtual.nomeCompleto) &&
                    isEmailValido(estadoAtual.email) &&
                    isTelefoneValido(estadoAtual.telefone) &&
                    isSenhaValida(estadoAtual.senha) &&
                    isConfirmarSenhaValida(estadoAtual.senha, estadoAtual.confirmarSenha)

        if (!formularioValido || estadoAtual.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val request = CadastroAlunoRequest(
                    nome = estadoAtual.nomeCompleto.trim(),
                    email = estadoAtual.email.trim(),
                    telefone = extrairNumerosTelefone(estadoAtual.telefone),
                    senha = estadoAtual.senha
                )

                val response = apiService.cadastrarAluno(request)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cadastroSucesso = true,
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
                        !mensagemApi.isNullOrBlank() -> mensagemApi
                        else -> "Não foi possível concluir o cadastro (${response.code()})."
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
       CHAMADA DA API: POST /cadastro/social
       ===================================================== */

    fun cadastrarComRedeSocial(provedor: String, tokenSocial: String = "") {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erroApi = null) }

            try {
                val response = apiService.cadastrarSocial(
                    CadastroSocialRequest(provedor = provedor, token = tokenSocial)
                )

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(isLoading = false, cadastroSucesso = true)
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
        _uiState.update { it.copy(cadastroSucesso = false) }
    }
}