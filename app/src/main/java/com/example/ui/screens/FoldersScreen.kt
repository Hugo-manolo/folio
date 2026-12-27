package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FileCategory
import com.example.data.FileEntry
import com.example.data.FileSource
import com.example.data.FileViewMode
import com.example.data.GridSize
import com.example.data.LinkedTree
import com.example.data.StorageRepository
import com.example.ui.FileUiState
import com.example.ui.FolderLocation
import com.example.ui.components.mochiFileCollectionSection
import com.example.ui.components.rememberGridColumns
import com.example.ui.i18n.LocalAppStrings
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiBarIconDropdown
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiLazyLargeTitleScaffold
import ui.feice.mochi.navigation.MochiTabReselectHandler
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.LocalMochiControlPalette
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.emphasized

enum class QuickCategory(
    val id: String,
    val label: String,
    val iconName: String,
    val tileColor: Color,
    val categories: Set<FileCategory>
) {
    Documents(
        id = "documents",
        label = "Documentos",
        iconName = "file-text",
        tileColor = Color(0xFFF5B400),
        categories = setOf(
            FileCategory.Pdf,
            FileCategory.WordDocs,
            FileCategory.Spreadsheets,
            FileCategory.Presentations,
            FileCategory.Ebooks,
            FileCategory.PlainText
        )
    ),
    Images(
        id = "images",
        label = "Imágenes",
        iconName = "image",
        tileColor = Color(0xFF6B74F5),
        categories = setOf(
            FileCategory.Images,
            FileCategory.Screenshots,
            FileCategory.Vectors
        )
    ),
    Videos(
        id = "videos",
        label = "Vídeos",
        iconName = "video",
        tileColor = Color(0xFF8B6CF6),
        categories = setOf(FileCategory.Videos)
    ),
    Music(
        id = "music",
        label = "Música",
        iconName = "music",
        tileColor = Color(0xFFEF4444),
        categories = setOf(FileCategory.Audio, FileCategory.VoiceNotes)
    ),
    Archives(
        id = "archives",
        label = "Archivos",
        iconName = "archive",
        tileColor = Color(0xFF2563EB),
        categories = setOf(FileCategory.Archives)
    ),
    Apks(
        id = "apks",
        label = "APKs",
        iconName = "package",
        tileColor = Color(0xFF22C55E),
        categories = setOf(FileCategory.Installers)
    ),
    Recorder(
        id = "recorder",
        label = "Grabadora",
        iconName = "mic",
        tileColor = Color(0xFF3A3A3C),
        categories = setOf(FileCategory.VoiceNotes, FileCategory.Audio)
    )
}

@Composable
fun FoldersHomeScreen(
    state: FileUiState,
    onOpenCategory: (QuickCategory) -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenLocalRoot: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenScreenshots: () -> Unit,
    onOpenLinkedTree: (LinkedTree) -> Unit,
    onLinkDeviceFolder: () -> Unit,
    onImportFile: () -> Unit,
    onCreateFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    var addMenuOpen by remember { mutableStateOf(false) }

    MochiTabReselectHandler {
        listState.animateScrollToItem(0)
    }

    val addItems = remember(s) {
        persistentListOf(
            MochiItem(
                label = s.newFolder,
                icon = { tint ->
                    MochiLucideIcon("folder-plus", tint = tint, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            ),
            MochiItem(
                label = s.importFile,
                icon = { tint ->
                    MochiLucideIcon("upload", tint = tint, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            ),
            MochiItem(
                label = s.linkDeviceFolder,
                icon = { tint ->
                    MochiLucideIcon("smartphone", tint = tint, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            )
        )
    }

    val topCategories = remember {
        listOf(
            QuickCategory.Documents to QuickCategory.Images,
            QuickCategory.Videos to QuickCategory.Music,
            QuickCategory.Archives to QuickCategory.Apks
        )
    }

    val chevronTint = LocalMochiControlPalette.current?.listChevron
        ?: MochiTheme.colorScheme.onSurfaceVariant

    MochiLazyLargeTitleScaffold(
        title = s.tabFolders,
        modifier = modifier,
        listState = listState,
        actions = {
            MochiBarIconDropdown(
                expanded = addMenuOpen,
                onExpandedChange = { addMenuOpen = it },
                items = addItems,
                onItemClick = { idx ->
                    addMenuOpen = false
                    when (idx) {
                        0 -> onCreateFolder()
                        1 -> onImportFile()
                        2 -> onLinkDeviceFolder()
                    }
                },
                navId = "folders.add",
                modifier = Modifier.testTag("folders_add_menu")
            ) {
                MochiLucideIcon(
                    name = "plus",
                    tint = MochiTheme.colorScheme.onSurface,
                    contentDescription = s.addFolderOrFile,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        // 2x3 Category pill grid in clean iOS/Mochi style
        topCategories.forEachIndexed { idx, (left, right) ->
            item(key = "cat_row_$idx") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiDefaults.PageHorizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val leftCount = left.categories.sumOf { state.categoryCounts[it] ?: 0 }
                    val rightCount = right.categories.sumOf { state.categoryCounts[it] ?: 0 }
                    CategoryPillCard(
                        category = left,
                        count = leftCount,
                        onClick = { onOpenCategory(left) },
                        modifier = Modifier.weight(1f)
                    )
                    CategoryPillCard(
                        category = right,
                        count = rightCount,
                        onClick = { onOpenCategory(right) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        item(key = "sp_after_categories") {
            Spacer(Modifier.height(10.dp))
        }

        // Quick access card: Descargas (sin Favoritos)
        mochiListSection(key = "quick_downloads_section") {
            row(key = "row_downloads") {
                MochiListRow(
                    title = s.downloads,
                    leading = {
                        MochiLucideIcon(
                            name = "download",
                            tint = MochiTheme.colorScheme.onSurface,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onOpenDownloads,
                    modifier = Modifier.testTag("location_downloads")
                )
            }
        }

        item(key = "sp_after_downloads") {
            Spacer(Modifier.height(12.dp))
        }

        // Device storage card: Mi teléfono + linked SAF folders
        mochiListSection(key = "device_storage_section") {
            row(key = "row_local_root") {
                MochiListRow(
                    title = s.myPhone,
                    value = StorageRepository.formatSize(state.localRootSizeBytes),
                    leading = {
                        MochiLucideIcon(
                            name = "smartphone",
                            tint = MochiTheme.colorScheme.onSurface,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onOpenLocalRoot,
                    modifier = Modifier.testTag("location_local_root")
                )
            }
            rows(
                count = state.settings.linkedTrees.size,
                key = { idx -> "tree_${state.settings.linkedTrees[idx].uriString}" }
            ) { idx ->
                val tree = state.settings.linkedTrees[idx]
                MochiListRow(
                    title = tree.displayName,
                    value = s.linkedStatus,
                    leading = {
                        MochiLucideIcon(
                            name = "folder-check",
                            tint = MochiTheme.colorScheme.primary,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = { onOpenLinkedTree(tree) },
                    modifier = Modifier.testTag("location_tree_${tree.displayName}")
                )
            }
            row(key = "row_link_folder") {
                MochiListRow(
                    title = s.linkFolderShort,
                    leading = {
                        MochiLucideIcon(
                            name = "folder-plus",
                            tint = MochiTheme.colorScheme.primary,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onLinkDeviceFolder,
                    modifier = Modifier.testTag("link_device_folder_row")
                )
            }
        }

        item(key = "sp_before_sources") {
            Spacer(Modifier.height(18.dp))
        }

        // Fuentes section matching the screenshot in iOS/Mochi style
        mochiListSection(
            key = "sources_section",
            header = s.sourcesHeader
        ) {
            row(key = "source_camera") {
                MochiListRow(
                    title = s.camera,
                    leadingStyle = MochiListLeadingStyle.Tile,
                    leading = {
                        MochiListIconTile(containerColor = Color(0xFF94A3B8)) {
                            MochiLucideIcon(
                                name = "camera",
                                tint = Color.White,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onOpenCamera,
                    modifier = Modifier.testTag("source_camera")
                )
            }
            row(key = "source_screenshots") {
                MochiListRow(
                    title = s.screenshotsSource,
                    leadingStyle = MochiListLeadingStyle.Tile,
                    leading = {
                        MochiListIconTile(containerColor = Color(0xFF8B6CF6)) {
                            MochiLucideIcon(
                                name = "scan",
                                tint = Color.White,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onOpenScreenshots,
                    modifier = Modifier.testTag("source_screenshots")
                )
            }
            row(key = "source_recorder") {
                MochiListRow(
                    title = s.recorder,
                    leadingStyle = MochiListLeadingStyle.Tile,
                    leading = {
                        MochiListIconTile(containerColor = Color(0xFF3A3A3C)) {
                            MochiLucideIcon(
                                name = "mic",
                                tint = Color.White,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    trailing = {
                        MochiLucideIcon(
                            name = "chevron-right",
                            tint = chevronTint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = { onOpenCategory(QuickCategory.Recorder) },
                    modifier = Modifier.testTag("source_recorder")
                )
            }
        }
    }
}

@Composable
private fun CategoryPillCard(
    category: QuickCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cat_pill_press"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MochiRoundedRectangle(22.dp))
            .background(MochiDefaults.groupedContainer())
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("category_tile_${category.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(MochiRoundedRectangle(10.dp))
                .background(category.tileColor),
            contentAlignment = Alignment.Center
        ) {
            MochiLucideIcon(
                name = category.iconName,
                tint = Color.White,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        BasicText(
            text = LocalAppStrings.current.quickCategoryLabel(category),
            style = MochiTheme.textStyles.subhead.emphasized().copy(
                color = MochiTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            BasicText(
                text = "$count",
                style = MochiTheme.textStyles.footnote.copy(
                    color = MochiTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryCollectionScreen(
    category: QuickCategory,
    files: List<FileEntry>,
    viewMode: FileViewMode,
    gridSize: GridSize,
    onBack: () -> Unit,
    onOpenFile: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    val columns = rememberGridColumns(gridSize)
    val categoryTitle = s.quickCategoryLabel(category)

    MochiLazyCompactTitleScaffold(
        title = categoryTitle,
        modifier = modifier,
        listState = listState,
        navigationIcon = {
            MochiBackButton(onClick = onBack)
        }
    ) {
        if (files.isEmpty()) {
            item(key = "empty_category") {
                MochiEmptyState(
                    title = s.emptyCategoryTitle,
                    message = s.emptyCategoryMsg(categoryTitle),
                    icon = {
                        MochiLucideIcon(
                            name = category.iconName,
                            tint = MochiTheme.colorScheme.onSurfaceVariant,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                )
            }
        } else {
            mochiFileCollectionSection(
                key = "cat_files_${category.id}",
                header = s.fileCountLabel(files.size),
                items = files,
                viewMode = viewMode,
                columns = columns,
                showFolderLabel = true,
                showTimeInsteadOfDate = false,
                onItemClick = onOpenFile
            )
        }
    }
}

@Composable
fun FolderBrowserScreen(
    location: FolderLocation,
    entries: List<FileEntry>,
    viewMode: FileViewMode,
    gridSize: GridSize,
    onBack: () -> Unit,
    onOpenFolder: (FileEntry) -> Unit,
    onOpenFile: (FileEntry) -> Unit,
    onRefreshFolder: () -> Unit,
    onCreateFolder: () -> Unit,
    onImportFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(location.id) {
        onRefreshFolder()
    }

    val s = LocalAppStrings.current
    val listState = rememberLazyListState()
    val columns = rememberGridColumns(gridSize)
    val folders = remember(entries) { entries.filter { it.isDirectory } }
    val files = remember(entries) { entries.filterNot { it.isDirectory } }
    val displayTitle = when (location.id) {
        "local_root" -> s.myPhone
        "local_downloads" -> s.downloads
        "local_camera" -> s.camera
        "local_screenshots" -> s.screenshotsSource
        else -> location.title
    }

    MochiLazyCompactTitleScaffold(
        title = displayTitle,
        modifier = modifier,
        listState = listState,
        navigationIcon = {
            MochiBackButton(onClick = onBack)
        },
        actions = {
            if (location.source == FileSource.Local) {
                MochiBarIconButton(
                    onClick = onCreateFolder,
                    navId = "folder.new",
                    modifier = Modifier.testTag("browser_new_folder_button")
                ) {
                    MochiLucideIcon(
                        name = "folder-plus",
                        tint = MochiTheme.colorScheme.onSurface,
                        contentDescription = s.newFolder,
                        modifier = Modifier.size(21.dp)
                    )
                }
                MochiBarIconButton(
                    onClick = onImportFile,
                    navId = "folder.import",
                    modifier = Modifier.testTag("browser_import_button")
                ) {
                    MochiLucideIcon(
                        name = "upload",
                        tint = MochiTheme.colorScheme.onSurface,
                        contentDescription = s.importFile,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    ) {
        if (entries.isEmpty()) {
            item(key = "empty_folder") {
                MochiEmptyState(
                    title = s.emptyFolderTitle,
                    message = if (location.source == FileSource.Local) {
                        s.emptyFolderLocalMsg
                    } else {
                        s.emptyFolderSafMsg
                    },
                    icon = {
                        MochiLucideIcon(
                            name = "folder-open",
                            tint = MochiTheme.colorScheme.onSurfaceVariant,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    },
                    action = if (location.source == FileSource.Local) {
                        {
                            MochiButton(
                                onClick = onImportFile,
                                style = MochiButtonStyle.Filled,
                                modifier = Modifier.testTag("empty_folder_import_button")
                            ) {
                                BasicText(s.importFile)
                            }
                        }
                    } else null
                )
            }
        } else {
            if (folders.isNotEmpty()) {
                mochiFileCollectionSection(
                    key = "subfolders",
                    header = s.foldersHeader,
                    items = folders,
                    viewMode = viewMode,
                    columns = columns,
                    showFolderLabel = false,
                    showTimeInsteadOfDate = false,
                    onItemClick = onOpenFolder
                )
                item(key = "sp_subfolders") {
                    Spacer(Modifier.height(MochiDefaults.SectionSpacing - 8.dp))
                }
            }
            if (files.isNotEmpty()) {
                mochiFileCollectionSection(
                    key = "files",
                    header = s.filesHeader,
                    items = files,
                    viewMode = viewMode,
                    columns = columns,
                    showFolderLabel = false,
                    showTimeInsteadOfDate = false,
                    onItemClick = onOpenFile
                )
            }
        }
    }
}
