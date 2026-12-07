package com.metacontent.cobblenav.client.gui.widget.pokefinder

import com.cobblemon.mod.common.client.gui.summary.widgets.SoundlessWidget
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderUi
import com.metacontent.cobblenav.client.settings.pokefinder.filter.FilterChip
import com.metacontent.cobblenav.utils.I18nUtil.label
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

class TrackingBar(x: Int, y: Int, width: Int) : SoundlessWidget(x, y, width, HEIGHT, Component.empty()) {
	companion object {
		const val HEIGHT = 13
		const val GAP = 3
		const val PADDING = 4
		const val REMOVE_WIDTH = 7
		const val TEXT_SCALE = 0.8f
	}

	private class PlacedChip(val chip: FilterChip, val x: Int, val width: Int)

	private val font = Minecraft.getInstance().font
	private var placed: List<PlacedChip> = emptyList()

	private fun chipWidth(chip: FilterChip) = (font.width(chip.text) * TEXT_SCALE).toInt() + 2 * PADDING + REMOVE_WIDTH

	override fun renderWidget(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
		val chips = CobblenavClient.pokefinderSettings?.getFilters().orEmpty().filter { it.isActive() }.flatMap { it.chips() }
		val title = label("pokefinder.tracking")
		PokefinderUi.text(guiGraphics, title, x, y + 3, PokefinderUi.MUTED, scale = TEXT_SCALE)
		var chipX = x + (font.width(title) * TEXT_SCALE).toInt() + GAP + 2

		if (chips.isEmpty()) {
			PokefinderUi.text(guiGraphics, label("pokefinder.tracking.everything"), chipX, y + 3, PokefinderUi.TEXT, x + width - chipX, scale = TEXT_SCALE)
			placed = emptyList()
			return
		}

		val result = mutableListOf<PlacedChip>()
		val moreWidth = (font.width("+99") * TEXT_SCALE).toInt() + 2
		chips.forEachIndexed { index, chip ->
			val chipWidth = chipWidth(chip)
			val reserved = if (index < chips.size - 1) moreWidth + GAP else 0
			if (chipX + chipWidth + reserved > x + width) {
				PokefinderUi.text(guiGraphics, Component.literal("+${chips.size - index}"), chipX, y + 3, PokefinderUi.MUTED, scale = TEXT_SCALE)
				placed = result
				renderChips(guiGraphics, i, j)
				return
			}
			result += PlacedChip(chip, chipX, chipWidth)
			chipX += chipWidth + GAP
		}
		placed = result
		renderChips(guiGraphics, i, j)
	}

	private fun renderChips(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int) {
		placed.forEach { placedChip ->
			val hovered = mouseX in placedChip.x until placedChip.x + placedChip.width && mouseY in y until y + height
			guiGraphics.fill(placedChip.x, y, placedChip.x + placedChip.width, y + height, if (hovered) PokefinderUi.DANGER else PokefinderUi.SELECTED)
			PokefinderUi.text(
				guiGraphics,
				placedChip.chip.text,
				placedChip.x + PADDING,
				y + 3,
				if (hovered) PokefinderUi.TEXT else PokefinderUi.SELECTED_TEXT,
				scale = TEXT_SCALE,
			)
			PokefinderUi.text(
				guiGraphics,
				Component.literal("×"),
				placedChip.x + placedChip.width - REMOVE_WIDTH,
				y + 3,
				if (hovered) PokefinderUi.TEXT else PokefinderUi.SELECTED_TEXT,
				scale = TEXT_SCALE,
			)
		}
	}

	fun isOverChip(mouseX: Int, mouseY: Int) = mouseY in y until y + height && placed.any { mouseX in it.x until it.x + it.width }

	override fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
		if (pMouseY < y || pMouseY >= y + height) return false
		val chip = placed.firstOrNull { pMouseX >= it.x && pMouseX < it.x + it.width } ?: return false
		chip.chip.remove()
		CobblenavClient.pokefinderSettings?.pruneInactive()
		return true
	}
}
