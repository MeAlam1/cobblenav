package com.metacontent.cobblenav.client.gui.pokenav

import com.cobblemon.mod.common.api.text.bold
import com.cobblemon.mod.common.client.render.drawScaledText
import com.cobblemon.mod.common.client.render.models.blockbench.FloatingState
import com.metacontent.cobblenav.api.contact.BattleResult
import com.metacontent.cobblenav.api.contact.ContactType
import com.metacontent.cobblenav.api.contact.PokenavContact
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.client.gui.widget.button.CheckBox
import com.metacontent.cobblenav.client.gui.widget.button.PokenavButton
import com.metacontent.cobblenav.client.gui.widget.layout.TableView
import com.metacontent.cobblenav.client.gui.widget.layout.scrollable.ScrollableView
import com.metacontent.cobblenav.networking.packet.server.SetContactSharingPacket
import com.metacontent.cobblenav.os.PokenavOS
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.drawPokemon
import com.metacontent.cobblenav.utils.extensions.splitText
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor
import java.awt.Color
import java.text.DateFormat
import java.util.Date

class ContactsScreen(
	os: PokenavOS,
	makeOpeningSound: Boolean = false,
	animateOpening: Boolean = false,
) : PokenavScreen(os, makeOpeningSound, animateOpening, label("contacts")) {
	companion object {
		const val LIST_WIDTH = 110
		const val ENTRY_HEIGHT = 20
		const val PADDING = 5
		const val TOP_BAR = 16
		const val BOTTOM_BAR = 20
		const val SHOWN_BATTLES = 3
		val PANEL_COLOR = FastColor.ARGB32.color(70, 0, 0, 0)
		val SELECTED_COLOR = FastColor.ARGB32.color(90, 255, 255, 255)
		private val DATE_FORMAT: DateFormat = DateFormat.getDateInstance(DateFormat.SHORT)
	}

	override val color = Color.decode("#C3BEA6").rgb

	private var selected: PokenavContact? = null
	private val modelStates = java.util.IdentityHashMap<Any, FloatingState>()

	private val contentX get() = screenX + VERTICAL_BORDER_DEPTH + PADDING
	private val contentY get() = screenY + HORIZONTAL_BORDER_DEPTH + TOP_BAR
	private val contentHeight get() = SCREEN_HEIGHT - TOP_BAR - BOTTOM_BAR
	private val detailX get() = contentX + LIST_WIDTH + PADDING
	private val detailWidth get() = SCREEN_WIDTH - LIST_WIDTH - 3 * PADDING

	override fun initScreen() {
		addDefaultBottomWidgets(
			includeBackButton = true,
			backAction = { changeScreen(MainScreen(os)) },
		)

		CheckBox(
			x = screenX + WIDTH - VERTICAL_BORDER_DEPTH - 80,
			y = screenY + HORIZONTAL_BORDER_DEPTH + 4,
			width = 8,
			height = 8,
			texture = CheckBox.CHECK_BOX,
			text = label("contacts.sharing"),
			default = CobblenavClient.contactData.sharing,
		) { SetContactSharingPacket(it.checked()).sendToServer() }.also { addBlockableWidget(it) }

		// newest first
		val contacts = CobblenavClient.contactData.contacts.sortedByDescending { it.battles.lastOrNull()?.date ?: it.date }
		selected = contacts.firstOrNull { it.id == selected?.id } ?: contacts.firstOrNull()

		val table = TableView<ContactEntry>(x = contentX, y = contentY, width = LIST_WIDTH - 4, columns = 1, verticalGap = 2f)
		table.add(contacts.map { ContactEntry(it) })
		addBlockableWidget(ScrollableView(contentX, contentY, LIST_WIDTH, contentHeight, child = table))
	}

	override fun renderOnBackLayer(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
		drawScaledText(guiGraphics, text = label("contacts").bold(), x = contentX, y = screenY + HORIZONTAL_BORDER_DEPTH + 4, shadow = true)
		guiGraphics.fill(contentX - 2, contentY - 2, contentX + LIST_WIDTH, contentY + contentHeight + 2, PANEL_COLOR)
		guiGraphics.fill(detailX - 2, contentY - 2, detailX + detailWidth, contentY + contentHeight + 2, PANEL_COLOR)
	}

	override fun renderOnFrontLayer(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
		val contact = selected ?: return text(guiGraphics, label("contacts.empty"), detailX + 2, contentY + 2, detailWidth - 6)
		var y = contentY + 2
		text(guiGraphics, Component.literal(contact.name).bold(), detailX + 2, y)
		y += 11
		text(guiGraphics, label("contacts.type.${contact.type.name.lowercase()}"), detailX + 2, y, color = 0xCCCCCC)
		text(guiGraphics, label("contacts.since", DATE_FORMAT.format(Date(contact.date))), detailX + detailWidth - 6, y, color = 0xCCCCCC, right = true)
		y += 13
		text(guiGraphics, label("contacts.record", contact.count(BattleResult.WIN), contact.count(BattleResult.LOSS), contact.count(BattleResult.ALLY)), detailX + 2, y)
		y += 13

		if (contact.battles.isEmpty()) return text(guiGraphics, label("contacts.no_battles"), detailX + 2, y, color = 0xCCCCCC)
		val rowHeight = (contentY + contentHeight - y) / SHOWN_BATTLES
		contact.battles.takeLast(SHOWN_BATTLES).asReversed().forEach { battle ->
			val resultColor = when (battle.result) {
				BattleResult.WIN -> 0x7CFC7C
				BattleResult.LOSS -> 0xFF7C7C
				BattleResult.ALLY -> 0x7CC8FF
			}
			text(guiGraphics, label("contacts.result.${battle.result.name.lowercase()}"), detailX + 2, y + 1, color = resultColor)
			text(guiGraphics, Component.literal(DATE_FORMAT.format(Date(battle.date))), detailX + 2, y + 11, color = 0xCCCCCC)
			battle.renderableTeam.forEachIndexed { index, pokemon ->
				drawPokemon(
					poseStack = guiGraphics.pose(),
					pokemon = pokemon,
					x = detailX + 70f + index * 22f,
					y = y + 2f,
					z = 100f,
					delta = delta,
					state = modelStates.getOrPut(pokemon) { FloatingState() },
					scale = 8f,
				)
			}
			y += rowHeight
		}
	}

	private fun text(guiGraphics: GuiGraphics, text: Component, x: Int, y: Int, width: Int? = null, color: Int = 0xFFFFFF, right: Boolean = false) {
		val mutable = text.copy()
		if (width != null) {
			splitText(mutable, width).forEachIndexed { i, line ->
				drawScaledText(guiGraphics, text = line, x = x, y = y + i * 10, colour = color, shadow = true)
			}
			return
		}
		val drawX = if (right) x - font.width(mutable) else x
		drawScaledText(guiGraphics, text = mutable, x = drawX, y = y, colour = color, shadow = true)
	}

	private inner class ContactEntry(val contact: PokenavContact) :
		PokenavButton(0, 0, LIST_WIDTH - 4, ENTRY_HEIGHT, Component.literal(contact.name), false, { selected = contact }) {
		override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
			if (selected?.id == contact.id || isHovered(mouseX, mouseY)) {
				guiGraphics.fill(x, y, x + width, y + height, SELECTED_COLOR)
			}
			text(guiGraphics, Component.literal(contact.name), x + 3, y + 2)
			val subtitle = if (contact.type == ContactType.PLAYER) label("contacts.type.player") else label("contacts.type.npc")
			text(guiGraphics, subtitle, x + 3, y + 11, color = 0xCCCCCC)
		}
	}
}
