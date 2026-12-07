package com.metacontent.cobblenav.client.gui.widget.pokefinder

import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.client.CobblemonClient
import com.cobblemon.mod.common.client.gui.summary.widgets.SoundlessWidget
import com.cobblemon.mod.common.client.render.models.blockbench.FloatingState
import com.cobblemon.mod.common.pokemon.RenderablePokemon
import com.cobblemon.mod.common.pokemon.Species
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.client.gui.pokefinder.NearbySpecies
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderUi
import com.metacontent.cobblenav.client.settings.pokefinder.filter.SpeciesFilter
import com.metacontent.cobblenav.spawndata.resultdata.PokemonSpawnResultRenderer
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.cobblenavScissor
import com.metacontent.cobblenav.utils.extensions.drawPokemon
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import kotlin.math.max
import kotlin.math.min

class SpeciesGridWidget(x: Int, y: Int, width: Int, height: Int) : SoundlessWidget(x, y, width, height, Component.empty()) {
	companion object {
		const val CELL = 28
		const val GAP = 2
		const val SCROLLBAR = 2
		const val MODEL_SCALE = 9f
	}

	var query = ""
		set(value) {
			field = value
			scroll = 0
		}

	var hovered: Species? = null
		private set

	private val settings = CobblenavClient.pokefinderSettings
	private val columns = (width - SCROLLBAR + GAP) / (CELL + GAP)
	private val states = hashMapOf<Species, FloatingState>()
	private val brokenModels = hashSetOf<Species>()
	private var scroll = 0
	private var cacheKey: Triple<String, Boolean, Int>? = null
	private var entries: List<Species> = emptyList()

	private fun entries(): List<Species> {
		val nearbyOnly = settings?.nearbyOnly == true
		val key = Triple(query, nearbyOnly, if (nearbyOnly) NearbySpecies.version else -1)
		if (key != cacheKey) {
			val source = if (nearbyOnly) NearbySpecies.species() else PokemonSpecies.implemented
			val search = query.trim().lowercase()
			entries = source
				.filter { search.isEmpty() || it.translatedName.string.lowercase().contains(search) || it.name.contains(search) }
				.distinct()
				.sortedBy { it.nationalPokedexNumber }
			cacheKey = key
		}
		return entries
	}

	private fun contentHeight() = (entries().size + columns - 1) / columns * (CELL + GAP)

	private fun maxScroll() = max(0, contentHeight() - height)

	private fun cellAt(mouseX: Double, mouseY: Double): Species? {
		if (!isMouseOver(mouseX, mouseY)) return null
		val column = ((mouseX - x) / (CELL + GAP)).toInt()
		val row = ((mouseY - y + scroll) / (CELL + GAP)).toInt()
		if (column >= columns) return null
		return entries().getOrNull(row * columns + column)
	}

	private fun selected(species: Species) =
		settings?.find(SpeciesFilter::class.java)?.contains(species.resourceIdentifier.toString()) == true

	override fun renderWidget(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
		val list = entries()
		hovered = cellAt(i.toDouble(), j.toDouble())

		if (list.isEmpty()) {
			val message = if (settings?.nearbyOnly == true && query.isBlank()) "pokefinder.grid.nothing_nearby" else "pokefinder.grid.no_results"
			PokefinderUi.text(guiGraphics, label(message), x + width / 2f, y + height / 2f - 4, PokefinderUi.MUTED, width - 8, centered = true)
			return
		}

		guiGraphics.cobblenavScissor(x, y, x + width, y + height)
		val firstRow = scroll / (CELL + GAP)
		val lastRow = (scroll + height) / (CELL + GAP)
		for (row in firstRow..lastRow) {
			for (column in 0 until columns) {
				val species = list.getOrNull(row * columns + column) ?: break
				renderCell(guiGraphics, species, x + column * (CELL + GAP), y + row * (CELL + GAP) - scroll, f)
			}
		}
		guiGraphics.disableScissor()

		if (maxScroll() > 0) {
			val thumbHeight = max(10, height * height / contentHeight())
			val thumbY = y + (height - thumbHeight) * scroll / maxScroll()
			guiGraphics.fill(x + width - SCROLLBAR, y, x + width, y + height, PokefinderUi.FILL)
			guiGraphics.fill(x + width - SCROLLBAR, thumbY, x + width, thumbY + thumbHeight, PokefinderUi.OUTLINE)
		}
	}

	private fun renderCell(guiGraphics: GuiGraphics, species: Species, cellX: Int, cellY: Int, delta: Float) {
		val isSelected = selected(species)
		PokefinderUi.box(guiGraphics, cellX, cellY, CELL, CELL, hovered = hovered == species)
		if (isSelected) {
			guiGraphics.renderOutline(cellX, cellY, CELL, CELL, PokefinderUi.ACCENT)
			guiGraphics.renderOutline(cellX + 1, cellY + 1, CELL - 2, CELL - 2, PokefinderUi.ACCENT)
		}

		if (species !in brokenModels) {
			val knowledge = CobblemonClient.clientPokedexData
				.getSpeciesRecord(species.resourceIdentifier)
				?.getFormRecord(species.standardForm.name)
				?.knowledge ?: PokedexEntryProgress.UNREGISTERED
			try {
				drawPokemon(
					poseStack = guiGraphics.pose(),
					pokemon = RenderablePokemon(species, emptySet()),
					x = cellX + CELL / 2f,
					y = cellY + 3f,
					z = 100f,
					delta = delta,
					state = states.getOrPut(species) { FloatingState() },
					scale = MODEL_SCALE,
					obscured = PokemonSpawnResultRenderer.shouldObscure(knowledge),
				)
			} catch (e: Exception) {
				brokenModels += species
				CobbleNav.LOGGER.error("Could not render {} in the PokéFinder", species.resourceIdentifier, e)
			}
		}

		PokefinderUi.text(
			guiGraphics,
			Component.literal(species.nationalPokedexNumber.toString()),
			cellX + 2,
			cellY + CELL - 6,
			if (isSelected) PokefinderUi.ACCENT else PokefinderUi.MUTED,
			scale = 0.5f,
		)
	}

	override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
		if (!isMouseOver(mouseX, mouseY)) return false
		scroll = min(maxScroll(), max(0, scroll - (verticalAmount * (CELL + GAP)).toInt()))
		return true
	}

	override fun mouseClicked(pMouseX: Double, pMouseY: Double, pButton: Int): Boolean {
		val species = cellAt(pMouseX, pMouseY) ?: return false
		settings?.getOrAdd(SpeciesFilter::class.java, ::SpeciesFilter)?.toggle(species.resourceIdentifier.toString())
		return true
	}
}
