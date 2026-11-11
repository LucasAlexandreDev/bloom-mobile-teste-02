/*
    Arquivo  : StartScreen.kt
    Autor    : Lucas Alexandre da Silva
    Descrição: Tela inicial da autenticação do Bloom
*/

package com.bloom.mobile.view.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.view.theme.BloomTheme
import kotlinx.coroutines.delay

// Tempo entre uma letra e outra (menor = mais rápido)
private const val TEMPO_POR_LETRA_MS = 90L


@Composable
fun StartScreen(
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // Mensagem da tela inicial
    val mensagem = stringResource(R.string.start_screen_message)

    // ---| Start Screen (elementos) |---

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Imagem de fundo
        Image(
            painter = painterResource(id = R.drawable.background_start_screen),
            contentDescription = "Imagem de fundo da aplicação",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Conteúdo por cima do fundo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Logo + mensagem
            Box(
                contentAlignment = Alignment.TopCenter
            ) {

                // Logo do Bloom
                Image(
                    painter = painterResource(id = R.drawable.logo_bloom),
                    contentDescription = "Logo do Bloom",
                    modifier = Modifier.size(360.dp)
                )

                // Mensagem animada em formato de arco
                TextoAnimado(
                    texto = mensagem,
                    modifier = Modifier.padding(top = 210.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorResource(R.color.start_screen_message),
                    textAlign = TextAlign.Center,
                    alturaArco = 22.dp,
                    inclinacaoMaxima = 8f
                )
            }

            // Espaçamento entre o conteúdo acima e o botão
            Spacer(
                modifier = Modifier.weight(1f)
            )

            // Botão de início
            StartButton(
                texto = "Começar",
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(60.dp)
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )
        }
    }
}


// Função responsável por animar o texto em formato de arco
@Composable
private fun TextoAnimado(
    texto: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = TextAlign.Center,
    tempoPorLetraMs: Long = TEMPO_POR_LETRA_MS,
    alturaArco: Dp = 22.dp,
    inclinacaoMaxima: Float = 8f
) {

    // Verifica se está sendo exibido no Preview
    val previa = LocalInspectionMode.current

    // Guarda a quantidade de caracteres já revelados
    var quantidade by remember(texto) {
        mutableIntStateOf(
            if (previa) texto.length else 0
        )
    }

    // Executa a animação, revelando um caractere por vez
    LaunchedEffect(texto, tempoPorLetraMs) {

        while (quantidade < texto.length) {

            delay(tempoPorLetraMs)
            quantidade++
        }
    }

    // Separa o texto em linhas quando houver quebra de linha
    val linhas = remember(texto) {
        texto.split('\n')
    }

    // Responsável por medir a largura dos caracteres
    val medidorTexto = rememberTextMeasurer()

    // Guarda a posição inicial de cada linha no texto original
    var indiceInicial = 0

    // Organiza as linhas verticalmente
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(alturaArco)
    ) {

        linhas.forEachIndexed { indiceLinha, linha ->

            // Mede a largura individual de cada caractere
            val larguras = remember(linha, style) {

                linha.map { caractere ->

                    medidorTexto.measure(
                        text = AnnotatedString(caractere.toString()),
                        style = style
                    ).size.width.toFloat()
                }
            }

            // Calcula a largura total da linha
            val larguraTotal = larguras.sum()

            // Guarda a largura acumulada dos caracteres
            var larguraAcumulada = 0f

            // Define a intensidade do arco de cada linha
            val fatorArco = if (indiceLinha == 0) {
                1f
            } else {
                0.65f
            }

            // Define a inclinação de cada linha
            val fatorInclinacao = if (indiceLinha == 0) {
                1f
            } else {
                0.25f
            }

            val alturaLinha = alturaArco * fatorArco

            val inclinacaoLinha = inclinacaoMaxima * fatorInclinacao

            // Organiza os caracteres horizontalmente
            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = when (textAlign) {
                    TextAlign.Start -> Arrangement.Start
                    TextAlign.End -> Arrangement.End
                    else -> Arrangement.Center
                },

                verticalAlignment = Alignment.CenterVertically
            ) {

                linha.forEachIndexed { indice, caractere ->

                    // Identifica a posição do caractere no texto completo
                    val indiceAtual = indiceInicial + indice

                    // Recupera a largura real aproximada do caractere
                    val larguraCaractere = larguras[indice]

                    // Calcula o centro real do caractere na linha
                    val centroCaractere =
                        larguraAcumulada + larguraCaractere / 2f

                    // Calcula a posição relativa ao centro da linha
                    val posicao = if (larguraTotal > 0f) {

                        (
                                (centroCaractere - larguraTotal / 2f) /
                                        (larguraTotal / 2f)
                                ).coerceIn(-1f, 1f)

                    } else {
                        0f
                    }

                    // As extremidades ficam mais baixas que o centro
                    val deslocamento =
                        alturaLinha * (posicao * posicao)

                    // Inclina as letras acompanhando o formato do arco
                    val inclinacao =
                        inclinacaoLinha * posicao

                    Text(
                        text = caractere.toString(),

                        modifier = Modifier
                            .offset(y = deslocamento)
                            .rotate(inclinacao),

                        style = style,

                        color = if (indiceAtual < quantidade) {
                            color
                        } else {
                            Color.Transparent
                        }
                    )

                    // Atualiza a largura acumulada
                    larguraAcumulada += larguraCaractere
                }
            }

            // Avança a posição inicial para a próxima linha
            indiceInicial += linha.length

            // Considera o caractere de quebra de linha
            if (indiceLinha < linhas.lastIndex) {
                indiceInicial++
            }
        }
    }
}


// Função responsável por gerar o botão da tela de início
@Composable
private fun StartButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val formato = RoundedCornerShape(50)

    // Degradê na horizontal: da cor 1 (esquerda) para a cor 2 (direita)
    val degrade = Brush.horizontalGradient(

        colors = listOf(
            colorResource(R.color.button_start_screen_1),
            colorResource(R.color.button_start_screen_2)
        )
    )

    // Container do botão
    Row(
        modifier = modifier
            .clip(formato)
            .background(
                brush = degrade,
                shape = formato
            )
            .border(
                1.dp,
                colorResource(R.color.button_border),
                formato
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        // Ícone da folha
        Image(
            painter = painterResource(id = R.drawable.button_start_folha),
            contentDescription = "Ícone da folha",
            modifier = Modifier.size(30.dp)
        )

        // Texto do botão
        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = colorResource(R.color.button_text),
            textAlign = TextAlign.Center,
            fontSize = 25.sp
        )

        // Ícone da seta
        Image(
            painter = painterResource(id = R.drawable.button_start_seta),
            contentDescription = "Ícone da seta",
            modifier = Modifier.size(33.dp)
        )
    }
}

@Composable
private fun StartScreenPreview() {

    BloomTheme {
        StartScreen(
            onStartClick = {}
        )
    }
}
