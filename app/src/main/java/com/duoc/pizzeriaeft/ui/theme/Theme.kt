package com.duoc.pizzeriaeft.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RojoPizza = Color(0xFFB71C1C)
private val Crema = Color(0xFFFFF8F0)
private val VerdeOk = Color(0xFF2E7D32)

private val LightColors = lightColorScheme(
    primary = RojoPizza,
    onPrimary = Color.White,
    secondary = VerdeOk,
    background = Crema,
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFEF9A9A),
    onPrimary = Color.Black,
    secondary = Color(0xFF81C784)
)

@Composable
fun PizzeriaTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
