package com.bloom.mobile.data.local

import android.content.Context
import com.bloom.mobile.model.FuncionalidadeBloom
import com.bloom.mobile.model.UltimaSessao

class UltimaSessaoStorage(context: Context) {

    private val prefs = context.getSharedPreferences("bloom_ultima_sessao", Context.MODE_PRIVATE)

    fun salvarUltimaSessao(sessao: UltimaSessao) {
        prefs.edit()
            .putString("funcionalidade_id", sessao.funcionalidade.id)
            .putString("detalhe", sessao.detalheSessao)
            .putString("tempo", sessao.tempoRestante)
            .apply()
    }

    fun obterUltimaSessao(): UltimaSessao {
        val funcionalidade = FuncionalidadeBloom.fromId(prefs.getString("funcionalidade_id", null))
        val detalhe = prefs.getString("detalhe", "Ciclo 4 de 5") ?: "Ciclo 4 de 5"
        val tempo = prefs.getString("tempo", "18 min restantes") ?: "18 min restantes"

        return UltimaSessao(
            funcionalidade = funcionalidade,
            detalheSessao = detalhe,
            tempoRestante = tempo
        )
    }
}