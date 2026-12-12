package com.altiplanogo.util

private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Solo revisa el formato del correo (no hay servidor). PROVISIONAL (C-13 de Cristian). */
fun correoValido(texto: String): Boolean = formatoCorreo.matches(texto.trim())

/** La contraseña debe tener 8 o más caracteres. */
fun contrasenaValida(texto: String): Boolean = texto.length >= 8
