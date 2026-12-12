package com.altiplanogo.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.CampoTexto
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.LogoAlpaca
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Pantalla 09 de Stitch (solo visual): no hay servidor; si los datos son válidos entra a Inicio. */
@Composable
fun LoginScreen(
    onIngresar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LoginContenido(
        estado = estado,
        onModo = viewModel::onModo,
        onNombre = viewModel::onNombre,
        onCorreo = viewModel::onCorreo,
        onContrasena = viewModel::onContrasena,
        onEnviar = { if (viewModel.validar()) onIngresar() },
        modifier = modifier
    )
}

@Composable
fun LoginContenido(
    estado: LoginUiState,
    onModo: (Boolean) -> Unit,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onContrasena: (String) -> Unit,
    onEnviar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        LogoAlpaca(tamano = 88.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.login_titulo),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.login_subtitulo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipFiltro(
                texto = stringResource(R.string.login_tab_ingresar),
                seleccionado = !estado.modoRegistro,
                onClick = { onModo(false) }
            )
            ChipFiltro(
                texto = stringResource(R.string.login_tab_crear),
                seleccionado = estado.modoRegistro,
                onClick = { onModo(true) }
            )
        }
        Spacer(Modifier.height(16.dp))

        if (estado.modoRegistro) {
            CampoTexto(
                valor = estado.nombre,
                onValorChange = onNombre,
                etiqueta = stringResource(R.string.login_nombre),
                modifier = Modifier.fillMaxWidth()
            )
        }
        CampoTexto(
            valor = estado.correo,
            onValorChange = onCorreo,
            etiqueta = stringResource(R.string.login_correo),
            tipoTeclado = KeyboardType.Email,
            mensajeError = if (estado.errorCorreo) stringResource(R.string.login_error_correo) else null,
            modifier = Modifier.fillMaxWidth()
        )
        CampoTexto(
            valor = estado.contrasena,
            onValorChange = onContrasena,
            etiqueta = stringResource(R.string.login_contrasena),
            esContrasena = true,
            mensajeError = if (estado.errorContrasena) stringResource(R.string.login_error_contrasena) else null,
            modifier = Modifier.fillMaxWidth()
        )

        if (!estado.modoRegistro) {
            TextButton(onClick = { /* visual: sin servidor */ }) {
                Text(
                    text = stringResource(R.string.login_olvido),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        BotonDorado(
            texto = stringResource(
                if (estado.modoRegistro) R.string.login_boton_crear else R.string.login_boton_ingresar
            ),
            onClick = onEnviar,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun LoginPreview() {
    AltiplanoGoTheme {
        LoginContenido(
            estado = LoginUiState(correo = "correo-malo", errorCorreo = true),
            onModo = {}, onNombre = {}, onCorreo = {}, onContrasena = {}, onEnviar = {}
        )
    }
}
