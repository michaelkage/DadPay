package com.dadpay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DadPayColorScheme = lightColorScheme(
    primary = DadPayOrange,
    onPrimary = DadPayWhite,
    secondary = DadPayPurple,
    onSecondary = DadPayWhite,
    tertiary = DadPayEmerald,
    onTertiary = DadPayWhite,
    background = DadPayOffWhite,
    onBackground = DadPayCharcoal,
    surface = DadPayWhite,
    onSurface = DadPayCharcoal,
    outline = DadPayBorder
)

@Composable
fun DadPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DadPayColorScheme,
        typography = DadPayTypography,
        content = content
    )
}
