package dev.apercorn.typstry.core.data

import io.github.vinceglb.filekit.*

/**
 * Stores and loads FileKit BookmarkData for workspace directories.
 * Bookmarks preserve SAF content:// URI permissions across app restarts.
 * Each bookmark is stored as a file in the app's databases directory.
 */
object BookmarkStorage {

	private val storageDir: PlatformFile
		get() = FileKit.databasesDir / "bookmarks"

	/**
	 * Save bookmark data from a [directory] (e.g. picked via SAF) associated with [workspaceId].
	 */
	suspend fun save(workspaceId: String, directory: PlatformFile) {
		storageDir.createDirectories()
		val bookmark = directory.bookmarkData()
		val file = storageDir / "$workspaceId.bookmark"
		file.write(bookmark.bytes)
	}

	/**
	 * Restore a [PlatformFile] from a saved bookmark for [workspaceId].
	 * Returns null if no bookmark exists or if it can't be restored.
	 */
	suspend fun restore(workspaceId: String): PlatformFile? {
		val file = storageDir / "$workspaceId.bookmark"
		if (!file.exists()) return null
		return try {
			val bytes = file.readBytes()
			PlatformFile.fromBookmarkData(bytes)
		} catch (_: Exception) {
			null
		}
	}

	/**
	 * Delete a saved bookmark for [workspaceId].
	 */
	suspend fun delete(workspaceId: String) {
		val file = storageDir / "$workspaceId.bookmark"
		if (file.exists()) file.delete()
	}
}