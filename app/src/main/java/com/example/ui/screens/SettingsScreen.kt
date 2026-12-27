package com.example.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CategoryGroup
import com.example.data.FileCategory
import com.example.data.SortOrder
import com.example.ui.FileUiState
import com.example.ui.i18n.LocalAppStrings
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListButton
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

@Composable
fun SettingsScreen(
    state: FileUiState,
    onBack: () -> Unit,
    onCategoryVisibleChange: (FileCategory, Boolean) -> Unit,
    onShowAllCategories: () -> Unit,
    onHideAllCategories: () -> Unit,
    onResetFilters: () -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onShowFolderLabelChange: (Boolean) -> Unit,
    onUnlinkTree: (String) -> Unit,
    onRestoreStarterFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    val settings = state.settings
    val categoriesByGroup = remember {
        CategoryGroup.entries.map { group ->
            group to FileCategory.entries.filter { it.group == group }
        }
    }

    MochiLazyCompactTitleScaffold(
        title = s.settingsTitle,
        modifier = modifier,
        listState = listState,
        navigationIcon = {
            MochiBackButton(onClick = onBack)
        }
    ) {
        mochiListSection(
            key = "main_view_section",
            header = s.mainViewHeader,
            footer = s.mainViewFooter
        ) {
            row(key = "show_folder_label") {
                MochiListRow(
                    title = s.showFolderLabelTitle,
                    trailing = {
                        MochiSwitch(
                            checked = settings.showFolderLabel,
                            onCheckedChange = onShowFolderLabelChange,
                            modifier = Modifier.testTag("switch_show_folder_label")
                        )
                    },
                    onClick = { onShowFolderLabelChange(!settings.showFolderLabel) }
                )
            }
            row(key = "show_all_action") {
                MochiListButton(
                    text = s.showAllCategories,
                    onClick = onShowAllCategories,
                    modifier = Modifier.testTag("settings_show_all")
                )
            }
            row(key = "hide_all_action") {
                MochiListButton(
                    text = s.hideAllCategories,
                    onClick = onHideAllCategories,
                    modifier = Modifier.testTag("settings_hide_all")
                )
            }
            row(key = "reset_filters_action") {
                MochiListButton(
                    text = s.resetFiltersDefault,
                    onClick = onResetFilters,
                    modifier = Modifier.testTag("settings_reset_filters")
                )
            }
        }

        item(key = "sp_set_sort") {
            Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
        }

        mochiListSection(
            key = "sort_section",
            header = s.sortHeader
        ) {
            rows(
                count = SortOrder.entries.size,
                key = { idx -> "sort_${SortOrder.entries[idx].name}" }
            ) { idx ->
                val order = SortOrder.entries[idx]
                val selected = settings.sortOrder == order
                MochiListRow(
                    title = s.sortOrderLabel(order),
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
                    onClick = { onSortOrderChange(order) },
                    modifier = Modifier.testTag("sort_${order.name.lowercase()}")
                )
            }
        }

        categoriesByGroup.forEach { (group, categories) ->
            item(key = "sp_group_${group.name}") {
                Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
            }
            mochiListSection(
                key = "group_${group.name}",
                header = s.categoryGroupTitle(group)
            ) {
                rows(
                    count = categories.size,
                    key = { idx -> "cat_${categories[idx].id}" }
                ) { idx ->
                    val category = categories[idx]
                    val visible = settings.isCategoryVisible(category)
                    val count = state.categoryCounts[category] ?: 0
                    MochiListRow(
                        title = s.categoryLabel(category),
                        subtitle = s.categorySubtitle(category),
                        value = if (count > 0) "$count" else null,
                        leading = {
                            MochiLucideIcon(
                                name = category.lucideIcon,
                                tint = if (visible) MochiTheme.colorScheme.onSurface else MochiTheme.colorScheme.onSurfaceVariant,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailing = {
                            MochiSwitch(
                                checked = visible,
                                onCheckedChange = { checked -> onCategoryVisibleChange(category, checked) },
                                modifier = Modifier.testTag("filter_switch_${category.id}")
                            )
                        },
                        onClick = { onCategoryVisibleChange(category, !visible) },
                        modifier = Modifier.testTag("filter_row_${category.id}")
                    )
                }
            }
        }

        if (settings.linkedTrees.isNotEmpty()) {
            item(key = "sp_set_trees") {
                Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
            }
            mochiListSection(
                key = "linked_trees_section",
                header = s.linkedTreesHeader
            ) {
                rows(
                    count = settings.linkedTrees.size,
                    key = { idx -> "unlink_${settings.linkedTrees[idx].uriString}" }
                ) { idx ->
                    val tree = settings.linkedTrees[idx]
                    MochiListRow(
                        title = tree.displayName,
                        value = s.unlinkAction,
                        leading = {
                            MochiLucideIcon(
                                name = "folder-x",
                                tint = MochiTheme.colorScheme.error,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        onClick = { onUnlinkTree(tree.uriString) },
                        modifier = Modifier.testTag("unlink_tree_${tree.displayName}")
                    )
                }
            }
        }

        item(key = "sp_set_data") {
            Spacer(Modifier.height(MochiDefaults.SectionSpacing - 12.dp))
        }

        mochiListSection(
            key = "local_storage_section",
            header = s.localStorageHeader,
            footer = s.localStorageFooter
        ) {
            row(key = "restore_starter") {
                MochiListButton(
                    text = s.restoreStarterFiles,
                    onClick = onRestoreStarterFiles,
                    modifier = Modifier.testTag("restore_starter_button")
                )
            }
        }
    }
}
