package com.altiplanogo.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.theme.AltiplanoGoTheme
import kotlinx.coroutines.launch

private data class PaginaOnboarding(
    @DrawableRes val imagen: Int,
    @StringRes val titulo: Int,
    @StringRes val texto: Int
)

// Cuando tengas las fotos reales (foto_onboarding_1.webp...), cambia aquí R.drawable.placeholder_atractivo.
private val paginas = listOf(
    PaginaOnboarding(R.drawable.placeholder_atractivo, R.string.onb_titulo_1, R.string.onb_texto_1),
    PaginaOnboarding(R.drawable.placeholder_atractivo, R.string.onb_titulo_2, R.string.onb_texto_2),
    PaginaOnboarding(R.drawable.placeholder_atractivo, R.string.onb_titulo_3, R.string.onb_texto_3)
)

/** Pantalla 02 de Stitch: 3 pasos que se deslizan, con puntos y botón Continuar / Empezar. */
@Composable
fun OnboardingScreen(
    onEmpezar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado = rememberPagerState(pageCount = { paginas.size })
    val scope = rememberCoroutineScope()
    val esUltima = estado.currentPage == paginas.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.fillMaxSize()) {
            HorizontalPager(state = estado, modifier = Modifier.weight(1f)) { indice ->
                PaginaContenido(paginas[indice])
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(paginas.size) { i ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (i == estado.currentPage) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == estado.currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
            BotonDorado(
                texto = stringResource(if (esUltima) R.string.onb_empezar else R.string.onb_continuar),
                onClick = {
                    if (esUltima) onEmpezar()
                    else scope.launch { estado.animateScrollToPage(estado.currentPage + 1) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .navigationBarsPadding()
            )
        }
        if (!esUltima) {
            TextButton(
                onClick = onEmpezar,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(8.dp)
            ) {
                Text(stringResource(R.string.onb_omitir), color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun PaginaContenido(pagina: PaginaOnboarding) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            Image(
                painter = painterResource(pagina.imagen),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Degradado para que la foto se funda con el fondo oscuro
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, MaterialTheme.colorScheme.background)
                        )
                    )
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(pagina.titulo),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(pagina.texto),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun OnboardingScreenPreview() {
    AltiplanoGoTheme { OnboardingScreen(onEmpezar = {}) }
}
