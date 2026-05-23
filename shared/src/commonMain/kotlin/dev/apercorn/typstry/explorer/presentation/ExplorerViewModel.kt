package dev.apercorn.typstry.explorer.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ExplorerViewModel : ViewModel() {

	private val _state = MutableStateFlow(ExplorerContract.State())
	val state: StateFlow<ExplorerContract.State> = _state.asStateFlow()

	fun onAction(action: ExplorerContract.Action) {
		when (action) {
			is ExplorerContract.Action.OnFolderClick -> handleFolderClick(action.path)
			is ExplorerContract.Action.OnFileClick -> handleFileClick(action.path)
			ExplorerContract.Action.OnNavigateUp -> handleNavigateUp()
			ExplorerContract.Action.OnNewFileClick -> handleNewFileClick()
			ExplorerContract.Action.OnNewFolderClick -> handleNewFolderClick()
			ExplorerContract.Action.OnRefresh -> handleRefresh()
		}
	}

	private fun handleFolderClick(path: String) {
		_state.update { it.copy(currentPath = path) }
	}

	private fun handleFileClick(path: String) {
		// TODO: open file
	}

	private fun handleNavigateUp() {
		_state.update { it.copy(currentPath = it.currentPath.substringBeforeLast("/")) }
	}

	private fun handleNewFileClick() {
		// TODO: create new file
	}

	private fun handleNewFolderClick() {
		// TODO: create new folder
	}

	private fun handleRefresh() {
		_state.update { it.copy(isLoading = true) }
		// TODO: load files
		_state.update { it.copy(isLoading = false) }
	}
}
