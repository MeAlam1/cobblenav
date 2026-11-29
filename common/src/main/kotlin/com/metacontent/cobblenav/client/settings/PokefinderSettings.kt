package com.metacontent.cobblenav.client.settings

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.settings.pokefinder.filter.RadarFilter

class PokefinderSettings : Settings<PokefinderSettings>() {
	companion object {
		const val NAME = "pokefinder"
	}

	@Transient
	override val name = NAME

	private val filters = mutableListOf<RadarFilter>()

	/** When enabled, Pokémon that belong to a player (sent out or pastured) are never shown by the Pokéfinder. */
	var ignoreOwnedPokemon = false
		set(value) {
			if (field != value) changed = true
			field = value
		}

	fun getFilters(): List<RadarFilter> = filters.toList()

	fun addFilter(filter: RadarFilter) {
		changed = true
		filters.add(filter)
	}

	fun removeFilter(filter: RadarFilter) {
		changed = true
		filters.remove(filter)
	}

	fun clearFilters() {
		changed = true
		filters.clear()
	}

	/**
	 * Filters are combined with OR: a Pokémon is shown if it matches at least one active filter.
	 * Without any active filter every Pokémon is shown.
	 */
	fun test(pokemon: Pokemon): Boolean {
		val activeFilters = filters.filter { it.isActive() }
		return activeFilters.isEmpty() || activeFilters.any { it.test(pokemon) }
	}

	fun test(entity: PokemonEntity): Boolean {
		// Pastured Pokémon also carry their owner's UUID, so this covers both sent-out and pastured Pokémon.
		if (ignoreOwnedPokemon && entity.ownerUUID != null) return false
		return test(entity.pokemon)
	}
}
