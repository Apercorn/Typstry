package dev.apercorn.typstry.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.apercorn.typstry.core.data.BookmarkStorage
import dev.apercorn.typstry.core.data.model.CreateWorkspaceRequest
import dev.apercorn.typstry.core.data.model.Workspace
import dev.apercorn.typstry.core.domain.WorkspaceManager
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
	private val workspaceManager: WorkspaceManager = WorkspaceManager()
) : ViewModel() {

	private val _state = MutableStateFlow(SettingsState())
	val state: StateFlow<SettingsState> = _state.asStateFlow()

	fun loadWorkspaces() {
		viewModelScope.launch {
			workspaceManager.workspaces.collect { workspaces ->
				_state.update { it.copy(workspaces = workspaces) }
			}
		}
		viewModelScope.launch {
			workspaceManager.activeWorkspaceId.collect { id ->
				_state.update { it.copy(activeWorkspaceId = id) }
			}
		}
	}

	fun showAddDialog() {
		_state.update { it.copy(showAddDialog = true) }
	}

	fun dismissAddDialog() {
		_state.update { it.copy(showAddDialog = false) }
	}

	fun addWorkspace(request: CreateWorkspaceRequest, pickedDirectory: PlatformFile? = null) {
		viewModelScope.launch {
			// Save bookmark BEFORE workspace appears in list to prevent race
			// where user taps radio before bookmark bytes are persisted.
			if (pickedDirectory != null) {
				val ws = workspaceManager.addWorkspace(request)
				BookmarkStorage.save(ws.id, pickedDirectory)
			} else {
				workspaceManager.addWorkspace(request)
			}
			_state.update { it.copy(showAddDialog = false) }
		}
	}

	fun setActive(id: String) {
		viewModelScope.launch {
			workspaceManager.setActiveWorkspace(id)
		}
	}

	fun removeWorkspace(id: String) {
		viewModelScope.launch {
			workspaceManager.removeWorkspace(id)
		}
	}
}

data class SettingsState(
	val workspaces: List<Workspace> = emptyList(),
	val activeWorkspaceId: String? = null,
	val showAddDialog: Boolean = false
)