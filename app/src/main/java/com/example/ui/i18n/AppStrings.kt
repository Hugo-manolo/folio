package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppAppearance
import com.example.data.AppLanguage
import com.example.data.CategoryGroup
import com.example.data.FileCategory
import com.example.data.FileViewMode
import com.example.data.GlassPreset
import com.example.data.GridSize
import com.example.data.MochiAccentSeed
import com.example.data.SortOrder
import com.example.data.ThemeMode
import com.example.ui.screens.QuickCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AppStrings(
    val isEnglish: Boolean,
    val locale: Locale,
    // Tabs
    val tabFiles: String,
    val tabFolders: String,
    val tabSearch: String,
    // Common
    val back: String,
    val cancel: String,
    val save: String,
    val create: String,
    val delete: String,
    val close: String,
    val open: String,
    val share: String,
    val rename: String,
    val selected: String,
    val enable: String,
    val moreOptions: String,
    // Files screen
    val menuInterface: String,
    val menuSettings: String,
    val emptyFilesTitle: String,
    val emptyFilesFilteredMsg: (Int) -> String,
    val emptyFilesDefaultMsg: String,
    val showAllButton: String,
    val importFile: String,
    val today: String,
    val yesterday: String,
    val itemCountShort: (Int) -> String,
    val itemCountLong: (Int) -> String,
    val fileCountLabel: (Int) -> String,
    val perRowLabel: (Int) -> String,
    // Folders screen
    val addFolderOrFile: String,
    val newFolder: String,
    val linkDeviceFolder: String,
    val linkFolderShort: String,
    val linkedStatus: String,
    val downloads: String,
    val myPhone: String,
    val sourcesHeader: String,
    val camera: String,
    val screenshotsSource: String,
    val recorder: String,
    val emptyCategoryTitle: String,
    val emptyCategoryMsg: (String) -> String,
    val emptyFolderTitle: String,
    val emptyFolderLocalMsg: String,
    val emptyFolderSafMsg: String,
    val foldersHeader: String,
    val filesHeader: String,
    val folderLabel: String,
    // Search screen
    val searchPlaceholder: String,
    val allChip: String,
    val searchEmptyTitle: String,
    val searchEmptyQueryMsg: (String) -> String,
    val searchEmptyHintMsg: String,
    val allContentHeader: String,
    val resultCountLabel: (Int) -> String,
    // Interface screen
    val interfaceTitle: String,
    val languageSectionHeader: String,
    val languageSystem: String,
    val viewSectionHeader: String,
    val viewListFooter: String,
    val viewGridFooter: String,
    val gridSizeTitle: String,
    val appearanceSectionHeader: String,
    val accentColorHeader: String,
    val materialsSectionHeader: String,
    val materialsFooter: String,
    val liquidGlass: String,
    val scrollEdgeBlur: String,
    // Settings screen
    val settingsTitle: String,
    val mainViewHeader: String,
    val mainViewFooter: String,
    val showFolderLabelTitle: String,
    val showAllCategories: String,
    val hideAllCategories: String,
    val resetFiltersDefault: String,
    val sortHeader: String,
    val linkedTreesHeader: String,
    val unlinkAction: String,
    val localStorageHeader: String,
    val localStorageFooter: String,
    val restoreStarterFiles: String,
    // Preview sheet
    val previewCategory: String,
    val previewSize: String,
    val previewDimensions: String,
    val previewContents: String,
    val previewContentsCount: (Int) -> String,
    val previewFolder: String,
    val previewModified: String,
    val previewFormat: String,
    // Dialogs
    val glassDialogTitle: String,
    val glassDialogMessage: String,
    val newFolderPlaceholder: String,
    val renamePlaceholder: String,
    val deleteTitle: (String) -> String,
    val deleteFolderMessage: String,
    val deleteFileMessage: String,
    // Toasts / errors
    val errNoAppToOpen: String,
    val errShareFailed: String
) {
    fun appearanceSubtitle(appearance: AppAppearance): String = when (appearance) {
        AppAppearance.Ios -> if (isEnglish) "Apple system palette and translucent materials" else "Paleta del sistema Apple y materiales translúcidos"
        AppAppearance.Mochi -> if (isEnglish) "Dynamic seed colors and continuous geometry" else "Colores dinámicos de semilla y geometría continua"
        AppAppearance.Nothing -> if (isEnglish) "Monochrome contrast with dot matrix and red accent" else "Contraste monocromo con matriz de puntos y acento rojo"
    }

    fun themeModeLabel(mode: ThemeMode): String = when (mode) {
        ThemeMode.System -> if (isEnglish) "System" else "Sistema"
        ThemeMode.Light -> if (isEnglish) "Light" else "Claro"
        ThemeMode.Dark -> if (isEnglish) "Dark" else "Oscuro"
    }

    fun glassPresetLabel(preset: GlassPreset): String = when (preset) {
        GlassPreset.Regular -> if (isEnglish) "Regular" else "Normal"
        GlassPreset.Thick -> if (isEnglish) "Thick" else "Grueso"
        GlassPreset.Frosted -> if (isEnglish) "Frosted" else "Esmerilado"
    }

    fun viewModeLabel(mode: FileViewMode): String = when (mode) {
        FileViewMode.Grid -> if (isEnglish) "Grid" else "Cuadrícula"
        FileViewMode.List -> if (isEnglish) "List" else "Lista"
    }

    fun gridSizeLabel(size: GridSize): String = when (size) {
        GridSize.Large -> if (isEnglish) "Large" else "Grande"
        GridSize.Medium -> if (isEnglish) "Medium" else "Media"
        GridSize.Small -> if (isEnglish) "Small" else "Pequeña"
    }

    fun accentSeedLabel(seed: MochiAccentSeed): String = when (seed) {
        MochiAccentSeed.Blue -> if (isEnglish) "Blue" else "Azul"
        MochiAccentSeed.Indigo -> if (isEnglish) "Indigo" else "Índigo"
        MochiAccentSeed.Emerald -> if (isEnglish) "Emerald" else "Esmeralda"
        MochiAccentSeed.Amber -> if (isEnglish) "Amber" else "Ámbar"
        MochiAccentSeed.Coral -> if (isEnglish) "Coral" else "Coral"
        MochiAccentSeed.Violet -> if (isEnglish) "Violet" else "Violeta"
    }

    fun sortOrderLabel(order: SortOrder): String = when (order) {
        SortOrder.Newest -> if (isEnglish) "Newest first" else "Más recientes"
        SortOrder.Oldest -> if (isEnglish) "Oldest first" else "Más antiguos"
        SortOrder.NameAsc -> if (isEnglish) "Name (A–Z)" else "Nombre (A–Z)"
        SortOrder.SizeDesc -> if (isEnglish) "Largest first" else "Mayor tamaño"
    }

    fun categoryGroupTitle(group: CategoryGroup): String = when (group) {
        CategoryGroup.CapturesAndDownloads -> if (isEnglish) "Captures & downloads" else "Capturas y descargas"
        CategoryGroup.Documents -> if (isEnglish) "Documents" else "Documentos"
        CategoryGroup.Media -> if (isEnglish) "Media" else "Multimedia"
        CategoryGroup.ArchivesAndDev -> if (isEnglish) "Archives & dev" else "Archivos y desarrollo"
    }

    fun categoryLabel(category: FileCategory): String = when (category) {
        FileCategory.Screenshots -> if (isEnglish) "Screenshots" else "Capturas de pantalla"
        FileCategory.TempDownloads -> if (isEnglish) "Temporary downloads" else "Descargas temporales"
        FileCategory.Hidden -> if (isEnglish) "Hidden files" else "Archivos ocultos"
        FileCategory.Pdf -> if (isEnglish) "PDF documents" else "Documentos PDF"
        FileCategory.WordDocs -> if (isEnglish) "Text documents" else "Documentos de texto"
        FileCategory.Spreadsheets -> if (isEnglish) "Spreadsheets" else "Hojas de cálculo"
        FileCategory.Presentations -> if (isEnglish) "Presentations" else "Presentaciones"
        FileCategory.Ebooks -> if (isEnglish) "E-books" else "Libros electrónicos"
        FileCategory.PlainText -> if (isEnglish) "Notes & plain text" else "Notas y texto plano"
        FileCategory.Images -> if (isEnglish) "Images & photos" else "Imágenes y fotos"
        FileCategory.Vectors -> if (isEnglish) "Vector graphics" else "Gráficos vectoriales"
        FileCategory.Videos -> if (isEnglish) "Videos" else "Vídeos"
        FileCategory.Audio -> if (isEnglish) "Audio & music" else "Audio y música"
        FileCategory.VoiceNotes -> if (isEnglish) "Voice notes" else "Notas de voz"
        FileCategory.Archives -> if (isEnglish) "Compressed archives" else "Archivos comprimidos"
        FileCategory.Installers -> if (isEnglish) "Android installers" else "Instaladores Android"
        FileCategory.Code -> if (isEnglish) "Source code" else "Código fuente"
        FileCategory.DataConfig -> if (isEnglish) "Data & config" else "Datos y configuración"
        FileCategory.Fonts -> if (isEnglish) "Fonts" else "Fuentes tipográficas"
        FileCategory.Other -> if (isEnglish) "Other files" else "Otros archivos"
    }

    fun categoryShortLabel(category: FileCategory): String {
        val label = categoryLabel(category)
        return label.substringBefore(" y ").substringBefore(" & ")
    }

    fun categorySubtitle(category: FileCategory): String = when (category) {
        FileCategory.Screenshots -> if (isEnglish) "Images saved in Screenshots or named Screenshot" else "Imágenes guardadas en Screenshots o con prefijo Screenshot"
        FileCategory.Hidden -> if (isEnglish) "Files starting with a dot (.)" else "Archivos que empiezan por punto (.)"
        FileCategory.VoiceNotes -> if (isEnglish) ".opus, .amr, recordings" else ".opus, .amr, grabaciones"
        FileCategory.Other -> if (isEnglish) "Any other unlisted extension" else "Cualquier otra extensión no listada"
        else -> category.subtitle
    }

    fun quickCategoryLabel(category: QuickCategory): String = when (category) {
        QuickCategory.Documents -> if (isEnglish) "Documents" else "Documentos"
        QuickCategory.Images -> if (isEnglish) "Images" else "Imágenes"
        QuickCategory.Videos -> if (isEnglish) "Videos" else "Vídeos"
        QuickCategory.Music -> if (isEnglish) "Music" else "Música"
        QuickCategory.Archives -> if (isEnglish) "Archives" else "Archivos"
        QuickCategory.Apks -> "APKs"
        QuickCategory.Recorder -> if (isEnglish) "Recorder" else "Grabadora"
    }

    fun formatDayHeader(key: String, representativeMillis: Long, fallbackTitle: String): String {
        if (key == "all") {
            return SortOrder.entries.firstOrNull { it.label == fallbackTitle }
                ?.let { sortOrderLabel(it) }
                ?: fallbackTitle
        }
        if (representativeMillis <= 0L) return fallbackTitle
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = todayCal.timeInMillis
        val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
        return when {
            representativeMillis >= todayStart -> today
            representativeMillis >= yesterdayStart -> yesterday
            else -> {
                val pattern = if (isEnglish) "EEEE, MMMM d" else "EEEE, d 'de' MMMM"
                SimpleDateFormat(pattern, locale)
                    .format(Date(representativeMillis))
                    .replaceFirstChar { it.uppercase(locale) }
            }
        }
    }

    fun formatFullDate(millis: Long): String {
        val pattern = if (isEnglish) "MMM d, yyyy, HH:mm" else "d MMM yyyy, HH:mm"
        return SimpleDateFormat(pattern, locale).format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        return SimpleDateFormat("HH:mm", locale).format(Date(millis))
    }
}

val SpanishStrings = AppStrings(
    isEnglish = false,
    locale = Locale("es", "ES"),
    tabFiles = "Archivos",
    tabFolders = "Carpetas",
    tabSearch = "Buscar",
    back = "Atrás",
    cancel = "Cancelar",
    save = "Guardar",
    create = "Crear",
    delete = "Eliminar",
    close = "Cerrar",
    open = "Abrir",
    share = "Compartir",
    rename = "Renombrar",
    selected = "Seleccionado",
    enable = "Activar",
    moreOptions = "Más opciones",
    menuInterface = "Interfaz",
    menuSettings = "Ajustes",
    emptyFilesTitle = "Sin archivos visibles",
    emptyFilesFilteredMsg = { n -> "Hay $n archivos ocultos por tus filtros actuales." },
    emptyFilesDefaultMsg = "Importa un archivo o vincula una carpeta desde Carpetas.",
    showAllButton = "Mostrar todo",
    importFile = "Importar archivo",
    today = "Hoy",
    yesterday = "Ayer",
    itemCountShort = { n -> if (n == 1) "1 elem." else "$n elem." },
    itemCountLong = { n -> if (n == 1) "1 elemento" else "$n elementos" },
    fileCountLabel = { n -> if (n == 1) "1 archivo" else "$n archivos" },
    perRowLabel = { n -> "$n por fila" },
    addFolderOrFile = "Añadir carpeta o archivo",
    newFolder = "Nueva carpeta",
    linkDeviceFolder = "Vincular carpeta del móvil",
    linkFolderShort = "Vincular carpeta",
    linkedStatus = "Vinculada",
    downloads = "Descargas",
    myPhone = "Mi teléfono",
    sourcesHeader = "Fuentes",
    camera = "Cámara",
    screenshotsSource = "Capturas de pantalla",
    recorder = "Grabadora",
    emptyCategoryTitle = "Sin archivos",
    emptyCategoryMsg = { label -> "No hay elementos en ${label.lowercase()} todavía." },
    emptyFolderTitle = "Carpeta vacía",
    emptyFolderLocalMsg = "Crea una subcarpeta o importa un archivo en esta ubicación.",
    emptyFolderSafMsg = "No hay elementos legibles en esta carpeta vinculada.",
    foldersHeader = "Carpetas",
    filesHeader = "Archivos",
    folderLabel = "Carpeta",
    searchPlaceholder = "Buscar archivos, carpetas o extensiones",
    allChip = "Todo",
    searchEmptyTitle = "Sin resultados",
    searchEmptyQueryMsg = { q -> "No se encontraron archivos para \"$q\"." },
    searchEmptyHintMsg = "Escribe un nombre, extensión o elige una categoría.",
    allContentHeader = "Todo el contenido",
    resultCountLabel = { n -> if (n == 1) "1 resultado" else "$n resultados" },
    interfaceTitle = "Interfaz",
    languageSectionHeader = "Idioma",
    languageSystem = "Sistema",
    viewSectionHeader = "Vista de archivos",
    viewListFooter = "Muestra los archivos en filas con miniatura, nombre y tamaño.",
    viewGridFooter = "Ajusta el tamaño de los cuadrados en Archivos, Carpetas y Buscar.",
    gridSizeTitle = "Tamaño de la cuadrícula",
    appearanceSectionHeader = "Apariencia",
    accentColorHeader = "Color de acento",
    materialsSectionHeader = "Materiales",
    materialsFooter = "Activa cristal translúcido en barras flotantes, menús y hojas modales.",
    liquidGlass = "Liquid Glass",
    scrollEdgeBlur = "Desenfoque de bordes",
    settingsTitle = "Ajustes",
    mainViewHeader = "Vista principal de Archivos",
    mainViewFooter = "Desactiva las categorías que no quieras ver en la lista diaria de descargas y recientes.",
    showFolderLabelTitle = "Mostrar carpeta de origen",
    showAllCategories = "Mostrar todas las categorías",
    hideAllCategories = "Ocultar todas las categorías",
    resetFiltersDefault = "Restablecer filtros por defecto",
    sortHeader = "Ordenación",
    linkedTreesHeader = "Carpetas vinculadas",
    unlinkAction = "Desvincular",
    localStorageHeader = "Almacenamiento local",
    localStorageFooter = "Vuelve a crear los archivos locales de ejemplo sin borrar tus carpetas vinculadas.",
    restoreStarterFiles = "Restaurar archivos de ejemplo",
    previewCategory = "Categoría",
    previewSize = "Tamaño",
    previewDimensions = "Dimensiones",
    previewContents = "Contenido",
    previewContentsCount = { n -> if (n == 1) "1 archivo" else "$n archivos" },
    previewFolder = "Carpeta",
    previewModified = "Modificado",
    previewFormat = "Formato",
    glassDialogTitle = "Activar Liquid Glass",
    glassDialogMessage = "Los efectos de refracción en tiempo real aumentan el uso de GPU y pueden incrementar el consumo de batería en algunos dispositivos.",
    newFolderPlaceholder = "Nombre de la carpeta",
    renamePlaceholder = "Nuevo nombre",
    deleteTitle = { name -> "Eliminar $name" },
    deleteFolderMessage = "Esta carpeta y todo su contenido se eliminarán definitivamente.",
    deleteFileMessage = "El archivo se eliminará definitivamente del almacenamiento.",
    errNoAppToOpen = "No hay una app disponible para abrir este formato",
    errShareFailed = "No se pudo compartir este archivo"
)

val EnglishStrings = AppStrings(
    isEnglish = true,
    locale = Locale.US,
    tabFiles = "Files",
    tabFolders = "Folders",
    tabSearch = "Search",
    back = "Back",
    cancel = "Cancel",
    save = "Save",
    create = "Create",
    delete = "Delete",
    close = "Close",
    open = "Open",
    share = "Share",
    rename = "Rename",
    selected = "Selected",
    enable = "Enable",
    moreOptions = "More options",
    menuInterface = "Interface",
    menuSettings = "Settings",
    emptyFilesTitle = "No visible files",
    emptyFilesFilteredMsg = { n -> "$n files are hidden by your current filters." },
    emptyFilesDefaultMsg = "Import a file or link a folder from Folders.",
    showAllButton = "Show all",
    importFile = "Import file",
    today = "Today",
    yesterday = "Yesterday",
    itemCountShort = { n -> if (n == 1) "1 item" else "$n items" },
    itemCountLong = { n -> if (n == 1) "1 item" else "$n items" },
    fileCountLabel = { n -> if (n == 1) "1 file" else "$n files" },
    perRowLabel = { n -> "$n per row" },
    addFolderOrFile = "Add folder or file",
    newFolder = "New folder",
    linkDeviceFolder = "Link device folder",
    linkFolderShort = "Link folder",
    linkedStatus = "Linked",
    downloads = "Downloads",
    myPhone = "My phone",
    sourcesHeader = "Sources",
    camera = "Camera",
    screenshotsSource = "Screenshots",
    recorder = "Recorder",
    emptyCategoryTitle = "No files",
    emptyCategoryMsg = { label -> "There are no items in ${label.lowercase()} yet." },
    emptyFolderTitle = "Empty folder",
    emptyFolderLocalMsg = "Create a subfolder or import a file in this location.",
    emptyFolderSafMsg = "There are no readable items in this linked folder.",
    foldersHeader = "Folders",
    filesHeader = "Files",
    folderLabel = "Folder",
    searchPlaceholder = "Search files, folders, or extensions",
    allChip = "All",
    searchEmptyTitle = "No results",
    searchEmptyQueryMsg = { q -> "No files matched \"$q\"." },
    searchEmptyHintMsg = "Type a name, extension, or choose a category.",
    allContentHeader = "All files",
    resultCountLabel = { n -> if (n == 1) "1 result" else "$n results" },
    interfaceTitle = "Interface",
    languageSectionHeader = "Language",
    languageSystem = "System",
    viewSectionHeader = "File view",
    viewListFooter = "Shows files as rows with thumbnail, name, and size.",
    viewGridFooter = "Adjust tile size in Files, Folders, and Search.",
    gridSizeTitle = "Grid size",
    appearanceSectionHeader = "Appearance",
    accentColorHeader = "Accent color",
    materialsSectionHeader = "Materials",
    materialsFooter = "Enable translucent glass on floating bars, menus, and sheets.",
    liquidGlass = "Liquid Glass",
    scrollEdgeBlur = "Scroll edge blur",
    settingsTitle = "Settings",
    mainViewHeader = "Files main view",
    mainViewFooter = "Turn off categories you do not want in the daily recents and downloads view.",
    showFolderLabelTitle = "Show source folder",
    showAllCategories = "Show all categories",
    hideAllCategories = "Hide all categories",
    resetFiltersDefault = "Reset filters to default",
    sortHeader = "Sorting",
    linkedTreesHeader = "Linked folders",
    unlinkAction = "Unlink",
    localStorageHeader = "Local storage",
    localStorageFooter = "Recreate starter sample files without removing your linked folders.",
    restoreStarterFiles = "Restore sample files",
    previewCategory = "Category",
    previewSize = "Size",
    previewDimensions = "Dimensions",
    previewContents = "Contents",
    previewContentsCount = { n -> if (n == 1) "1 file" else "$n files" },
    previewFolder = "Folder",
    previewModified = "Modified",
    previewFormat = "Format",
    glassDialogTitle = "Enable Liquid Glass",
    glassDialogMessage = "Real-time refraction increases GPU usage and may affect battery life on some devices.",
    newFolderPlaceholder = "Folder name",
    renamePlaceholder = "New name",
    deleteTitle = { name -> "Delete $name" },
    deleteFolderMessage = "This folder and all its contents will be permanently deleted.",
    deleteFileMessage = "This file will be permanently deleted from storage.",
    errNoAppToOpen = "No app is available to open this file type",
    errShareFailed = "Could not share this file"
)

fun resolveAppStrings(language: AppLanguage, systemLocale: Locale = Locale.getDefault()): AppStrings {
    return when (language) {
        AppLanguage.Es -> SpanishStrings
        AppLanguage.En -> EnglishStrings
        AppLanguage.System -> if (systemLocale.language.lowercase(Locale.ROOT).startsWith("en")) {
            EnglishStrings
        } else {
            SpanishStrings
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { SpanishStrings }
