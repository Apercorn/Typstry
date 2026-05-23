package dev.apercorn.typstry.core.presentation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator

@Composable
fun FloatingNavBar(tabs: List<cafe.adriel.voyager.navigator.tab.Tab>) {
	val tabNavigator = LocalTabNavigator.current

	NavigationBar {
		tabs.forEach { tab ->
			NavigationBarItem(
				selected = tabNavigator.current == tab,
				onClick = { tabNavigator.current = tab },
				icon = {
					tab.options.icon?.let { painter ->
						Icon(painter, contentDescription = tab.options.title)
					}
				},
				label = { Text(tab.options.title) }
			)
		}
	}
}
