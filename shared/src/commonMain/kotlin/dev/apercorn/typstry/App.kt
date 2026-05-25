package dev.apercorn.typstry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import dev.apercorn.typstry.core.presentation.FloatingNavBar
import dev.apercorn.typstry.core.presentation.LocalCurrentEditorFile
import dev.apercorn.typstry.core.presentation.LocalTabNavigator
import dev.apercorn.typstry.core.presentation.LocalTopBarActionsState
import dev.apercorn.typstry.core.presentation.LocalTopBarTitleState
import dev.apercorn.typstry.core.presentation.LocalWorkspaceManager
import dev.apercorn.typstry.core.presentation.TopBarAction
import dev.apercorn.typstry.core.presentation.TypstryTheme
import dev.apercorn.typstry.core.presentation.AppTopBar
import dev.apercorn.typstry.core.domain.WorkspaceManager
import dev.apercorn.typstry.editor.presentation.EditorTab
import dev.apercorn.typstry.explorer.presentation.ExplorerTab
import dev.apercorn.typstry.git.presentation.GitTab
import dev.apercorn.typstry.search.presentation.SearchTab
import dev.apercorn.typstry.settings.presentation.SettingsTab

private val navTabs = listOf(EditorTab, ExplorerTab, GitTab, SettingsTab)

@Composable
@Preview
fun App() {
    val topBarTitleState = remember { mutableStateOf("") }
    val topBarActionsState = remember { mutableStateOf(emptyList<TopBarAction>()) }
    val currentEditorFile = remember { mutableStateOf<String?>(null) }
    val workspaceManager = remember { WorkspaceManager() }

    TypstryTheme {
        CompositionLocalProvider(
            LocalTopBarTitleState provides topBarTitleState,
            LocalTopBarActionsState provides topBarActionsState,
            LocalWorkspaceManager provides workspaceManager
        ) {
            TabNavigator(ExplorerTab) { tabNavigator ->
                CompositionLocalProvider(
                    LocalTabNavigator provides tabNavigator,
                    LocalCurrentEditorFile provides currentEditorFile
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Scaffold(
                            topBar = {
                                AppTopBar()
                            },
                            containerColor = Color(0xFF141414)
                        ) { padding ->
                            Box(modifier = Modifier.padding(padding)) {
                                CurrentTab()
                            }
                        }

                        FloatingNavBar(
                            tabs = navTabs,
                            onSearchClick = { tabNavigator.current = SearchTab },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}