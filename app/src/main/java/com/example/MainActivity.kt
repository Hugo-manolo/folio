package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FileSource
import com.example.ui.FileViewModel
import com.example.ui.FolderLocation
import com.example.ui.screens.CategoryCollectionScreen
import com.example.ui.screens.FilePreviewSheet
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.FolderBrowserScreen
import com.example.ui.screens.FoldersHomeScreen
import com.example.ui.screens.InterfaceScreen
import com.example.ui.screens.QuickCategory
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.FolioTheme
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.basic.MochiDialogTextField
import ui.feice.mochi.basic.MochiTabBarDefaults
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.mochiSheetBackdrop
import ui.feice.mochi.basic.rememberMochiSheetState
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.content.rememberMochiThemeRevealState
import ui.feice.mochi.effect.content.revealOrChange
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.navigation.rememberMochiTabScaffoldState
import ui.feice.mochi.utils.mochiEnableEdgeToEdge
import java.io.File

private const val ROUTE_TABS = "tabs"
private const val ROUTE_INTERFACE = "interface"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_FOLDER_PREFIX = "folder:"
private const val ROUTE_CATEGORY_PREFIX = "category:"

class MainActivity : ComponentActivity() {

    private val viewModel: FileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            FolioApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun FolioApp(viewModel: FileViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val folderContents by viewModel.folderContents.collectAsStateWithLifecycle()
    val revealState = rememberMochiThemeRevealState()
    val toastState = rememberMochiToastState()
    val previewSheetState = rememberMochiSheetState()
    val navigator = rememberMochiNavigator(ROUTE_TABS)
    val tabState = rememberMochiTabScaffoldState()
    val folderRoutes = remember { mutableStateMapOf<String, FolderLocation>() }

    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingImportFolder by remember { mutableStateOf<FolderLocation?>(null) }

    val openTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }.onFailure {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            viewModel.linkSafTree(uri)
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val targetLoc = pendingImportFolder ?: viewModel.rootLocalLocation()
            val targetDir = if (targetLoc.source == FileSource.Local) {
                File(targetLoc.path)
            } else {
                viewModel.storage.localRoot
            }
            viewModel.importFile(uri, targetDir, targetLoc)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            toastState.show(title = msg)
        }
    }

    LaunchedEffect(state.isPreviewOpen) {
        if (state.isPreviewOpen) previewSheetState.show() else previewSheetState.hide()
    }

    val currentRoute = navigator.current
    val activeFolder = if (currentRoute.startsWith(ROUTE_FOLDER_PREFIX)) {
        folderRoutes[currentRoute.removePrefix(ROUTE_FOLDER_PREFIX)]
    } else null

    fun pushUnique(route: String) {
        if (navigator.current != route) {
            navigator.push(route)
        }
    }

    fun pushFolder(location: FolderLocation) {
        folderRoutes[location.id] = location
        pushUnique("$ROUTE_FOLDER_PREFIX${location.id}")
    }

    FolioTheme(
        settings = state.settings,
        revealState = revealState
    ) {
        val s = LocalAppStrings.current
        Box(modifier = Modifier.fillMaxSize()) {
            MochiNavHost(
                navigator = navigator,
                modifier = Modifier
                    .fillMaxSize()
                    .mochiSheetBackdrop(previewSheetState)
            ) { route ->
                when {
                    route == ROUTE_TABS -> {
                        val tabs = remember(s) {
                            persistentListOf(
                                MochiTabItem(
                                    label = s.tabFiles,
                                    icon = { color ->
                                        MochiLucideIcon(
                                            name = "file-text",
                                            tint = color,
                                            contentDescription = s.tabFiles,
                                            style = MochiIconStyle.Outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    selectedIcon = { color ->
                                        MochiLucideIcon(
                                            name = "file-text",
                                            tint = color,
                                            contentDescription = s.tabFiles,
                                            style = MochiIconStyle.Filled,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                ),
                                MochiTabItem(
                                    label = s.tabFolders,
                                    icon = { color ->
                                        MochiLucideIcon(
                                            name = "smartphone",
                                            tint = color,
                                            contentDescription = s.tabFolders,
                                            style = MochiIconStyle.Outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    selectedIcon = { color ->
                                        MochiLucideIcon(
                                            name = "smartphone",
                                            tint = color,
                                            contentDescription = s.tabFolders,
                                            style = MochiIconStyle.Filled,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                ),
                                MochiTabItem(
                                    label = s.tabSearch,
                                    icon = { color ->
                                        MochiLucideIcon(
                                            name = "search",
                                            tint = color,
                                            contentDescription = s.tabSearch,
                                            style = MochiIconStyle.Outline,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    selectedIcon = { color ->
                                        MochiLucideIcon(
                                            name = "search",
                                            tint = color,
                                            contentDescription = s.tabSearch,
                                            style = MochiIconStyle.Filled,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                )
                            )
                        }

                        MochiTabScaffold(
                            items = tabs,
                            state = tabState,
                            behavior = MochiTabBarDefaults.iconOnlyBehavior(
                                selectedLabelOnly = true
                            )
                        ) { index ->
                            when (index) {
                                0 -> FilesScreen(
                                    state = state,
                                    onFileClick = { viewModel.openPreview(it) },
                                    onOpenInterface = { pushUnique(ROUTE_INTERFACE) },
                                    onOpenSettings = { pushUnique(ROUTE_SETTINGS) },
                                    onResetFilters = { viewModel.resetFiltersToDefault() },
                                    onImportFile = {
                                        pendingImportFolder = File(viewModel.storage.localRoot, "Descargas").let {
                                            FolderLocation("local_downloads", "Descargas", it.absolutePath, FileSource.Local)
                                        }
                                        importFileLauncher.launch(arrayOf("*/*"))
                                    }
                                )

                                1 -> FoldersHomeScreen(
                                    state = state,
                                    onOpenCategory = { cat -> pushUnique("$ROUTE_CATEGORY_PREFIX${cat.id}") },
                                    onOpenDownloads = { pushFolder(viewModel.downloadsLocation()) },
                                    onOpenLocalRoot = { pushFolder(viewModel.rootLocalLocation()) },
                                    onOpenCamera = { pushFolder(viewModel.cameraLocation()) },
                                    onOpenScreenshots = { pushFolder(viewModel.screenshotsLocation()) },
                                    onOpenLinkedTree = { tree ->
                                        pushFolder(
                                            FolderLocation(
                                                id = "saf:${tree.uriString}",
                                                title = tree.displayName,
                                                path = tree.uriString,
                                                source = FileSource.SafTree,
                                                isRoot = true
                                            )
                                        )
                                    },
                                    onLinkDeviceFolder = { openTreeLauncher.launch(null) },
                                    onImportFile = {
                                        pendingImportFolder = viewModel.downloadsLocation()
                                        importFileLauncher.launch(arrayOf("*/*"))
                                    },
                                    onCreateFolder = { viewModel.openNewFolderDialog() }
                                )

                                else -> SearchScreen(
                                    state = state,
                                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                                    onCategorySelect = { viewModel.onSearchCategorySelect(it) },
                                    onFileClick = { viewModel.openPreview(it) }
                                )
                            }
                        }
                    }

                    route == ROUTE_INTERFACE -> {
                        InterfaceScreen(
                            settings = state.settings,
                            onBack = { navigator.pop() },
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onViewModeChange = { viewModel.setViewMode(it) },
                            onGridSizeChange = { viewModel.setGridSize(it) },
                            onAppearanceChange = { next ->
                                revealState.revealOrChange {
                                    viewModel.setAppearance(next)
                                }
                            },
                            onThemeModeChange = { next ->
                                revealState.revealOrChange {
                                    viewModel.setThemeMode(next)
                                }
                            },
                            onAccentSeedChange = { viewModel.setAccentSeed(it) },
                            onLiquidGlassChange = { viewModel.toggleLiquidGlass(it) },
                            onScrollEdgeBlurChange = { viewModel.setScrollEdgeBlur(it) },
                            onGlassPresetChange = { viewModel.setGlassPreset(it) }
                        )
                    }

                    route == ROUTE_SETTINGS -> {
                        SettingsScreen(
                            state = state,
                            onBack = { navigator.pop() },
                            onCategoryVisibleChange = { cat, visible ->
                                viewModel.setCategoryVisible(cat, visible)
                            },
                            onShowAllCategories = { viewModel.setAllCategoriesVisible(true) },
                            onHideAllCategories = { viewModel.setAllCategoriesVisible(false) },
                            onResetFilters = { viewModel.resetFiltersToDefault() },
                            onSortOrderChange = { viewModel.setSortOrder(it) },
                            onShowFolderLabelChange = { viewModel.setShowFolderLabel(it) },
                            onUnlinkTree = { viewModel.unlinkSafTree(it) },
                            onRestoreStarterFiles = { viewModel.restoreStarterFiles() }
                        )
                    }

                    route.startsWith(ROUTE_FOLDER_PREFIX) -> {
                        val loc = folderRoutes[route.removePrefix(ROUTE_FOLDER_PREFIX)]
                            ?: viewModel.rootLocalLocation()
                        val entries = folderContents[loc.id].orEmpty()
                        FolderBrowserScreen(
                            location = loc,
                            entries = entries,
                            viewMode = state.settings.viewMode,
                            gridSize = state.settings.gridSize,
                            onBack = { navigator.pop() },
                            onOpenFolder = { subfolder ->
                                pushFolder(
                                    FolderLocation(
                                        id = subfolder.id,
                                        title = subfolder.name,
                                        path = subfolder.path,
                                        source = subfolder.source
                                    )
                                )
                            },
                            onOpenFile = { file -> viewModel.openPreview(file) },
                            onRefreshFolder = { viewModel.loadFolder(loc) },
                            onCreateFolder = { viewModel.openNewFolderDialog() },
                            onImportFile = {
                                pendingImportFolder = loc
                                importFileLauncher.launch(arrayOf("*/*"))
                            }
                        )
                    }

                    route.startsWith(ROUTE_CATEGORY_PREFIX) -> {
                        val catId = route.removePrefix(ROUTE_CATEGORY_PREFIX)
                        val category = QuickCategory.entries.firstOrNull { it.id == catId }
                            ?: QuickCategory.Documents
                        val files = remember(state.allFiles, category) {
                            viewModel.filesForCategories(category.categories)
                        }
                        CategoryCollectionScreen(
                            category = category,
                            files = files,
                            viewMode = state.settings.viewMode,
                            gridSize = state.settings.gridSize,
                            onBack = { navigator.pop() },
                            onOpenFile = { file -> viewModel.openPreview(file) }
                        )
                    }
                }
            }

            FilePreviewSheet(
                state = previewSheetState,
                preview = state.previewData,
                onDismiss = { viewModel.dismissPreview() },
                onOpenExternal = { entry ->
                    runCatching {
                        context.startActivity(viewModel.storage.createOpenIntent(entry))
                    }.onFailure {
                        viewModel.emitMessage(s.errNoAppToOpen)
                    }
                },
                onShare = { entry ->
                    runCatching {
                        context.startActivity(viewModel.storage.createShareIntent(entry))
                    }.onFailure {
                        viewModel.emitMessage(s.errShareFailed)
                    }
                },
                onRename = { entry -> viewModel.requestRename(entry) },
                onDelete = { entry -> viewModel.requestDelete(entry) }
            )

            // Liquid Glass GPU/battery warning dialog per Mochi guidelines
            MochiDialog(
                visible = state.showGlassWarningDialog,
                onDismissRequest = { viewModel.dismissLiquidGlassWarning() },
                title = s.glassDialogTitle,
                message = s.glassDialogMessage,
                actions = persistentListOf(
                    MochiDialogAction(
                        label = s.cancel,
                        role = MochiDialogActionRole.Cancel,
                        onClick = { viewModel.dismissLiquidGlassWarning() }
                    ),
                    MochiDialogAction(
                        label = s.enable,
                        role = MochiDialogActionRole.Primary,
                        onClick = { viewModel.acceptLiquidGlassWarning() }
                    )
                )
            )

            // New Folder dialog
            var newFolderName by remember(state.showNewFolderDialog) { mutableStateOf("") }
            val newFolderTarget = activeFolder?.takeIf { it.source == FileSource.Local }
                ?: viewModel.rootLocalLocation()
            MochiDialog(
                visible = state.showNewFolderDialog,
                onDismissRequest = { viewModel.dismissNewFolderDialog() },
                title = s.newFolder,
                actions = persistentListOf(
                    MochiDialogAction(
                        label = s.cancel,
                        role = MochiDialogActionRole.Cancel,
                        onClick = { viewModel.dismissNewFolderDialog() }
                    ),
                    MochiDialogAction(
                        label = s.create,
                        role = MochiDialogActionRole.Primary,
                        enabled = newFolderName.isNotBlank(),
                        onClick = {
                            viewModel.createFolder(newFolderName, File(newFolderTarget.path), newFolderTarget)
                        }
                    )
                )
            ) {
                MochiDialogTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    placeholder = s.newFolderPlaceholder
                )
            }

            // Rename dialog
            val renameTarget = state.renameTarget
            var renameValue by remember(renameTarget?.id) { mutableStateOf(renameTarget?.name.orEmpty()) }
            MochiDialog(
                visible = renameTarget != null,
                onDismissRequest = { viewModel.dismissRename() },
                title = s.rename,
                actions = persistentListOf(
                    MochiDialogAction(
                        label = s.cancel,
                        role = MochiDialogActionRole.Cancel,
                        onClick = { viewModel.dismissRename() }
                    ),
                    MochiDialogAction(
                        label = s.save,
                        role = MochiDialogActionRole.Primary,
                        enabled = renameTarget != null && renameValue.isNotBlank() && renameValue != renameTarget.name,
                        onClick = { viewModel.confirmRename(renameValue, activeFolder) }
                    )
                )
            ) {
                MochiDialogTextField(
                    value = renameValue,
                    onValueChange = { renameValue = it },
                    placeholder = s.renamePlaceholder
                )
            }

            // Delete confirmation dialog
            val deleteTarget = state.deleteTarget
            MochiDialog(
                visible = deleteTarget != null,
                onDismissRequest = { viewModel.dismissDelete() },
                title = deleteTarget?.let { s.deleteTitle(it.name) } ?: "",
                message = if (deleteTarget?.isDirectory == true) {
                    s.deleteFolderMessage
                } else {
                    s.deleteFileMessage
                },
                actions = persistentListOf(
                    MochiDialogAction(
                        label = s.cancel,
                        role = MochiDialogActionRole.Cancel,
                        onClick = { viewModel.dismissDelete() }
                    ),
                    MochiDialogAction(
                        label = s.delete,
                        role = MochiDialogActionRole.Destructive,
                        onClick = { viewModel.confirmDelete(activeFolder) }
                    )
                )
            )

            MochiToastHost(
                state = toastState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
