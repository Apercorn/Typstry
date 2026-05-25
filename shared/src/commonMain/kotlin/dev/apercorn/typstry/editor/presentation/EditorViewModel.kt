package dev.apercorn.typstry.editor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.apercorn.typstry.explorer.data.ExplorerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditorViewModel : ViewModel() {

	private val _state = MutableStateFlow(EditorState())
	val state: StateFlow<EditorState> = _state.asStateFlow()

	fun loadFile(path: String) {
		if (path == _state.value.filePath) return
		_state.update { it.copy(filePath = path, content = "", isLoading = true, error = null) }
		viewModelScope.launch {
			val text = withContext(Dispatchers.Default) {
				ExplorerRepository.readFileText(path)
			}
			if (text != null) {
				_state.update { it.copy(content = text, isLoading = false) }
			} else {
				_state.update { it.copy(isLoading = false, error = "Failed to read file") }
			}
		}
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
) {
	val fileName: String get() = filePath?.substringAfterLast('/')?.substringAfterLast('\\') ?: ""
	val isTypst: Boolean get() = fileName.endsWith(".typ")
}