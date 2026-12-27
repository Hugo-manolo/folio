package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppAppearance
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.DayGroup
import com.example.data.FileCategory
import com.example.data.FileEntry
import com.example.data.FilePreviewData
import com.example.data.FileSource
import com.example.data.FileViewMode
import com.example.data.GlassPreset
import com.example.data.GridSize
import com.example.data.LinkedTree
import com.example.data.MochiAccentSeed
import com.example.data.SettingsRepository
import com.example.data.SortOrder
import com.example.data.StorageRepository
import com.example.data.TabLabelMode
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

data class FolderLocation(
    val id: String,
    val title: String,
    val path: String,
    val source: FileSource,
    val isRoot: Boolean = false
)

data class FileUiState(
    val isLoading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val allFiles: List<FileEntry> = emptyList(),
    val visibleDayGroups: List<DayGroup> = emptyList(),
    val visibleFileCount: Int = 0,
    val hiddenFileCount: Int = 0,
    val categoryCounts: Map<FileCategory, Int> = emptyMap(),
    val localFolders: List<FileEntry> = emptyList(),
    val localRootSizeBytes: Long = 0L,
    val localRootFileCount: Int = 0,
    val searchQuery: String = "",
    val searchCategoryFilter: FileCategory? = null,
    val searchResults: List<FileEntry> = emptyList(),
    val previewData: FilePreviewData? = null,
    val isPreviewOpen: Boolean = false,
    val renameTarget: FileEntry? = null,
    val deleteTarget: FileEntry? = null,
    val showNewFolderDialog: Boolean = false,
    val showGlassWarningDialog: Boolean = false
)

class FileViewModel(application: Application) : AndroidViewModel(application) {

    val storage = StorageRepository(application)
    private val settingsRepo = SettingsRepository(application)

    private val _uiState = MutableStateFlow(FileUiState())
    val uiState: StateFlow<FileUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _folderContents = MutableStateFlow<Map<String, List<FileEntry>>>(emptyMap())
    val folderContents: StateFlow<Map<String, List<FileEntry>>> = _folderContents.asStateFlow()

    init {
        viewModelScope.launch {
            storage.ensureInitializedWorkspace()
            settingsRepo.settingsFlow.collectLatest { settings ->
                _uiState.update { state ->
                    applyComputedState(state.copy(settings = settings))
                }
                refreshFiles(settings.linkedTrees)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            refreshFiles(_uiState.value.settings.linkedTrees)
        }
    }

    private suspend fun refreshFiles(linkedTrees: List<LinkedTree>) {
        val all = storage.listAllFiles(linkedTrees)
        val folders = storage.getLocalFolderSummaries()
        val totalSize = storage.getLocalRootTotalSize()
        val totalCount = storage.getLocalRootFileCount()
        _uiState.update { state ->
            applyComputedState(
                state.copy(
                    isLoading = false,
                    allFiles = all,
                    localFolders = folders,
                    localRootSizeBytes = totalSize,
                    localRootFileCount = totalCount
                )
            )
        }
    }

    fun loadFolder(location: FolderLocation) {
        viewModelScope.launch {
            val entries = when (location.source) {
                FileSource.Local -> storage.listLocalDirectory(File(location.path))
                FileSource.SafTree -> storage.listSafDirectory(location.path, location.title)
            }
            _folderContents.update { it + (location.id to entries) }
        }
    }

    fun rootLocalLocation(): FolderLocation = FolderLocation(
        id = "local_root",
        title = "Mi teléfono",
        path = storage.localRoot.absolutePath,
        source = FileSource.Local,
        isRoot = true
    )

    fun downloadsLocation(): FolderLocation = FolderLocation(
        id = "local_downloads",
        title = "Descargas",
        path = File(storage.localRoot, "Descargas").absolutePath,
        source = FileSource.Local
    )

    fun screenshotsLocation(): FolderLocation = FolderLocation(
        id = "local_screenshots",
        title = "Capturas de pantalla",
        path = File(storage.localRoot, "Imágenes/Screenshots").absolutePath,
        source = FileSource.Local
    )

    fun cameraLocation(): FolderLocation = FolderLocation(
        id = "local_camera",
        title = "Cámara",
        path = File(storage.localRoot, "Imágenes").absolutePath,
        source = FileSource.Local
    )

    fun filesForCategories(categories: Set<FileCategory>): List<FileEntry> {
        return _uiState.value.allFiles
            .filter { it.category in categories }
            .sortedByDescending { it.lastModifiedMillis }
    }

    private fun applyComputedState(state: FileUiState): FileUiState {
        val counts = state.allFiles.groupingBy { it.category }.eachCount()
        val visible = state.allFiles.filter { state.settings.isCategoryVisible(it.category) }
        val sortedVisible = sortEntries(visible, state.settings.sortOrder)
        val dayGroups = if (state.settings.sortOrder == SortOrder.Newest || state.settings.sortOrder == SortOrder.Oldest) {
            StorageRepository.groupByDay(sortedVisible)
        } else {
            if (sortedVisible.isEmpty()) emptyList()
            else listOf(DayGroup("all", state.settings.sortOrder.label, sortedVisible))
        }

        val query = state.searchQuery.trim().lowercase(Locale.getDefault())
        val catFilter = state.searchCategoryFilter
        val searchMatches = state.allFiles.filter { entry ->
            val matchesCat = catFilter == null || entry.category == catFilter
            val matchesQuery = query.isEmpty() ||
                entry.name.lowercase(Locale.getDefault()).contains(query) ||
                entry.folderLabel.lowercase(Locale.getDefault()).contains(query) ||
                entry.extension.lowercase(Locale.getDefault()).contains(query) ||
                entry.category.label.lowercase(Locale.getDefault()).contains(query)
            matchesCat && matchesQuery
        }.let { sortEntries(it, SortOrder.Newest) }

        return state.copy(
            visibleDayGroups = dayGroups,
            visibleFileCount = visible.size,
            hiddenFileCount = (state.allFiles.size - visible.size).coerceAtLeast(0),
            categoryCounts = counts,
            searchResults = searchMatches
        )
    }

    private fun sortEntries(entries: List<FileEntry>, order: SortOrder): List<FileEntry> {
        return when (order) {
            SortOrder.Newest -> entries.sortedByDescending { it.lastModifiedMillis }
            SortOrder.Oldest -> entries.sortedBy { it.lastModifiedMillis }
            SortOrder.NameAsc -> entries.sortedBy { it.name.lowercase(Locale.getDefault()) }
            SortOrder.SizeDesc -> entries.sortedByDescending { it.sizeBytes }
        }
    }

    // Search
    fun onSearchQueryChange(query: String) {
        _uiState.update { applyComputedState(it.copy(searchQuery = query)) }
    }

    fun onSearchCategorySelect(category: FileCategory?) {
        _uiState.update { state ->
            val next = if (state.searchCategoryFilter == category) null else category
            applyComputedState(state.copy(searchCategoryFilter = next))
        }
    }

    // Preview & File Actions
    fun openPreview(entry: FileEntry) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(previewData = FilePreviewData(entry), isPreviewOpen = true)
            }
            val loaded = storage.loadPreviewData(entry)
            _uiState.update { state ->
                if (state.previewData?.entry?.id == entry.id) {
                    state.copy(previewData = loaded)
                } else state
            }
        }
    }

    fun dismissPreview() {
        _uiState.update { it.copy(isPreviewOpen = false) }
    }

    fun requestRename(entry: FileEntry) {
        _uiState.update { it.copy(renameTarget = entry) }
    }

    fun dismissRename() {
        _uiState.update { it.copy(renameTarget = null) }
    }

    fun confirmRename(newName: String, activeFolder: FolderLocation? = null) {
        val target = _uiState.value.renameTarget ?: return
        _uiState.update { it.copy(renameTarget = null) }
        viewModelScope.launch {
            val result = storage.renameEntry(target, newName)
            result.onSuccess {
                _messages.tryEmit("Renombrado a $newName")
                _uiState.update { it.copy(isPreviewOpen = false) }
                refreshFiles(_uiState.value.settings.linkedTrees)
                activeFolder?.let { loadFolder(it) }
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "No se pudo renombrar")
            }
        }
    }

    fun requestDelete(entry: FileEntry) {
        _uiState.update { it.copy(deleteTarget = entry) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(deleteTarget = null) }
    }

    fun confirmDelete(activeFolder: FolderLocation? = null) {
        val target = _uiState.value.deleteTarget ?: return
        _uiState.update { it.copy(deleteTarget = null) }
        viewModelScope.launch {
            val result = storage.deleteEntry(target)
            result.onSuccess {
                _messages.tryEmit("Eliminado: ${target.name}")
                _uiState.update { it.copy(isPreviewOpen = false) }
                refreshFiles(_uiState.value.settings.linkedTrees)
                activeFolder?.let { loadFolder(it) }
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "No se pudo eliminar")
            }
        }
    }

    fun openNewFolderDialog() {
        _uiState.update { it.copy(showNewFolderDialog = true) }
    }

    fun dismissNewFolderDialog() {
        _uiState.update { it.copy(showNewFolderDialog = false) }
    }

    fun createFolder(name: String, targetDir: File, activeFolder: FolderLocation) {
        _uiState.update { it.copy(showNewFolderDialog = false) }
        viewModelScope.launch {
            storage.createLocalFolder(targetDir, name).onSuccess {
                _messages.tryEmit("Carpeta creada: ${it.name}")
                refreshFiles(_uiState.value.settings.linkedTrees)
                loadFolder(activeFolder)
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "No se pudo crear la carpeta")
            }
        }
    }

    fun importFile(uri: Uri, targetDir: File, activeFolder: FolderLocation? = null) {
        viewModelScope.launch {
            storage.importUriIntoFolder(uri, targetDir).onSuccess { file ->
                _messages.tryEmit("Importado: ${file.name}")
                refreshFiles(_uiState.value.settings.linkedTrees)
                activeFolder?.let { loadFolder(it) }
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "No se pudo importar")
            }
        }
    }

    fun linkSafTree(treeUri: Uri) {
        viewModelScope.launch {
            val name = storage.resolveTreeDisplayName(treeUri)
            settingsRepo.addLinkedTree(LinkedTree(treeUri.toString(), name))
            _messages.tryEmit("Carpeta vinculada: $name")
        }
    }

    fun unlinkSafTree(uriString: String) {
        viewModelScope.launch {
            settingsRepo.removeLinkedTree(uriString)
            _messages.tryEmit("Carpeta desvinculada")
        }
    }

    fun restoreStarterFiles() {
        viewModelScope.launch {
            storage.restoreStarterFiles()
            refreshFiles(_uiState.value.settings.linkedTrees)
            _messages.tryEmit("Archivos de ejemplo restaurados")
        }
    }

    // Settings
    fun setAppearance(appearance: AppAppearance) {
        viewModelScope.launch { settingsRepo.setAppearance(appearance) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setAccentSeed(seed: MochiAccentSeed) {
        viewModelScope.launch { settingsRepo.setAccentSeed(seed) }
    }

    fun toggleLiquidGlass(enabled: Boolean) {
        if (enabled && !_uiState.value.settings.glassWarningAccepted) {
            _uiState.update { it.copy(showGlassWarningDialog = true) }
            return
        }
        viewModelScope.launch { settingsRepo.setLiquidGlass(enabled) }
    }

    fun acceptLiquidGlassWarning() {
        _uiState.update { it.copy(showGlassWarningDialog = false) }
        viewModelScope.launch { settingsRepo.setLiquidGlass(enabled = true, acceptedWarning = true) }
    }

    fun dismissLiquidGlassWarning() {
        _uiState.update { it.copy(showGlassWarningDialog = false) }
    }

    fun setScrollEdgeBlur(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setScrollEdgeBlur(enabled) }
    }

    fun setGlassPreset(preset: GlassPreset) {
        viewModelScope.launch { settingsRepo.setGlassPreset(preset) }
    }

    fun setTabLabelMode(mode: TabLabelMode) {
        viewModelScope.launch { settingsRepo.setTabLabelMode(mode) }
    }

    fun setViewMode(mode: FileViewMode) {
        viewModelScope.launch { settingsRepo.setViewMode(mode) }
    }

    fun setGridSize(size: GridSize) {
        viewModelScope.launch { settingsRepo.setGridSize(size) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepo.setLanguage(language) }
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { settingsRepo.setSortOrder(order) }
    }

    fun setShowFolderLabel(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowFolderLabel(show) }
    }

    fun setCategoryVisible(category: FileCategory, visible: Boolean) {
        viewModelScope.launch { settingsRepo.setCategoryVisible(category, visible) }
    }

    fun setAllCategoriesVisible(visible: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAllCategoriesVisible(visible)
            _messages.tryEmit(if (visible) "Todas las categorías visibles" else "Categorías ocultadas")
        }
    }

    fun resetFiltersToDefault() {
        viewModelScope.launch {
            settingsRepo.resetFiltersToDefault()
            _messages.tryEmit("Filtros restablecidos")
        }
    }

    fun emitMessage(message: String) {
        _messages.tryEmit(message)
    }
}
