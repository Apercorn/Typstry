package dev.apercorn.typstry.explorer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.apercorn.typstry.core.domain.WorkspaceManager
import dev.apercorn.typstry.explorer.data.ExplorerRepository
import dev.apercorn.typstry.explorer.data.FileNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExplorerViewModel(
	private val workspaceManager: WorkspaceManager = WorkspaceManager()
) : ViewModel() {

	private val _state = MutableStateFlow(ExplorerContract.State())
	val state: StateFlow<ExplorerContract.State> = _state.asStateFlow()

	init {
		viewModelScope.launch {
			workspaceManager.activeWorkspace.collect { ws ->
				val path = ws?.localPath ?: ""
				_state.update { it.copy(workspacePath = path) }
				if (path.isNotBlank()) scanTree(path)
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
			ExplorerContract.Action.OnToggleIncludeTypstFiles -> {
				_state.update { it.copy(includeTypstFiles = !it.includeTypstFiles) }
				rescanCurrent()
			}
			ExplorerContract.Action.OnToggleIncludeMdFiles -> {
				_state.update { it.copy(includeMdFiles = !it.includeMdFiles) }
				rescanCurrent()
			}
			ExplorerContract.Action.OnExpandAll -> handleExpandAll()
			ExplorerContract.Action.OnCollapseAll -> handleCollapseAll()
		}
	}

	// --- lazy expand / folder click ---

	private fun handleFolderClick(path: String) {
		toggleExpand(path)
	}

	private fun toggleExpand(path: String) {
		val node = findDir(_state.value.fileTree, path) ?: return
		if (node.isExpanded) {
			// Collapse
			_state.update { current ->
				current.copy(
					fileTree = setExpanded(current.fileTree, path, false),
					selectedFolder = null,
				)
			}
		} else if (!node.isLoaded) {
			// Lazy-load children, then expand
			loadDirChildren(path)
		} else {
			// Already loaded — just expand
			_state.update { current ->
				val newTree = setExpanded(current.fileTree, path, true)
				val selected = findDir(newTree, path)
				current.copy(fileTree = newTree, selectedFolder = selected)
			}
		}
	}

	private fun loadDirChildren(path: String) {
		viewModelScope.launch {
			val children = withContext(Dispatchers.Default) {
				ExplorerRepository.loadChildren(path)
			}
			_state.update { state ->
				val newTree = replaceDir(state.fileTree, path) { dir ->
					dir.copy(
						children = children,
						isExpanded = true,
						isLoaded = true,
					)
				}
				val selected = findDir(newTree, path)
				state.copy(fileTree = newTree, selectedFolder = selected)
			}
		}
	}

	// --- placeholder actions ---

	private fun handleFileClick(path: String) { /* TODO */ }
	private fun handleNavigateUp() {
		_state.update { it.copy(currentPath = it.currentPath.substringBeforeLast("/")) }
	}
	private fun handleNewFileClick() { /* TODO */ }
	private fun handleNewFolderClick() { /* TODO */ }
	private fun handleAddFileTo(path: String) { /* TODO */ }
	private fun handleAddFolderTo(path: String) { /* TODO */ }

	private fun handleRefresh() {
		val path = _state.value.workspacePath
		if (path.isNotBlank()) scanTree(path)
	}

	// --- scan ---

	private fun scanTree(path: String) {
		_state.update { it.copy(isLoading = true, error = null) }
		viewModelScope.launch {
			try {
				ExplorerRepository.clearCache()
				val wsId = workspaceManager.getActiveWorkspace()?.id
				val tree = withContext(Dispatchers.Default) {
					ExplorerRepository.scanSingleLevel(
						rootPath = path,
						workspaceId = wsId,
					)
				}
				_state.update {
					it.copy(
						fileTree = tree,
						currentPath = path,
						isLoading = false,
						selectedFolder = null,
					)
				}
			} catch (e: Exception) {
				_state.update {
					it.copy(
						isLoading = false,
						error = e.message ?: "Failed to scan directory",
					)
				}
			}
		}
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
		expanded: Boolean,
	): List<FileNode> {
		return nodes.map { node ->
			when (node) {
				is FileNode.Directory -> {
					if (node.path == path) node.copy(isExpanded = expanded)
					else node.copy(children = setExpanded(node.children, path, expanded))
				}
				is FileNode.File -> node
			}
		}
	}

	private fun setAllExpanded(
		nodes: List<FileNode>,
		expanded: Boolean,
	): List<FileNode> {
		return nodes.map { node ->
			when (node) {
				is FileNode.Directory -> node.copy(
					isExpanded = expanded,
					children = setAllExpanded(node.children, expanded),
				)
				is FileNode.File -> node
			}
		}
	}

	private fun findDir(
		nodes: List<FileNode>,
		path: String,
	): FileNode.Directory? {
		for (node in nodes) {
			if (node is FileNode.Directory) {
				if (node.path == path) return node
				val found = findDir(node.children, path)
				if (found != null) return found
			}
		}
		return null
	}

	/** Replace a Directory at [path] via [transform], return new tree. */
	private fun replaceDir(
		nodes: List<FileNode>,
		path: String,
		transform: (FileNode.Directory) -> FileNode.Directory,
	): List<FileNode> {
		return nodes.map { node ->
			when (node) {
				is FileNode.Directory -> {
					if (node.path == path) transform(node)
					else node.copy(children = replaceDir(node.children, path, transform))
				}
				is FileNode.File -> node
			}
		}
	}

	private fun rescanCurrent() {
		val path = _state.value.workspacePath
		if (path.isNotBlank()) scanTree(path)
	}
}
