/*
    Arquivo: CardAnotacoesRecentes.kt
    Autor: Lucas Alexandre da Silva
    Data: 29/11/2026
    Descrição: Componente independente para exibição das Anotações Recentes na tela
               Organizar, utilizando LiquidGlassSurface estrutural, BloomIconMedal,
               ilustração floral decorativa alinhada à direita e botão "Nova anotação +".
*/

package com.bloom.mobile.view.composable.organizacao

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bloom.mobile.R
import com.bloom.mobile.model.organizacao.AnotacaoEstudanteItem
import com.bloom.mobile.view.composable.common.BloomIconMedal
import com.bloom.mobile.view.composable.glass.LiquidGlassSurface

@Composable
fun CardAnotacoesRecentes(
    anotacoes: List<AnotacaoEstudanteItem>,
    @DrawableRes iconeCabecalhoResId: Int = R.drawable.paper,
    @DrawableRes florDecorativaResId: Int = R.drawable.folha_button_return,
    onAnotacaoClick: (AnotacaoEstudanteItem) -> Unit = {},
    onNovaAnotacaoClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val ButtonDarkGreen = Color(0xFF364E32)
    val CardShape = RoundedCornerShape(30.dp)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(CardShape),
        cornerRadius = 30.dp,
        isInteractive = false,
        showShadow = true
    ) {
        CompositionLocalProvider(LocalContentColor provides DeepForestGreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cabeçalho: Medalhão + "Anotações recentes"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BloomIconMedal(
                        iconResId = iconeCabecalhoResId,
                        contentDescription = "Anotações recentes",
                        outerSize = 36.dp,
                        innerSize = 27.dp,
                        iconSize = 14.dp,
                        iconTint = Color.White
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Anotações recentes",
                        color = DeepForestGreen,
                        style = TextStyle(
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.graphicsLayer()
                    )
                }

                // Lista de cards das anotações recentes
                anotacoes.forEach { anotacao ->
                    ItemAnotacaoRecenteCard(
                        anotacao = anotacao,
                        florDecorativaResId = florDecorativaResId,
                        onClick = { onAnotacaoClick(anotacao) }
                    )
                }

                // Botão inferior "Nova anotação +" (sem ação ativa por enquanto)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(ButtonDarkGreen)
                        .clickable { onNovaAnotacaoClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Nova anotação",
                            color = Color.White,
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+",
                            color = Color.White,
                            style = TextStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 21.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemAnotacaoRecenteCard(
    anotacao: AnotacaoEstudanteItem,
    @DrawableRes florDecorativaResId: Int,
    onClick: () -> Unit
) {
    val DeepForestGreen = Color(0xFF2C4830)
    val MediumForestGreen = Color(0xFF43593E)
    val ItemShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(ItemShape)
            .background(Color.White.copy(alpha = 0.44f))
            .border(1.1.dp, Color.White.copy(alpha = 0.72f), ItemShape)
            .clickable { onClick() }
    ) {
        // Ilustração floral decorativa alinhada no canto inferior direito
        Image(
            painter = painterResource(id = florDecorativaResId),
            contentDescription = null,
            alignment = Alignment.BottomEnd,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxHeight()
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Quadrado arredondado translúcido com o medalhão de ícone dentro
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.50f))
                    .border(1.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                BloomIconMedal(
                    iconResId = anotacao.iconeResId,
                    contentDescription = anotacao.titulo,
                    outerSize = 36.dp,
                    innerSize = 27.dp,
                    iconSize = 15.dp,
                    iconTint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = anotacao.titulo,
                    color = DeepForestGreen,
                    style = TextStyle(
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = anotacao.descricao,
                    color = MediumForestGreen,
                    style = TextStyle(
                        color = MediumForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "›",
                color = DeepForestGreen,
                style = TextStyle(
                    color = DeepForestGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            )
        }
    }
}