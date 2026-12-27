package com.example.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FileEntry
import com.example.ui.FileUiState
import com.example.ui.components.mochiFileCollectionSection
import com.example.ui.components.rememberGridColumns
import com.example.ui.i18n.LocalAppStrings
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarIconDropdown
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiLazyLargeTitleScaffold
import ui.feice.mochi.navigation.MochiTabReselectHandler
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

@Composable
fun FilesScreen(
    state: FileUiState,
    onFileClick: (FileEntry) -> Unit,
    onOpenInterface: () -> Unit,
    onOpenSettings: () -> Unit,
    onResetFilters: () -> Unit,
    onImportFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    var menuExpanded by remember { mutableStateOf(false) }
    val columns = rememberGridColumns(state.settings.gridSize)

    MochiTabReselectHandler {
        listState.animateScrollToItem(0)
    }

    val menuItems = remember(s) {
        persistentListOf(
            MochiItem(
                label = s.menuInterface,
                icon = { tint ->
                    MochiLucideIcon(
                        name = "palette",
                        tint = tint,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            ),
            MochiItem(
                label = s.menuSettings,
                icon = { tint ->
                    MochiLucideIcon(
                        name = "sliders-horizontal",
                        tint = tint,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        )
    }

    MochiLazyLargeTitleScaffold(
        title = s.tabFiles,
        modifier = modifier,
        listState = listState,
        actions = {
            MochiBarIconDropdown(
                expanded = menuExpanded,
                onExpandedChange = { menuExpanded = it },
                items = menuItems,
                onItemClick = { index ->
                    menuExpanded = false
                    when (index) {
                        0 -> onOpenInterface()
                        1 -> onOpenSettings()
                    }
                },
                navId = "files.more",
                modifier = Modifier.testTag("files_more_menu")
            ) {
                MochiLucideIcon(
                    name = "ellipsis-vertical",
                    tint = MochiTheme.colorScheme.onSurface,
                    contentDescription = s.moreOptions,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        if (!state.isLoading && state.visibleDayGroups.isEmpty()) {
            item(key = "empty_files") {
                MochiEmptyState(
                    title = s.emptyFilesTitle,
                    message = if (state.hiddenFileCount > 0) {
                        s.emptyFilesFilteredMsg(state.hiddenFileCount)
                    } else {
                        s.emptyFilesDefaultMsg
                    },
                    icon = {
                        MochiLucideIcon(
                            name = "file-text",
                            tint = MochiTheme.colorScheme.onSurfaceVariant,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    },
                    action = {
                        if (state.hiddenFileCount > 0) {
                            MochiButton(
                                onClick = onResetFilters,
                                style = MochiButtonStyle.Filled,
                                modifier = Modifier.testTag("reset_filters_empty_button")
                            ) {
                                BasicText(s.showAllButton)
                            }
                        } else {
                            MochiButton(
                                onClick = onImportFile,
                                style = MochiButtonStyle.Filled,
                                modifier = Modifier.testTag("import_file_empty_button")
                            ) {
                                BasicText(s.importFile)
                            }
                        }
                    }
                )
            }
        } else {
            state.visibleDayGroups.forEach { group ->
                val header = s.formatDayHeader(group.key, group.representativeMillis, group.title)
                mochiFileCollectionSection(
                    key = "day_${group.key}",
                    header = header,
                    items = group.files,
                    viewMode = state.settings.viewMode,
                    columns = columns,
                    showFolderLabel = state.settings.showFolderLabel,
                    showTimeInsteadOfDate = group.key != "all",
                    onItemClick = onFileClick
                )
                item(key = "spacer_${group.key}") {
                    Spacer(Modifier.height(MochiDefaults.SectionSpacing - 8.dp))
                }
            }
        }
    }
}
