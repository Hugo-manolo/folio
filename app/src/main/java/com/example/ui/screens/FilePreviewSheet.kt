package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.FileEntry
import com.example.data.FilePreviewData
import com.example.data.FileSource
import com.example.data.StorageRepository
import com.example.ui.i18n.LocalAppStrings
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonGroup
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetState
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.emphasized
import java.io.File

@Composable
fun FilePreviewSheet(
    state: MochiSheetState,
    preview: FilePreviewData?,
    onDismiss: () -> Unit,
    onOpenExternal: (FileEntry) -> Unit,
    onShare: (FileEntry) -> Unit,
    onRename: (FileEntry) -> Unit,
    onDelete: (FileEntry) -> Unit
) {
    val s = LocalAppStrings.current
    MochiSheet(
        state = state,
        onDismiss = onDismiss
    ) {
        val data = preview ?: return@MochiSheet
        val entry = data.entry
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BasicText(
                    text = entry.name,
                    style = MochiTheme.textStyles.titleMedium.emphasized().copy(
                        color = MochiTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                MochiIconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("preview_close_button")
                ) {
                    MochiLucideIcon(
                        name = "x",
                        tint = MochiTheme.colorScheme.onSurfaceVariant,
                        contentDescription = s.close,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (entry.isImagePreviewable) {
                val model: Any = if (entry.source == FileSource.Local) File(entry.path) else entry.uri
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(MochiRoundedRectangle(22.dp))
                        .background(MochiTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = model,
                        contentDescription = entry.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
            } else if (!data.textContent.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp, max = 220.dp)
                        .clip(MochiRoundedRectangle(20.dp))
                        .background(MochiTheme.colorScheme.surfaceVariant)
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    BasicText(
                        text = data.textContent,
                        style = MochiTheme.textStyles.footnote.copy(
                            color = MochiTheme.colorScheme.onSurface
                        )
                    )
                }
                Spacer(Modifier.height(20.dp))
            } else if (data.zipEntries.isNotEmpty()) {
                MochiListCard {
                    data.zipEntries.take(8).forEach { inner ->
                        MochiListRow(
                            title = inner,
                            leading = {
                                MochiLucideIcon(
                                    name = "file",
                                    tint = MochiTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MochiButtonGroup {
                    MochiButton(
                        onClick = { onOpenExternal(entry) },
                        style = MochiButtonStyle.Filled,
                        modifier = Modifier.testTag("preview_open_button")
                    ) {
                        BasicText(s.open)
                    }
                    MochiButton(
                        onClick = { onShare(entry) },
                        style = MochiButtonStyle.Tonal,
                        modifier = Modifier.testTag("preview_share_button")
                    ) {
                        BasicText(s.share)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MochiIconButton(
                        onClick = { onRename(entry) },
                        modifier = Modifier.testTag("preview_rename_button")
                    ) {
                        MochiLucideIcon(
                            name = "pencil",
                            tint = MochiTheme.colorScheme.onSurface,
                            contentDescription = s.rename,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    MochiIconButton(
                        onClick = { onDelete(entry) },
                        modifier = Modifier.testTag("preview_delete_button")
                    ) {
                        MochiLucideIcon(
                            name = "trash-2",
                            tint = MochiTheme.colorScheme.error,
                            contentDescription = s.delete,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            MochiListCard {
                MochiListRow(
                    title = s.previewCategory,
                    value = s.categoryLabel(entry.category)
                )
                MochiListRow(
                    title = s.previewSize,
                    value = StorageRepository.formatSize(entry.sizeBytes)
                )
                if (data.imageDimensions != null) {
                    MochiListRow(
                        title = s.previewDimensions,
                        value = data.imageDimensions
                    )
                }
                if (data.zipTotalCount > 0) {
                    MochiListRow(
                        title = s.previewContents,
                        value = s.previewContentsCount(data.zipTotalCount)
                    )
                }
                MochiListRow(
                    title = s.previewFolder,
                    value = entry.folderLabel
                )
                MochiListRow(
                    title = s.previewModified,
                    value = s.formatFullDate(entry.lastModifiedMillis)
                )
                if (entry.extension.isNotBlank()) {
                    MochiListRow(
                        title = s.previewFormat,
                        value = entry.extension
                    )
                }
            }
        }
    }
}
