package dev.apercorn.typstry.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioStorage
import dev.apercorn.typstry.core.data.model.AppSettings
import dev.apercorn.typstry.core.data.model.WorkspacePreferences
import io.github.vinceglb.filekit.*
import okio.FileSystem
import okio.Path.Companion.toPath

object DataStoreManager {

	private val dirPath = FileKit.databasesDir.path.toPath()

	val appSettingsStore: DataStore<AppSettings> = DataStoreFactory.create(
		storage = OkioStorage(
			fileSystem = FileSystem.SYSTEM,
			serializer = KotlinxSerializer(AppSettings(), AppSettings.serializer()),
			producePath = { dirPath / "app_settings.json" }
		)
	)

	val workspaceStore: DataStore<WorkspacePreferences> = DataStoreFactory.create(
		storage = OkioStorage(
			fileSystem = FileSystem.SYSTEM,
			serializer = KotlinxSerializer(WorkspacePreferences(), WorkspacePreferences.serializer()),
			producePath = { dirPath / "workspaces.json" }
		)
	)
}