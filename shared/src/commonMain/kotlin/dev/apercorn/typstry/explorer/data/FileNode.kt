package dev.apercorn.typstry.explorer.data

sealed interface FileNode {
	val name: String
	val path: String

	data class File(
		override val name: String,
		override val path: String
	) : FileNode

	data class Directory(
		override val name: String,
		override val path: String,
		val children: List<FileNode> = emptyList(),
		val isExpanded: Boolean = false
	) : FileNode
}