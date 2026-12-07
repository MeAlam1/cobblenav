package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.CobblenavClient
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class FilterChip(val text: Component, val remove: () -> Unit)

interface RadarFilter {
	val type: ResourceLocation

	fun test(pokemon: Pokemon): Boolean

	fun test(entity: PokemonEntity): Boolean = test(entity.pokemon)

	fun isActive(): Boolean = true

	fun describe(): Component

	fun chips(): List<FilterChip> = listOf(FilterChip(describe()) { CobblenavClient.pokefinderSettings?.removeFilter(this) })
}
