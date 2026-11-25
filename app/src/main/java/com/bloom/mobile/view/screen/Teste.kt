package com.bloom.mobile.view.screen

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bloom.mobile.R
import com.bloom.mobile.view.composable.glass.ProvideLiquidBackdrop
import com.bloom.mobile.view.composable.home.Header
import com.bloom.mobile.view.composable.poupap.home.AcessoRapido

@Composable
fun TesteScreen(
    @DrawableRes backdropResId: Int = R.drawable.background_start_screen,
    @DrawableRes avatarResId: Int = R.drawable.perfil,
    @DrawableRes pomodoroImageResId: Int = R.drawable.pomoro,
    @DrawableRes diarioImageResId: Int = R.drawable.diario,
    @DrawableRes tarefasImageResId: Int = R.drawable.tarefas,
    @DrawableRes musicaImageResId: Int = R.drawable.musica,
    @DrawableRes ideiasImageResId: Int = R.drawable.ideias,
    @DrawableRes mascoteImageResId: Int = R.drawable.mascote
) {
    val context = LocalContext.current
    var isQuickAccessOpen by remember { mutableStateOf(false) }

    ProvideLiquidBackdrop(backdropResId = backdropResId) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Imagem de fundo da tela
            Image(
                painter = painterResource(id = backdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Cabeçalho fixo no topo
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                Header(
                    avatarResId = avatarResId,
                    isQuickAccessOpen = isQuickAccessOpen,
                    onToggleQuickAccess = { isQuickAccessOpen = !isQuickAccessOpen },
                    onProfileClick = {
                        Toast.makeText(context, "Perfil clicado", Toast.LENGTH_SHORT).show()
                    },
                    onSosClick = {
                        Toast.makeText(context, "SOS acionado", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Aba animada de Acessos Rápidos alinhada ao centro do Header
            AcessoRapido(
                visible = isQuickAccessOpen,
                onDismiss = { isQuickAccessOpen = false },
                onItemClick = { item ->
                    isQuickAccessOpen = false
                    Toast.makeText(context, "Abrindo: ${item.label}", Toast.LENGTH_SHORT).show()
                },
                pomodoroImageResId = pomodoroImageResId,
                diarioImageResId = diarioImageResId,
                tarefasImageResId = tarefasImageResId,
                musicaImageResId = musicaImageResId,
                ideiasImageResId = ideiasImageResId,
                mascoteImageResId = mascoteImageResId,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 56.dp)
            )
        }
    }
}