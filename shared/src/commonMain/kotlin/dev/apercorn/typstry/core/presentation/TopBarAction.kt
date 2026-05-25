package dev.apercorn.typstry.core.presentation

import androidx.compose.ui.graphics.vector.ImageVector

data class TopBarAction(
	val icon: ImageVector?,
	val contentDescription: String,
	val onClick: () -> Unit
)

sealed interface TopBarMenuItem {
	val icon: ImageVector?
	val label: String

	data class Action(
		override val icon: ImageVector? = null,
		override val label: String,
		val onClick: () -> Unit
	) : TopBarMenuItem

	data class Toggle(
		override val icon: ImageVector? = null,
		override val label: String,
		val checked: Boolean,
		val onToggle: () -> Unit
	) : TopBarMenuItem
}
