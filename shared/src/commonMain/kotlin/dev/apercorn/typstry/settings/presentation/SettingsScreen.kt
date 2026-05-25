package dev.apercorn.typstry.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import dev.apercorn.typstry.core.data.model.CreateWorkspaceRequest
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.settings.presentation.components.AddWorkspaceDialog
import dev.apercorn.typstry.settings.presentation.components.WorkspaceItem
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.apercorn.typstry.settings.presentation.SettingsScreen
import dev.apercorn.typstry.settings.presentation.SettingsViewModel
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.Res
import typstry.shared.generated.resources.ic_settings

object SettingsTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = painterResource(Res.drawable.ic_settings)
			return remember { TabOptions(index = 3u, title = "Settings", icon = icon) }
		}

	@Composable
	override fun Content() {
		val viewModel = remember { SettingsViewModel() }
		SettingsScreen(viewModel = viewModel)
	}
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = remember { SettingsViewModel() }) {
	val state by viewModel.state.collectAsState()
	val topBarTitleState = LocalTopBarTitleState.current
	val topBarActionsState = LocalTopBarActionsState.current

	DisposableEffect(Unit) {
		topBarTitleState.value = "Workspace Settings"

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	LaunchedEffect(Unit) {
		viewModel.loadWorkspaces()
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(16.dp)
	) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically
		) {
			Text(
				text = "Workspaces",
				style = MaterialTheme.typography.titleMedium
			)
			IconButton(onClick = { viewModel.showAddDialog() }) {
				Icon(
					imageVector = Icons.Default.Add,
					contentDescription = "Add Workspace"
				)
			}
		}

		Spacer(Modifier.height(8.dp))

		if (state.workspaces.isEmpty()) {
			Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center
			) {
				Text(
					text = "No workspaces yet.\nTap + to add one.",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
				)
			}
		} else {
			LazyColumn {
				items(state.workspaces, key = { it.id }) { ws ->
					WorkspaceItem(
						workspace = ws,
						isActive = ws.id == state.activeWorkspaceId,
						onSelect = { viewModel.setActive(ws.id) },
						onDelete = { viewModel.removeWorkspace(ws.id) }
					)
				}
			}
		}
	}

	if (state.showAddDialog) {
		AddWorkspaceDialog(
			onDismiss = { viewModel.dismissAddDialog() },
			onConfirm = { name, localPath, gitRepo, pickedFile ->
				viewModel.addWorkspace(
					request = CreateWorkspaceRequest(
						name = name,
						localPath = localPath,
						gitRepo = gitRepo
					),
					pickedDirectory = pickedFile
				)
			}
		)
	}
}
