package dev.apercorn.typstry.core.presentation

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector

data class TopBarAction(
	val icon: Painter?,
	val contentDescription: String,
	val onClick: () -> Unit
)

sealed interface TopBarMenuItem {
	val icon: Painter?
	val label: String

	data class Action(
		override val icon: Painter? = null,
		override val label: String,
		val onClick: () -> Unit
	) : TopBarMenuItem

	data class Toggle(
		override val icon: Painter? = null,
		override val label: String,
		val checked: Boolean,
		val onToggle: () -> Unit
	) : TopBarMenuItem
}
