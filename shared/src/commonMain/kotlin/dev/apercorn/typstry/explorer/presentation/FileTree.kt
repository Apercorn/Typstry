package dev.apercorn.typstry.explorer.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.apercorn.typstry.explorer.data.FileNode
import dev.apercorn.typstry.explorer.data.isVisible
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.*

private val indentationWidth = 20.dp
private val treeLineColor = Color(0xFF3A3A3A)

/**
 * Recursively renders a file tree with:
 * - Vertical guide lines connecting parent → child
 * - L-shaped corner connectors for the last item at each depth
 * - Folder expand/collapse with animated children
 * - Selection highlight + inline add file/add folder buttons
 */
@Composable
fun FileTree(
	nodes: List<FileNode>,
	selectedFolderPath: String?,
	showExtensions: Boolean,
	includeTypst: Boolean,
	includeMd: Boolean,
	onToggleExpand: (String) -> Unit,
	onFileClick: (String) -> Unit,
	onAddFile: (String) -> Unit,
	onAddFolder: (String) -> Unit,
	modifier: Modifier = Modifier,
	isLastChild: List<Boolean> = emptyList()
) {
	Column(modifier = modifier) {
		nodes.forEachIndexed { index, node ->
			val isLast = index == nodes.lastIndex
			val childIsLast = isLastChild + isLast
			when (node) {
				is FileNode.Directory -> {
					val isSelected = node.path == selectedFolderPath
					DirectoryNode(
						directory = node,
						isSelected = isSelected,
						parentIsLast = isLastChild,
						isLast = isLast,
						showExtensions = showExtensions,
						includeTypst = includeTypst,
						includeMd = includeMd,
						onToggleExpand = { onToggleExpand(node.path) },
						onAddFile = { onAddFile(node.path) },
						onAddFolder = { onAddFolder(node.path) }
					)

					AnimatedVisibility(
						visible = node.isExpanded,
						enter = expandVertically(),
						exit = shrinkVertically()
					) {
						FileTree(
							nodes = node.children,
							selectedFolderPath = selectedFolderPath,
							showExtensions = showExtensions,
							includeTypst = includeTypst,
							includeMd = includeMd,
							onToggleExpand = onToggleExpand,
							onFileClick = onFileClick,
							onAddFile = onAddFile,
							onAddFolder = onAddFolder,
							isLastChild = childIsLast
						)
					}
				}

				is FileNode.File -> {
					if (node.isVisible(includeTypst, includeMd)) {
						FileRow(
							file = node,
							parentIsLast = isLastChild,
							isLast = isLast,
							showExtensions = showExtensions,
							onFileClick = { onFileClick(node.path) }
						)
					}
				}
			}
		}
	}
}

@Composable
private fun DirectoryNode(
	directory: FileNode.Directory,
	isSelected: Boolean,
	parentIsLast: List<Boolean>,
	isLast: Boolean,
	showExtensions: Boolean,
	includeTypst: Boolean,
	includeMd: Boolean,
	onToggleExpand: () -> Unit,
	onAddFile: () -> Unit,
	onAddFolder: () -> Unit
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(6.dp))
			.background(if (isSelected) Color.White.copy(alpha = 0.06f) else Color.Transparent)
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				onClick = onToggleExpand
			)
			.padding(vertical = 4.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		TreeIndent(parentIsLast = parentIsLast, isLast = isLast)

		// L-connector / T-connector arm
		Box(
			modifier = Modifier
				.width(12.dp)
				.height(20.dp),
			contentAlignment = Alignment.CenterStart
		) {
			// horizontal arm
			Box(
				modifier = Modifier
					.width(12.dp)
					.height(1.dp)
					.background(treeLineColor)
			)
		}

		// Chevron
		Icon(
			imageVector = Icons.Outlined.ChevronRight,
			contentDescription = if (directory.isExpanded) "Collapse" else "Expand",
			modifier = Modifier
				.size(18.dp)
				.rotate(if (directory.isExpanded) 90f else 0f),
			tint = Color.White.copy(alpha = 0.5f)
		)

		Spacer(Modifier.width(6.dp))

		// Folder icon
		Icon(
			imageVector = if (directory.isExpanded) Icons.Outlined.FolderOpen else Icons.Outlined.Folder,
			contentDescription = "Folder",
			modifier = Modifier.size(20.dp),
			tint = if (isSelected)
				MaterialTheme.colorScheme.primary
			else
				Color.White.copy(alpha = 0.7f)
		)

		Spacer(Modifier.width(8.dp))

		Text(
			text = directory.name,
			style = MaterialTheme.typography.bodyMedium,
			color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.9f),
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f)
		)

		AnimatedVisibility(visible = isSelected) {
			Row {
				IconButton(onClick = onAddFile, modifier = Modifier.size(32.dp)) {
					Icon(
						imageVector = Icons.Outlined.NoteAdd,
						contentDescription = "Add File",
						modifier = Modifier.size(18.dp),
						tint = Color.White.copy(alpha = 0.6f)
					)
				}
				IconButton(onClick = onAddFolder, modifier = Modifier.size(32.dp)) {
					Icon(
						imageVector = Icons.Outlined.CreateNewFolder,
						contentDescription = "Add Folder",
						modifier = Modifier.size(18.dp),
						tint = Color.White.copy(alpha = 0.6f)
					)
				}
			}
		}
	}
}

@Composable
private fun FileRow(
	file: FileNode.File,
	parentIsLast: List<Boolean>,
	isLast: Boolean,
	showExtensions: Boolean,
	onFileClick: () -> Unit
) {
	val ext = file.name.substringAfterLast('.', "").lowercase()
	val fileIcon = iconForExtension(ext)
	val displayName = if (showExtensions) file.name else file.name.substringBeforeLast('.')

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(6.dp))
			.clickable { onFileClick() }
			.padding(vertical = 4.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		TreeIndent(parentIsLast = parentIsLast, isLast = isLast)

		// L-connector / T-connector arm
		Box(
			modifier = Modifier
				.width(12.dp)
				.height(20.dp),
			contentAlignment = Alignment.CenterStart
		) {
			Box(
				modifier = Modifier
					.width(12.dp)
					.height(1.dp)
					.background(treeLineColor)
			)
		}

		// File icon (aligned with chevron-less entries)
		Spacer(Modifier.width(18.dp))
		Spacer(Modifier.width(6.dp))

		Icon(
			imageVector = fileIcon,
			contentDescription = "File",
			modifier = Modifier.size(18.dp),
			tint = Color.White.copy(alpha = 0.5f)
		)

		Spacer(Modifier.width(8.dp))

		Text(
			text = displayName,
			style = MaterialTheme.typography.bodyMedium,
			color = Color.White.copy(alpha = 0.8f),
			maxLines = 1,
			overflow = TextOverflow.Ellipsis
		)
	}
}

/**
 * Draws vertical guide lines for ancestor levels.
 * - If parent at level X was NOT the last child: full vertical line (|)
 * - If parent at level X WAS the last child: empty space (no line continues)
 */
@Composable
private fun TreeIndent(parentIsLast: List<Boolean>, isLast: Boolean) {
	for (isParentLast in parentIsLast) {
		Box(
			modifier = Modifier
				.width(indentationWidth)
				.height(20.dp),
			contentAlignment = Alignment.Center
		) {
			if (!isParentLast) {
				Box(
					modifier = Modifier
						.width(1.dp)
						.height(20.dp)
						.background(treeLineColor)
				)
			}
		}
	}
}

private fun iconForExtension(ext: String): ImageVector {
	return when (ext) {
		"png", "jpg", "jpeg", "gif", "webp", "bmp", "svg" -> Icons.Outlined.Image
		"md", "typ" -> Icons.Outlined.Description
		else -> Icons.Outlined.Description
	}
}