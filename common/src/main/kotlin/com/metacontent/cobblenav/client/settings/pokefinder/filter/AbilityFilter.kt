package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.api.abilities.Abilities
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class AbilityFilter(abilities: MutableSet<String> = mutableSetOf()) : ValueSetFilter(abilities) {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("ability")
	}

	override val type = TYPE

	override fun matches(pokemon: Pokemon, value: String) = pokemon.ability.name.equals(value, true)

	override fun label(value: String): Component =
		Abilities.get(value)?.let { Component.translatable(it.displayName) } ?: Component.literal(value)
}
