package com.metacontent.cobblenav.client.gui.pokefinder

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderOverlay.Companion.RADIUS
import com.metacontent.cobblenav.client.gui.pokenav.FishingnavScreen
import com.metacontent.cobblenav.client.gui.pokenav.PokenavScreen
import com.metacontent.cobblenav.client.gui.widget.StatusBarWidget
import com.metacontent.cobblenav.client.gui.widget.TextFieldWidget
import com.metacontent.cobblenav.client.gui.widget.button.IconButton
import com.metacontent.cobblenav.client.gui.widget.layout.scrollable.ScrollableView
import com.metacontent.cobblenav.client.gui.widget.pokefinder.SpeciesGridWidget
import com.metacontent.cobblenav.client.gui.widget.pokefinder.ToggleButton
import com.metacontent.cobblenav.client.gui.widget.pokefinder.TrackingBar
import com.metacontent.cobblenav.client.gui.widget.pokefinder.TraitsPanel
import com.metacontent.cobblenav.os.PokenavOS
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.fillWithOutline
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor
import net.minecraft.world.phys.AABB

class PokefinderScreen : PokenavScreen(PokenavOS(CobbleNav.version), true, true, label("pokefinder")) {
	companion object {
		const val PADDING = 4
		const val CONTROL_HEIGHT = 13
		const val TOP = 20
		const val BODY_TOP = 36
		const val BODY_BOTTOM = 176
		const val LEFT_WIDTH = 152
		const val COLUMN_GAP = 8
		const val MODE_WIDTH = 24
		const val CLEAR_WIDTH = 36
		const val SWITCH_OFF_SIZE = 15
	}

	override val color = FastColor.ARGB32.color(255, 44, 92, 124)

	private val settings = CobblenavClient.pokefinderSettings

	private var innerX = 0
	private var innerY = 0

	private lateinit var searchField: TextFieldWidget
	private lateinit var grid: SpeciesGridWidget
	private lateinit var traits: TraitsPanel
	private lateinit var traitsView: ScrollableView
	private lateinit var trackingBar: TrackingBar

	private var countedTick = Long.MIN_VALUE
	private var matchCount = 0

	override fun initScreen() {
		innerX = screenX + VERTICAL_BORDER_DEPTH
		innerY = screenY + HORIZONTAL_BORDER_DEPTH
		NearbySpecies.refresh()

		val leftX = innerX + PADDING
		val rightX = leftX + LEFT_WIDTH + COLUMN_GAP
		val rightWidth = innerX + SCREEN_WIDTH - PADDING - rightX

		IconButton(
			pX = leftX - 1,
			pY = innerY + 2,
			pWidth = SWITCH_OFF_SIZE,
			pHeight = SWITCH_OFF_SIZE,
			texture = FishingnavScreen.SWITCH_OFF,
			action = { onClose() },
		).also { addBlockableWidget(it) }

		grid = SpeciesGridWidget(leftX, innerY + BODY_TOP, LEFT_WIDTH, BODY_BOTTOM - BODY_TOP).also { addBlockableWidget(it) }

		searchField = TextFieldWidget(
			x = leftX,
			y = innerY + TOP,
			width = LEFT_WIDTH - 2 * MODE_WIDTH - 4,
			height = CONTROL_HEIGHT,
			lineWidth = LEFT_WIDTH - 2 * MODE_WIDTH - 10,
			lineX = leftX + 3,
			textColor = PokefinderUi.TEXT,
			onChange = { grid.query = it },
		).also { addBlockableWidget(it) }

		ToggleButton(
			width = MODE_WIDTH,
			height = CONTROL_HEIGHT,
			text = label("pokefinder.mode.all"),
			hint = label("pokefinder.mode.all.description"),
			selected = { settings?.nearbyOnly != true },
		) { settings?.nearbyOnly = false }
			.place(leftX + LEFT_WIDTH - 2 * MODE_WIDTH - 2, innerY + TOP)
			.also { addBlockableWidget(it) }
		ToggleButton(
			width = MODE_WIDTH,
			height = CONTROL_HEIGHT,
			text = label("pokefinder.mode.nearby"),
			hint = label("pokefinder.mode.nearby.description"),
			selected = { settings?.nearbyOnly == true },
		) {
			settings?.nearbyOnly = true
			NearbySpecies.refresh()
		}
			.place(leftX + LEFT_WIDTH - MODE_WIDTH, innerY + TOP)
			.also { addBlockableWidget(it) }

		traits = TraitsPanel(rightX, innerY + TOP, rightWidth - 5)
		traitsView = ScrollableView(
			x = rightX,
			y = innerY + TOP,
			width = rightWidth,
			height = BODY_BOTTOM - TOP,
			child = traits,
		).also { addBlockableWidget(it) }

		trackingBar = TrackingBar(leftX, innerY + BODY_BOTTOM + 6, SCREEN_WIDTH - 2 * PADDING - CLEAR_WIDTH - 4).also { addBlockableWidget(it) }

		ToggleButton(
			width = CLEAR_WIDTH,
			height = TrackingBar.HEIGHT,
			text = label("pokefinder.clear"),
			hint = label("pokefinder.clear.description"),
			selected = { false },
		) { settings?.clearFilters() }
			.place(innerX + SCREEN_WIDTH - PADDING - CLEAR_WIDTH, trackingBar.y)
			.also { addBlockableWidget(it) }

		StatusBarWidget(
			screenX + WIDTH - VERTICAL_BORDER_DEPTH - StatusBarWidget.WIDTH - 2,
			screenY + HEIGHT - HORIZONTAL_BORDER_DEPTH - StatusBarWidget.HEIGHT,
		).also { addUnblockableWidget(it) }
	}

	override fun renderOnBackLayer(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
		PokefinderUi.text(guiGraphics, label("pokefinder"), innerX + PADDING + SWITCH_OFF_SIZE + 4, innerY + 6, shadow = true)
		val matches = label("pokefinder.matches", matchCount())
		PokefinderUi.text(guiGraphics, matches, innerX + SCREEN_WIDTH - PADDING - font.width(matches), innerY + 6)

		panel(guiGraphics, grid.x, grid.y, grid.width, grid.height)
		panel(guiGraphics, traitsView.x, traitsView.y, traitsView.width, traitsView.height)
	}

	override fun renderOnFrontLayer(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
		if (searchField.value.isEmpty() && !searchField.isFocused) {
			PokefinderUi.text(guiGraphics, label("pokefinder.search"), searchField.x + 3, searchField.y + 3, PokefinderUi.MUTED, searchField.width - 6, scale = 0.8f)
		}

		val hint: Component = grid.hovered?.let { label("pokefinder.hint.species", it.nationalPokedexNumber, it.translatedName) }
			?: traits.takeIf { traitsView.isMouseOver(mouseX.toDouble(), mouseY.toDouble()) }?.hint(mouseX, mouseY)
			?: label("pokefinder.hint.remove").takeIf { trackingBar.isOverChip(mouseX, mouseY) }
			?: label("pokefinder.any_filter")
		PokefinderUi.text(
			guiGraphics,
			hint,
			innerX + PADDING,
			innerY + SCREEN_HEIGHT - 9,
			PokefinderUi.MUTED,
			SCREEN_WIDTH - 2 * PADDING - StatusBarWidget.WIDTH - 6,
			scale = 0.8f,
		)
	}

	private fun panel(guiGraphics: GuiGraphics, x: Int, y: Int, width: Int, height: Int) {
		guiGraphics.fillWithOutline(x - 2, y - 2, x + width + 2, y + height + 2, PokefinderUi.PANEL, PokefinderUi.OUTLINE)
	}

	private fun matchCount(): Int {
		val level = minecraft?.level ?: return 0
		if (level.gameTime == countedTick) return matchCount
		countedTick = level.gameTime
		val pos = player?.position() ?: return 0
		matchCount = settings?.let { settings ->
			level.getEntitiesOfClass(PokemonEntity::class.java, AABB.ofSize(pos, RADIUS, RADIUS, RADIUS)) { settings.test(it) }.size
		} ?: 0
		return matchCount
	}

	override fun mouseClicked(d: Double, e: Double, i: Int): Boolean {
		searchField.isFocused = false
		traits.abilityField.isFocused = false
		return super.mouseClicked(d, e, i)
	}

	override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean =
		searchField.keyPressed(keyCode, scanCode, modifiers) ||
			traits.abilityField.keyPressed(keyCode, scanCode, modifiers) ||
			super.keyPressed(keyCode, scanCode, modifiers)

	override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
		searchField.charTyped(codePoint, modifiers)
		traits.abilityField.charTyped(codePoint, modifiers)
		return true
	}

	override fun onScreenChange() {
		settings?.pruneInactive()
	}
}
