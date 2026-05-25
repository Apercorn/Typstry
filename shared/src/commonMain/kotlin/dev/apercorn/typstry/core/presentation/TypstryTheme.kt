package dev.apercorn.typstry.core.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
	background = Color(0xFF101010),
	surface = Color(0xFF141414),
	surfaceVariant = Color(0xFF212122),
	outline = Color(0xFF2E2D2D),
	outlineVariant = Color(0xFF2E2D2D),
	onBackground = Color.White,
	onSurface = Color.White,
	onSurfaceVariant = Color(0xFF9E9E9E),
	primary = Color(0xFF6C8CFF),
	onPrimary = Color.White,
	primaryContainer = Color(0xFF2E2E2E),
	onPrimaryContainer = Color.White,
	secondaryContainer = Color(0xFF2E2D2D),
	onSecondaryContainer = Color.White,
)

@Composable
fun TypstryTheme(
	content: @Composable () -> Unit
) {
	MaterialTheme(
		colorScheme = DarkColorScheme,
		content = content
	)
}