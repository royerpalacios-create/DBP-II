package com.altiplanogo.ui.marketplace

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.EstadoPublicacion
import com.altiplanogo.data.repository.esDe
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoCarga
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.FavoritoBoton
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.util.fechaCorta

/** Ficha completa: fotos, precio, vendedor, ubicación, WhatsApp y, para moderadores, la revisión. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PublicacionDetalleScreen(
    publicacionId: String,
    onVolver: () -> Unit,
    onVerMapa: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PublicacionDetalleViewModel = viewModel()
) {
    LaunchedEffect(publicacionId) { viewModel.cargar(publicacionId) }
    val publicacion by viewModel.publicacion.collectAsStateWithLifecycle()
    val fotos by viewModel.fotos.collectAsStateWithLifecycle()
    val historial by viewModel.historial.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val esFavorito by viewModel.esFavorito.collectAsStateWithLifecycle()
    val resultado by viewModel.resultado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var pidiendoMotivo by rememberSaveable { mutableStateOf<EstadoPublicacion?>(null) }

    val textoGuardado = stringResource(R.string.market_moderacion_guardada)
    val textoError = stringResource(R.string.market_error_guardar)
    LaunchedEffect(resultado) {
        resultado?.let {
            Toast.makeText(contexto, if (it) textoGuardado else textoError, Toast.LENGTH_SHORT).show()
            viewModel.limpiarResultado()
        }
    }

    Column(modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.market_detalle_titulo), onVolver = onVolver)
        val pub = publicacion
        when {
            cargando -> EstadoCarga()
            pub == null -> EstadoVacio(
                titulo = stringResource(R.string.market_no_disponible),
                mensaje = stringResource(R.string.market_no_disponible_mensaje),
                emoji = "🛍️"
            )
            else -> Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ---- Fotos (se deslizan) ----
                val imagenes = fotos.ifEmpty { listOf(pub.miniatura) }
                val pager = rememberPagerState { imagenes.size }
                Box {
                    HorizontalPager(state = pager) { pagina ->
                        ImagenBase64(
                            base64 = imagenes[pagina],
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                    if (usuario != null) {
                        FavoritoBoton(
                            esFavorito = esFavorito,
                            onClick = viewModel::alternarFavorito,
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        )
                    }
                    if (imagenes.size > 1) {
                        Surface(
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            shape = FormaPildora,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        ) {
                            Text(
                                "${pager.currentPage + 1}/${imagenes.size}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // ---- Estado: solo lo ven el dueño y los moderadores ----
                if (pub.estado != EstadoPublicacion.APPROVED) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EtiquetaEstado(pub.estado)
                    }
                    if (pub.motivoRechazo.isNotBlank()) {
                        Text(
                            stringResource(R.string.market_motivo, pub.motivoRechazo),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Text(pub.titulo, style = MaterialTheme.typography.headlineSmall)
                Text(pub.categoria.etiqueta, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text(precioTexto(pub), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                LineaVendedor(pub)
                Text(pub.descripcion, style = MaterialTheme.typography.bodyLarge)

                // ---- Datos del local ----
                if (pub.direccion.isNotBlank() || pub.horario.isNotBlank() || pub.servicios.isNotBlank()) {
                    Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Dato(stringResource(R.string.market_direccion), pub.direccion)
                            Dato(stringResource(R.string.market_horario), pub.horario)
                            Dato(stringResource(R.string.market_servicios), pub.servicios)
                        }
                    }
                }
                if (pub.vaAlMapa && pub.estado == EstadoPublicacion.APPROVED) {
                    OutlinedButton(onClick = onVerMapa, shape = FormaPildora, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.market_ver_mapa))
                    }
                }
                if (pub.whatsapp.isNotBlank()) {
                    val mensaje = stringResource(R.string.market_whatsapp_mensaje, pub.titulo)
                    BotonDorado(
                        texto = stringResource(R.string.market_whatsapp),
                        onClick = { abrirWhatsApp(contexto, pub.whatsapp, mensaje) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // ---- Moderación ----
                val esModerador = usuario?.esModerador == true
                val puedeDecidir = esModerador && (!pub.esDe(usuario) || usuario?.esAdmin == true)
                if (puedeDecidir) {
                    Text(stringResource(R.string.market_revision), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (pub.estado != EstadoPublicacion.APPROVED) {
                            BotonDorado(
                                texto = stringResource(R.string.market_aprobar),
                                onClick = { viewModel.decidir(EstadoPublicacion.APPROVED) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pub.estado == EstadoPublicacion.PENDING) {
                            OutlinedButton(
                                onClick = { pidiendoMotivo = EstadoPublicacion.REJECTED },
                                shape = FormaPildora,
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) { Text(stringResource(R.string.market_rechazar), color = MaterialTheme.colorScheme.error) }
                        }
                        if (pub.estado == EstadoPublicacion.APPROVED || pub.estado == EstadoPublicacion.PAUSED) {
                            OutlinedButton(
                                onClick = { pidiendoMotivo = EstadoPublicacion.SUSPENDED },
                                shape = FormaPildora,
                                modifier = Modifier.weight(1f).height(52.dp)
                            ) { Text(stringResource(R.string.market_suspender), color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
                if (historial.isNotEmpty()) {
                    Text(stringResource(R.string.market_historial), style = MaterialTheme.typography.titleMedium)
                    historial.forEach { reg ->
                        Text(
                            text = stringResource(
                                R.string.market_historial_linea,
                                fechaCorta(reg.fecha),
                                reg.accion.etiqueta,
                                reg.por
                            ) + if (reg.motivo.isNotBlank()) " — ${reg.motivo}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pidiendoMotivo?.let { estado ->
        DialogoMotivo(
            titulo = stringResource(
                if (estado == EstadoPublicacion.REJECTED) R.string.market_rechazar else R.string.market_suspender
            ),
            onConfirmar = { motivo ->
                viewModel.decidir(estado, motivo)
                pidiendoMotivo = null
            },
            onCerrar = { pidiendoMotivo = null }
        )
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    if (valor.isBlank()) return
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Pide el motivo del rechazo o la suspensión (el dueño lo verá en "Mi negocio"). */
@Composable
private fun DialogoMotivo(titulo: String, onConfirmar: (String) -> Unit, onCerrar: () -> Unit) {
    var motivo by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = {
            OutlinedTextField(
                value = motivo,
                onValueChange = { motivo = it.take(300) },
                label = { Text(stringResource(R.string.market_motivo_etiqueta)) },
                supportingText = { Text(stringResource(R.string.market_motivo_ayuda)) },
                minLines = 3
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(motivo.trim()) }, enabled = motivo.trim().length >= 5) {
                Text(stringResource(R.string.market_confirmar))
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text(stringResource(R.string.market_cancelar)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
}
