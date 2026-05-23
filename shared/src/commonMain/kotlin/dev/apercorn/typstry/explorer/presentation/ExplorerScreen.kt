package dev.apercorn.typstry.explorer.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.lifecycle.viewmodel.compose.viewModel
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.core.presentation.TopBarAction

// ----- Tab -----

object ExplorerTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = rememberVectorPainter(Icons.Outlined.Folder)
			return remember { TabOptions(index = 1u, title = "Files", icon = icon) }
		}

	@Composable
	override fun Content() {
		ExplorerScreen()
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

	DisposableEffect(Unit) {
		topBarTitleState.value = "Files"
		topBarActionsState.value = listOf(
			TopBarAction(
				icon = Icons.AutoMirrored.Outlined.NoteAdd,
				contentDescription = "New File",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnNewFileClick) }
			),
			TopBarAction(
				icon = Icons.Outlined.CreateNewFolder,
				contentDescription = "New Folder",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnRefresh) }
			),
			TopBarAction(
				icon = Icons.Outlined.Refresh,
				contentDescription = "Refresh",
				onClick = { viewModel.onAction(ExplorerContract.Action.OnRefresh) }
			)
		)

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	ExplorerContent(state = state, onAction = viewModel::onAction)
}

@Composable
fun ExplorerContent(
	state: ExplorerContract.State,
	onAction: (ExplorerContract.Action) -> Unit
) {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		when {
			state.isLoading -> CircularProgressIndicator()
			state.error != null -> Text("Error: ${state.error}")
			else -> Text("Files: ${state.fileTree.size} items, Path: ${state.currentPath}")
		}
	}
}


