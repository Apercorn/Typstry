package dev.apercorn.typstry.explorer.presentation

import dev.apercorn.typstry.explorer.data.FileNode

object ExplorerContract {

	data class State(
		val fileTree: List<FileNode> = emptyList(),
		val workspacePath: String = "",
		val currentPath: String = "",
		val selectedFolder: FileNode.Directory? = null,
		val isLoading: Boolean = false,
		val error: String? = null,
		val showFileExtensions: Boolean = true,
		val includeTypstFiles: Boolean = true,
		val includeMdFiles: Boolean = true,
		val expandAll: Boolean = false,
		val collapseAll: Boolean = false
	)

	sealed interface Action {
		data class OnFolderClick(val path: String) : Action
		data class OnFileClick(val path: String) : Action
		data class OnToggleExpand(val path: String) : Action
		data object OnNavigateUp : Action
		data object OnNewFileClick : Action
		data object OnNewFolderClick : Action
		data class OnAddFileTo(val path: String) : Action
		data class OnAddFolderTo(val path: String) : Action
		data object OnRefresh : Action
		data object OnToggleShowFileExtensions : Action
		data object OnToggleIncludeTypstFiles : Action
		data object OnToggleIncludeMdFiles : Action
		data object OnExpandAll : Action
		data object OnCollapseAll : Action
	}
}
