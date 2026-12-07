package com.metacontent.cobblenav.client.gui.widget.pokefinder

import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderUi
import com.metacontent.cobblenav.client.gui.widget.button.PokenavButton
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

class ToggleButton(
	width: Int,
	height: Int,
	private val text: Component? = null,
	val hint: Component? = null,
	private val selected: () -> Boolean,
	private val content: ((GuiGraphics, ToggleButton, Boolean) -> Unit)? = null,
	action: () -> Unit,
) : PokenavButton(0, 0, width, height, text ?: Component.empty(), false, { action() }) {
	override fun renderWidget(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
		val isSelected = selected()
		PokefinderUi.box(guiGraphics, x, y, width, height, isSelected, isHovered(i, j))
		content?.invoke(guiGraphics, this, isSelected)
		text?.let {
			PokefinderUi.text(
				guiGraphics,
				it,
				x + width / 2f,
				y + (height - 7) / 2f,
				if (isSelected) PokefinderUi.SELECTED_TEXT else PokefinderUi.TEXT,
				maxWidth = width - 4,
				centered = true,
				scale = 0.8f,
			)
		}
	}

	fun place(x: Int, y: Int): ToggleButton {
		this.x = x
		this.y = y
		return this
	}
}
