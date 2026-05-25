package dev.apercorn.typstry.settings.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.apercorn.typstry.core.data.model.Workspace

@Composable
fun WorkspaceItem(
	workspace: Workspace,
	isActive: Boolean,
	onSelect: () -> Unit,
	onDelete: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onSelect() }
			.padding(vertical = 8.dp, horizontal = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		RadioButton(selected = isActive, onClick = onSelect)
		Spacer(Modifier.width(8.dp))
		Icon(
			imageVector = Icons.Outlined.Folder,
			contentDescription = null,
			tint = if (isActive) MaterialTheme.colorScheme.primary
			else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
		)
		Spacer(Modifier.width(8.dp))
		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = workspace.name,
				style = MaterialTheme.typography.bodyLarge,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			Text(
				text = workspace.localPath,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
		IconButton(onClick = onDelete) {
			Icon(
				imageVector = Icons.Outlined.Delete,
				contentDescription = "Delete workspace",
				tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
			)
		}
	}
}