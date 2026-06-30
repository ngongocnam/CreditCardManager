package com.example.cardmanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary            = Primary,
    onPrimary          = OnPrimary,
    primaryContainer   = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary          = Secondary,
    onSecondary        = OnSecondary,
    secondaryContainer = SecondaryContainer,
    background         = Background,
    surface            = Surface,
    surfaceVariant     = SurfaceVariant,
    onSurface          = OnSurface,
    onSurfaceVariant   = OnSurfaceVariant,
    error              = Error
)

@Composable
fun CardManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
