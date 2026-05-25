package dev.apercorn.typstry.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import org.jetbrains.compose.resources.painterResource
import typstry.shared.generated.resources.*

@Composable
fun FloatingNavBar(
	tabs: List<Tab>,
	onSearchClick: () -> Unit = {},
	modifier: Modifier = Modifier,
	backgroundColor: Color = Color(0xFF1E1E1E).copy(alpha = 0.85f),
	selectedColor: Color = Color.White.copy(alpha = 0.1f)
) {
	val tabNavigator = LocalTabNavigator.current

	Box(
		modifier = modifier
			.padding(bottom = 38.dp),
		contentAlignment = Alignment.BottomCenter
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(16.dp)
		) {
			// Pill with main tabs
			Surface(
				modifier = Modifier
					.border(
						2.dp,
						MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
						RoundedCornerShape(32.dp)
					),
				shape = RoundedCornerShape(32.dp),
				// shadowElevation = 8.dp,
				color = backgroundColor
			) {
				Row(
					modifier = Modifier.padding(
						horizontal = 4.dp,
						vertical = 4.dp
					),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalAlignment = Alignment.CenterVertically
				) {
					tabs.forEach { tab ->
						val selected = tabNavigator.current == tab

						Box(
							modifier = Modifier
								.clip(RoundedCornerShape(32.dp))
								.background(if (selected) selectedColor else Color.Transparent)
								.clickable(
									interactionSource = remember { MutableInteractionSource() },
									onClick = { tabNavigator.current = tab }
								)
								.padding(horizontal = 20.dp, vertical = 10.dp),
							contentAlignment = Alignment.Center
						) {
							tab.options.icon?.let { painter ->
								Icon(
									painter = painter,
									contentDescription = tab.options.title,
									modifier = Modifier.size(28.dp),
									tint = if (selected)
										Color.White
									else
										Color.White.copy(alpha = 0.6f)
								)
							}
						}
					}
				}
			}

			// Standalone Search Button
			Surface(
				modifier = Modifier
					.border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape),
				shape = CircleShape,
				// shadowElevation = 8.dp,
				color = backgroundColor
			) {
				Box(
					modifier = Modifier
						.clip(CircleShape)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							onClick = onSearchClick
						)
						.padding(all = 10.dp + 7.dp),
					contentAlignment = Alignment.Center
				) {
					Icon(
						painter = painterResource(Res.drawable.ic_search),
						contentDescription = "Search",
						modifier = Modifier.size(22.dp),
						tint = Color.White.copy(alpha = 0.6f)
					)
				}
			}
		}
	}
}

// ---------- Preview ----------

private class PreviewTab(
	private val _options: TabOptions
) : Tab {
	override val options: TabOptions
		@Composable get() = _options

	@Composable
	override fun Content() {
	}
}

@Preview
@Composable
fun FloatingNavBarPreview() {
	val tabs = listOf(
		PreviewTab(
			TabOptions(index = 0u, title = "Editor", icon = painterResource(Res.drawable.ic_text_content))
		),
		PreviewTab(
			TabOptions(index = 1u, title = "Files", icon = painterResource(Res.drawable.ic_folder))
		),
		PreviewTab(
			TabOptions(index = 2u, title = "Git", icon = painterResource(Res.drawable.ic_git_merge))
		),
		PreviewTab(
			TabOptions(
				index = 3u,
				title = "Settings",
				icon = painterResource(Res.drawable.ic_settings)
			)
		)
	)

	TypstryTheme {
		TabNavigator(tabs.first()) {
			Box(
				modifier = Modifier
					.fillMaxSize()
					.background(Color(0xFF141414))
			) {
				FloatingNavBar(
					tabs = tabs,
					onSearchClick = {}
				)
			}
		}
	}
}
