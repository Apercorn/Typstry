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
		val isExpanded: Boolean = false,
		val isLoaded: Boolean = false,
	) : FileNode
}

// File extensions to show in explorer
private val visibleExtensions = setOf(
	"typ", "md",
	"png", "jpg", "jpeg", "gif", "webp",
	"svg"
)

fun FileNode.isVisible(includeTypst: Boolean, includeMd: Boolean): Boolean {
	return when (this) {
		is FileNode.File -> {
			val ext = name.substringAfterLast('.', "").lowercase()
			ext in visibleExtensions && when (ext) {
				"typ" -> includeTypst
				"md" -> includeMd
				else -> true
			}
		}
		is FileNode.Directory -> {
			if (!isLoaded) true // show unloaded dirs so user can expand
			else children.any { child -> child.isVisible(includeTypst, includeMd) }
		}
	}
}