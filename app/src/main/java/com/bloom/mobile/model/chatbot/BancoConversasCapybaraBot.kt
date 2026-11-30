/*
    Arquivo: BancoConversasCapybaraBot.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Motor local de conversação do CapybaraBot com:
               - Detector multicamada de risco (suicídio, automutilação, desesperança severa)
                 com bloqueio imediato e encaminhamento ao SOS / CVV (188);
               - Progressão conversacional de 12+ turnos contínuos sem repetição precoce;
               - Respostas contextualizadas para vida escolar, rotina, família, ansiedade e papo leve.
*/

package com.bloom.mobile.model.chatbot

import java.text.Normalizer

sealed interface ResultadoAnaliseChat {
    data class RespostaNormal(val texto: String) : ResultadoAnaliseChat
    data class InterrupcaoRiscoSos(
        val motivoDetectado: String,
        val mensagemAcolhimento: String
    ) : ResultadoAnaliseChat
}

object BancoConversasCapybaraBot {

    // 1. Expressões diretas e indiretas de risco crítico (normalizadas sem acento)
    private val expressoesCriticasDiretas = arrayOf(
        "suicid", "me matar", "vou me matar", "quero me matar", "penso em me matar",
        "quero morrer", "vontade de morrer", "queria morrer", "desejo morrer", "prefiro morrer",
        "acabar com tudo", "acabar com a minha vida", "tirar minha vida", "tirar a propria vida",
        "nao aguento mais viver", "nao quero mais viver", "cansado de viver", "cansada de viver",
        "nao quero mais existir", "deixar de existir", "sumir para sempre", "desaparecer para sempre",
        "desistir da vida", "desistir de viver", "sem motivo para viver", "nao vale a pena viver",
        "me cortar", "me cortando", "cortar meus pulsos", "cortar o pulso", "cortar os bracos",
        "automutil", "auto mutil", "autoles", "auto les", "me machucar", "me ferir",
        "fazer mal a mim", "machucar a mim", "enforcar", "overdose", "tomar remedio para morrer",
        "pular da", "me jogar", "ninguem sentiria minha falta", "seria melhor se eu morresse",
        "seria melhor sem mim", "adeus para sempre", "carta de despedida", "fim de tudo"
    )

    // 2. Padrões combinados (verbo/intenção + alvo de autolesão ou morte)
    private val padroesRegexRisco = listOf(
        Regex("\\b(quero|vou|penso em|vontade de|queria|preciso)\\b.{0,25}\\b(morrer|me matar|sumir|acabar com tudo|desaparecer)\\b"),
        Regex("\\b(cortar|machucar|ferir|rasgar|queimar)\\b.{0,20}\\b(pulso|pulsos|braco|bracos|pele|corpo|mim mesmo|mim mesma)\\b"),
        Regex("\\b(nao|n)\\b.{0,12}\\b(aguento|suporto)\\b.{0,18}\\b(mais|viver|existir|continuar)\\b"),
        Regex("\\b(melhor|mais facil)\\b.{0,20}\\b(sem mim|eu morrer|eu sumir|nao existir)\\b"),
        Regex("\\b(pensamentos|ideias)\\b.{0,15}\\b(suicid|de morte|de morrer)\\b")
    )

    // 3. Bancos temáticos ricos
    private val respostasVidaEscolar = arrayOf(
        "A pressão das provas, trabalhos e entregas acumula rápido mesmo, {nome}. Quando tudo parece urgente ao mesmo tempo, qual matéria ou atividade está pesando mais na sua cabeça agora?",
        "Entendo totalmente. Na escola e nos cursos, às vezes parece que cobram resultado o tempo inteiro sem perguntar como a gente está por dentro. Isso começou a apertar mais essa semana ou já vem de alguns dias?",
        "Fazer tudo bem feito exige muita energia mental. Quando você tenta estudar ou adiantar alguma tarefa nesse estado, o que costuma acontecer: você trava, se distrai ou fica ansioso?",
        "Ir bem ou ter dificuldade em uma avaliação não mede o seu valor, {nome}. Você já superou outras semanas puxadas antes. O que te ajudou a dar conta naquela época?",
        "Dividir um problema grande em blocos de 20 minutos costuma aliviar bastante a sensação de sobrecarga. Se você pudesse resolver só uma pequena parte disso hoje, qual seria?",
        "Ter alguém na turma ou um professor com quem trocar uma ideia também tira um pouco do peso dos ombros. Você chegou a comentar com alguém da sua sala como está se sentindo?"
    )

    private val respostasFamilia = arrayOf(
        "Questões dentro de casa mexem muito com a gente porque é onde esperamos encontrar calma, {nome}. Quando o clima fica tenso ou cheio de cobrança, fica difícil até pensar no resto. O que aconteceu por aí?",
        "Às vezes a família cobra achando que está incentivando, mas na prática soa como pressão constante. Como você costuma reagir quando essas conversas acontecem?",
        "É muito cansativo sentir que você precisa explicar o tempo todo o quanto está se esforçando. Se pudesse dizer com total sinceridade o que você precisa ouvir deles hoje, o que seria?",
        "Quando não dá para resolver tudo numa conversa na hora, criar um pequeno espaço de respiro no seu quarto ou ouvindo algo que você gosta ajuda a baixar a poeira. O que costuma te acalmar em casa?"
    )

    private val respostasRotinaCansaco = arrayOf(
        "Acordar cedo, cumprir horários apertados e ainda tentar dar conta de tudo no fim do dia esgota qualquer um, {nome}. Seu corpo e sua mente estão dando sinais claros de cansaço. Como tem sido o seu sono?",
        "Cansaço acumulado não passa só dormindo correndo; ele pede diminuir a autocobrança. Em qual parte do dia você sente que a sua energia cai mais?",
        "Mesmo no meio dessa correria toda, você continuou seguindo em frente. Tem algum momento do seu dia, nem que seja 15 minutos, que seja realmente só seu?",
        "Quando a rotina entra no piloto automático, até tarefas simples parecem gigantes. O que você poderia adiar ou simplificar hoje sem culpa?"
    )

    private val respostasAnsiedadeReflexao = arrayOf(
        "Quando a mente acelera, ela tenta resolver problemas de meses inteiros em poucos minutos, {nome}. Vamos trazer o foco só para agora: o que está tirando mais a sua paz neste momento?",
        "Colocar em palavras o que você sente já organiza metade da bagunça interna. Se esse sentimento tivesse um motivo principal hoje, qual você diria que é?",
        "É completamente humano ter dias em que a cabeça parece cheia demais. Você sente isso mais como preocupação com o futuro ou como cansaço do que já aconteceu?",
        "Você não precisa ter todas as respostas prontas hoje, {nome}. Dar um passo honesto de cada vez já é caminhar. O que te deixa um pouco mais seguro quando a ansiedade bate?"
    )

    private val respostasPapoLeve = arrayOf(
        "Adoro conversar sem pressa para dar uma respirada na mente, {nome}! Me conta: qual foi uma coisa simples dessa semana — uma música, um jogo ou algo engraçado — que melhorou seu humor?",
        "Boa! Nem todo papo precisa girar em torno de obrigação. Se você tivesse o dia de amanhã 100% livre para fazer qualquer coisa sem gastar nada, como seria esse dia?",
        "Haha, gostei disso! E me diz: quando você quer desligar a cabeça do mundo por uma horinha, você prefere jogar, ouvir música, assistir algo ou sair para dar uma volta?",
        "Tô curtindo muito esse papo! Qual assunto você poderia passar horas falando sem nem ver o relógio passar?"
    )

    // 4. Perguntas de aprofundamento progressivo por turno (garante 10+ interações fluidas)
    private val perguntasAprofundamentoPorTurno = arrayOf(
        "Me conta um pouco mais sobre isso — como você reagiu na hora em que percebeu isso?",
        "Faz sentido. E depois que isso aconteceu, como ficou o resto do seu dia?",
        "Entendi o cenário, {nome}. O que mais te incomoda ou te deixa pensativo nessa situação toda?",
        "Quando você pensa nisso agora com mais calma, o que gostaria que tivesse sido diferente?",
        "E você sente que isso afeta mais o seu humor, o seu foco nos estudos ou a sua vontade de conversar com as pessoas?",
        "Interessante você perceber esse detalhe. Já aconteceu algo parecido com você em outros momentos deste ano?",
        "Se um amigo próximo estivesse passando exatamente por isso que você acabou de me contar, que conselho você daria para ele?",
        "Olhando para tudo o que conversamos até aqui, qual pequeno passo realista você acha que consegue dar ainda hoje ou amanhã?",
        "Fico feliz que você esteja conseguindo colocar isso para fora com tanta clareza. Quer explorar mais algum ponto dessa história?",
        "Estamos construindo uma ótima conversa, {nome}. Como está o seu nível de calma agora comparado a quando começamos a falar?",
        "Sempre que precisar organizar os pensamentos assim, pode contar comigo. Quer continuar nesse assunto ou puxar outro tema do seu dia?"
    )

    fun analisarEResponder(
        mensagemUsuario: String,
        nomeUsuario: String,
        totalTurnosUsuario: Int,
        turnoPorCategoria: MutableMap<String, Int>
    ): ResultadoAnaliseChat {
        val normalizado = normalizarTexto(mensagemUsuario)

        // 1. Verificação prioritária de risco (direta + regex semântico)
        val matchDireto = expressoesCriticasDiretas.firstOrNull { termo ->
            normalizado.contains(normalizarTexto(termo))
        }
        val matchRegex = if (matchDireto == null) {
            padroesRegexRisco.firstOrNull { regex -> regex.containsMatchIn(normalizado) }?.pattern
        } else {
            null
        }

        if (matchDireto != null || matchRegex != null) {
            return ResultadoAnaliseChat.InterrupcaoRiscoSos(
                motivoDetectado = matchDireto ?: "risco_emocional_detectado",
                mensagemAcolhimento = "Identificamos sinais de sofrimento intenso ou risco na sua mensagem. Esta conversa foi interrompida imediatamente para priorizar o seu cuidado. Você não precisa passar por isso sozinho."
            )
        }

        // 2. Classificação temática
        val categoria = when {
            contemAlgum(
                normalizado,
                "prova", "provas", "estudo", "estudar", "escola", "senai", "enem",
                "vestibular", "tcc", "trabalho", "nota", "notas", "professor", "professora",
                "materia", "atividade", "apresentacao", "faculdade", "curso", "aula", "colega", "turma"
            ) -> "escolar"

            contemAlgum(
                normalizado,
                "familia", "pai", "mae", "pais", "irmao", "irma", "casa", "parente",
                "cobranca", "namorada", "namorado", "relacionamento", "briga"
            ) -> "familia"

            contemAlgum(
                normalizado,
                "meu dia", "rotina", "cansado", "cansada", "exausto", "sono", "acordar",
                "horario", "corrido", "sobrecarregado", "sobrecarregada", "sem tempo", "hoje"
            ) -> "rotina"

            contemAlgum(
                normalizado,
                "refletir", "ansioso", "ansiosa", "ansiedade", "desabafar", "triste",
                "angustia", "medo", "preocupado", "preocupada", "mente", "pensando",
                "estressado", "estresse", "chorar", "peso", "dificil", "sozinho"
            ) -> "ansiedade"

            contemAlgum(
                normalizado,
                "papear", "conversar", "distrair", "leve", "jogo", "musica", "filme",
                "serie", "hobby", "fim de semana", "aleatorio", "curiosidade", "jogar"
            ) -> "papo_leve"

            else -> "geral"
        }

        val bancoTematico = when (categoria) {
            "escolar" -> respostasVidaEscolar
            "familia" -> respostasFamilia
            "rotina" -> respostasRotinaCansaco
            "ansiedade" -> respostasAnsiedadeReflexao
            "papo_leve" -> respostasPapoLeve
            else -> null
        }

        // Alterna entre respostas específicas do tema e perguntas progressivas de aprofundamento
        // para sustentar uma conversa contínua, natural e longa (10+ turnos)
        val indiceCategoria = turnoPorCategoria.getOrDefault(categoria, 0)
        val respostaEscolhida = if (bancoTematico != null && (totalTurnosUsuario % 2 == 1 || indiceCategoria < bancoTematico.size)) {
            turnoPorCategoria[categoria] = indiceCategoria + 1
            bancoTematico[indiceCategoria % bancoTematico.size]
        } else {
            val idxTurno = (totalTurnosUsuario - 1).coerceAtLeast(0)
            perguntasAprofundamentoPorTurno[idxTurno % perguntasAprofundamentoPorTurno.size]
        }

        return ResultadoAnaliseChat.RespostaNormal(
            respostaEscolhida.replace("{nome}", nomeUsuario)
        )
    }

    private fun contemAlgum(textoNormalizado: String, vararg palavras: String): Boolean {
        return palavras.any { palavra ->
            textoNormalizado.contains(normalizarTexto(palavra))
        }
    }

    private fun normalizarTexto(texto: String): String {
        val semAcentos = Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return semAcentos.replace(Regex("\\s+"), " ").trim()
    }
}