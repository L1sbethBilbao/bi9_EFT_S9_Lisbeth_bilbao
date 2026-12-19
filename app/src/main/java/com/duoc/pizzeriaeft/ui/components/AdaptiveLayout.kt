package com.duoc.pizzeriaeft.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** En tablet / landscape centra el contenido y limita el ancho de lectura. */
@Composable
fun ContenidoAdaptativo(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val maxLectura = if (maxWidth >= 600.dp) 720.dp else maxWidth
        Box(
            modifier = Modifier
                .widthIn(max = maxLectura)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}
