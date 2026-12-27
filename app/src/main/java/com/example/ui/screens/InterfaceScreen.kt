package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppAppearance
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.FileViewMode
import com.example.data.GlassPreset
import com.example.data.GridSize
import com.example.data.MochiAccentSeed
import com.example.data.ThemeMode
import com.example.ui.i18n.LocalAppStrings
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

@Composable
fun InterfaceScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onViewModeChange: (FileViewMode) -> Unit,
    onGridSizeChange: (GridSize) -> Unit,
    onAppearanceChange: (AppAppearance) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentSeedChange: (MochiAccentSeed) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit,
    onScrollEdgeBlurChange: (Boolean) -> Unit,
    onGlassPresetChange: (GlassPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    val languageLabels = remember(s) { persistentListOf(s.languageSystem, "Español", "English") }
    val viewModeLabels = remember(s) { FileViewMode.entries.map { s.viewModeLabel(it) }.toImmutableList() }
    val gridSizeLabels = remember(s) { GridSize.entries.map { s.gridSizeLabel(it) }.toImmutableList() }
    val appearanceLabels = remember { AppAppearance.entries.map { it.label }.toImmutableList() }
    val themeModeLabels = remember(s) { ThemeMode.entries.map { s.themeModeLabel(it) }.toImmutableList() }
    val glassPresetLabels = remember(s) { GlassPreset.entries.map { s.glassPresetLabel(it) }.toImmutableList() }

    MochiLazyCompactTitleScaffold(
        title = s.interfaceTitle,
        modifier = modifier,
        listState = listState,
        navigationIcon = {
            MochiBackButton(onClick = onBack)
        }
    ) {
        // 1. Language
        mochiListSection(
            key = "language_section",
            header = s.languageSectionHeader
        ) {
            row(key = "language_row") {
                MochiSegmentedControl(
                    selectedIndex = AppLanguage.entries.indexOf(settings.language),
                    onSelect = { onLanguageChange(AppLanguage.entries[it]) },
                    items = languageLabels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("language_segmented")
                )
            }
        }

        item(key = "sp_if_lang") {
            Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
        }

        // 2. File layout (Grid / List + grid size)
        mochiListSection(
            key = "layout_section",
            header = s.viewSectionHeader,
            footer = when (settings.viewMode) {
                FileViewMode.List -> s.viewListFooter
                FileViewMode.Grid -> s.viewGridFooter
            }
        ) {
            row(key = "view_mode_row") {
                MochiSegmentedControl(
                    selectedIndex = FileViewMode.entries.indexOf(settings.viewMode),
                    onSelect = { onViewModeChange(FileViewMode.entries[it]) },
                    items = viewModeLabels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("view_mode_segmented")
                )
            }
            if (settings.viewMode == FileViewMode.Grid) {
                row(key = "grid_size_label") {
                    MochiListRow(
                        title = s.gridSizeTitle,
                        value = s.perRowLabel(settings.gridSize.compactColumns)
                    )
                }
                row(key = "grid_size_row") {
                    MochiSegmentedControl(
                        selectedIndex = GridSize.entries.indexOf(settings.gridSize),
                        onSelect = { onGridSizeChange(GridSize.entries[it]) },
                        items = gridSizeLabels,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("grid_size_segmented")
                    )
                }
            }
        }

        item(key = "sp_if_1") {
            Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
        }

        // 3. Appearance and color
        mochiListSection(
            key = "appearance_section",
            header = s.appearanceSectionHeader,
            footer = s.appearanceSubtitle(settings.appearance)
        ) {
            row(key = "appearance_style_row") {
                MochiSegmentedControl(
                    selectedIndex = AppAppearance.entries.indexOf(settings.appearance),
                    onSelect = { onAppearanceChange(AppAppearance.entries[it]) },
                    items = appearanceLabels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("appearance_segmented")
                )
            }
            row(key = "theme_mode_row") {
                MochiSegmentedControl(
                    selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                    onSelect = { onThemeModeChange(ThemeMode.entries[it]) },
                    items = themeModeLabels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("theme_mode_segmented")
                )
            }
        }

        if (settings.appearance == AppAppearance.Mochi) {
            item(key = "sp_if_accent") {
                Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
            }
            mochiListSection(
                key = "accent_seed_section",
                header = s.accentColorHeader
            ) {
                rows(
                    count = MochiAccentSeed.entries.size,
                    key = { idx -> "seed_${MochiAccentSeed.entries[idx].name}" }
                ) { idx ->
                    val seed = MochiAccentSeed.entries[idx]
                    val selected = settings.accentSeed == seed
                    MochiListRow(
                        title = s.accentSeedLabel(seed),
                        leading = {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(MochiCapsule)
                                    .background(Color(seed.argb))
                            )
                        },
                        trailing = {
                            if (selected) {
                                MochiLucideIcon(
                                    name = "check",
                                    tint = MochiTheme.colorScheme.primary,
                                    contentDescription = s.selected,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        onClick = { onAccentSeedChange(seed) },
                        modifier = Modifier.testTag("accent_${seed.name.lowercase()}")
                    )
                }
            }
        }

        item(key = "sp_if_2") {
            Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
        }

        // 4. Materials & Liquid Glass
        mochiListSection(
            key = "materials_section",
            header = s.materialsSectionHeader,
            footer = s.materialsFooter
        ) {
            row(key = "liquid_glass") {
                MochiListRow(
                    title = s.liquidGlass,
                    trailing = {
                        MochiSwitch(
                            checked = settings.liquidGlass,
                            onCheckedChange = onLiquidGlassChange,
                            modifier = Modifier.testTag("switch_liquid_glass")
                        )
                    },
                    onClick = { onLiquidGlassChange(!settings.liquidGlass) }
                )
            }
            if (settings.liquidGlass) {
                row(key = "glass_preset") {
                    MochiSegmentedControl(
                        selectedIndex = GlassPreset.entries.indexOf(settings.glassPreset),
                        onSelect = { onGlassPresetChange(GlassPreset.entries[it]) },
                        items = glassPresetLabels,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("glass_preset_segmented")
                    )
                }
            }
            row(key = "scroll_blur") {
                MochiListRow(
                    title = s.scrollEdgeBlur,
                    trailing = {
                        MochiSwitch(
                            checked = settings.scrollEdgeBlur,
                            onCheckedChange = onScrollEdgeBlurChange,
                            modifier = Modifier.testTag("switch_scroll_blur")
                        )
                    },
                    onClick = { onScrollEdgeBlurChange(!settings.scrollEdgeBlur) }
                )
            }
        }
    }
}
