package dev.apercorn.typstry.search.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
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

object SearchTab : Tab {

	override val options: TabOptions
		@Composable get() {
			val icon = rememberVectorPainter(Icons.Outlined.Search)
			return remember { TabOptions(index = 4u, title = "Search", icon = icon) }
		}

	@Composable
	override fun Content() {
		SearchScreen()
	}
}

@Composable
fun SearchScreen() {
	val topBarTitleState = LocalTopBarTitleState.current
	val topBarActionsState = LocalTopBarActionsState.current

	DisposableEffect(Unit) {
		topBarTitleState.value = "Search"

		onDispose {
			topBarTitleState.value = ""
			topBarActionsState.value = emptyList()
		}
	}

	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text("Search — coming soon")
	}
}
