package dev.apercorn.typstry.explorer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.apercorn.typstry.core.domain.WorkspaceManager
import dev.apercorn.typstry.explorer.data.FileNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExplorerViewModel(
	private val workspaceManager: WorkspaceManager = WorkspaceManager()
) : ViewModel() {

	private val _state = MutableStateFlow(ExplorerContract.State())
	val state: StateFlow<ExplorerContract.State> = _state.asStateFlow()

	init {
		// Observe active workspace to update path
		viewModelScope.launch {
			workspaceManager.activeWorkspace.collect { ws ->
				_state.update { it.copy(workspacePath = ws?.localPath ?: "") }
			}
		}
	}

	fun onAction(action: ExplorerContract.Action) {
		when (action) {
			is ExplorerContract.Action.OnFolderClick -> handleFolderClick(action.path)
			is ExplorerContract.Action.OnFileClick -> handleFileClick(action.path)
			is ExplorerContract.Action.OnToggleExpand -> toggleExpand(action.path)
			ExplorerContract.Action.OnNavigateUp -> handleNavigateUp()
			ExplorerContract.Action.OnNewFileClick -> handleNewFileClick()
			ExplorerContract.Action.OnNewFolderClick -> handleNewFolderClick()
			is ExplorerContract.Action.OnAddFileTo -> handleAddFileTo(action.path)
			is ExplorerContract.Action.OnAddFolderTo -> handleAddFolderTo(action.path)
			ExplorerContract.Action.OnRefresh -> handleRefresh()
			ExplorerContract.Action.OnToggleShowFileExtensions -> _state.update {
				it.copy(showFileExtensions = !it.showFileExtensions)
			}
			ExplorerContract.Action.OnToggleIncludeTypstFiles -> _state.update {
				it.copy(includeTypstFiles = !it.includeTypstFiles)
			}
			ExplorerContract.Action.OnToggleIncludeMdFiles -> _state.update {
				it.copy(includeMdFiles = !it.includeMdFiles)
			}
			ExplorerContract.Action.OnExpandAll -> handleExpandAll()
			ExplorerContract.Action.OnCollapseAll -> handleCollapseAll()
		}
	}

	private fun handleFolderClick(path: String) {
		_state.update { current ->
			val newTree = setExpanded(current.fileTree, path, expanded = true)
			val selected = findDir(newTree, path)
			current.copy(fileTree = newTree, selectedFolder = selected)
		}
	}

	private fun toggleExpand(path: String) {
		_state.update { current ->
			val node = findDir(current.fileTree, path)
			val newExpanded = node?.let { !it.isExpanded } ?: true
			val newTree = setExpanded(current.fileTree, path, newExpanded)
			val selected = findDir(newTree, path)
			current.copy(fileTree = newTree, selectedFolder = selected)
		}
	}

	private fun handleFileClick(path: String) {
		// TODO: open file in editor
	}

	private fun handleNavigateUp() {
		_state.update { it.copy(currentPath = it.currentPath.substringBeforeLast("/")) }
	}

	private fun handleNewFileClick() {
		val selected = _state.value.selectedFolder
		val target = selected?.path ?: _state.value.currentPath
		// TODO: create file at target
	}

	private fun handleNewFolderClick() {
		val selected = _state.value.selectedFolder
		val target = selected?.path ?: _state.value.currentPath
		// TODO: create folder at target
	}

	private fun handleAddFileTo(path: String) {
		// TODO: prompt and create file at path
	}

	private fun handleAddFolderTo(path: String) {
		// TODO: prompt and create folder at path
	}

	private fun handleRefresh() {
		_state.update { it.copy(isLoading = true) }
		// TODO: actual file system scan from workspacePath
		_state.update { it.copy(isLoading = false) }
	}

	private fun handleExpandAll() {
		_state.update { it.copy(fileTree = setAllExpanded(it.fileTree, true)) }
	}

	private fun handleCollapseAll() {
		_state.update {
			it.copy(fileTree = setAllExpanded(it.fileTree, false), selectedFolder = null)
		}
	}

	// --- tree helpers ---

	private fun setExpanded(
		nodes: List<FileNode>,
		path: String,
		expanded: Boolean
	): List<FileNode> {
		return nodes.map { node ->
			when (node) {
				is FileNode.Directory -> {
					if (node.path == path) {
						node.copy(isExpanded = expanded)
					} else {
						node.copy(children = setExpanded(node.children, path, expanded))
					}
				}
				is FileNode.File -> node
			}
		}
	}

	private fun setAllExpanded(
		nodes: List<FileNode>,
		expanded: Boolean
	): List<FileNode> {
		return nodes.map { node ->
			when (node) {
				is FileNode.Directory -> node.copy(
					isExpanded = expanded,
					children = setAllExpanded(node.children, expanded)
				)
				is FileNode.File -> node
			}
		}
	}

	private fun findDir(nodes: List<FileNode>, path: String): FileNode.Directory? {
		for (node in nodes) {
			if (node is FileNode.Directory) {
				if (node.path == path) return node
				val found = findDir(node.children, path)
				if (found != null) return found
			}
		}
		return null
	}
}
