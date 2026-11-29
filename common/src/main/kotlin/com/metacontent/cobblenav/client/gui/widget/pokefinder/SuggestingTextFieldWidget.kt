package com.metacontent.cobblenav.client.gui.widget.pokefinder

import com.cobblemon.mod.common.client.gui.summary.widgets.SoundlessWidget
import com.metacontent.cobblenav.api.generalresources.ColorRepository
import com.metacontent.cobblenav.client.gui.widget.TextFieldWidget
import com.metacontent.cobblenav.utils.extensions.fillWithOutline
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor
import org.lwjgl.glfw.GLFW

/**
 * A [TextFieldWidget] that shows a dropdown of clickable values below it while focused.
 * Clicking a value (or pressing Tab for the first one) replaces the value that is currently being typed.
 */
class SuggestingTextFieldWidget(
	private val textField: TextFieldWidget,
	private val suggestions: List<String>,
	private val separator: Char,
) : SoundlessWidget(textField.x, textField.y, textField.width, textField.height, Component.empty()) {
	companion object {
		const val MAX_ROWS = 4
		const val CHIP_HEIGHT = 11
		const val CHIP_PADDING = 3
		const val GAP = 2
	}

	private class Chip(val value: String, val x: Int, val y: Int, val width: Int) {
		fun contains(mouseX: Double, mouseY: Double) = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + CHIP_HEIGHT
	}

	private val font = Minecraft.getInstance().font
	private val fieldHeight = textField.height
	private var chips: List<Chip> = emptyList()
	private var layoutKey: Triple<String, Int, Int>? = null

	init {
		addWidget(textField)
	}

	private val currentToken: String
		get() = textField.value.substringAfterLast(separator).trim()

	private fun enteredTokens(): Set<String> = textField.value
		.split(separator)
		.dropLast(1)
		.map { it.trim().lowercase() }
		.toSet()

	private fun matchingSuggestions(): List<String> {
		val token = currentToken.lowercase()
		val entered = enteredTokens()
		val available = suggestions.filter { it.lowercase() !in entered && !it.equals(token, true) }
		if (token.isEmpty()) return available
		val (startsWith, rest) = available.partition { it.lowercase().startsWith(token) }
		return startsWith + rest.filter { it.lowercase().contains(token) }
	}

	private fun showsSuggestions() = textField.isFocused

	private fun layoutChips(): List<Chip> {
		if (!showsSuggestions()) {
			chips = emptyList()
			layoutKey = null
			return chips
		}
		val key = Triple(textField.value, x, y)
		if (key == layoutKey) return chips

		val result = mutableListOf<Chip>()
		var chipX = x
		var row = 0
		for (value in matchingSuggestions()) {
			val chipWidth = minOf(font.width(value) + 2 * CHIP_PADDING, width)
			if (chipX + chipWidth > x + width) {
				row++
				chipX = x
			}
			if (row >= MAX_ROWS) break
			result += Chip(value, chipX, y + fieldHeight + GAP + row * (CHIP_HEIGHT + GAP), chipWidth)
			chipX += chipWidth + GAP
		}
		chips = result
		layoutKey = key
		return result
	}

	override fun getHeight(): Int {
		val chips = layoutChips()
		if (chips.isEmpty()) return fieldHeight
		return chips.maxOf { it.y + CHIP_HEIGHT } - y + GAP
	}

	override fun renderWidget(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
		textField.render(guiGraphics, i, j, f)

		val textColor = ColorRepository.get("pokefinder_text")
		val background = ColorRepository.get("pokefinder_background")
		layoutChips().forEach { chip ->
			val hovered = chip.contains(i.toDouble(), j.toDouble())
			guiGraphics.fillWithOutline(
				chip.x,
				chip.y,
				chip.x + chip.width,
				chip.y + CHIP_HEIGHT,
				FastColor.ARGB32.opaque(if (hovered) textColor else background),
				FastColor.ARGB32.opaque(textColor),
			)
			guiGraphics.drawString(
				font,
				font.plainSubstrByWidth(chip.value, chip.width - 2 * CHIP_PADDING),
				chip.x + CHIP_PADDING,
				chip.y + 2,
				FastColor.ARGB32.opaque(if (hovered) background else textColor),
				false,
			)
		}
	}

	private fun accept(value: String) {
		val text = textField.value
		val prefix = text.substringBeforeLast(separator, "").let { if (it.isEmpty()) it else "$it$separator" }
		val spacing = if (separator == ' ' || prefix.isEmpty()) "" else " "
		textField.value = "$prefix$spacing$value$separator" + if (separator == ' ') "" else " "
		textField.isFocused = true
	}

	override fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
		chips.firstOrNull { it.contains(pMouseX, pMouseY) }?.let {
			accept(it.value)
			return true
		}
		return textField.mouseClicked(pMouseX, pMouseY, pButton)
	}

	override fun keyPressed(pKeyCode: Int, pScanCode: Int, pModifiers: Int): Boolean {
		if (pKeyCode == GLFW.GLFW_KEY_TAB && showsSuggestions()) {
			layoutChips().firstOrNull()?.let {
				accept(it.value)
				return true
			}
		}
		return super.keyPressed(pKeyCode, pScanCode, pModifiers)
	}

	override fun setX(i: Int) {
		textField.x += i - x
		super.setX(i)
	}

	override fun setY(i: Int) {
		textField.y += i - y
		super.setY(i)
	}

	override fun setFocused(bl: Boolean) {
		super.setFocused(bl)
		textField.isFocused = bl
	}
}
