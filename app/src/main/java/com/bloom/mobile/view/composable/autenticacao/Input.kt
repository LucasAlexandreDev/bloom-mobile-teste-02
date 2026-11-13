
/*
    Arquivo: Input.kt
    Autor: Lucas Alexandre da Silva
    Descrição: Componentes reutilizáveis de entrada de dados do Bloom.
*/

package com.bloom.mobile.view.composable.autenticacao

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.bloom.mobile.R


/* =========================================================
   INPUT BASE
   - Estrutura principal dos campos.
   - Recebe texto, ícone, placeholder e configurações.
   - Pode exibir uma borda vermelha em caso de erro.
   ========================================================= */

object InputBase {

    @Composable
    fun Campo(
        valor: String,
        onValorChange: (String) -> Unit,
        placeholder: String,
        icone: Int,
        modifier: Modifier = Modifier,
        isError: Boolean = false,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        trailingContent: (@Composable () -> Unit)? = null
    ) {

        /* CONFIGURAÇÃO DA BORDA */

        val corBorda = if (isError) {
            Color(0xFFFF5252)
        } else {
            Color.White.copy(alpha = 0.22f)
        }

        /* ESTRUTURA DO INPUT */

        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(CircleShape)

                /* FUNDO DEGRADÊ */

                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xAA526348),
                            Color(0xAA374432)
                        )
                    )
                )

                /* BORDA */

                .border(
                    width = if (isError) 1.5.dp else 1.dp,
                    color = corBorda,
                    shape = CircleShape
                )

                .padding(horizontal = 18.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            /* ÍCONE PRINCIPAL */

            Image(
                painter = painterResource(id = icone),
                contentDescription = null,
                modifier = Modifier.size(23.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            /* CAMPO DE TEXTO */

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {

                /* PLACEHOLDER */

                if (valor.isEmpty()) {

                    androidx.compose.material3.Text(
                        text = placeholder,
                        color = Color(0xFFD1DCC6),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                /* DIGITAÇÃO */

                BasicTextField(
                    value = valor,
                    onValueChange = onValorChange,
                    modifier = Modifier.fillMaxWidth(),

                    textStyle = TextStyle(
                        color = Color(0xFFFFF6DF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),

                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    visualTransformation = visualTransformation,

                    cursorBrush = SolidColor(Color.White)
                )
            }

            /* ÍCONE ADICIONAL */

            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}


/* =========================================================
   INPUT DE E-MAIL
   - Utiliza o InputBase.
   - Configura o teclado para endereço de e-mail.
   ========================================================= */

@Composable
fun InputEmail(
    valor: String,
    onValorChange: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {

    InputBase.Campo(
        valor = valor,
        onValorChange = onValorChange,
        placeholder = "E-mail",
        icone = R.drawable.input_email,

        isError = isError,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email
        ),

        modifier = modifier
    )
}


/* =========================================================
   INPUT DE SENHA
   - Utiliza o InputBase.
   - Permite esconder e mostrar a senha.
   - Altera o ícone do olho conforme a visualização.
   ========================================================= */


@Composable
fun InputSenha(
    valor: String,
    onValorChange: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier,
    placeholder: String = "Senha"
) {

    /* CONTROLA A VISUALIZAÇÃO DA SENHA */

    var mostrarSenha by remember {
        mutableStateOf(false)
    }

    InputBase.Campo(
        valor = valor,

        onValorChange = onValorChange,

        placeholder = placeholder,

        icone = R.drawable.input_senha,

        isError = isError,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),

        /* ESCONDE OU EXIBE A SENHA */

        visualTransformation = if (mostrarSenha) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },

        /* BOTÃO DO OLHO */

        trailingContent = {

            Image(
                painter = painterResource(
                    id = if (mostrarSenha) {
                        R.drawable.input_olho
                    } else {
                        R.drawable.input_olho_fechado
                    }
                ),

                contentDescription = if (mostrarSenha) {
                    "Esconder senha"
                } else {
                    "Mostrar senha"
                },

                modifier = Modifier
                    .size(25.dp)
                    .clickable {
                        mostrarSenha = !mostrarSenha
                    }
            )
        },

        modifier = modifier
    )
}



/* =========================================================
   INPUT NOME COMPLETO
   - Recebe o nome completo do estudante.
   - Utiliza o teclado de texto.
   - Permite identificar campos inválidos.
   ========================================================= */

/* =========================================================
   INPUT NOME COMPLETO
   - Recebe o nome completo do estudante.
   - Utiliza ícone personalizado do Bloom.
   - Capitaliza automaticamente as palavras.
   ========================================================= */

@Composable
fun InputNomeCompleto(
    valor: String,
    onValorChange: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {

    InputBase.Campo(
        valor = valor,

        onValorChange = onValorChange,

        placeholder = "Nome completo",

        icone = R.drawable.input_person,

        isError = isError,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),

        modifier = modifier
    )
}

/* =========================================================
   INPUT TELEFONE
   - Recebe o telefone do estudante.
   - Formata o número automaticamente.
   - Aceita telefones com 10 ou 11 dígitos.
   ========================================================= */

/* =========================================================
   INPUT TELEFONE
   - Recebe o telefone do estudante.
   - Utiliza ícone personalizado do Bloom.
   - Formata o número automaticamente.
   - Aceita 10 ou 11 dígitos.
   ========================================================= */

@Composable
fun InputTelefone(
    valor: String,
    onValorChange: (String) -> Unit,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {

    InputBase.Campo(
        valor = valor,

        onValorChange = { novoValor ->

            /* MANTÉM SOMENTE OS NÚMEROS */

            val numeros = novoValor
                .filter { it.isDigit() }
                .take(11)


            /* FORMATA O TELEFONE */

            val telefoneFormatado = when {

                numeros.isEmpty() -> ""

                numeros.length <= 2 -> {
                    "($numeros"
                }

                numeros.length <= 7 -> {
                    "(${numeros.take(2)}) ${numeros.drop(2)}"
                }

                else -> {
                    "(${numeros.take(2)}) " +
                            "${numeros.drop(2).take(5)}-" +
                            numeros.drop(7)
                }
            }

            onValorChange(telefoneFormatado)
        },

        placeholder = "(99) 99999-9999",

        icone = R.drawable.input_phone,

        isError = isError,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next
        ),

        modifier = modifier
    )
}

@Composable
fun InputConfirmarSenha(
    valor: String,
    onValorChange: (String) -> Unit,
    isError: Boolean = false
) {

    InputSenha(
        valor = valor,

        onValorChange = onValorChange,

        isError = isError,

        placeholder = "Confirmar senha"
    )
}
