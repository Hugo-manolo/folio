package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.data.AppAppearance
import com.example.data.AppSettings
import com.example.data.GlassPreset
import com.example.data.ThemeMode
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.resolveAppStrings
import ui.feice.mochi.effect.content.MochiThemeRevealHost
import ui.feice.mochi.effect.content.MochiThemeRevealState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.ios.iosColorScheme
import ui.feice.mochi.ios.iosControlPalette
import ui.feice.mochi.ios.iosMaterials
import ui.feice.mochi.nothing.nothingColorScheme
import ui.feice.mochi.nothing.nothingControlPalette
import ui.feice.mochi.theme.LocalMochiControlPalette
import ui.feice.mochi.theme.MochiControlPalette
import ui.feice.mochi.theme.MochiGlass
import ui.feice.mochi.theme.MochiGlassStyle
import ui.feice.mochi.theme.MochiMaterials
import ui.feice.mochi.theme.MochiScrollEdge
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.MochiTopBarStyle
import ui.feice.mochi.theme.animateMochiColorScheme
import ui.feice.mochi.theme.darkColorScheme
import ui.feice.mochi.theme.lightColorScheme
import ui.feice.mochi.theme.mochiGlassMaterials

@Composable
fun FolioTheme(
    settings: AppSettings,
    revealState: MochiThemeRevealState,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val targetColors = when (settings.appearance) {
        AppAppearance.Ios -> iosColorScheme(isDark = dark)
        AppAppearance.Nothing -> nothingColorScheme(isDark = dark)
        AppAppearance.Mochi -> {
            val seed = Color(settings.accentSeed.argb)
            if (dark) darkColorScheme(keyColor = seed) else lightColorScheme(keyColor = seed)
        }
    }

    val controlPalette = when (settings.appearance) {
        AppAppearance.Ios -> iosControlPalette(isDark = dark)
        AppAppearance.Nothing -> nothingControlPalette(isDark = dark)
        AppAppearance.Mochi -> LocalMochiControlPalette.current
    }

    val glassStyle = when (settings.glassPreset) {
        GlassPreset.Regular -> MochiGlassStyle.Regular
        GlassPreset.Thick -> MochiGlassStyle.Thick
        GlassPreset.Frosted -> MochiGlassStyle.Frosted
    }

    val scrollEdge = if (settings.scrollEdgeBlur) {
        MochiScrollEdge(style = MochiTopBarStyle.GradientBlur)
    } else {
        MochiScrollEdge(style = MochiTopBarStyle.SolidFade)
    }

    val materials = when (settings.appearance) {
        AppAppearance.Ios -> iosMaterials(
            glass = settings.liquidGlass,
            blur = settings.scrollEdgeBlur,
            glassMaterial = MochiGlass(style = glassStyle)
        )
        AppAppearance.Mochi, AppAppearance.Nothing -> {
            if (settings.liquidGlass) {
                mochiGlassMaterials(
                    glass = MochiGlass(style = glassStyle),
                    menu = MochiGlass(style = MochiGlassStyle.Thick),
                    scrollEdge = scrollEdge
                )
            } else {
                MochiMaterials(scrollEdge = scrollEdge)
            }
        }
    }

    val animatedColors = animateMochiColorScheme(targetColors)
    val appStrings = remember(settings.language) { resolveAppStrings(settings.language) }

    MochiThemeRevealHost(state = revealState) {
        MochiTheme(
            colors = animatedColors,
            materials = materials
        ) {
            CompositionLocalProvider(
                LocalMochiControlPalette provides controlPalette,
                LocalAppStrings provides appStrings
            ) {
                ProvideMochiOverscroll {
                    content()
                }
            }
        }
    }
}
