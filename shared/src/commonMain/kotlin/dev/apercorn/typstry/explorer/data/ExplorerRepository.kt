package dev.apercorn.typstry.explorer.data

import dev.apercorn.typstry.core.data.BookmarkStorage
import io.github.vinceglb.filekit.*

object ExplorerRepository {

	// Cache child PlatformFiles so lazy loading preserves SAF permissions
	private val dirCache = mutableMapOf<String, PlatformFile>()

	fun clearCache() {
		dirCache.clear()
	}

	/**
	 * Scans only the top level of [rootPath], building [FileNode] tree with
	 * [FileNode.Directory.isLoaded] = false (children fetched on expand).
	 */
	suspend fun scanSingleLevel(
		rootPath: String,
		workspaceId: String? = null,
		sort: Boolean = true,
	): List<FileNode> {
		val root = resolveRoot(rootPath, workspaceId) ?: return emptyList()
		if (!root.exists() || !root.isDirectory()) return emptyList()
		return scanChildrenOf(root, sort)
	}

	/**
	 * Loads children for a previously-scanned directory identified by [dirPath].
	 * Relies on [dirCache] to get [PlatformFile] with SAF permissions intact.
	 */
	suspend fun loadChildren(
		dirPath: String,
		sort: Boolean = true,
	): List<FileNode> {
		val dir = dirCache[dirPath] ?: return emptyList()
		return scanChildrenOf(dir, sort)
	}

	/** Resolve root — bookmark first, skip content:// fallback. */
	private suspend fun resolveRoot(
		path: String,
		workspaceId: String?,
	): PlatformFile? {
		if (workspaceId != null) {
			val fromBookmark = BookmarkStorage.restore(workspaceId)
			if (fromBookmark != null && fromBookmark.exists() && fromBookmark.isDirectory()) {
				dirCache[path] = fromBookmark
				return fromBookmark
			}
		}
		if (path.startsWith("content://")) return null
		return try {
			PlatformFile(path).also { dirCache[path] = it }
		} catch (_: Exception) {
			null
		}
	}

	/** List a single directory level, cache children, return [FileNode] list. */
	private suspend fun scanChildrenOf(
		dir: PlatformFile,
		sort: Boolean,
	): List<FileNode> {
		val entries = dir.list().filter { !it.name.startsWith(".") }
		// Cache each entry by its path so lazy loads retain SAF permissions
		entries.forEach { dirCache[it.path] = it }

		val dirs = entries.filter { it.isDirectory() }
		val files = entries.filter { it.isRegularFile() }

		val nodes = mutableListOf<FileNode>()

		for (subDir in (if (sort) dirs.sortedBy { it.name } else dirs)) {
			nodes.add(
				FileNode.Directory(
					name = subDir.name,
					path = subDir.path,
					// Children NOT loaded yet — lazy
					isLoaded = false,
				)
			)
		}
		for (file in (if (sort) files.sortedBy { it.name } else files)) {
			nodes.add(
				FileNode.File(
					name = file.name,
					path = file.path,
				)
			)
		}
		return nodes
	}

	/**
	 * Read file contents as UTF-8 text. Uses cached [PlatformFile] (SAF) or
	 * falls back to raw [PlatformFile] constructor for non-content URIs.
	 */
	suspend fun readFileText(path: String): String? {
		val file = dirCache[path] ?: try {
			if (path.startsWith("content://")) return null
			PlatformFile(path)
		} catch (_: Exception) { return null }
		return try {
			file.readBytes().decodeToString()
		} catch (_: Exception) { null }
	}
}