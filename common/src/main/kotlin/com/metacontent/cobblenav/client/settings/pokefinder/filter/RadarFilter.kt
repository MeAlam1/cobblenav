package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.pokemon.Pokemon
import net.minecraft.resources.ResourceLocation

interface RadarFilter {
	val type: ResourceLocation

	fun test(pokemon: Pokemon): Boolean

	/**
	 * A filter that has nothing configured yet (e.g. an empty text field) is ignored entirely,
	 * otherwise it would match every Pokémon since filters are combined with OR.
	 */
	fun isActive(): Boolean = true
}
