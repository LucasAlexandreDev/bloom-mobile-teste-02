/*
    Arquivo: LoginScreen.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Tela de login do Bloom
 */
package com.bloom.mobile.view.screen

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.autenticacao.BloomButton
import com.bloom.mobile.view.composable.autenticacao.Input

@Composable
fun LoginScreen(
    onLoginClick: (email: String, senha: String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Textos digitados. rememberSaveable mantém os valores se a tela for recriada
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {

        // Imagem de fundo: ocupa a tela toda, cortando o excesso se necessário
        Image(
            painter = painterResource(id = R.drawable.background_login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Conteúdo por cima do fundo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Logo menor, alinhada à esquerda. O offset puxa a logo um pouco
            Image(
                painter = painterResource(id = R.drawable.logo_bloom),
                contentDescription = "Logo do Bloom",
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.Start)
                    .offset(x = (-24).dp)
            )

            // Espaço entre a logo e o título (deixa o urso do fundo aparecer)
            Spacer(modifier = Modifier.height(110.dp))

            // Título
            Text(
                text = "Bem-vindo de volta!",
                style = MaterialTheme.typography.titleLarge,
                color = colorResource(R.color.login_title),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtítulo com a folhinha (a imagem da folha é pintada com a cor do subtítulo)
            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(
                    text = "Que bom ter você aqui no Bloom",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.login_subtitle)
                )

                Spacer(modifier = Modifier.size(6.dp))

                Image(
                    painter = painterResource(id = R.drawable.folha_login),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(colorResource(R.color.login_subtitle))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Campos prontos do objeto Input: cada um já vem montado
            Input.Email(
                value = email,
                onValueChange = { email = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Input.Senha(
                value = senha,
                onValueChange = { senha = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Link "Esqueceu sua senha?" alinhado à direita e sublinhado.
            Text(
                text = "Esqueceu sua senha?",
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(onClick = onForgotPasswordClick),
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.login_link),
                textDecoration = TextDecoration.Underline
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Botão "Entrar": envia o e-mail e a senha digitados
            BloomButton(
                texto = "Entrar",
                onClick = { onLoginClick(email, senha) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botões redondos do Google e do Facebook, lado a lado
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                SocialButton(
                    icone = R.drawable.login_google,
                    descricao = "Entrar com Google",
                    onClick = onGoogleClick
                )
                SocialButton(
                    icone = R.drawable.login_facebook,
                    descricao = "Entrar com Facebook",
                    onClick = onFacebookClick
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            CreateAccountButton(
                texto = "Criar uma conta",
                onClick = onCreateAccountClick,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SocialButton(
    @DrawableRes icone: Int,
    descricao: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(colorResource(R.color.input_background), CircleShape)
            .border(1.dp, colorResource(R.color.input_border), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = icone),
            contentDescription = descricao,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun CreateAccountButton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .height(56.dp)
            .clip(formato)
            .border(1.dp, colorResource(R.color.button_text), formato)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Espaço do mesmo tamanho da seta, para o texto ficar centralizado
        Spacer(modifier = Modifier.size(24.dp))

        Text(
            text = texto,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = colorResource(R.color.button_text),
            textAlign = TextAlign.Center
        )

        Image(
            painter = painterResource(id = R.drawable.button_start_seta),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
    }
}
