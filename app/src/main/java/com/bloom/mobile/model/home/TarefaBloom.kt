/*
    Arquivo: TarefaBloom.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Modelo de domínio das tarefas/compromissos vinculados ao calendário real,
               com suporte a ícone nativo, URI da galeria ou URL vinda da API.
*/

package com.bloom.mobile.model.home

import android.net.Uri
import androidx.annotation.DrawableRes
import com.bloom.mobile.R
import java.time.LocalDate

data class TarefaBloom(
    val id: String,
    val titulo: String,
    val data: LocalDate,
    val atual: Int,
    val meta: Int,
    @DrawableRes val iconeResId: Int = R.drawable.tarefas,
    val iconeUri: Uri? = null,
    val iconeUrl: String? = null,
    val concluida: Boolean = atual >= meta
) {
    val ciclosRestantes: Int
        get() = (meta - atual).coerceAtLeast(0)

    val progresso: Float
        get() = if (meta <= 0) 1f else (atual.toFloat() / meta.toFloat()).coerceIn(0f, 1f)
}