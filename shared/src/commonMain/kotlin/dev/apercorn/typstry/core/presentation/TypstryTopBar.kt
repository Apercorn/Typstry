package dev.apercorn.typstry.core.presentation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf

val LocalTopBarTitleState = compositionLocalOf { mutableStateOf("") as MutableState<String> }
val LocalTopBarActionsState =
	compositionLocalOf { mutableStateOf(emptyList<TopBarAction>()) as MutableState<List<TopBarAction>> }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypstryTopBar() {
	val title = LocalTopBarTitleState.current.value
	val actions = LocalTopBarActionsState.current.value

	TopAppBar(
		title = { Text(title) },
		actions = {
			actions.forEach { action ->
				IconButton(onClick = action.onClick) {
					Icon(action.icon, contentDescription = action.contentDescription)
				}
			}
		}
	)
}
