/*
    Arquivo: HomeViewModel.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: ViewModel da Home responsável pelo estado da última sessão, navegação
               do calendário real, feriados/datas comemorativas, ordenação dinâmica
               das tarefas (concluídas apenas ao finalizar todos os ciclos) e API.
*/

package com.bloom.mobile.viewModel.home

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bloom.mobile.R
import com.bloom.mobile.data.local.DataComemorativaBrasil
import com.bloom.mobile.data.local.FeriadosBrasilRepository
import com.bloom.mobile.data.local.UltimaSessaoStorage
import com.bloom.mobile.estadoUI.CalendarioUiState
import com.bloom.mobile.estadoUI.network.MultipartHelper
import com.bloom.mobile.estadoUI.network.calendario.CalendarioApiService
import com.bloom.mobile.model.FuncionalidadeBloom
import com.bloom.mobile.model.UltimaSessao
import com.bloom.mobile.model.home.TarefaBloom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = UltimaSessaoStorage(application.applicationContext)

    var calendarioApiService: CalendarioApiService? = null

    private val _uiState = MutableStateFlow<CalendarioUiState>(CalendarioUiState.Idle)
    val uiState: StateFlow<CalendarioUiState> = _uiState.asStateFlow()

    // --- Estado da Última Sessão ---
    private val _ultimaSessao = MutableStateFlow(storage.obterUltimaSessao())
    val ultimaSessao: StateFlow<UltimaSessao> = _ultimaSessao.asStateFlow()

    // --- Estado do Calendário Real e Tarefas ---
    private val dataInicial = LocalDate.of(2026, 11, 3)

    private val _mesAtual = MutableStateFlow(YearMonth.from(dataInicial))
    val mesAtual: StateFlow<YearMonth> = _mesAtual.asStateFlow()

    private val _diaSelecionado = MutableStateFlow(dataInicial)
    val diaSelecionado: StateFlow<LocalDate> = _diaSelecionado.asStateFlow()

    private val _todasTarefas = MutableStateFlow(criarTarefasIniciais())
    val todasTarefas: StateFlow<List<TarefaBloom>> = _todasTarefas.asStateFlow()

    // --- Métodos Existentes da Última Sessão ---
    fun registrarSessao(
        funcionalidade: FuncionalidadeBloom,
        detalheSessao: String,
        tempoRestante: String
    ) {
        val novaSessao = UltimaSessao(
            funcionalidade = funcionalidade,
            detalheSessao = detalheSessao,
            tempoRestante = tempoRestante
        )
        storage.salvarUltimaSessao(novaSessao)
        _ultimaSessao.value = novaSessao
    }

    fun recarregar() {
        _ultimaSessao.value = storage.obterUltimaSessao()
        sincronizarCompromissosDaApi()
    }

    // --- Sincronização com GET /compromissos ---
    fun sincronizarCompromissosDaApi() {
        val service = calendarioApiService ?: return
        viewModelScope.launch {
            _uiState.value = CalendarioUiState.Loading
            try {
                val response = service.listarCompromissos()
                if (response.isSuccessful) {
                    val listaApi = response.body()?.dados.orEmpty().map { dto ->
                        TarefaBloom(
                            id = dto.id,
                            titulo = dto.titulo,
                            data = runCatching { LocalDate.parse(dto.data.take(10)) }
                                .getOrDefault(_diaSelecionado.value),
                            atual = dto.atual,
                            meta = dto.meta.coerceAtLeast(1),
                            iconeUrl = dto.iconeUrl,
                            concluida = dto.atual >= dto.meta
                        )
                    }
                    if (listaApi.isNotEmpty()) {
                        _todasTarefas.value = listaApi
                    }
                    _uiState.value = CalendarioUiState.Success(_todasTarefas.value)
                } else {
                    _uiState.value = CalendarioUiState.Error("Erro ao carregar compromissos (${response.code()})")
                }
            } catch (e: Exception) {
                _uiState.value = CalendarioUiState.Error(e.message ?: "Falha de conexão")
            }
        }
    }

    // --- Feriados e Datas Comemorativas ---
    fun obterFeriadosDoMes(mes: YearMonth): Map<LocalDate, DataComemorativaBrasil> {
        return FeriadosBrasilRepository.obterDatasDoAno(mes.year)
            .filterKeys { it.month == mes.month }
    }

    fun obterDataComemorativaDoDia(data: LocalDate): DataComemorativaBrasil? {
        return FeriadosBrasilRepository.obterDataComemorativa(data)
    }

    // --- Navegação do Calendário ---
    fun selecionarDia(data: LocalDate) {
        _diaSelecionado.value = data
        _mesAtual.value = YearMonth.from(data)
    }

    fun irParaMesAnterior() {
        val novoMes = _mesAtual.value.minusMonths(1)
        _mesAtual.value = novoMes
        val diaAjustado = _diaSelecionado.value.dayOfMonth.coerceAtMost(novoMes.lengthOfMonth())
        _diaSelecionado.value = novoMes.atDay(diaAjustado)
    }

    fun irParaProximoMes() {
        val novoMes = _mesAtual.value.plusMonths(1)
        _mesAtual.value = novoMes
        val diaAjustado = _diaSelecionado.value.dayOfMonth.coerceAtMost(novoMes.lengthOfMonth())
        _diaSelecionado.value = novoMes.atDay(diaAjustado)
    }

    fun selecionarAno(ano: Int) {
        val novoMes = YearMonth.of(ano, _mesAtual.value.month)
        _mesAtual.value = novoMes
        val diaAjustado = _diaSelecionado.value.dayOfMonth.coerceAtMost(novoMes.lengthOfMonth())
        _diaSelecionado.value = novoMes.atDay(diaAjustado)
    }

    // --- Manipulação e Ordenação Dinâmica das Tarefas (conclusão somente ao completar todos os ciclos) ---
    fun incrementarTarefa(tarefaId: String) {
        var tarefaAtualizada: TarefaBloom? = null
        _todasTarefas.update { lista ->
            lista.map { tarefa ->
                if (tarefa.id == tarefaId && tarefa.atual < tarefa.meta) {
                    val novoAtual = tarefa.atual + 1
                    tarefa.copy(
                        atual = novoAtual,
                        concluida = novoAtual >= tarefa.meta
                    ).also { tarefaAtualizada = it }
                } else {
                    tarefa
                }
            }
        }

        val service = calendarioApiService ?: return
        val item = tarefaAtualizada ?: return
        viewModelScope.launch {
            runCatching {
                service.atualizarCompromisso(
                    id = item.id,
                    atual = MultipartHelper.textoParaRequestBody(item.atual.toString())
                )
                if (item.concluida) {
                    service.concluirCompromisso(item.id)
                }
            }
        }
    }

    fun decrementarTarefa(tarefaId: String) {
        var tarefaAtualizada: TarefaBloom? = null
        _todasTarefas.update { lista ->
            lista.map { tarefa ->
                if (tarefa.id == tarefaId && tarefa.atual > 0) {
                    val novoAtual = tarefa.atual - 1
                    tarefa.copy(
                        atual = novoAtual,
                        concluida = false
                    ).also { tarefaAtualizada = it }
                } else {
                    tarefa
                }
            }
        }

        val service = calendarioApiService ?: return
        val item = tarefaAtualizada ?: return
        viewModelScope.launch {
            runCatching {
                service.atualizarCompromisso(
                    id = item.id,
                    atual = MultipartHelper.textoParaRequestBody(item.atual.toString())
                )
            }
        }
    }

    fun adicionarNovaTarefa(titulo: String, meta: Int, iconeUri: Uri?) {
        if (titulo.isBlank()) return
        val dataAtual = _diaSelecionado.value
        val idTemporario = "tarefa_${System.currentTimeMillis()}"
        val nova = TarefaBloom(
            id = idTemporario,
            titulo = titulo.trim(),
            data = dataAtual,
            atual = 0,
            meta = meta.coerceAtLeast(1),
            iconeResId = R.drawable.tarefas,
            iconeUri = iconeUri
        )
        _todasTarefas.update { it + nova }

        val service = calendarioApiService ?: return
        viewModelScope.launch {
            _uiState.value = CalendarioUiState.Loading
            try {
                val partIcone = iconeUri?.let {
                    MultipartHelper.uriParaMultipart(getApplication(), it, "icone")
                }
                val response = service.criarCompromisso(
                    titulo = MultipartHelper.textoParaRequestBody(nova.titulo),
                    data = MultipartHelper.textoParaRequestBody(dataAtual.toString()),
                    meta = MultipartHelper.textoParaRequestBody(nova.meta.toString()),
                    icone = partIcone
                )
                if (response.isSuccessful) {
                    val criado = response.body()?.dados
                    if (criado != null) {
                        _todasTarefas.update { lista ->
                            lista.map {
                                if (it.id == idTemporario) {
                                    it.copy(
                                        id = criado.id,
                                        iconeUrl = criado.iconeUrl ?: it.iconeUrl
                                    )
                                } else {
                                    it
                                }
                            }
                        }
                    }
                    _uiState.value = CalendarioUiState.Success(_todasTarefas.value)
                } else {
                    _uiState.value = CalendarioUiState.Error("Erro ao criar compromisso (${response.code()})")
                }
            } catch (e: Exception) {
                _uiState.value = CalendarioUiState.Error(e.message ?: "Erro ao enviar tarefa")
            }
        }
    }

    fun filtrarEOrdenarTarefasDoDia(todas: List<TarefaBloom>, data: LocalDate): List<TarefaBloom> {
        return todas
            .filter { it.data == data }
            .sortedWith(
                compareBy<TarefaBloom> { it.concluida }
                    .thenBy { it.ciclosRestantes }
                    .thenBy { it.id }
            )
    }

    private fun criarTarefasIniciais(): List<TarefaBloom> {
        return listOf(
            TarefaBloom(
                id = "t1",
                titulo = "Dar comida pro cachorro",
                data = LocalDate.of(2026, 11, 3),
                atual = 8,
                meta = 10,
                iconeResId = R.drawable.tarefas
            ),
            TarefaBloom(
                id = "t2",
                titulo = "Revisar ciclos de estudo",
                data = LocalDate.of(2026, 11, 3),
                atual = 5,
                meta = 8,
                iconeResId = R.drawable.estudo
            ),
            TarefaBloom(
                id = "t3",
                titulo = "Beber água durante o treino",
                data = LocalDate.of(2026, 11, 6),
                atual = 2,
                meta = 6,
                iconeResId = R.drawable.exercicio
            )
        )
    }
}