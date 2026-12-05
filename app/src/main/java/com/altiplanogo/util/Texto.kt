package com.altiplanogo.util

import java.text.Normalizer

// "Cañón" y "canon" coinciden; "TITICACA" y "titicaca" también
fun String.normalizar(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
