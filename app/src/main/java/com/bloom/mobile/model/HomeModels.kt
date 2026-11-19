package com.bloom.mobile.model

import androidx.annotation.DrawableRes

data class EstudanteUiModel(
    val id: String = "",
    val nome: String = "Manoel",
    val subtituloSaudacao: String = "Que bom ter você aqui.",
    val avatarUrl: String? = null,
    @DrawableRes val avatarResId: Int? = null
)

enum class TipoSessao {
    POMODORO,
    MOMENTO_BLOOM
}

/**
 * Modelo dinâmico para o CardSessao.
 * Suporta até 3 imagens de plantas nos cantos, além de título e subtítulo dinâmicos.
 */
data class SessaoCardUiModel(
    val id: String,
    val titulo: String,
    val subtitulo: String,
    val detalheExtra: String? = null,
    val tipo: TipoSessao = TipoSessao.POMODORO,
    val exibirBotaoPlay: Boolean = false,
    @DrawableRes val plantaTopRightRes: Int? = null,
    @DrawableRes val plantaBottomLeftRes: Int? = null,
    @DrawableRes val plantaBottomRightRes: Int? = null
)

data class DiaCalendarioUiModel(
    val numero: String,
    val diaSemana: String,
    val dataFormatada: String,
    val selecionado: Boolean = false
)

data class TarefaUiModel(
    val id: String,
    val titulo: String,
    val atual: Int,
    val meta: Int,
    val concluida: Boolean = false
) {
    val progresso: Float
        get() = if (meta > 0) (atual.toFloat() / meta.toFloat()).coerceIn(0f, 1f) else 0f
}

data class NoticiaUiModel(
    val id: String,
    val tag: String,
    val horario: String,
    val titulo: String,
    @DrawableRes val imagemResId: Int? = null,
    val imagemUrl: String? = null
)

enum class MenuAba {
    INICIO,
    EXPLORAR,
    CONFIGURACOES
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val estudante: EstudanteUiModel = EstudanteUiModel(),
    val sessaoAtiva: SessaoCardUiModel = SessaoCardUiModel(
        id = "pomodoro_1",
        titulo = "Continue de onde parou",
        subtitulo = "Pomodoro - Ciclo 4 de 5",
        detalheExtra = "18 min restantes",
        tipo = TipoSessao.POMODORO,
        exibirBotaoPlay = true
    ),
    val momentoBloom: SessaoCardUiModel = SessaoCardUiModel(
        id = "bloom_1",
        titulo = "Momento Bloom",
        subtitulo = "Se você mergulhar uma passa em um suco de uva ela vira uma uva?",
        tipo = TipoSessao.MOMENTO_BLOOM,
        exibirBotaoPlay = false
    ),
    val mesAnoTitulo: String = "Novembro 2026",
    val dataSelecionadaDescricao: String = "Terça-feira, 3 de Novembro",
    val diasCalendario: List<DiaCalendarioUiModel> = emptyList(),
    val tarefas: List<TarefaUiModel> = emptyList(),
    val noticias: List<NoticiaUiModel> = emptyList(),
    val abaSelecionada: MenuAba = MenuAba.EXPLORAR,
    val erro: String? = null
)