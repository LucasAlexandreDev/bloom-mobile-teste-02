/*
    Arquivo: Input.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Campos de texto das telas de autenticação
 */

package com.bloom.mobile.view.composable.autenticacao

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R

/**
 * Campos prontos do app. Para criar um novo campo, é só adicionar
 * uma função aqui chamando o InputBase com o ícone, a dica e o teclado certos.
 */
object Input {

    // Campo de e-mail: ícone de envelope e teclado próprio para e-mail.
    @Composable
    fun Email(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        InputBase(
            value = value,
            onValueChange = onValueChange,
            hint = "E-mail",
            iconeInicio = R.drawable.input_email,
            opcoesTeclado = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = modifier
        )
    }

    // Campo de senha: cadeado, texto escondido e olho para mostrar/esconder a senha.
    @Composable
    fun Senha(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        // Guarda se a senha está visível. Fica aqui dentro, pois só este campo usa.
        var senhaVisivel by remember { mutableStateOf(false) }

        InputBase(
            value = value,
            onValueChange = onValueChange,
            hint = "Senha",
            iconeInicio = R.drawable.input_senha,

            // Visível: mostra o texto normal. Escondida: troca as letras por bolinha
            transformacaoVisual = if (senhaVisivel) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            opcoesTeclado = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done // o botão do teclado fecha o teclado
            ),

            // Ícone do olho no final do campo; ao tocar, alterna a visibilidade.
            iconeFim = if (senhaVisivel) R.drawable.input_olho_fechado else R.drawable.input_email,
            descricaoIconeFim = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
            onIconeFimClick = { senhaVisivel = !senhaVisivel },
            modifier = modifier
        )
    }
}
@Composable
private fun InputBase(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    @DrawableRes iconeInicio: Int,
    opcoesTeclado: KeyboardOptions,
    modifier: Modifier = Modifier,
    transformacaoVisual: VisualTransformation = VisualTransformation.None,
    @DrawableRes iconeFim: Int? = null,
    descricaoIconeFim: String? = null,
    onIconeFimClick: (() -> Unit)? = null
) {
    val formato = RoundedCornerShape(28.dp)

    // Estilo do texto digitado (fonte do tema + cor do campo).
    val estiloTexto = MaterialTheme.typography.bodyLarge.copy(
        color = colorResource(R.color.input_text)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(formato)
            .background(colorResource(R.color.input_background), formato)
            .border(1.dp, colorResource(R.color.input_border), formato)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ícone do início (decorativo).
        Image(
            painter = painterResource(id = iconeInicio),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Área do texto: a dica aparece atrás do campo enquanto ele estiver vazio.
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorResource(R.color.input_hint)
                )
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = estiloTexto,
                cursorBrush = SolidColor(colorResource(R.color.input_text)),
                visualTransformation = transformacaoVisual,
                keyboardOptions = opcoesTeclado
            )
        }

        // Ícone do final (só aparece se foi informado, como o olho da senha).
        if (iconeFim != null) {
            Spacer(modifier = Modifier.width(12.dp))

            Image(
                painter = painterResource(id = iconeFim),
                contentDescription = descricaoIconeFim,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onIconeFimClick?.invoke() }
            )
        }
    }
}