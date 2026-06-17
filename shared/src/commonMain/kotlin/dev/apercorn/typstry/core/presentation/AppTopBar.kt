package dev.apercorn.typstry.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValuer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.TabNavigator
import dev.apercorn.typstry.core.domain.WorkspaceManager

val LocalTopBarTitleState = compositionLocalOf { mutableStateOf("") }
val LocalTopBarActionsState =
	compositionLocalOf { mutableStateOf(emptyList<TopBarAction>()) }
val LocalTopBarMenuItemsState =
	compositionLocalOf { mutableStateOf(emptyList<TopBarMenuItem>()) }
val LocalWorkspaceManager = compositionLocalOf<WorkspaceManager> { error("No WorkspaceManager provided") }
val LocalCurrentEditorFile = compositionLocalOf { mutableStateOf<String?>(null) }
val LocalTabNavigator = compositionLocalOf<TabNavigator> { error("No TabNavigator provided") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar() {
	val title = LocalTopBarTitleState.current.value
	val actions = LocalTopBarActionsState.current.value
	val menuItems = LocalTopBarMenuItemsState.current.value
	var menuExpanded by remember { mutableStateOf(false) }
	val hasMenuItems = menuItems.isNotEmpty()

	TopAppBar(
		title = { Text(title, fontWeight = FontWeight.Bold) },
		actions = {
			if (actions.isNotEmpty() || hasMenuItems) {
				Surface(
					modifier = Modifier
						.padding(end = 12.dp)
						.border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(32.dp)),
					shape = RoundedCornerShape(32.dp),
					color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
				) {
					Row(
						modifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp),
						horizontalArrangement = Arrangement.spacedBy(1.dp),
						verticalAlignment = Alignment.CenterVertically
					) {
						actions.forEach { action ->
							action.icon?.let { icon ->
								IconButton(
									onClick = action.onClick,
									modifier = Modifier.clip(CircleShape)
								) {
									Icon(
										painter = icon,
										contentDescription = action.contentDescription,
										tint = MaterialTheme.colorScheme.onSurfaceVariant
									)
								}
							}
						}

						// Ellipsis as last button in pill
						if (hasMenuItems) {
							Box {
								IconButton(
									onClick = { menuExpanded = true }
								) {
									Icon(
										imageVector = Icons.Outlined.MoreVert,
										contentDescription = "More",
										tint = MaterialTheme.colorScheme.onSurfaceVariant
									)
								}

								DropdownMenu(
									expanded = menuExpanded,
									onDismissRequest = { menuExpanded = false },
									modifier = Modifier
										.background(
											MaterialTheme.colorScheme.surfaceVariant,
											RoundedCornerShape(16.dp)
										)
										.border(
											1.dp,
											MaterialTheme.colorScheme.outline,
											RoundedCornerShape(16.dp)
										)
								) {
									menuItems.forEachIndexed { index, item ->
										when (item) {
											is TopBarMenuItem.Action -> {
												DropdownMenuItem(
													text = { Text(item.label) },
													onClick = {
														menuExpanded = false
														item.onClick()
													},
													leadingIcon = {
														item.icon?.let { icon ->
															Icon(
																painter = icon,
																contentDescription = item.label,
																tint = MaterialTheme.colorScheme.onSurfaceVariant
															)
														}
													}
												)
											}

											is TopBarMenuItem.Toggle -> {
												DropdownMenuItem(
													text = { Text(item.label) },
													onClick = { item.onToggle() },
													leadingIcon = {
														item.icon?.let { icon ->
															Icon(
																painter = icon,
																contentDescription = item.label,
																tint = MaterialTheme.colorScheme.onSurfaceVariant
															)
														}
													},
													trailingIcon = {
														Checkbox(
															checked = item.checked,
															onCheckedChange = { item.onToggle() }
														)
													}
												)
											}
										}

										if (index < menuItems.lastIndex) {
											HorizontalDivider(
												color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
											)
										}
									}
								}
							}
						}
					}
				}
			}
		}
	)
}

// ---------- Preview ----------

@Preview(widthDp = 400, heightDp = 800)
@Composable
fun AppTopBarPreview() {
	val visibilityIcon = rememberVectorPainter(Icons.Outlined.Visibility)
	val articleIcon = rememberVectorPainter(Icons.AutoMirrored.Outlined.Article)
	val unfoldMoreIcon = rememberVectorPainter(Icons.Outlined.UnfoldMore)
	val unfoldLessIcon = rememberVectorPainter(Icons.Outlined.UnfoldLess)

	val menuItems = remember {
		mutableStateOf(
			listOf(
				TopBarMenuItem.Toggle(
					icon = visibilityIcon,
					label = "Show File Extensions",
					checked = true,
					onToggle = {}
				),
				TopBarMenuItem.Toggle(
					icon = articleIcon,
					label = "Include Typst Files",
					checked = false,
					onToggle = {}
				),
				TopBarMenuItem.Toggle(
					icon = articleIcon,
					label = "Include Markdown Files",
					checked = true,
					onToggle = {}
				),
				TopBarMenuItem.Action(
					icon = unfoldMoreIcon,
					label = "Expand All",
					onClick = {}
				),
				TopBarMenuItem.Action(
					icon = unfoldLessIcon,
					label = "Collapse All",
					onClick = {}
				)
			))
	}

	val noteAddIcon = rememberVectorPainter(Icons.AutoMirrored.Outlined.NoteAdd)
	val createNewFolderIcon = rememberVectorPainter(Icons.Outlined.CreateNewFolder)

	TypstryTheme {
		CompositionLocalProvider(
			LocalTopBarTitleState provides remember { mutableStateOf("Files") },
			LocalTopBarActionsState provides remember {
				mutableStateOf(
					listOf(
						TopBarAction(noteAddIcon, "New File") {},
						TopBarAction(createNewFolderIcon, "New Folder") {}
					)
				)
			},
			LocalTopBarMenuItemsState provides menuItems
		) {
			AppTopBar()
		}
	}
}
