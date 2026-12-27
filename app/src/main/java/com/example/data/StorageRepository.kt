package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class StorageRepository(private val context: Context) {

    val localRoot: File
        get() = File(context.filesDir, "Almacenamiento").also { if (!it.exists()) it.mkdirs() }

    private val fileProviderAuthority: String
        get() = "${context.packageName}.fileprovider"

    suspend fun ensureInitializedWorkspace() = withContext(Dispatchers.IO) {
        val marker = File(localRoot, ".folio_initialized")
        if (!marker.exists()) {
            seedRealStarterFiles()
            marker.writeText("1")
        }
    }

    suspend fun restoreStarterFiles() = withContext(Dispatchers.IO) {
        seedRealStarterFiles()
        File(localRoot, ".folio_initialized").writeText("1")
    }

    suspend fun listAllFiles(linkedTrees: List<LinkedTree>): List<FileEntry> = withContext(Dispatchers.IO) {
        val results = mutableListOf<FileEntry>()
        collectLocalFiles(localRoot, results)
        for (tree in linkedTrees) {
            runCatching {
                val doc = DocumentFile.fromTreeUri(context, Uri.parse(tree.uriString))
                if (doc != null && doc.canRead()) {
                    collectSafFiles(doc, tree.displayName, results, depth = 0, maxDepth = 3)
                }
            }
        }
        results
    }

    suspend fun listLocalDirectory(dir: File): List<FileEntry> = withContext(Dispatchers.IO) {
        val safeDir = if (dir.exists() && dir.isDirectory) dir else localRoot
        val children = safeDir.listFiles().orEmpty()
            .filterNot { it.name == ".folio_initialized" }
        val entries = children.map { it.toFileEntry() }
        entries.sortedWith(
            compareByDescending<FileEntry> { it.isDirectory }
                .thenBy { it.name.lowercase(Locale.getDefault()) }
        )
    }

    suspend fun listSafDirectory(treeUriString: String, rootLabel: String): List<FileEntry> = withContext(Dispatchers.IO) {
        val doc = DocumentFile.fromTreeUri(context, Uri.parse(treeUriString))
            ?: DocumentFile.fromSingleUri(context, Uri.parse(treeUriString))
            ?: return@withContext emptyList()
        doc.listFiles().mapNotNull { child ->
            val name = child.name ?: return@mapNotNull null
            val isDir = child.isDirectory
            val uri = child.uri
            FileEntry(
                id = "saf:$uri",
                name = name,
                path = uri.toString(),
                parentPath = treeUriString,
                folderLabel = rootLabel,
                isDirectory = isDir,
                sizeBytes = if (isDir) 0L else child.length(),
                lastModifiedMillis = child.lastModified().takeIf { it > 0 } ?: System.currentTimeMillis(),
                mimeType = child.type ?: guessMime(name),
                category = FileCategory.classify(name, rootLabel),
                source = FileSource.SafTree,
                uriString = uri.toString(),
                childCount = if (isDir) runCatching { child.listFiles().size }.getOrDefault(0) else 0
            )
        }.sortedWith(
            compareByDescending<FileEntry> { it.isDirectory }
                .thenBy { it.name.lowercase(Locale.getDefault()) }
        )
    }

    suspend fun createLocalFolder(parent: File, rawName: String): Result<File> = withContext(Dispatchers.IO) {
        val cleanName = rawName.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_")
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nombre vacío"))
        val target = File(parent, cleanName)
        if (target.exists()) return@withContext Result.failure(IllegalStateException("Ya existe una carpeta con ese nombre"))
        if (target.mkdirs()) Result.success(target)
        else Result.failure(IllegalStateException("No se pudo crear la carpeta"))
    }

    suspend fun importUriIntoFolder(sourceUri: Uri, targetDir: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val resolvedName = queryDisplayName(sourceUri)
                ?: "archivo_${System.currentTimeMillis()}"
            val cleanName = resolvedName.replace(Regex("[/\\\\:*?\"<>|]"), "_")
            val dest = uniqueFile(targetDir, cleanName)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: error("No se pudo leer el archivo seleccionado")
            dest
        }
    }

    suspend fun renameEntry(entry: FileEntry, newRawName: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanName = newRawName.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_")
        if (cleanName.isEmpty()) return@withContext Result.failure(IllegalArgumentException("Nombre vacío"))
        runCatching {
            when (entry.source) {
                FileSource.Local -> {
                    val file = File(entry.path)
                    val target = File(file.parentFile, cleanName)
                    if (target.exists()) error("Ya existe un elemento con ese nombre")
                    if (!file.renameTo(target)) error("No se pudo renombrar")
                }
                FileSource.SafTree -> {
                    val doc = DocumentFile.fromSingleUri(context, entry.uri)
                        ?: error("No se pudo acceder al archivo")
                    if (!doc.renameTo(cleanName)) error("La carpeta vinculada no permite renombrar")
                }
            }
        }
    }

    suspend fun deleteEntry(entry: FileEntry): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            when (entry.source) {
                FileSource.Local -> {
                    val file = File(entry.path)
                    val ok = if (file.isDirectory) file.deleteRecursively() else file.delete()
                    if (!ok) error("No se pudo eliminar")
                }
                FileSource.SafTree -> {
                    val doc = DocumentFile.fromSingleUri(context, entry.uri)
                        ?: error("No se pudo acceder al archivo")
                    if (!doc.delete()) error("No se pudo eliminar el archivo externo")
                }
            }
        }
    }

    suspend fun loadPreviewData(entry: FileEntry): FilePreviewData = withContext(Dispatchers.IO) {
        var textContent: String? = null
        var zipEntries: List<String> = emptyList()
        var zipTotal = 0
        var dims: String? = null

        if (entry.isTextPreviewable) {
            textContent = runCatching {
                when (entry.source) {
                    FileSource.Local -> File(entry.path).readText(StandardCharsets.UTF_8).take(12_000)
                    FileSource.SafTree -> context.contentResolver.openInputStream(entry.uri)
                        ?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText().take(12_000) }
                }
            }.getOrNull()
        } else if (entry.category == FileCategory.Archives && entry.extension == "ZIP" && entry.source == FileSource.Local) {
            runCatching {
                ZipFile(File(entry.path)).use { zip ->
                    val list = zip.entries().toList().map { it.name }
                    zipTotal = list.size
                    zipEntries = list.take(24)
                }
            }
        } else if (entry.isImagePreviewable) {
            dims = runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                when (entry.source) {
                    FileSource.Local -> BitmapFactory.decodeFile(entry.path, opts)
                    FileSource.SafTree -> context.contentResolver.openInputStream(entry.uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    }
                }
                if (opts.outWidth > 0 && opts.outHeight > 0) "${opts.outWidth} × ${opts.outHeight} px" else null
            }.getOrNull()
        }

        FilePreviewData(
            entry = entry,
            textContent = textContent,
            zipEntries = zipEntries,
            zipTotalCount = zipTotal,
            imageDimensions = dims
        )
    }

    fun getShareableUri(entry: FileEntry): Uri {
        return when (entry.source) {
            FileSource.Local -> FileProvider.getUriForFile(context, fileProviderAuthority, File(entry.path))
            FileSource.SafTree -> entry.uri
        }
    }

    fun createOpenIntent(entry: FileEntry): Intent {
        val uri = getShareableUri(entry)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, entry.mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createShareIntent(entry: FileEntry): Intent {
        val uri = getShareableUri(entry)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = entry.mimeType.ifBlank { "*/*" }
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, "Compartir ${entry.name}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun resolveTreeDisplayName(treeUri: Uri): String {
        val doc = DocumentFile.fromTreeUri(context, treeUri)
        val raw = doc?.name
        if (!raw.isNullOrBlank()) return raw
        val seg = treeUri.lastPathSegment ?: return "Carpeta vinculada"
        return seg.substringAfterLast(':').substringAfterLast('/').ifBlank { "Carpeta vinculada" }
    }

    fun getLocalFolderSummaries(): List<FileEntry> {
        val entries = localRoot.listFiles().orEmpty()
            .filter { it.isDirectory && it.name != ".folio_initialized" }
            .map { it.toFileEntry() }
            .sortedBy { it.name.lowercase(Locale.getDefault()) }
        return entries
    }

    fun getLocalRootTotalSize(): Long = localRoot.walkTopDown()
        .filter { it.isFile && it.name != ".folio_initialized" }
        .sumOf { it.length() }

    fun getLocalRootFileCount(): Int = localRoot.walkTopDown()
        .count { it.isFile && it.name != ".folio_initialized" }

    private fun collectLocalFiles(dir: File, out: MutableList<FileEntry>) {
        dir.listFiles().orEmpty().forEach { child ->
            if (child.name == ".folio_initialized") return@forEach
            if (child.isDirectory) {
                collectLocalFiles(child, out)
            } else {
                out.add(child.toFileEntry())
            }
        }
    }

    private fun collectSafFiles(
        dir: DocumentFile,
        folderLabel: String,
        out: MutableList<FileEntry>,
        depth: Int,
        maxDepth: Int
    ) {
        if (depth > maxDepth || out.size > 400) return
        dir.listFiles().forEach { child ->
            val name = child.name ?: return@forEach
            if (child.isDirectory) {
                collectSafFiles(child, name, out, depth + 1, maxDepth)
            } else {
                val uri = child.uri
                out.add(
                    FileEntry(
                        id = "saf:$uri",
                        name = name,
                        path = uri.toString(),
                        parentPath = dir.uri.toString(),
                        folderLabel = folderLabel,
                        isDirectory = false,
                        sizeBytes = child.length(),
                        lastModifiedMillis = child.lastModified().takeIf { it > 0 } ?: System.currentTimeMillis(),
                        mimeType = child.type ?: guessMime(name),
                        category = FileCategory.classify(name, folderLabel),
                        source = FileSource.SafTree,
                        uriString = uri.toString()
                    )
                )
            }
        }
    }

    private fun File.toFileEntry(): FileEntry {
        val parent = parentFile ?: localRoot
        val folderLabel = if (parent.absolutePath == localRoot.absolutePath) "Almacenamiento" else parent.name
        val category = if (isDirectory) FileCategory.Other else FileCategory.classify(name, relativeTo(localRoot).path)
        return FileEntry(
            id = "local:$absolutePath",
            name = name,
            path = absolutePath,
            parentPath = parent.absolutePath,
            folderLabel = folderLabel,
            isDirectory = isDirectory,
            sizeBytes = if (isDirectory) 0L else length(),
            lastModifiedMillis = lastModified(),
            mimeType = if (isDirectory) "resource/folder" else guessMime(name),
            category = category,
            source = FileSource.Local,
            uriString = Uri.fromFile(this).toString(),
            childCount = if (isDirectory) listFiles().orEmpty().count { it.name != ".folio_initialized" } else 0
        )
    }

    private fun uniqueFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val base = name.substringBeforeLast('.')
        val ext = if ('.' in name) ".${name.substringAfterLast('.')}" else ""
        var i = 1
        while (candidate.exists()) {
            candidate = File(dir, "$base ($i)$ext")
            i++
        }
        return candidate
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }

    private fun seedRealStarterFiles() {
        val now = System.currentTimeMillis()
        val hour = 60 * 60 * 1000L
        val day = 24 * hour

        val downloads = File(localRoot, "Descargas").apply { mkdirs() }
        val documents = File(localRoot, "Documentos").apply { mkdirs() }
        val images = File(localRoot, "Imágenes").apply { mkdirs() }
        val screenshots = File(images, "Screenshots").apply { mkdirs() }
        val music = File(localRoot, "Música").apply { mkdirs() }
        val archives = File(localRoot, "Archivos").apply { mkdirs() }
        val projects = File(documents, "Proyectos").apply { mkdirs() }

        // Today
        writePdf(
            File(downloads, "Factura_Diciembre_2026.pdf"),
            "Factura Diciembre 2026 - Resumen de servicios locales",
            now - 1 * hour
        )
        writeImage(
            File(screenshots, "Screenshot_20261227_0942.png"),
            intArrayOf(0xFF1E3A8A.toInt(), 0xFF3B82F6.toInt(), 0xFF93C5FD.toInt()),
            "CAPTURA 09:42",
            now - 2 * hour
        )
        writeText(
            File(downloads, "Notas_reunion_equipo.md"),
            "# Reunión semanal\n\n- Revisar filtros de la vista principal de Archivos\n- Confirmar estilos iOS, Mochi y Nothing\n- Probar carpetas vinculadas con SAF\n\n## Próximos pasos\n1. Exportar resumen mensual en PDF\n2. Limpiar descargas antiguas\n",
            now - 3 * hour
        )
        writeImage(
            File(downloads, "Portada_proyecto_studio.png"),
            intArrayOf(0xFF0F766E.toInt(), 0xFF14B8A6.toInt(), 0xFF99F6E4.toInt()),
            "STUDIO",
            now - 4 * hour
        )
        writeText(
            File(downloads, "config_interfaz.json"),
            "{\n  \"tema\": \"iOS\",\n  \"liquidGlass\": true,\n  \"agruparPorDias\": true,\n  \"ocultarCapturas\": false,\n  \"orden\": \"recientes\"\n}\n",
            now - 5 * hour
        )

        // Yesterday
        writePdf(
            File(downloads, "Billete_Tren_Madrid_Sevilla.pdf"),
            "Billete AVE - Salida 08:30 Estacion Atocha",
            now - 1 * day - 2 * hour
        )
        writeZip(
            File(archives, "Recursos_diseno_v2.zip"),
            mapOf(
                "README.txt" to "Recursos de interfaz v2\nIncluye iconos y guia de color.",
                "paleta.json" to "{ \"acento\": \"#007AFF\", \"fondo\": \"#F2F2F7\" }",
                "notas.md" to "## Cambios\n- Esquinas continuas G2\n- Barra flotante adaptable"
            ),
            now - 1 * day - 4 * hour
        )
        writeText(
            File(documents, "Presupuesto_Q1_2027.csv"),
            "Concepto,Categoria,Importe,Estado\nHosting anual,Infraestructura,180.00,Pagado\nTipografías,Diseño,65.00,Pendiente\nDominio web,Infraestructura,14.90,Pagado\nAlmacenamiento copia,Seguridad,48.00,Pendiente\n",
            now - 1 * day - 6 * hour
        )
        writeImage(
            File(screenshots, "Screenshot_20261226_1815.png"),
            intArrayOf(0xFF374151.toInt(), 0xFF6B7280.toInt(), 0xFFE5E7EB.toInt()),
            "CAPTURA 18:15",
            now - 1 * day - 8 * hour
        )

        // 2 days ago
        writeText(
            File(projects, "FileFilter.kt"),
            "package com.example.core\n\nfun shouldShow(ext: String, hidden: Set<String>): Boolean {\n    return ext.lowercase() !in hidden\n}\n",
            now - 2 * day - 3 * hour
        )
        writeText(
            File(downloads, "Guia_viaje_Lisboa.txt"),
            "Lugares recomendados en Lisboa:\n\n1. Miradouro de Santa Luzia al atardecer\n2. Tranvía 28 por Alfama\n3. Torre de Belém y pasteles\n4. LX Factory\n",
            now - 2 * day - 5 * hour
        )
        writeImage(
            File(images, "Atardecer_playa_norte.jpg"),
            intArrayOf(0xFFEA580C.toInt(), 0xFFF59E0B.toInt(), 0xFFFDE68A.toInt()),
            "COSTA",
            now - 2 * day - 9 * hour,
            asJpeg = true
        )

        // 4 days ago
        writePdf(
            File(documents, "Contrato_alquiler_firmado.pdf"),
            "Documento PDF de referencia - Copia digital archivada",
            now - 4 * day - 1 * hour
        )
        writeText(
            File(downloads, "icono_geometrico.svg"),
            "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 120 120\">\n  <rect x=\"12\" y=\"12\" width=\"96\" height=\"96\" rx=\"28\" fill=\"#226DFC\"/>\n  <circle cx=\"60\" cy=\"60\" r=\"24\" fill=\"#FFFFFF\"/>\n</svg>\n",
            now - 4 * day - 4 * hour
        )
        writeBytes(
            File(music, "Idea_melodia_03.m4a"),
            "FTYP_AUDIO_PLACEHOLDER".repeat(220).toByteArray(),
            now - 4 * day - 7 * hour
        )

        // 7 days ago
        writeText(
            File(downloads, "respaldo_parcial.tmp"),
            "Archivo temporal de prueba para demostrar el filtro de descargas temporales.",
            now - 6 * day
        )
        writeText(
            File(localRoot, ".folio_cache_index"),
            "oculto=true\n",
            now - 7 * day
        )
        writeBytes(
            File(downloads, "Nota_de_voz_lunes.opus"),
            "OPUS_VOICE_DATA".repeat(160).toByteArray(),
            now - 7 * day - 2 * hour
        )
        writeText(
            File(documents, "Resumen_lecturas_2026.md"),
            "# Lecturas 2026\n\n- El diseño de los objetos cotidianos\n- Arquitectura de software limpia\n- Tipografía digital contemporánea\n",
            now - 8 * day
        )
    }

    private fun writeText(file: File, content: String, timestamp: Long) {
        file.writeText(content, StandardCharsets.UTF_8)
        file.setLastModified(timestamp)
    }

    private fun writeBytes(file: File, bytes: ByteArray, timestamp: Long) {
        file.writeBytes(bytes)
        file.setLastModified(timestamp)
    }

    private fun writeImage(
        file: File,
        colors: IntArray,
        label: String,
        timestamp: Long,
        asJpeg: Boolean = false
    ) {
        val width = 480
        val height = 360
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                colors, null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 255, 255, 255)
        }
        canvas.drawCircle(width * 0.78f, height * 0.25f, 84f, circlePaint)
        canvas.drawRoundRect(RectF(36f, height - 108f, width - 36f, height - 32f), 28f, 28f, circlePaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(label, 64f, height - 60f, textPaint)

        FileOutputStream(file).use { out ->
            val fmt = if (asJpeg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
            bmp.compress(fmt, 88, out)
        }
        bmp.recycle()
        file.setLastModified(timestamp)
    }

    private fun writePdf(file: File, title: String, timestamp: Long) {
        val escaped = title.replace("(", "\\(").replace(")", "\\)")
        val stream = "BT /F1 18 Tf 50 740 Td ($escaped) Tj ET"
        val out = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()
        fun writeAscii(s: String) = out.write(s.toByteArray(StandardCharsets.US_ASCII))
        writeAscii("%PDF-1.4\n")
        offsets.add(out.size()); writeAscii("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
        offsets.add(out.size()); writeAscii("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
        offsets.add(out.size()); writeAscii("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n")
        offsets.add(out.size()); writeAscii("4 0 obj << /Length ${stream.length} >> stream\n$stream\nendstream endobj\n")
        offsets.add(out.size()); writeAscii("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
        val xrefPos = out.size()
        writeAscii("xref\n0 6\n0000000000 65535 f \n")
        offsets.forEach { writeAscii(String.format(Locale.US, "%010d 00000 n \n", it)) }
        writeAscii("trailer << /Size 6 /Root 1 0 R >>\nstartxref\n$xrefPos\n%%EOF\n")
        file.writeBytes(out.toByteArray())
        file.setLastModified(timestamp)
    }

    private fun writeZip(file: File, entries: Map<String, String>, timestamp: Long) {
        ZipOutputStream(FileOutputStream(file)).use { zos ->
            entries.forEach { (name, content) ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(StandardCharsets.UTF_8))
                zos.closeEntry()
            }
        }
        file.setLastModified(timestamp)
    }

    companion object {
        fun guessMime(fileName: String): String {
            val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            if (ext.isEmpty()) return "application/octet-stream"
            return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
                ?: when (ext) {
                    "md", "markdown", "kt", "kts", "yaml", "yml", "toml", "json" -> "text/plain"
                    "apk" -> "application/vnd.android.package-archive"
                    "opus" -> "audio/ogg"
                    else -> "application/octet-stream"
                }
        }

        fun formatSize(bytes: Long): String {
            if (bytes < 1024L) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024.0) return String.format(Locale.getDefault(), "%.1f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024.0) return String.format(Locale.getDefault(), "%.1f MB", mb)
            return String.format(Locale.getDefault(), "%.2f GB", mb / 1024.0)
        }

        fun formatTime(millis: Long): String {
            return SimpleDateFormat("HH:mm", Locale("es", "ES")).format(Date(millis))
        }

        fun formatFullDate(millis: Long): String {
            return SimpleDateFormat("d MMM yyyy, HH:mm", Locale("es", "ES")).format(Date(millis))
        }

        fun groupByDay(files: List<FileEntry>): List<DayGroup> {
            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val todayStart = todayCal.timeInMillis
            val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
            val dayFmt = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
            val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

            val grouped = linkedMapOf<String, Pair<String, MutableList<FileEntry>>>()
            for (file in files) {
                val key = keyFmt.format(Date(file.lastModifiedMillis))
                val label = when {
                    file.lastModifiedMillis >= todayStart -> "Hoy"
                    file.lastModifiedMillis >= yesterdayStart -> "Ayer"
                    else -> dayFmt.format(Date(file.lastModifiedMillis))
                        .replaceFirstChar { it.uppercase(Locale("es", "ES")) }
                }
                val bucket = grouped.getOrPut(key) { label to mutableListOf() }
                bucket.second.add(file)
            }
            return grouped.entries.map { (k, pair) ->
                DayGroup(
                    key = k,
                    title = pair.first,
                    files = pair.second,
                    representativeMillis = pair.second.firstOrNull()?.lastModifiedMillis ?: 0L
                )
            }
        }
    }
}
