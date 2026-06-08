package br.com.brunoaseff.geokmp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Blue80,
    onPrimary = Cream10,
    secondary = Coral70,
    onSecondary = Cream10,
    tertiary = Sage70,
    onTertiary = Cream10,
    background = Cream95,
    onBackground = Ink10,
    surface = Cream99,
    onSurface = Ink10,
    onSurfaceVariant = Ink50,
    tertiaryContainer = Sage20,
    onTertiaryContainer = Ink10,
)

private val DarkColors = darkColorScheme(
    primary = Blue60,
    onPrimary = Cream99,
    secondary = Coral70,
    onSecondary = Cream10,
    tertiary = Sage70,
    onTertiary = Cream10,
    background = Ink10,
    onBackground = Cream95,
    surface = Ink20,
    onSurface = Cream95,
    onSurfaceVariant = Cream70,
    tertiaryContainer = Ink50,
    onTertiaryContainer = Cream95,
)

@Composable
fun GeoKmpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = GeoTypography,
        content = content,
    )
}

