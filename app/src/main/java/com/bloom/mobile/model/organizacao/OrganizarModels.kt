/*
    Arquivo: OrganizarModels.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Modelos de dados e DTOs do módulo Organizar (Anotações e Diário),
               alinhados com as rotas Express de /anotacao e /diario do back-end Bloom.
*/

package com.bloom.mobile.model.organizacao

import androidx.annotation.DrawableRes
import com.bloom.mobile.R

enum class NivelHumorCapivara(
    val codigoApi: String,
    val titulo: String,
    @DrawableRes val imagemResId: Int
) {
    MUITO_BEM(
        codigoApi = "muito_bem",
        titulo = "Muito bem",
        imagemResId = R.drawable.muito_bem
    ),
    BEM(
        codigoApi = "bem",
        titulo = "Bem",
        imagemResId = R.drawable.bem
    ),
    NORMAL(
        codigoApi = "normal",
        titulo = "Normal",
        imagemResId = R.drawable.normal
    ),
    NAO_MUITO_BEM(
        codigoApi = "nao_muito_bem",
        titulo = "Não muito bem",
        imagemResId = R.drawable.nao_muito_bem
    ),
    SOBRECARREGADO(
        codigoApi = "sobrecarregado",
        titulo = "Sobrecarregado",
        imagemResId = R.drawable.sobrecarregado
    )
}

data class AnotacaoEstudanteItem(
    val id: String,
    val titulo: String,
    val descricao: String,
    val tempoEstimado: String? = null,
    val tagCategoria: String? = null,
    @DrawableRes val iconeResId: Int = R.drawable.lamp_icon,
    val iconeUrlRemota: String? = null,
    val atualizadoEm: String = ""
)

data class RegistroDiarioRequest(
    val humor: String,
    val relatoDia: String
)

object DadosSimuladosOrganizar {
    val anotacoesIniciais = listOf(
        AnotacaoEstudanteItem(
            id = "anot_1",
            titulo = "Jogo de gatos",
            descricao = "Criar um jogo onde você é uma idosa e precisa obter o máximo de gatos...",
            tempoEstimado = "20 min",
            tagCategoria = "Jogos",
            iconeResId = R.drawable.lamp_icon,
            atualizadoEm = "2026-11-29T18:30:00Z"
        ),
        AnotacaoEstudanteItem(
            id = "anot_2",
            titulo = "Jogo Angry Birds",
            descricao = "Quero criar um fan-game rpg de Angry Birds...",
            iconeResId = R.drawable.lamp_icon,
            atualizadoEm = "2026-11-28T15:10:00Z"
        ),
        AnotacaoEstudanteItem(
            id = "anot_3",
            titulo = "Jogo Angry Birds",
            descricao = "Quero criar um fan-game rpg de Angry Birds...",
            iconeResId = R.drawable.lamp_icon,
            atualizadoEm = "2026-11-27T11:45:00Z"
        )
    )
}