package com.example.data

import android.net.Uri
import androidx.compose.runtime.Immutable

enum class AppAppearance(val label: String, val subtitle: String) {
    Ios("iOS", "Paleta del sistema Apple y materiales translúcidos"),
    Mochi("Mochi", "Colores dinámicos de semilla y geometría continua"),
    Nothing("Nothing", "Contraste monocromo con matriz de puntos y acento rojo")
}

enum class ThemeMode(val label: String) {
    System("Sistema"),
    Light("Claro"),
    Dark("Oscuro")
}

enum class GlassPreset(val label: String) {
    Regular("Normal"),
    Thick("Grueso"),
    Frosted("Esmerilado")
}

enum class TabLabelMode(val label: String, val subtitle: String) {
    SelectedOnly("Solo seleccionada", "Se expande la pestaña activa con icono y texto"),
    All("Todas", "Muestra icono y etiqueta en las tres pestañas"),
    IconsOnly("Solo iconos", "Cápsula compacta sin texto")
}

enum class FileViewMode(val label: String) {
    Grid("Cuadrícula"),
    List("Lista")
}

enum class GridSize(val label: String, val compactColumns: Int, val mediumColumns: Int, val expandedColumns: Int) {
    Large("Grande", 2, 3, 4),
    Medium("Media", 3, 4, 5),
    Small("Pequeña", 4, 5, 6)
}

enum class AppLanguage {
    System,
    Es,
    En
}

enum class SortOrder(val label: String) {
    Newest("Más recientes"),
    Oldest("Más antiguos"),
    NameAsc("Nombre (A–Z)"),
    SizeDesc("Mayor tamaño")
}

enum class MochiAccentSeed(val label: String, val argb: Long) {
    Blue("Azul", 0xFF007AFF),
    Indigo("Índigo", 0xFF5856D6),
    Emerald("Esmeralda", 0xFF10B981),
    Amber("Ámbar", 0xFFF59E0B),
    Coral("Coral", 0xFFFF5A5F),
    Violet("Violeta", 0xFF8B5CF6)
}

enum class CategoryGroup(val title: String) {
    CapturesAndDownloads("Capturas y descargas"),
    Documents("Documentos"),
    Media("Multimedia"),
    ArchivesAndDev("Archivos y desarrollo")
}

enum class FileCategory(
    val id: String,
    val label: String,
    val subtitle: String,
    val lucideIcon: String,
    val group: CategoryGroup,
    val extensions: Set<String> = emptySet(),
    val defaultVisible: Boolean = true
) {
    Screenshots(
        id = "screenshots",
        label = "Capturas de pantalla",
        subtitle = "Imágenes guardadas en Screenshots o con prefijo Screenshot",
        lucideIcon = "scan",
        group = CategoryGroup.CapturesAndDownloads,
        defaultVisible = true
    ),
    TempDownloads(
        id = "temp_downloads",
        label = "Descargas temporales",
        subtitle = ".tmp, .part, .crdownload",
        lucideIcon = "clock",
        group = CategoryGroup.CapturesAndDownloads,
        extensions = setOf("tmp", "part", "crdownload", "download"),
        defaultVisible = false
    ),
    Hidden(
        id = "hidden",
        label = "Archivos ocultos",
        subtitle = "Archivos que empiezan por punto (.)",
        lucideIcon = "eye-off",
        group = CategoryGroup.CapturesAndDownloads,
        defaultVisible = false
    ),
    Pdf(
        id = "pdf",
        label = "Documentos PDF",
        subtitle = ".pdf",
        lucideIcon = "file-text",
        group = CategoryGroup.Documents,
        extensions = setOf("pdf")
    ),
    WordDocs(
        id = "word_docs",
        label = "Documentos de texto",
        subtitle = ".doc, .docx, .odt, .rtf",
        lucideIcon = "file-type",
        group = CategoryGroup.Documents,
        extensions = setOf("doc", "docx", "odt", "rtf")
    ),
    Spreadsheets(
        id = "spreadsheets",
        label = "Hojas de cálculo",
        subtitle = ".xls, .xlsx, .csv, .ods",
        lucideIcon = "table",
        group = CategoryGroup.Documents,
        extensions = setOf("xls", "xlsx", "csv", "ods", "tsv")
    ),
    Presentations(
        id = "presentations",
        label = "Presentaciones",
        subtitle = ".ppt, .pptx, .odp, .key",
        lucideIcon = "presentation",
        group = CategoryGroup.Documents,
        extensions = setOf("ppt", "pptx", "odp", "key")
    ),
    Ebooks(
        id = "ebooks",
        label = "Libros electrónicos",
        subtitle = ".epub, .mobi, .azw3",
        lucideIcon = "book-open",
        group = CategoryGroup.Documents,
        extensions = setOf("epub", "mobi", "azw3", "fb2")
    ),
    PlainText(
        id = "plain_text",
        label = "Notas y texto plano",
        subtitle = ".txt, .md, .log",
        lucideIcon = "file-pen",
        group = CategoryGroup.Documents,
        extensions = setOf("txt", "md", "markdown", "log", "ini", "cfg")
    ),
    Images(
        id = "images",
        label = "Imágenes y fotos",
        subtitle = ".jpg, .png, .webp, .heic, .gif",
        lucideIcon = "image",
        group = CategoryGroup.Media,
        extensions = setOf("jpg", "jpeg", "png", "webp", "heic", "heif", "gif", "bmp", "avif")
    ),
    Vectors(
        id = "vectors",
        label = "Gráficos vectoriales",
        subtitle = ".svg, .eps",
        lucideIcon = "pen-tool",
        group = CategoryGroup.Media,
        extensions = setOf("svg", "eps")
    ),
    Videos(
        id = "videos",
        label = "Vídeos",
        subtitle = ".mp4, .mkv, .mov, .webm",
        lucideIcon = "video",
        group = CategoryGroup.Media,
        extensions = setOf("mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v")
    ),
    Audio(
        id = "audio",
        label = "Audio y música",
        subtitle = ".mp3, .wav, .flac, .m4a, .aac",
        lucideIcon = "music",
        group = CategoryGroup.Media,
        extensions = setOf("mp3", "wav", "flac", "m4a", "ogg", "aac", "wma")
    ),
    VoiceNotes(
        id = "voice_notes",
        label = "Notas de voz",
        subtitle = ".opus, .amr, grabaciones",
        lucideIcon = "mic",
        group = CategoryGroup.Media,
        extensions = setOf("opus", "amr", "3ga")
    ),
    Archives(
        id = "archives",
        label = "Archivos comprimidos",
        subtitle = ".zip, .rar, .7z, .tar, .gz",
        lucideIcon = "archive",
        group = CategoryGroup.ArchivesAndDev,
        extensions = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")
    ),
    Installers(
        id = "installers",
        label = "Instaladores Android",
        subtitle = ".apk, .xapk, .apkm, .aab",
        lucideIcon = "package",
        group = CategoryGroup.ArchivesAndDev,
        extensions = setOf("apk", "xapk", "apkm", "aab")
    ),
    Code(
        id = "code",
        label = "Código fuente",
        subtitle = ".kt, .java, .py, .js, .ts, .html, .css",
        lucideIcon = "code",
        group = CategoryGroup.ArchivesAndDev,
        extensions = setOf("kt", "kts", "java", "py", "js", "ts", "tsx", "jsx", "html", "htm", "css", "c", "cpp", "rs", "go", "sh")
    ),
    DataConfig(
        id = "data_config",
        label = "Datos y configuración",
        subtitle = ".json, .xml, .yaml, .toml, .sql",
        lucideIcon = "braces",
        group = CategoryGroup.ArchivesAndDev,
        extensions = setOf("json", "xml", "yaml", "yml", "toml", "sql", "gradle", "properties")
    ),
    Fonts(
        id = "fonts",
        label = "Fuentes tipográficas",
        subtitle = ".ttf, .otf, .woff, .woff2",
        lucideIcon = "type",
        group = CategoryGroup.ArchivesAndDev,
        extensions = setOf("ttf", "otf", "woff", "woff2")
    ),
    Other(
        id = "other",
        label = "Otros archivos",
        subtitle = "Cualquier otra extensión no listada",
        lucideIcon = "file",
        group = CategoryGroup.ArchivesAndDev
    );

    companion object {
        val defaultHiddenIds: Set<String> = entries.filterNot { it.defaultVisible }.map { it.id }.toSet()

        fun classify(name: String, parentPath: String): FileCategory {
            if (name.startsWith(".")) return Hidden
            val lowerName = name.lowercase()
            val lowerParent = parentPath.lowercase()
            val ext = lowerName.substringAfterLast('.', "")

            val isScreenshotName = lowerName.startsWith("screenshot") ||
                lowerName.startsWith("captura") ||
                lowerName.contains("screen_shot") ||
                lowerParent.contains("screenshot") ||
                lowerParent.contains("captura")

            if (isScreenshotName && ext in Images.extensions) {
                return Screenshots
            }
            if (lowerName.startsWith("voice") || lowerName.startsWith("nota_de_voz") ||
                lowerName.startsWith("grabacion") || lowerParent.contains("recordings")
            ) {
                if (ext in Audio.extensions || ext in VoiceNotes.extensions) return VoiceNotes
            }
            return entries.firstOrNull { ext.isNotEmpty() && ext in it.extensions } ?: Other
        }
    }
}

enum class FileSource {
    Local,
    SafTree
}

@Immutable
data class FileEntry(
    val id: String,
    val name: String,
    val path: String,
    val parentPath: String,
    val folderLabel: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val mimeType: String,
    val category: FileCategory,
    val source: FileSource,
    val uriString: String,
    val childCount: Int = 0
) {
    val extension: String
        get() = if (isDirectory) "" else name.substringAfterLast('.', "").uppercase()

    val isImagePreviewable: Boolean
        get() = !isDirectory && (category == FileCategory.Images || category == FileCategory.Screenshots)

    val isTextPreviewable: Boolean
        get() = !isDirectory && category in setOf(
            FileCategory.PlainText,
            FileCategory.Code,
            FileCategory.DataConfig,
            FileCategory.Spreadsheets,
            FileCategory.Vectors
        ) && sizeBytes <= 256 * 1024L

    val uri: Uri
        get() = Uri.parse(uriString)
}

@Immutable
data class LinkedTree(
    val uriString: String,
    val displayName: String
)

@Immutable
data class DayGroup(
    val key: String,
    val title: String,
    val files: List<FileEntry>,
    val representativeMillis: Long = 0L
)

@Immutable
data class AppSettings(
    val appearance: AppAppearance = AppAppearance.Ios,
    val themeMode: ThemeMode = ThemeMode.System,
    val accentSeed: MochiAccentSeed = MochiAccentSeed.Blue,
    val liquidGlass: Boolean = false,
    val scrollEdgeBlur: Boolean = true,
    val glassPreset: GlassPreset = GlassPreset.Regular,
    val tabLabelMode: TabLabelMode = TabLabelMode.SelectedOnly,
    val viewMode: FileViewMode = FileViewMode.Grid,
    val gridSize: GridSize = GridSize.Medium,
    val language: AppLanguage = AppLanguage.System,
    val sortOrder: SortOrder = SortOrder.Newest,
    val showFolderLabel: Boolean = true,
    val hiddenCategoryIds: Set<String> = FileCategory.defaultHiddenIds,
    val linkedTrees: List<LinkedTree> = emptyList(),
    val glassWarningAccepted: Boolean = false
) {
    fun isCategoryVisible(category: FileCategory): Boolean = category.id !in hiddenCategoryIds
}

@Immutable
data class FilePreviewData(
    val entry: FileEntry,
    val textContent: String? = null,
    val zipEntries: List<String> = emptyList(),
    val zipTotalCount: Int = 0,
    val imageDimensions: String? = null
)
