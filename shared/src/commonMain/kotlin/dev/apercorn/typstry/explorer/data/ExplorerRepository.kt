package dev.apercorn.typstry.explorer.data

import co.touchlab.kermit.Logger
import dev.apercorn.typstry.core.data.BookmarkStorage
import io.github.vinceglb.filekit.*

private val log = Logger.withTag("ExplorerRepo")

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
		log.d { "scanSingleLevel path=$rootPath" }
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
		val dir = dirCache[dirPath] ?: run {
			log.w { "loadChildren: no cached PlatformFile for $dirPath" }
			return emptyList()
		}
		log.d { "loadChildren $dirPath" }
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
				log.d { "resolveRoot: using bookmark for workspace=$workspaceId" }
				dirCache[path] = fromBookmark
				return fromBookmark
			}
			log.d { "resolveRoot: no valid bookmark for workspace=$workspaceId, trying fallback" }
		}
		if (path.startsWith("content://")) {
			log.w { "resolveRoot: content:// URI without valid bookmark — returning null" }
			return null
		}
		return try {
			PlatformFile(path).also {
				dirCache[path] = it
				log.d { "resolveRoot: created PlatformFile from path" }
			}
		} catch (e: Exception) {
			log.e(e) { "resolveRoot: failed to create PlatformFile for $path" }
			null
		}
	}

	/** List a single directory level, cache children, return [FileNode] list. */
	private suspend fun scanChildrenOf(
		dir: PlatformFile,
		sort: Boolean,
	): List<FileNode> {
		log.d { "scanChildrenOf ${dir.path}" }
		val entries = dir.list().filter { !it.name.startsWith(".") }
		entries.forEach { dirCache[it.path] = it }

		val dirs = entries.filter { it.isDirectory() }
		val files = entries.filter { it.isRegularFile() }

		val nodes = mutableListOf<FileNode>()

		for (subDir in (if (sort) dirs.sortedBy { it.name } else dirs)) {
			nodes.add(
				FileNode.Directory(
					name = subDir.name,
					path = subDir.path,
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
		log.d { "scanChildrenOf ${dir.path} -> ${nodes.size} nodes (${dirs.size} dirs, ${files.size} files)" }
		return nodes
	}

	/**
	 * Read file contents as UTF-8 text.
	 */
	suspend fun readFileText(path: String): String? {
		val file = dirCache[path] ?: try {
			if (path.startsWith("content://")) {
				log.w { "readFileText: content:// URI not in cache — returning null" }
				return null
			}
			PlatformFile(path)
		} catch (e: Exception) {
			log.e(e) { "readFileText: failed to create PlatformFile for $path" }
			return null
		}
		return try {
			file.readBytes().decodeToString().also {
				log.d { "readFileText: read ${it.length} chars from $path" }
			}
		} catch (e: Exception) {
			log.e(e) { "readFileText: failed to read $path" }
			null
		}
	}

	/**
	 * Recursively walks the directory at [rootPath] and returns a map of
	 * relative path → file content for all text-based files.
	 *
	 * Only includes files with extensions that typst could resolve:
	 * .typ, .md, .txt, and common config/data formats.
	 * Binary files (images, fonts) are skipped as the lite bundle handles them
	 * via CDN — full offline VFS for binaries can be added later with [mapShadow].
	 *
	 * Uses [dirCache] so SAF permissions are preserved during traversal.
	 */
	suspend fun collectProjectFiles(
		rootPath: String,
		workspaceId: String? = null,
	): Map<String, String> {
		val root = resolveRoot(rootPath, workspaceId) ?: return emptyMap()
		if (!root.exists() || !root.isDirectory()) return emptyMap()
		log.d { "collectProjectFiles: walking $rootPath" }
		val result = mutableMapOf<String, String>()
		walkRecursive(root, root.path, result)
		log.d { "collectProjectFiles: collected ${result.size} files" }
		return result
	}

	private suspend fun walkRecursive(
		dir: PlatformFile,
		rootPath: String,
		result: MutableMap<String, String>,
	) {
		val entries = dir.list().filter { !it.name.startsWith(".") }
		entries.forEach { dirCache[it.path] = it }

		for (entry in entries) {
			if (entry.isDirectory()) {
				walkRecursive(entry, rootPath, result)
			} else if (entry.isRegularFile()) {
				val ext = entry.name.substringAfterLast('.', "").lowercase()
				if (ext in textFileExtensions) {
					val relativePath = entry.path
						.removePrefix(rootPath)
						.trimStart('/', '\\')
					val content = try {
						entry.readBytes().decodeToString()
					} catch (e: Exception) {
						log.w { "collectProjectFiles: skipping unreadable file ${entry.path}" }
						null
					}
					if (content != null) {
						result[relativePath] = content
					}
				}
			}
		}
	}
}

private val textFileExtensions = setOf(
	"typ", "md", "txt", "json", "yaml", "yml", "toml",
	"css", "html", "js", "ts", "xml",
)