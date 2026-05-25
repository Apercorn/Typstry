package dev.apercorn.typstry.editor.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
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

	DisposableEffect(Unit) {
		topBarTitleState.value = "Editor"

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text("Editor — coming soon")
	}
}
