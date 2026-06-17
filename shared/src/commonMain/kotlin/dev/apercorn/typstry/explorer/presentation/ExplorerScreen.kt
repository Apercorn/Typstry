package dev.apercorn.typstry.explorer.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.apercorn.typstry.core.presentation.LocalCurrentEditorFile
import dev.apercorn.typstry.core.presentation.LocalTabNavigator
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarMenuItemsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.core.presentation.TopBarAction
import dev.apercorn.typstry.core.presentation.TopBarMenuItem
import dev.apercorn.typstry.editor.presentation.EditorTab
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.*

// ----- Tab -----

object ExplorerTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = painterResource(Res.drawable.ic_folder)
			return remember { TabOptions(index = 1u, title = "Files", icon = icon) }
		}

	@Composable
	override fun Content() {
		val viewModel = remember { ExplorerViewModel() }
		ExplorerScreen(viewModel = viewModel)
	}
}

// ----- Screen -----

@Composable
fun ExplorerScreen(
	viewModel: ExplorerViewModel = viewModel { ExplorerViewModel() }
) {
	val state by viewModel.state.collectAsState()
	val topBarTitleState = LocalTopBarTitleState.current
	val topBarActionsState = LocalTopBarActionsState.current
	val topBarMenuItemsState = LocalTopBarMenuItemsState.current
	val tabNavigator = LocalTabNavigator.current
	val currentEditorFile = LocalCurrentEditorFile.current

	val noteAddIcon = rememberVectorPainter(Icons.AutoMirrored.Outlined.NoteAdd)
	val createNewFolderIcon = rememberVectorPainter(Icons.Outlined.CreateNewFolder)
	val unfoldMoreIcon = rememberVectorPainter(Icons.Outlined.UnfoldMore)
	val unfoldLessIcon = rememberVectorPainter(Icons.Outlined.UnfoldLess)

	DisposableEffect(noteAddIcon, createNewFolderIcon) {
		topBarTitleState.value = "Files"
		topBarActionsState.value = listOf(
			TopBarAction(
				icon = noteAddIcon,
				contentDescription = "New File",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnNewFileClick) }
			),
			TopBarAction(
				icon = createNewFolderIcon,
				contentDescription = "New Folder",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnNewFolderClick) }
			)
		)

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
			topBarMenuItemsState.value = emptyList()
		}
	}

	// Intercept file clicks to open in editor and switch tab
	val onAction: (ExplorerContract.Action) -> Unit = { action ->
		if (action is ExplorerContract.Action.OnFileClick) {
			currentEditorFile.value = action.path
			tabNavigator.current = EditorTab
		}
		viewModel.onAction(action)
	}

	LaunchedEffect(state.showFileExtensions, state.includeTypstFiles, state.includeMdFiles, unfoldMoreIcon, unfoldLessIcon) {
		topBarMenuItemsState.value = listOf(
			TopBarMenuItem.Action(
				icon = unfoldMoreIcon,
				label = "Expand All",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnExpandAll) }
			),
			TopBarMenuItem.Action(
				icon = unfoldLessIcon,
				label = "Collapse All",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnCollapseAll) }
			),
			TopBarMenuItem.Toggle(
				label = "Show File Extensions",
				checked = state.showFileExtensions,
				onToggle = { viewModel.onAction(ExplorerContract.Action.OnToggleShowFileExtensions) }
			),
			TopBarMenuItem.Toggle(
				label = "Include Typst Files",
				checked = state.includeTypstFiles,
				onToggle = { viewModel.onAction(ExplorerContract.Action.OnToggleIncludeTypstFiles) }
			),
			TopBarMenuItem.Toggle(
				label = "Include Markdown Files",
				checked = state.includeMdFiles,
				onToggle = { viewModel.onAction(ExplorerContract.Action.OnToggleIncludeMdFiles) }
			),
		)
	}

	ExplorerContent(state = state, onAction = onAction)
}

@Composable
fun ExplorerContent(
	state: ExplorerContract.State,
	onAction: (ExplorerContract.Action) -> Unit
) {
	Box(modifier = Modifier.fillMaxSize()) {
		when {
			state.isLoading -> {
				Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
			}

			state.error != null -> {
				Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
					Text(
						text = "Error: ${state.error}",
						color = MaterialTheme.colorScheme.error
					)
				}
			}

			state.fileTree.isEmpty() -> {
				Column(
					modifier = Modifier.fillMaxSize(),
					horizontalAlignment = Alignment.CenterHorizontally,
					verticalArrangement = Arrangement.Center
				) {
					if (state.workspacePath.isNotEmpty()) {
						Icon(
							imageVector = Icons.Outlined.Folder,
							contentDescription = null,
							modifier = Modifier.size(48.dp),
							tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
						)
						Spacer(Modifier.height(12.dp))
						Text(
							text = "Workspace is empty",
							style = MaterialTheme.typography.bodyLarge,
							color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
						)
						Text(
							text = "Add files to ${state.workspacePath}",
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
						)
					} else {
						Text(
							text = "No workspace selected",
							style = MaterialTheme.typography.bodyLarge,
							color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
						)
						Text(
							text = "Open Settings to add a workspace",
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
						)
					}
				}
			}

			else -> Column(
				modifier = Modifier
					.fillMaxSize()
					.padding(horizontal = 8.dp)
			) {
				// Workspace path bar
				Text(
					text = state.workspacePath,
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = 4.dp, vertical = 8.dp)
				)
				HorizontalDivider(
					color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
				)

				// Scrollable file tree
				Column(
					modifier = Modifier
						.fillMaxSize()
						.verticalScroll(rememberScrollState())
						.padding(vertical = 8.dp)
				) {
					FileTree(
						nodes = state.fileTree,
						selectedFolderPath = state.selectedFolder?.path,
						showExtensions = state.showFileExtensions,
						includeTypst = state.includeTypstFiles,
						includeMd = state.includeMdFiles,
						onToggleExpand = { path ->
							onAction(ExplorerContract.Action.OnToggleExpand(path))
						},
						onFileClick = { path ->
							onAction(ExplorerContract.Action.OnFileClick(path))
						},
						onAddFile = { path ->
							onAction(ExplorerContract.Action.OnAddFileTo(path))
						},
						onAddFolder = { path ->
							onAction(ExplorerContract.Action.OnAddFolderTo(path))
						}
					)
				}
			}
		}
	}
}


