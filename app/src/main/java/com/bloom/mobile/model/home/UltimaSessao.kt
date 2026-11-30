/*
    Arquivo: UltimaSessao.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Fonte única de verdade para todas as funcionalidades do Bloom (Acesso Rápido
               e Explorar), reaproveitando exatamente os drawables existentes para alimentar
               os popups e o card dinâmico "Continue de onde parou".
*/
package com.bloom.mobile.model


import androidx.annotation.DrawableRes
import com.bloom.mobile.R

enum class CategoriaModulo {
    ACESSO_RAPIDO,
    EXPLORAR,
    GERAL
}

enum class FuncionalidadeBloom(
    val id: String,
    val label: String,
    val tituloSessao: String,
    val rotaDestino: String,
    val categoria: CategoriaModulo,
    @DrawableRes val imageResId: Int
) {
    // --- Itens do Acesso Rápido (AcessoRapido.kt) ---
    POMODORO(
        id = "pomodoro",
        label = "Pomoro",
        tituloSessao = "Pomodoro",
        rotaDestino = "pomodoro",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.pomoro
    ),
    DIARIO(
        id = "diario",
        label = "Diario",
        tituloSessao = "Diário",
        rotaDestino = "diario",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.diario
    ),
    TAREFAS(
        id = "tarefas",
        label = "Tarefas",
        tituloSessao = "Tarefas",
        rotaDestino = "tarefas",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.tarefas
    ),
    MUSICA(
        id = "musica",
        label = "Musica",
        tituloSessao = "Música",
        rotaDestino = "musica",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.musica
    ),
    IDEIAS(
        id = "ideias",
        label = "Ideias",
        tituloSessao = "Ideias",
        rotaDestino = "ideias",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.ideias
    ),
    MASCOTE(
        id = "mascote",
        label = "Mascote",
        tituloSessao = "CapybaraBot",
        rotaDestino = "mascote",
        categoria = CategoriaModulo.ACESSO_RAPIDO,
        imageResId = R.drawable.mascote
    ),

    // --- Itens do Explorar (MenuNavegation.kt) ---
    ORGANIZAR(
        id = "organizar",
        label = "Organizar",
        tituloSessao = "Organizar",
        rotaDestino = "organizar",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.organizacao
    ),
    ESTUDO(
        id = "estudo",
        label = "Estudo",
        tituloSessao = "Estudo",
        rotaDestino = "estudo",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.estudo
    ),
    EXERCICIOS(
        id = "exercicios",
        label = "Exercícios",
        tituloSessao = "Exercícios",
        rotaDestino = "exercicios",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.exercicio
    ),
    INSTITUICAO(
        id = "instituicao",
        label = "Instituição",
        tituloSessao = "Instituição",
        rotaDestino = "instituicao",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.instituicao
    ),
    CONQUISTAS(
        id = "conquistas",
        label = "Conquistas",
        tituloSessao = "Conquistas",
        rotaDestino = "conquistas",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.conquista
    ),
    NOTIFICACOES(
        id = "notificacao",
        label = "Notificações",
        tituloSessao = "Notificações",
        rotaDestino = "notificacao",
        categoria = CategoriaModulo.EXPLORAR,
        imageResId = R.drawable.notificacao
    ),

    // --- Funcionalidades Gerais ---
    CHAT(
        id = "chat",
        label = "Chat",
        tituloSessao = "Chat",
        rotaDestino = "chat",
        categoria = CategoriaModulo.GERAL,
        imageResId = R.drawable.chat // Troque para R.drawable.mascote se o drawable do chat ainda não existir
    );

    companion object {
        fun fromId(id: String?): FuncionalidadeBloom {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: POMODORO
        }

        fun acessosRapidos(): List<FuncionalidadeBloom> {
            return entries.filter { it.categoria == CategoriaModulo.ACESSO_RAPIDO }
        }

        fun explorarItems(): List<FuncionalidadeBloom> {
            return entries.filter { it.categoria == CategoriaModulo.EXPLORAR }
        }
    }
}

data class UltimaSessao(
    val funcionalidade: FuncionalidadeBloom = FuncionalidadeBloom.POMODORO,
    val detalheSessao: String = "Ciclo 4 de 5",
    val tempoRestante: String = "18 min restantes"
) {
    val nomeSessao: String get() = funcionalidade.tituloSessao
    val iconeResId: Int get() = funcionalidade.imageResId
    val rotaDestino: String get() = funcionalidade.rotaDestino
}