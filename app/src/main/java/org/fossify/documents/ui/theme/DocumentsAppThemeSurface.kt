package org.fossify.documents.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.fossify.commons.compose.system_ui_controller.rememberSystemUiController
import org.fossify.commons.compose.theme.AppThemeSurface
import org.fossify.documents.extensions.config
import org.fossify.documents.helpers.DocPulseThemeMode

@Composable
internal fun DocumentsAppThemeSurface(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val preferences = remember(context) { context.config }
    val themeMode by preferences.docPulseThemeModeFlow
        .collectAsStateWithLifecycle(initialValue = preferences.docPulseThemeMode)
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        DocPulseThemeMode.SYSTEM -> systemDark
        DocPulseThemeMode.LIGHT -> false
        DocPulseThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) DocPulseDarkColorScheme else DocPulseLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    AppThemeSurface {
        CompositionLocalProvider(LocalDocPulseColors provides extendedColors) {
            MaterialTheme(colorScheme = colorScheme) {
                DocumentsSystemBars(darkIcons = !useDark)
                content()
            }
        }
    }
}

@Composable
private fun DocumentsSystemBars(darkIcons: Boolean) {
    val controller = rememberSystemUiController()

    DisposableEffect(controller, darkIcons) {
        controller.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = darkIcons,
        )
        onDispose { }
    }
}
