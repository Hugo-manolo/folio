package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.FileCategory
import com.example.data.FileEntry
import com.example.ui.FileUiState
import com.example.ui.components.mochiFileCollectionSection
import com.example.ui.components.rememberGridColumns
import com.example.ui.i18n.LocalAppStrings
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiSearchBar
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiLazyLargeTitleScaffold
import ui.feice.mochi.navigation.MochiTabReselectHandler
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

@Composable
fun SearchScreen(
    state: FileUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (FileCategory?) -> Unit,
    onFileClick: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    val columns = rememberGridColumns(state.settings.gridSize)

    MochiTabReselectHandler {
        listState.animateScrollToItem(0)
    }

    val quickCategories = remember(state.categoryCounts) {
        listOf(
            FileCategory.Pdf,
            FileCategory.Images,
            FileCategory.Screenshots,
            FileCategory.PlainText,
            FileCategory.Spreadsheets,
            FileCategory.Archives,
            FileCategory.Code,
            FileCategory.Audio
        ).filter { (state.categoryCounts[it] ?: 0) > 0 }
    }

    MochiLazyLargeTitleScaffold(
        title = s.tabSearch,
        modifier = modifier,
        listState = listState
    ) {
        item(key = "search_bar") {
            MochiSearchBar(
                query = state.searchQuery,
                onQueryChange = onQueryChange,
                placeholder = s.searchPlaceholder,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MochiDefaults.PageHorizontalPadding)
                    .testTag("search_input")
            )
            Spacer(Modifier.height(12.dp))
        }

        if (quickCategories.isNotEmpty()) {
            item(key = "search_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = MochiDefaults.PageHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MochiChip(
                        label = s.allChip,
                        selected = state.searchCategoryFilter == null,
                        onClick = { onCategorySelect(null) },
                        modifier = Modifier.testTag("search_chip_all")
                    )
                    quickCategories.forEach { cat ->
                        MochiChip(
                            label = s.categoryShortLabel(cat),
                            selected = state.searchCategoryFilter == cat,
                            onClick = { onCategorySelect(cat) },
                            modifier = Modifier.testTag("search_chip_${cat.id}")
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        if (state.searchResults.isEmpty()) {
            item(key = "search_empty") {
                MochiEmptyState(
                    title = s.searchEmptyTitle,
                    message = if (state.searchQuery.isNotBlank()) {
                        s.searchEmptyQueryMsg(state.searchQuery)
                    } else {
                        s.searchEmptyHintMsg
                    },
                    icon = {
                        MochiLucideIcon(
                            name = "search",
                            tint = MochiTheme.colorScheme.onSurfaceVariant,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                )
            }
        } else {
            val headerLabel = if (state.searchQuery.isBlank() && state.searchCategoryFilter == null) {
                s.allContentHeader
            } else {
                s.resultCountLabel(state.searchResults.size)
            }
            mochiFileCollectionSection(
                key = "search_results",
                header = headerLabel,
                items = state.searchResults,
                viewMode = state.settings.viewMode,
                columns = columns,
                showFolderLabel = true,
                showTimeInsteadOfDate = false,
                onItemClick = onFileClick
            )
        }
    }
}
