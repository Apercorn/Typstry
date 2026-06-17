package dev.apercorn.typstry.editor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.apercorn.typstry.explorer.data.ExplorerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val log = Logger.withTag("Editor")

class EditorViewModel : ViewModel() {

	private val _state = MutableStateFlow(EditorState())
	val state: StateFlow<EditorState> = _state.asStateFlow()

	fun loadFile(path: String) {
		if (path == _state.value.filePath) {
			log.d { "loadFile: already loaded $path" }
			return
		}
		log.d { "loadFile: $path" }
		_state.update { it.copy(filePath = path, content = "", isLoading = true, error = null) }
		viewModelScope.launch {
			val text = withContext(Dispatchers.Default) {
				ExplorerRepository.readFileText(path)
			}
			if (text != null) {
				log.d { "loadFile: loaded ${text.length} chars from $path" }
				_state.update { it.copy(content = text, isLoading = false) }
			} else {
				log.w { "loadFile: failed to read $path" }
				_state.update { it.copy(isLoading = false, error = "Failed to read file") }
			}
		}
	}

	fun togglePreview() {
		_state.update { it.copy(previewMode = !it.previewMode) }
	}

	fun clear() {
		_state.value = EditorState()
	}
}

data class EditorState(
	val filePath: String? = null,
	val content: String = "",
	val isLoading: Boolean = false,
	val error: String? = null,
	val previewMode: Boolean = false,
) {
	val fileName: String get() = filePath?.substringAfterLast('/')?.substringAfterLast('\\') ?: ""
	val isTypst: Boolean get() = fileName.endsWith(".typ")
}