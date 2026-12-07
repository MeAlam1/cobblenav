package com.metacontent.cobblenav.client.gui.pokefinder

import com.cobblemon.mod.common.client.render.drawScaledText
import com.metacontent.cobblenav.utils.extensions.fillWithOutline
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.FastColor

object PokefinderUi {
	val TEXT = FastColor.ARGB32.color(255, 255, 255, 255)
	val MUTED = FastColor.ARGB32.color(255, 185, 205, 220)
	val FILL = FastColor.ARGB32.color(80, 0, 0, 0)
	val FILL_HOVER = FastColor.ARGB32.color(140, 0, 0, 0)
	val PANEL = FastColor.ARGB32.color(45, 0, 0, 0)
	val OUTLINE = FastColor.ARGB32.color(110, 255, 255, 255)
	val SELECTED = FastColor.ARGB32.color(235, 255, 255, 255)
	val SELECTED_TEXT = FastColor.ARGB32.color(255, 35, 70, 95)
	val ACCENT = FastColor.ARGB32.color(255, 255, 214, 92)
	val DANGER = FastColor.ARGB32.color(255, 220, 75, 75)

	fun box(guiGraphics: GuiGraphics, x: Int, y: Int, width: Int, height: Int, selected: Boolean = false, hovered: Boolean = false) {
		guiGraphics.fillWithOutline(
			x,
			y,
			x + width,
			y + height,
			when {
				selected -> SELECTED
				hovered -> FILL_HOVER
				else -> FILL
			},
			if (selected) SELECTED else OUTLINE,
		)
	}

	fun text(
		guiGraphics: GuiGraphics,
		text: Component,
		x: Number,
		y: Number,
		colour: Int = TEXT,
		maxWidth: Int? = null,
		centered: Boolean = false,
		scale: Float = 1f,
		shadow: Boolean = false,
	) = drawScaledText(
		context = guiGraphics,
		text = text as? MutableComponent ?: text.copy(),
		x = x,
		y = y,
		colour = colour,
		maxCharacterWidth = maxWidth?.let { (it / scale).toInt() } ?: Int.MAX_VALUE,
		centered = centered,
		scale = scale,
		shadow = shadow,
	)

	fun sectionTitle(guiGraphics: GuiGraphics, text: Component, x: Int, y: Int, width: Int) {
		text(guiGraphics, text, x, y, MUTED, scale = 0.75f)
		guiGraphics.fill(x, y + 7, x + width, y + 8, OUTLINE)
	}
}
