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

	var nearbyOnly = false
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

	fun <T : RadarFilter> find(filterClass: Class<T>): T? = filters.firstNotNullOfOrNull { filterClass.takeIf { c -> c.isInstance(it) }?.cast(it) }

	fun <T : RadarFilter> getOrAdd(filterClass: Class<T>, create: () -> T): T = find(filterClass) ?: create().also(::addFilter)

	fun <T : RadarFilter> toggleFlag(filterClass: Class<T>, create: () -> T) {
		find(filterClass)?.let(::removeFilter) ?: addFilter(create())
	}

	fun pruneInactive() {
		if (filters.removeIf { !it.isActive() }) changed = true
	}

	fun clearFilters() {
		changed = true
		filters.clear()
	}

	/**
	 * Filters are combined with OR: a Pokémon is shown if it matches at least one active filter.
	 * Without any active filter every Pokémon is shown.
	 */
	fun test(pokemon: Pokemon): Boolean = matchesAnyActiveFilter { it.test(pokemon) }

	fun test(entity: PokemonEntity): Boolean {
		if (ignoreOwnedPokemon && entity.ownerUUID != null) return false
		return matchesAnyActiveFilter { it.test(entity) }
	}

	fun hasActiveFilters(): Boolean = filters.any { it.isActive() }

	private inline fun matchesAnyActiveFilter(test: (RadarFilter) -> Boolean): Boolean =
		!hasActiveFilters() || filters.any { it.isActive() && test(it) }
}
