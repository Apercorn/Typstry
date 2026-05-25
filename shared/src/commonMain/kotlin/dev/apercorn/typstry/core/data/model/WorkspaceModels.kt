package dev.apercorn.typstry.core.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
	val isDarkMode: Boolean = false,
	val lastActiveWorkspaceId: String? = null
)

@Serializable
data class Workspace(
	val id: String,
	val name: String,
	val localPath: String,
	val gitRepo: String? = null,
	val createdAt: Long,
	val lastOpenedAt: Long
)

@Serializable
data class WorkspacePreferences(
	val workspaces: List<Workspace> = emptyList()
)

@Serializable
data class CreateWorkspaceRequest(
	val name: String,
	val localPath: String,
	val gitRepo: String? = null
)