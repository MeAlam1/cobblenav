package com.metacontent.cobblenav.client.gui.widget

import com.cobblemon.mod.common.api.gui.blitk
import com.cobblemon.mod.common.client.gui.summary.widgets.SoundlessWidget
import com.metacontent.cobblenav.utils.extensions.fillWithOutline
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor

class TextFieldWidget(
	x: Int,
	y: Int,
	width: Int,
	height: Int,
	lineWidth: Int = width,
	lineHeight: Int = height,
	lineX: Int = x + (width - lineWidth) / 2,
	lineY: Int = y + (lineHeight - Minecraft.getInstance().font.lineHeight) / 2 + 1,
	default: String = "",
	textColor: Int = 0xffffff,
	private val textureSheet: ResourceLocation? = null,
	private val outlineColor: () -> Int = { OUTLINE },
	private val onChange: (String) -> Unit,
) : SoundlessWidget(x, y, width, height, Component.literal(default)) {
	companion object {
		val FILL = FastColor.ARGB32.color(90, 0, 0, 0)
		val FILL_FOCUSED = FastColor.ARGB32.color(150, 0, 0, 0)
		val OUTLINE = FastColor.ARGB32.color(120, 255, 255, 255)
	}

	private val editBox: EditBox =
		EditBox(
			Minecraft.getInstance().font,
			lineX,
			lineY,
			lineWidth,
			lineHeight,
			message,
		).also {
			it.setMaxLength(Int.MAX_VALUE)
			it.value = default
			it.setTextColor(textColor)
			it.setResponder(onChange)
			it.isBordered = false
			addWidget(it)
		}

	var value: String
		get() = editBox.value
		set(value) {
			editBox.value = value
		}

	override fun renderWidget(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
		if (textureSheet == null) {
			guiGraphics.fillWithOutline(x, y, x + width, y + height, if (isFocused) FILL_FOCUSED else FILL, outlineColor())
			editBox.renderWidget(guiGraphics, i, j, f)
			return
		}
		blitk(
			matrixStack = guiGraphics.pose(),
			texture = textureSheet,
			x = x,
			y = y,
			width = width,
			height = height,
			vOffset = if (isFocused) height else 0,
			textureHeight = height * 2,
		)
		editBox.renderWidget(guiGraphics, i, j, f)
	}

	override fun setX(i: Int) {
		editBox.x += i - x
		super.setX(i)
	}

	override fun setY(i: Int) {
		editBox.y += i - y
		super.setY(i)
	}

	override fun setFocused(bl: Boolean) {
		super.setFocused(bl)
		editBox.isFocused = bl
	}

	override fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean = clicked(pMouseX, pMouseY).also {
		isFocused = it
		if (it) {
			editBox.onClick(pMouseX, pMouseY)
		}
	}
}
