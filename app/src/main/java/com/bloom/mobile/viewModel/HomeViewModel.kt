package com.bloom.mobile.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.model.DiaCalendarioUiModel
import com.bloom.mobile.model.EstudanteUiModel
import com.bloom.mobile.model.HomeUiState
import com.bloom.mobile.model.MenuAba
import com.bloom.mobile.model.NoticiaUiModel
import com.bloom.mobile.model.TarefaUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(criarEstadoInicial())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /**
     * Ponto de integração futura com a API REST do Estudante (Retrofit / Ktor).
     */
    fun carregarDadosEstudante(estudanteId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, erro = null) }
            try {
                // TODO: Substituir pela chamada real do repositório da API do Estudante
                // val response = estudanteRepository.buscarPerfilHome(estudanteId)
                // _uiState.update { it.copy(isLoading = false, estudante = response.toUiModel()) }
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        erro = e.message ?: "Erro ao carregar dados do estudante"
                    )
                }
            }
        }
    }

    fun selecionarDia(numeroDia: String) {
        _uiState.update { state ->
            val diasAtualizados = state.diasCalendario.map { dia ->
                dia.copy(selecionado = dia.numero == numeroDia)
            }
            val diaAtivo = diasAtualizados.find { it.selecionado }
            state.copy(
                diasCalendario = diasAtualizados,
                dataSelecionadaDescricao = diaAtivo?.dataFormatada ?: state.dataSelecionadaDescricao
            )
        }
    }

    fun incrementarTarefa(tarefaId: String) {
        _uiState.update { state ->
            state.copy(
                tarefas = state.tarefas.map { tarefa ->
                    if (tarefa.id == tarefaId && tarefa.atual < tarefa.meta) {
                        val novoAtual = tarefa.atual + 1
                        tarefa.copy(atual = novoAtual, concluida = novoAtual == tarefa.meta)
                    } else tarefa
                }
            )
        }
    }

    fun decrementarTarefa(tarefaId: String) {
        _uiState.update { state ->
            state.copy(
                tarefas = state.tarefas.map { tarefa ->
                    if (tarefa.id == tarefaId && tarefa.atual > 0) {
                        val novoAtual = tarefa.atual - 1
                        tarefa.copy(atual = novoAtual, concluida = false)
                    } else tarefa
                }
            )
        }
    }

    fun alternarConclusaoTarefa(tarefaId: String) {
        _uiState.update { state ->
            state.copy(
                tarefas = state.tarefas.map { tarefa ->
                    if (tarefa.id == tarefaId) {
                        val concluida = !tarefa.concluida
                        tarefa.copy(
                            concluida = concluida,
                            atual = if (concluida) tarefa.meta else 0
                        )
                    } else tarefa
                }
            )
        }
    }

    fun adicionarNovaTarefa(titulo: String, meta: Int = 10) {
        if (titulo.isBlank()) return
        _uiState.update { state ->
            val nova = TarefaUiModel(
                id = "tarefa_${System.currentTimeMillis()}",
                titulo = titulo.trim(),
                atual = 0,
                meta = meta.coerceAtLeast(1)
            )
            state.copy(tarefas = state.tarefas + nova)
        }
    }

    fun selecionarAbaMenu(aba: MenuAba) {
        _uiState.update { it.copy(abaSelecionada = aba) }
    }

    private fun criarEstadoInicial(): HomeUiState {
        return HomeUiState(
            estudante = EstudanteUiModel(
                id = "1",
                nome = "Manoel",
                subtituloSaudacao = "Que bom ter você aqui."
            ),
            diasCalendario = listOf(
                DiaCalendarioUiModel("01", "Dom", "Domingo, 1 de Novembro", false),
                DiaCalendarioUiModel("02", "Seg", "Segunda-feira, 2 de Novembro", false),
                DiaCalendarioUiModel("03", "Ter", "Terça-feira, 3 de Novembro", true),
                DiaCalendarioUiModel("04", "Qua", "Quarta-feira, 4 de Novembro", false),
                DiaCalendarioUiModel("05", "Qui", "Quinta-feira, 5 de Novembro", false),
                DiaCalendarioUiModel("06", "Sex", "Sexta-feira, 6 de Novembro", false)
            ),
            tarefas = listOf(
                TarefaUiModel(
                    id = "1",
                    titulo = "Dar comida pro cachorro",
                    atual = 8,
                    meta = 10
                ),
                TarefaUiModel(
                    id = "2",
                    titulo = "Dar comida pro cachorro",
                    atual = 8,
                    meta = 10
                )
            ),
            noticias = listOf(
                NoticiaUiModel(
                    id = "not_1",
                    tag = "SENAI",
                    horario = "Hoje, 21:48",
                    titulo = "Vai uma pizza aí? Festa da pizza na escola!"
                ),
                NoticiaUiModel(
                    id = "not_2",
                    tag = "EVENTO",
                    horario = "Ontem, 16:20",
                    titulo = "Feira de Tecnologia e Inovação abre inscrições"
                )
            )
        )
    }
}