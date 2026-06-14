package com.example.localbookmanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = LibraryPrimary,
    secondary = LibrarySecondary,
    tertiary = LibraryTertiary,
    error = LibraryError
)

private val DarkColors = darkColorScheme(
    primary = LibraryPrimary,
    secondary = LibrarySecondary,
    tertiary = LibraryTertiary,
    error = LibraryError
)

@Composable
fun LocalBookManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
