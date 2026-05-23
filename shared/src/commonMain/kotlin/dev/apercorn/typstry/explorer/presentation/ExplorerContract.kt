package dev.apercorn.typstry.explorer.presentation

import dev.apercorn.typstry.explorer.data.FileNode

object ExplorerContract {

	data class State(
		val fileTree: List<FileNode> = emptyList(),
		val currentPath: String = "",
		val isLoading: Boolean = false,
		val error: String? = null
	)

	sealed interface Action {
		data class OnFolderClick(val path: String) : Action
		data class OnFileClick(val path: String) : Action
		data object OnNavigateUp : Action
		data object OnNewFileClick : Action
		data object OnNewFolderClick : Action
		data object OnRefresh : Action
	}
}
