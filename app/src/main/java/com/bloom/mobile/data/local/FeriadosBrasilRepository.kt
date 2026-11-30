/*
    Arquivo: FeriadosBrasilRepository.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Repositório de feriados nacionais (fixos e móveis via algoritmo de Páscoa)
               e datas comemorativas do Brasil para exibição no calendário da Home.
*/

package com.bloom.mobile.data.local

import java.time.LocalDate
import java.time.Month

data class DataComemorativaBrasil(
    val data: LocalDate,
    val titulo: String,
    val ehFeriadoNacional: Boolean
)

object FeriadosBrasilRepository {

    private val cachePorAno = mutableMapOf<Int, Map<LocalDate, DataComemorativaBrasil>>()

    fun obterDatasDoAno(ano: Int): Map<LocalDate, DataComemorativaBrasil> {
        return cachePorAno.getOrPut(ano) {
            val mapa = LinkedHashMap<LocalDate, DataComemorativaBrasil>()

            fun adicionar(mes: Month, dia: Int, titulo: String, feriado: Boolean) {
                val data = LocalDate.of(ano, mes, dia)
                mapa[data] = DataComemorativaBrasil(data, titulo, feriado)
            }

            fun adicionarData(data: LocalDate, titulo: String, feriado: Boolean) {
                mapa[data] = DataComemorativaBrasil(data, titulo, feriado)
            }

            // Feriados Nacionais Fixos
            adicionar(Month.JANUARY, 1, "Confraternização Universal", true)
            adicionar(Month.APRIL, 21, "Tiradentes", true)
            adicionar(Month.MAY, 1, "Dia do Trabalhador", true)
            adicionar(Month.SEPTEMBER, 7, "Independência do Brasil", true)
            adicionar(Month.OCTOBER, 12, "Nossa Senhora Aparecida", true)
            adicionar(Month.NOVEMBER, 2, "Finados", true)
            adicionar(Month.NOVEMBER, 15, "Proclamação da República", true)
            adicionar(Month.NOVEMBER, 20, "Dia Nacional de Zumbi e da Consciência Negra", true)
            adicionar(Month.DECEMBER, 25, "Natal", true)

            // Feriados Móveis (calculados pela Páscoa)
            val pascoa = calcularDomingoPascoa(ano)
            adicionarData(pascoa.minusDays(48), "Segunda-feira de Carnaval", false)
            adicionarData(pascoa.minusDays(47), "Carnaval", true)
            adicionarData(pascoa.minusDays(46), "Quarta-feira de Cinzas", false)
            adicionarData(pascoa.minusDays(2), "Sexta-feira Santa", true)
            adicionarData(pascoa, "Domingo de Páscoa", true)
            adicionarData(pascoa.plusDays(60), "Corpus Christi", true)

            // Datas Comemorativas Relevantes
            adicionar(Month.MARCH, 8, "Dia Internacional da Mulher", false)
            adicionar(Month.APRIL, 19, "Dia dos Povos Indígenas", false)
            adicionar(Month.APRIL, 22, "Descobrimento do Brasil", false)
            adicionar(Month.JUNE, 5, "Dia Mundial do Meio Ambiente", false)
            adicionar(Month.JUNE, 12, "Dia dos Namorados", false)
            adicionar(Month.JUNE, 24, "Dia de São João", false)
            adicionar(Month.AUGUST, 11, "Dia do Estudante", false)
            adicionar(Month.SEPTEMBER, 10, "Dia Mundial de Prevenção ao Suicídio", false)
            adicionar(Month.OCTOBER, 10, "Dia Mundial da Saúde Mental", false)
            adicionar(Month.OCTOBER, 15, "Dia do Professor", false)
            adicionar(Month.OCTOBER, 31, "Dia das Bruxas (Halloween)", false)
            adicionar(Month.DECEMBER, 24, "Véspera de Natal", false)
            adicionar(Month.DECEMBER, 31, "Véspera de Ano Novo", false)

            mapa
        }
    }

    fun obterDataComemorativa(data: LocalDate): DataComemorativaBrasil? {
        return obterDatasDoAno(data.year)[data]
    }

    private fun calcularDomingoPascoa(ano: Int): LocalDate {
        val a = ano % 19
        val b = ano / 100
        val c = ano % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val mes = (h + l - 7 * m + 114) / 31
        val dia = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(ano, mes, dia)
    }
}