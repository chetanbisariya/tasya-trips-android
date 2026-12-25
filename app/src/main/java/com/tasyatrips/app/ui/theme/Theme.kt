package com.tasyatrips.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MapleOrange = Color(0xFFC2410C)
val MapleCrimson = Color(0xFFB91C1C)
val MapleAmber = Color(0xFFF97316)
val MapleCream = Color(0xFFFFFAF5)
val MapleTint = Color(0xFFFFF7ED)
val MapleDarkSurface = Color(0xFF1C1917)
val MapleDarkCard = Color(0xFF292524)

private val LightColors = lightColorScheme(
    primary = MapleOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7F1D1D),
    secondary = MapleCrimson,
    onSecondary = Color.White,
    tertiary = MapleAmber,
    background = MapleCream,
    surface = Color.White,
    surfaceVariant = MapleTint,
    onBackground = Color(0xFF1C1917),
    onSurface = Color(0xFF1C1917),
)

private val DarkColors = darkColorScheme(
    primary = MapleAmber,
    onPrimary = Color(0xFF1C1917),
    primaryContainer = Color(0xFF7F1D1D),
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = Color(0xFFF87171),
    background = MapleDarkSurface,
    surface = MapleDarkCard,
    surfaceVariant = Color(0xFF332D2B),
    onBackground = Color(0xFFFAFAF9),
    onSurface = Color(0xFFFAFAF9),
)

@Composable
fun TasyaTripsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
