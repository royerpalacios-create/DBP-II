package com.altiplanogo.ui.login

import com.altiplanogo.data.model.Usuario
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.altiplanogo.data.repository.ErrorAuth
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.CampoTexto
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.LogoAlpaca
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Pantalla 09 de Stitch: inicio de sesión y registro con Firebase Authentication. */
@Composable
fun LoginScreen(
    onIngresar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Cuando el servidor acepta el ingreso o el registro, pasa a Inicio.
    LaunchedEffect(estado.ingresoExitoso) {
        if (estado.ingresoExitoso) onIngresar()
    }

    LoginContenido(
        estado = estado,
        onModo = viewModel::onModo,
        onNombre = viewModel::onNombre,
        onCorreo = viewModel::onCorreo,
        onContrasena = viewModel::onContrasena,
        onEnviar = viewModel::enviar,
        onOlvido = viewModel::recuperarContrasena,
        onRol = viewModel::onRol,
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
    onOlvido: () -> Unit,
    modifier: Modifier = Modifier,
    onRol: (String) -> Unit = {}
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
            // Tipo de cuenta: turista, vendedor/artesano o empresa (nunca admin ni moderador).
            Text(
                text = stringResource(R.string.login_tipo_cuenta),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                ChipFiltro(
                    texto = stringResource(R.string.login_rol_turista),
                    seleccionado = estado.rol == Usuario.ROL_USUARIO,
                    onClick = { onRol(Usuario.ROL_USUARIO) }
                )
                ChipFiltro(
                    texto = stringResource(R.string.login_rol_vendedor),
                    seleccionado = estado.rol == Usuario.ROL_VENDEDOR,
                    onClick = { onRol(Usuario.ROL_VENDEDOR) }
                )
                ChipFiltro(
                    texto = stringResource(R.string.login_rol_empresa),
                    seleccionado = estado.rol == Usuario.ROL_EMPRESA,
                    onClick = { onRol(Usuario.ROL_EMPRESA) }
                )
            }
            Spacer(Modifier.height(12.dp))
            CampoTexto(
                valor = estado.nombre,
                onValorChange = onNombre,
                etiqueta = stringResource(R.string.login_nombre),
                mensajeError = if (estado.errorNombre) stringResource(R.string.login_error_nombre) else null,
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
            TextButton(onClick = onOlvido, enabled = !estado.cargando) {
                Text(
                    text = stringResource(R.string.login_olvido),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        estado.errorServidor?.let { error ->
            Text(
                text = stringResource(error.mensaje()),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        if (estado.avisoRecuperacion) {
            Text(
                text = stringResource(R.string.login_aviso_recuperacion),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        if (estado.cargando) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        } else {
            BotonDorado(
                texto = stringResource(
                    if (estado.modoRegistro) R.string.login_boton_crear else R.string.login_boton_ingresar
                ),
                onClick = onEnviar,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Texto que ve el usuario para cada error del servidor. */
private fun ErrorAuth.mensaje(): Int = when (this) {
    ErrorAuth.CREDENCIALES -> R.string.login_error_credenciales
    ErrorAuth.CORREO_EN_USO -> R.string.login_error_correo_en_uso
    ErrorAuth.CONTRASENA_DEBIL -> R.string.login_error_contrasena_debil
    ErrorAuth.SIN_RED -> R.string.login_error_sin_red
    ErrorAuth.DESCONOCIDO -> R.string.login_error_desconocido
}

@Preview(showSystemUi = true)
@Composable
private fun LoginPreview() {
    AltiplanoGoTheme {
        LoginContenido(
            estado = LoginUiState(correo = "correo-malo", errorCorreo = true),
            onModo = {}, onNombre = {}, onCorreo = {}, onContrasena = {}, onEnviar = {}, onOlvido = {}
        )
    }
}
