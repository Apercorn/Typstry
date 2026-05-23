package dev.apercorn.typstry.git.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState

object GitTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = rememberVectorPainter(Icons.Outlined.Share)
			return remember { TabOptions(index = 2u, title = "Git", icon = icon) }
		}

	@Composable
	override fun Content() {
		GitScreen()
	}
}

@Composable
fun GitScreen() {
	val topBarTitleState = LocalTopBarTitleState.current
	val topBarActionsState = LocalTopBarActionsState.current

	DisposableEffect(Unit) {
		topBarTitleState.value = "Source Control"

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text("Git — coming soon")
	}
}
