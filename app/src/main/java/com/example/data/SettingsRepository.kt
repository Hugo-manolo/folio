package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.folioDataStore: DataStore<Preferences> by preferencesDataStore(name = "folio_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val APPEARANCE = stringPreferencesKey("appearance")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_SEED = stringPreferencesKey("accent_seed")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
        val SCROLL_EDGE_BLUR = booleanPreferencesKey("scroll_edge_blur")
        val GLASS_PRESET = stringPreferencesKey("glass_preset")
        val TAB_LABEL_MODE = stringPreferencesKey("tab_label_mode")
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val GRID_SIZE = stringPreferencesKey("grid_size")
        val LANGUAGE = stringPreferencesKey("language")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHOW_FOLDER_LABEL = booleanPreferencesKey("show_folder_label")
        val HIDDEN_CATEGORIES = stringSetPreferencesKey("hidden_categories")
        val LINKED_TREES = stringSetPreferencesKey("linked_trees")
        val GLASS_WARNING_ACCEPTED = booleanPreferencesKey("glass_warning_accepted")
        val INITIALIZED_FILTERS = booleanPreferencesKey("initialized_filters")
    }

    val settingsFlow: Flow<AppSettings> = context.folioDataStore.data.map { prefs ->
        val appearance = prefs[Keys.APPEARANCE]
            ?.let { name -> AppAppearance.entries.firstOrNull { it.name == name } }
            ?: AppAppearance.Ios
        val themeMode = prefs[Keys.THEME_MODE]
            ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
            ?: ThemeMode.System
        val accentSeed = prefs[Keys.ACCENT_SEED]
            ?.let { name -> MochiAccentSeed.entries.firstOrNull { it.name == name } }
            ?: MochiAccentSeed.Blue
        val glassPreset = prefs[Keys.GLASS_PRESET]
            ?.let { name -> GlassPreset.entries.firstOrNull { it.name == name } }
            ?: GlassPreset.Regular
        val tabLabelMode = prefs[Keys.TAB_LABEL_MODE]
            ?.let { name -> TabLabelMode.entries.firstOrNull { it.name == name } }
            ?: TabLabelMode.SelectedOnly
        val viewMode = prefs[Keys.VIEW_MODE]
            ?.let { name -> FileViewMode.entries.firstOrNull { it.name == name } }
            ?: FileViewMode.Grid
        val gridSize = prefs[Keys.GRID_SIZE]
            ?.let { name -> GridSize.entries.firstOrNull { it.name == name } }
            ?: GridSize.Medium
        val language = prefs[Keys.LANGUAGE]
            ?.let { name -> AppLanguage.entries.firstOrNull { it.name == name } }
            ?: AppLanguage.System
        val sortOrder = prefs[Keys.SORT_ORDER]
            ?.let { name -> SortOrder.entries.firstOrNull { it.name == name } }
            ?: SortOrder.Newest

        val hidden = if (prefs[Keys.INITIALIZED_FILTERS] == true) {
            prefs[Keys.HIDDEN_CATEGORIES] ?: emptySet()
        } else {
            FileCategory.defaultHiddenIds
        }

        val trees = (prefs[Keys.LINKED_TREES] ?: emptySet()).mapNotNull { encoded ->
            val sep = encoded.indexOf('|')
            if (sep <= 0) null
            else LinkedTree(
                uriString = encoded.substring(0, sep),
                displayName = encoded.substring(sep + 1)
            )
        }.sortedBy { it.displayName.lowercase() }

        AppSettings(
            appearance = appearance,
            themeMode = themeMode,
            accentSeed = accentSeed,
            liquidGlass = prefs[Keys.LIQUID_GLASS] ?: false,
            scrollEdgeBlur = prefs[Keys.SCROLL_EDGE_BLUR] ?: true,
            glassPreset = glassPreset,
            tabLabelMode = tabLabelMode,
            viewMode = viewMode,
            gridSize = gridSize,
            language = language,
            sortOrder = sortOrder,
            showFolderLabel = prefs[Keys.SHOW_FOLDER_LABEL] ?: true,
            hiddenCategoryIds = hidden,
            linkedTrees = trees,
            glassWarningAccepted = prefs[Keys.GLASS_WARNING_ACCEPTED] ?: false
        )
    }

    suspend fun setAppearance(appearance: AppAppearance) {
        context.folioDataStore.edit { it[Keys.APPEARANCE] = appearance.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.folioDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentSeed(seed: MochiAccentSeed) {
        context.folioDataStore.edit { it[Keys.ACCENT_SEED] = seed.name }
    }

    suspend fun setLiquidGlass(enabled: Boolean, acceptedWarning: Boolean = true) {
        context.folioDataStore.edit {
            it[Keys.LIQUID_GLASS] = enabled
            if (acceptedWarning) it[Keys.GLASS_WARNING_ACCEPTED] = true
        }
    }

    suspend fun setScrollEdgeBlur(enabled: Boolean) {
        context.folioDataStore.edit { it[Keys.SCROLL_EDGE_BLUR] = enabled }
    }

    suspend fun setGlassPreset(preset: GlassPreset) {
        context.folioDataStore.edit { it[Keys.GLASS_PRESET] = preset.name }
    }

    suspend fun setTabLabelMode(mode: TabLabelMode) {
        context.folioDataStore.edit { it[Keys.TAB_LABEL_MODE] = mode.name }
    }

    suspend fun setViewMode(mode: FileViewMode) {
        context.folioDataStore.edit { it[Keys.VIEW_MODE] = mode.name }
    }

    suspend fun setGridSize(size: GridSize) {
        context.folioDataStore.edit { it[Keys.GRID_SIZE] = size.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.folioDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setSortOrder(order: SortOrder) {
        context.folioDataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setShowFolderLabel(show: Boolean) {
        context.folioDataStore.edit { it[Keys.SHOW_FOLDER_LABEL] = show }
    }

    suspend fun setCategoryVisible(category: FileCategory, visible: Boolean) {
        context.folioDataStore.edit { prefs ->
            val current = if (prefs[Keys.INITIALIZED_FILTERS] == true) {
                prefs[Keys.HIDDEN_CATEGORIES] ?: emptySet()
            } else {
                FileCategory.defaultHiddenIds
            }
            val next = if (visible) current - category.id else current + category.id
            prefs[Keys.INITIALIZED_FILTERS] = true
            prefs[Keys.HIDDEN_CATEGORIES] = next
        }
    }

    suspend fun setAllCategoriesVisible(visible: Boolean) {
        context.folioDataStore.edit { prefs ->
            prefs[Keys.INITIALIZED_FILTERS] = true
            prefs[Keys.HIDDEN_CATEGORIES] = if (visible) {
                emptySet()
            } else {
                FileCategory.entries.map { it.id }.toSet()
            }
        }
    }

    suspend fun resetFiltersToDefault() {
        context.folioDataStore.edit { prefs ->
            prefs[Keys.INITIALIZED_FILTERS] = true
            prefs[Keys.HIDDEN_CATEGORIES] = FileCategory.defaultHiddenIds
        }
    }

    suspend fun addLinkedTree(tree: LinkedTree) {
        context.folioDataStore.edit { prefs ->
            val current = (prefs[Keys.LINKED_TREES] ?: emptySet())
                .filterNot { it.startsWith("${tree.uriString}|") }
                .toSet()
            prefs[Keys.LINKED_TREES] = current + "${tree.uriString}|${tree.displayName}"
        }
    }

    suspend fun removeLinkedTree(uriString: String) {
        context.folioDataStore.edit { prefs ->
            val current = prefs[Keys.LINKED_TREES] ?: emptySet()
            prefs[Keys.LINKED_TREES] = current.filterNot { it.startsWith("$uriString|") }.toSet()
        }
    }
}
