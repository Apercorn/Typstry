package dev.apercorn.typstry.editor.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.monkopedia.kodemirror.KodeMirror
import com.monkopedia.kodemirror.basic.setup.basicSetup
import com.monkopedia.kodemirror.lang.markdown.markdown
import com.monkopedia.kodemirror.theme.one.dark.oneDark
import com.monkopedia.kodemirror.view.rememberEditorSession
import dev.apercorn.typstry.core.presentation.LocalCurrentEditorFile
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.editor.data.typstLanguage
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.Res
import typstry.shared.generated.resources.ic_text_content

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
	val state = viewModel.state

	// Observe file path from explorer clicks
	LaunchedEffect(currentEditorFile.value) {
		val path = currentEditorFile.value
		if (path != null) {
			viewModel.loadFile(path)
		}
	}

	// Update top bar title
	val fileName = state.value.fileName
	DisposableEffect(fileName) {
		topBarTitleState.value = fileName.ifEmpty { "Editor" }
		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	// Editor body — edge-to-edge full screen behind nav bar
	Box(modifier = Modifier.fillMaxSize()) {
		when {
			state.value.isLoading -> {
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					CircularProgressIndicator()
				}
			}

			state.value.error != null -> {
				Box(
					modifier = Modifier.fillMaxSize(),
					contentAlignment = Alignment.Center
				) {
					Text(
						text = "Error: ${state.value.error}",
						color = MaterialTheme.colorScheme.error
					)
				}
			}

			state.value.filePath == null -> {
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
				val doc = state.value.content
				val isTypst = state.value.isTypst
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
