package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FileCategory
import com.example.data.FileEntry
import com.example.data.FileSource
import com.example.data.FileViewMode
import com.example.data.GridSize
import com.example.data.StorageRepository
import com.example.ui.i18n.LocalAppStrings
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSectionHeader
import ui.feice.mochi.list.mochiListSection
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.LocalMochiControlPalette
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.MochiWidthClass
import ui.feice.mochi.theme.emphasized
import java.io.File

@Composable
fun rememberGridColumns(gridSize: GridSize = GridSize.Medium): Int {
    return when (MochiDefaults.widthClass()) {
        MochiWidthClass.Compact -> gridSize.compactColumns
        MochiWidthClass.Medium -> gridSize.mediumColumns
        MochiWidthClass.Expanded -> gridSize.expandedColumns
    }
}

fun LazyListScope.mochiFileCollectionSection(
    key: String,
    header: String?,
    items: List<FileEntry>,
    viewMode: FileViewMode,
    columns: Int,
    showFolderLabel: Boolean,
    showTimeInsteadOfDate: Boolean,
    onItemClick: (FileEntry) -> Unit
) {
    when (viewMode) {
        FileViewMode.Grid -> {
            mochiSquareGridSection(
                key = key,
                header = header,
                items = items,
                columns = columns
            ) { entry ->
                FileSquareTile(
                    entry = entry,
                    showFolderLabel = showFolderLabel,
                    showTimeInsteadOfDate = showTimeInsteadOfDate,
                    compact = columns >= 4,
                    onClick = { onItemClick(entry) }
                )
            }
        }
        FileViewMode.List -> {
            mochiListSection(
                key = "${key}_list",
                header = header
            ) {
                rows(
                    count = items.size,
                    key = { idx -> "${key}_item_${items[idx].id}" }
                ) { idx ->
                    val entry = items[idx]
                    FileListRow(
                        entry = entry,
                        showFolderLabel = showFolderLabel,
                        showTimeInsteadOfDate = showTimeInsteadOfDate,
                        onClick = { onItemClick(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FileListRow(
    entry: FileEntry,
    showFolderLabel: Boolean,
    showTimeInsteadOfDate: Boolean,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val iconTint = categoryIconTint(entry.category)
    val previewTint = categoryPreviewContainer(entry.category)
    val chevronTint = LocalMochiControlPalette.current?.listChevron
        ?: MochiTheme.colorScheme.onSurfaceVariant

    val subtitle = when {
        entry.isDirectory -> s.itemCountLong(entry.childCount)
        showFolderLabel -> entry.folderLabel
        showTimeInsteadOfDate -> s.formatTime(entry.lastModifiedMillis)
        else -> null
    }
    val trailingValue = if (entry.isDirectory) {
        ""
    } else {
        StorageRepository.formatSize(entry.sizeBytes)
    }

    MochiListRow(
        title = entry.name,
        subtitle = subtitle,
        value = trailingValue,
        leading = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MochiRoundedRectangle(10.dp))
                    .background(
                        if (entry.isDirectory) MochiTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else previewTint
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (entry.isImagePreviewable) {
                    val model: Any = if (entry.source == FileSource.Local) File(entry.path) else entry.uri
                    AsyncImage(
                        model = model,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MochiLucideIcon(
                        name = if (entry.isDirectory) "folder" else entry.category.lucideIcon,
                        tint = if (entry.isDirectory) MochiTheme.colorScheme.primary else iconTint,
                        contentDescription = if (entry.isDirectory) s.folderLabel else s.categoryLabel(entry.category),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        trailing = if (entry.isDirectory) {
            {
                MochiLucideIcon(
                    name = "chevron-right",
                    tint = chevronTint,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        onClick = onClick,
        modifier = Modifier.testTag("file_row_${entry.name}")
    )
}

fun <T> LazyListScope.mochiSquareGridSection(
    key: String,
    header: String?,
    items: List<T>,
    columns: Int,
    itemContent: @Composable (T) -> Unit
) {
    if (!header.isNullOrBlank()) {
        item(key = "${key}_header") {
            MochiListSectionHeader(
                text = header,
                modifier = Modifier.padding(horizontal = MochiDefaults.PageHorizontalPadding)
            )
            Spacer(Modifier.height(8.dp))
        }
    }
    val chunked = items.chunked(columns.coerceAtLeast(1))
    itemsIndexed(
        items = chunked,
        key = { rowIdx, _ -> "${key}_row_$rowIdx" }
    ) { rowIdx, rowItems ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MochiDefaults.PageHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            rowItems.forEach { item ->
                Box(modifier = Modifier.weight(1f)) {
                    itemContent(item)
                }
            }
            val missing = columns - rowItems.size
            repeat(missing.coerceAtLeast(0)) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        if (rowIdx < chunked.lastIndex) {
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun FileSquareTile(
    entry: FileEntry,
    showFolderLabel: Boolean,
    showTimeInsteadOfDate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tile_press"
    )

    val containerColor = MochiDefaults.groupedContainer()
    val iconTint = categoryIconTint(entry.category)
    val previewTint = categoryPreviewContainer(entry.category)

    val secondaryText = when {
        entry.isDirectory -> s.itemCountShort(entry.childCount)
        showFolderLabel -> entry.folderLabel
        showTimeInsteadOfDate -> s.formatTime(entry.lastModifiedMillis)
        else -> StorageRepository.formatSize(entry.sizeBytes)
    }

    val outerRadius = if (compact) 16.dp else 20.dp
    val innerRadius = if (compact) 12.dp else 15.dp
    val innerPad = if (compact) 5.dp else 6.dp
    val iconSize = if (compact) 24.dp else 30.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MochiRoundedRectangle(outerRadius))
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(innerPad)
            .testTag("file_tile_${entry.name}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MochiRoundedRectangle(innerRadius))
                .background(if (entry.isDirectory) MochiTheme.colorScheme.primary.copy(alpha = 0.14f) else previewTint),
            contentAlignment = Alignment.Center
        ) {
            if (entry.isImagePreviewable) {
                val model: Any = if (entry.source == FileSource.Local) File(entry.path) else entry.uri
                AsyncImage(
                    model = model,
                    contentDescription = entry.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                MochiLucideIcon(
                    name = if (entry.isDirectory) "folder" else entry.category.lucideIcon,
                    tint = if (entry.isDirectory) MochiTheme.colorScheme.primary else iconTint,
                    contentDescription = if (entry.isDirectory) s.folderLabel else s.categoryLabel(entry.category),
                    modifier = Modifier.size(iconSize)
                )
                if (!compact && !entry.isDirectory && entry.extension.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .clip(MochiCapsule)
                            .background(MochiTheme.colorScheme.surface.copy(alpha = 0.84f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        BasicText(
                            text = entry.extension.take(4),
                            style = MochiTheme.textStyles.labelSmall.emphasized().copy(
                                color = MochiTheme.colorScheme.onSurface
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(if (compact) 5.dp else 7.dp))

        BasicText(
            text = entry.name,
            style = (if (compact) MochiTheme.textStyles.labelSmall else MochiTheme.textStyles.footnote)
                .emphasized()
                .copy(color = MochiTheme.colorScheme.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 3.dp)
        )

        if (!compact) {
            Spacer(Modifier.height(2.dp))

            BasicText(
                text = secondaryText,
                style = MochiTheme.textStyles.labelSmall.copy(
                    color = MochiTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .padding(bottom = 3.dp)
            )
        } else {
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
fun LocationSquareTile(
    title: String,
    subtitle: String,
    iconName: String,
    tint: Color,
    isAccentTile: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "loc_press"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.12f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MochiRoundedRectangle(24.dp))
            .background(MochiDefaults.groupedContainer())
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MochiRoundedRectangle(14.dp))
                .background(if (isAccentTile) tint else tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            MochiLucideIcon(
                name = iconName,
                tint = if (isAccentTile) Color.White else tint,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        }
        Column {
            BasicText(
                text = title,
                style = MochiTheme.textStyles.subhead.emphasized().copy(
                    color = MochiTheme.colorScheme.onSurface
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            BasicText(
                text = subtitle,
                style = MochiTheme.textStyles.footnote.copy(
                    color = MochiTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun categoryPreviewContainer(category: FileCategory): Color = when (category) {
    FileCategory.Pdf -> MochiTheme.colorScheme.error.copy(alpha = 0.12f)
    FileCategory.Images, FileCategory.Screenshots, FileCategory.Vectors -> MochiTheme.colorScheme.primary.copy(alpha = 0.12f)
    FileCategory.Videos -> MochiTheme.colorScheme.tertiary.copy(alpha = 0.14f)
    FileCategory.Audio, FileCategory.VoiceNotes -> MochiTheme.colorScheme.secondary.copy(alpha = 0.14f)
    else -> MochiTheme.colorScheme.surfaceVariant
}

@Composable
private fun categoryIconTint(category: FileCategory): Color = when (category) {
    FileCategory.Pdf -> MochiTheme.colorScheme.error
    FileCategory.Images, FileCategory.Screenshots, FileCategory.Vectors -> MochiTheme.colorScheme.primary
    FileCategory.Videos -> MochiTheme.colorScheme.tertiary
    FileCategory.Audio, FileCategory.VoiceNotes -> MochiTheme.colorScheme.secondary
    else -> MochiTheme.colorScheme.onSurfaceVariant
}
