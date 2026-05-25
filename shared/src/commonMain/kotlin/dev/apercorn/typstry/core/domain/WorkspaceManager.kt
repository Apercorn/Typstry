package dev.apercorn.typstry.core.domain

import dev.apercorn.typstry.core.data.BookmarkStorage
import dev.apercorn.typstry.core.data.DataStoreManager
import dev.apercorn.typstry.core.data.model.CreateWorkspaceRequest
import dev.apercorn.typstry.core.data.model.Workspace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class WorkspaceManager {

	private val workspaceStore get() = DataStoreManager.workspaceStore
	private val settingsStore get() = DataStoreManager.appSettingsStore

	val workspaces: Flow<List<Workspace>> = workspaceStore.data.map { it.workspaces }

	val activeWorkspaceId: Flow<String?> = settingsStore.data.map { it.lastActiveWorkspaceId }

	val activeWorkspace: Flow<Workspace?> = combine(
		settingsStore.data,
		workspaceStore.data
	) { settings, prefs ->
		val id = settings.lastActiveWorkspaceId ?: return@combine null
		prefs.workspaces.find { it.id == id }
	}

	suspend fun addWorkspace(request: CreateWorkspaceRequest): Workspace {
		val now = epochMillis()
		val ws = Workspace(
			id = generateId(),
			name = request.name,
			localPath = request.localPath,
			gitRepo = request.gitRepo,
			createdAt = now,
			lastOpenedAt = now
		)
		workspaceStore.updateData { prefs ->
			prefs.copy(workspaces = prefs.workspaces + ws)
		}
		return ws
	}

	suspend fun removeWorkspace(id: String) {
		workspaceStore.updateData { prefs ->
			prefs.copy(workspaces = prefs.workspaces.filter { it.id != id })
		}
		settingsStore.updateData { settings ->
			if (settings.lastActiveWorkspaceId == id) settings.copy(lastActiveWorkspaceId = null)
			else settings
		}
		// Clean up saved bookmark
		BookmarkStorage.delete(id)
	}

	suspend fun setActiveWorkspace(id: String?) {
		settingsStore.updateData { it.copy(lastActiveWorkspaceId = id) }
	}

	suspend fun getActiveWorkspace(): Workspace? {
		val settings = settingsStore.data.first()
		val id = settings.lastActiveWorkspaceId ?: return null
		val prefs = workspaceStore.data.first()
		return prefs.workspaces.find { it.id == id }
	}

	suspend fun getAllWorkspaces(): List<Workspace> {
		return workspaceStore.data.first().workspaces
	}
}

private fun generateId(): String {
	val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
	return buildString(32) {
		repeat(32) { append(chars[Random.nextInt(chars.length)]) }
	}
}