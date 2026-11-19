package org.fossify.documents.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.fossify.commons.compose.theme.SimpleTheme
import org.fossify.documents.R
import org.fossify.documents.models.DocumentSort
import org.fossify.documents.ui.theme.LocalDocPulseColors

@Composable
internal fun DocPulseBrandBar(
    hasDocuments: Boolean,
    selectedSort: DocumentSort,
    actions: DocumentsMainActions,
) {
    val palette = LocalDocPulseColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.headerStart, palette.headerEnd),
                    ),
                    shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(id = R.string.app_name),
                modifier = Modifier.size(34.dp),
                tint = Color.Unspecified,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.app_name),
                style = SimpleTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = SimpleTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = stringResource(id = R.string.docpulse_tagline),
                style = SimpleTheme.typography.labelSmall,
                color = palette.tealAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        HomeSortMenu(
            selectedSort = selectedSort,
            onSortSelect = actions.onSortSelected,
        )
        DocumentsOverflowMenu(
            hasDocuments = hasDocuments,
            actions = actions,
        )
    }
}

@Composable
internal fun DocPulseQuickActionsRow(
    actions: DocumentsMainActions,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DocPulseQuickActionCard(
            icon = Icons.Filled.UploadFile,
            label = stringResource(id = R.string.quick_open_file),
            accentColor = SimpleTheme.colorScheme.primary,
            onClick = actions.openDocument,
        )
        DocPulseQuickActionCard(
            icon = Icons.Filled.FolderOpen,
            label = stringResource(id = R.string.quick_folders),
            accentColor = LocalDocPulseColors.current.tealAccent,
            onClick = actions.openFolder,
        )
        DocPulseQuickActionCard(
            icon = Icons.AutoMirrored.Filled.NoteAdd,
            label = stringResource(id = R.string.quick_new_note),
            accentColor = SimpleTheme.colorScheme.primary,
            onClick = actions.newTextFile,
        )
        DocPulseQuickActionCard(
            icon = Icons.Filled.EditNote,
            label = stringResource(id = R.string.quick_new_md),
            accentColor = LocalDocPulseColors.current.tealAccent,
            onClick = actions.newMarkdownFile,
        )
    }
}

@Composable
private fun DocPulseQuickActionCard(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val palette = LocalDocPulseColors.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.cardContainer,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = SimpleTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = SimpleTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
