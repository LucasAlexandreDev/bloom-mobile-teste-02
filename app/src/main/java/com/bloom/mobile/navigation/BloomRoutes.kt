
/*
    Arquivo: BloomRoutes.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Identificadores únicos das rotas de navegação do Bloom

 */
package com.bloom.mobile.navigation

object BloomRoutes {

        // Tela de abertura da aplicação
        const val SPLASH = "splash"

        // Telas de autenticação
        const val START = "start"
        const val LOGIN = "login"
        const val CADASTRO = "cadastro"

        const val RECUPERAR_SENHA1 = "recuperar_senha1"

        const val RECUPERAR_SENHA2 = "recuperar_senha2"

        const val RECUPERAR_SENHA3 = "recuperar_senha3"

        const val HOME = "home"

        const val CHATBOT = "chatbot"

        const val DENUNCIA = "denuncia"
        const val HISTORICO_DENUNCIAS = "historico_denuncias"

        const val DETALHES_DENUNCIA = "detalhes_denuncia/{denunciaId}"
        fun detalhesDenuncia(denunciaId: Int): String = "detalhes_denuncia/$denunciaId"

        const val CHAT_DENUNCIA = "chat_denuncia/{denunciaId}"
        fun chatDenuncia(denunciaId: Int): String = "chat_denuncia/$denunciaId"




}
