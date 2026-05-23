package dev.apercorn.typstry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import dev.apercorn.typstry.core.presentation.FloatingNavBar
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.core.presentation.TopBarAction
import dev.apercorn.typstry.core.presentation.TypstryTopBar
import dev.apercorn.typstry.editor.presentation.EditorTab
import dev.apercorn.typstry.explorer.presentation.ExplorerTab
import dev.apercorn.typstry.git.presentation.GitTab
import dev.apercorn.typstry.search.presentation.SearchTab
import dev.apercorn.typstry.settings.presentation.SettingsTab

private val allTabs = listOf(EditorTab, ExplorerTab, GitTab, SettingsTab, SearchTab)

@Composable
@Preview
fun App() {
	val topBarTitleState = remember { mutableStateOf("") }
	val topBarActionsState = remember { mutableStateOf(emptyList<TopBarAction>()) }

	CompositionLocalProvider(
		LocalTopBarTitleState provides topBarTitleState,
		LocalTopBarActionsState provides topBarActionsState
	) {
		TabNavigator(ExplorerTab) { tabNavigator ->
			Scaffold(
				topBar = {
					TypstryTopBar()
				},
				bottomBar = {
					FloatingNavBar(tabs = allTabs)
				}
			) { padding ->
				Box(modifier = Modifier.padding(padding)) {
					CurrentTab()
				}
			}
		}
	}
}