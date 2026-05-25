package dev.apercorn.typstry.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.rememberDirectoryPickerLauncher
import io.github.vinceglb.filekit.path

@Composable
fun AddWorkspaceDialog(
	onDismiss: () -> Unit,
	onConfirm: (name: String, localPath: String, gitRepo: String?, pickedFile: PlatformFile?) -> Unit,
) {
	var name by remember { mutableStateOf("") }
	var localPath by remember { mutableStateOf("") }
	var gitRepo by remember { mutableStateOf("") }
	var pickedDirectory by remember { mutableStateOf<PlatformFile?>(null) }

	val directoryPicker = rememberDirectoryPickerLauncher { directory ->
		pickedDirectory = directory
		localPath = directory?.path ?: ""
	}

	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text("Add Workspace") },
		text = {
			Column {
				OutlinedTextField(
					value = name,
					onValueChange = { name = it },
					label = { Text("Name") },
					singleLine = true,
					modifier = Modifier.fillMaxWidth(),
				)
				Spacer(Modifier.height(8.dp))

				Surface(
					onClick = { directoryPicker.launch() },
					shape = RoundedCornerShape(8.dp),
					color = MaterialTheme.colorScheme.surfaceVariant,
					modifier = Modifier.fillMaxWidth(),
				) {
					Row(
						modifier = Modifier.padding(12.dp),
						verticalAlignment = Alignment.CenterVertically,
					) {
						Icon(
							imageVector = if (localPath.isNotEmpty())
								Icons.Outlined.FolderOpen else Icons.Outlined.Folder,
							contentDescription = null,
							modifier = Modifier.size(20.dp),
							tint = if (localPath.isNotEmpty())
								MaterialTheme.colorScheme.primary
							else
								MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
						)
						Spacer(Modifier.width(8.dp))
						Text(
							text = localPath.ifEmpty { "Select directory\u2026" },
							style = MaterialTheme.typography.bodyMedium,
							color = if (localPath.isNotEmpty())
								MaterialTheme.colorScheme.onSurface
							else
								MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
							maxLines = 1,
							overflow = TextOverflow.Ellipsis,
						)
					}
				}

				Spacer(Modifier.height(8.dp))
				OutlinedTextField(
					value = gitRepo,
					onValueChange = { gitRepo = it },
					label = { Text("Git Repo (optional)") },
					singleLine = true,
					modifier = Modifier.fillMaxWidth(),
				)
			}
		},
		confirmButton = {
			TextButton(
				onClick = {
					if (name.isNotBlank() && localPath.isNotBlank()) {
						onConfirm(name.trim(), localPath.trim(), gitRepo.trim().ifBlank { null }, pickedDirectory)
					}
				},
			) {
				Text("Create")
			}
		},
		dismissButton = {
			TextButton(onClick = onDismiss) {
				Text("Cancel")
			}
		},
	)
}