
/*
    Arquivo: CalendarioUiState.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Estados de interface (Loading, Success, Error) para as operações de
               calendário, compromissos e etapas na Home.
*/

package com.bloom.mobile.estadoUI
import com.bloom.mobile.model.home.TarefaBloom

sealed interface CalendarioUiState {
    data object Idle : CalendarioUiState
    data object Loading : CalendarioUiState
    data class Success(val tarefas: List<TarefaBloom>) : CalendarioUiState
    data class Error(val mensagem: String) : CalendarioUiState
}