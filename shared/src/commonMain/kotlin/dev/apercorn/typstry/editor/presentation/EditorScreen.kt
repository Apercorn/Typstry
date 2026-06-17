package dev.apercorn.typstry.editor.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.monkopedia.kodemirror.state.plus
import com.monkopedia.kodemirror.view.KodeMirror
import com.monkopedia.kodemirror.basicsetup.basicSetup
import com.monkopedia.kodemirror.lang.markdown.markdown
import com.monkopedia.kodemirror.themonedark.oneDark
import com.monkopedia.kodemirror.view.rememberEditorSession
import dev.apercorn.typstry.core.presentation.LocalCurrentEditorFile
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.core.presentation.TopBarAction
import dev.apercorn.typstry.editor.data.typstLanguage
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.*

object EditorTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = painterResource(Res.drawable.ic_text_content)
			return remember { TabOptions(index = 0u, title = "Editor", icon = icon) }
		}

	@Composable
	override fun Content() {
		EditorScreen()
	}
}

@Composable
fun EditorScreen() {
	val topBarTitleState = LocalTopBarTitleState.current
	val topBarActionsState = LocalTopBarActionsState.current
	val currentEditorFile = LocalCurrentEditorFile.current
	val viewModel = remember { EditorViewModel() }
	val state by viewModel.state.collectAsState()

	// Observe file path from explorer clicks
	LaunchedEffect(currentEditorFile.value) {
		val path = currentEditorFile.value
		if (path != null) {
			viewModel.loadFile(path)
		}
	}

	val displayIcon = painterResource(Res.drawable.ic_display)

	// Update top bar title and actions
	val fileName = state.fileName
	val isTypst = state.isTypst
	val previewMode = state.previewMode
	val filePath = state.filePath

	DisposableEffect(fileName, isTypst, previewMode, filePath, displayIcon) {
		topBarTitleState.value = "Editor"

		val actions = mutableListOf<TopBarAction>()
		if (isTypst && filePath != null) {
			actions.add(
				TopBarAction(
					icon = displayIcon,
					contentDescription = if (previewMode) "Show Editor" else "Show Preview",
					onClick = { viewModel.togglePreview() }
				)
			)
		}
		topBarActionsState.value = actions

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	// Editor body — edge-to-edge full screen behind nav bar
	Box(modifier = Modifier.fillMaxSize()) {
		when {
			state.isLoading -> {
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					CircularProgressIndicator()
				}
			}

			state.error != null -> {
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					Text(
						text = "Error: ${state.error}",
						color = MaterialTheme.colorScheme.error
					)
				}
			}

			state.filePath == null -> {
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					Text(
						text = "Select a file from the Files tab",
						color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
					)
				}
			}

			else -> {
				if (state.previewMode && state.isTypst) {
					val rootPath = state.filePath!!
						.substringBeforeLast('/')
						.substringBeforeLast('\\')
					TypstPreview(
						mainContent = state.content,
						projectRoot = rootPath,
						modifier = Modifier.fillMaxSize()
					)
				} else {
					val doc = state.content
					val isTypst = state.isTypst
					val langExtension = if (isTypst) typstLanguage.extension else markdown().extension

					val session = rememberEditorSession(
						doc = doc,
						extensions = basicSetup + langExtension + oneDark
					)

					KodeMirror(
						session = session,
						modifier = Modifier.fillMaxSize()
					)
				}
			}
		}
	}
}
