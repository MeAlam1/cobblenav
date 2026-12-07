package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.api.types.ElementalTypes
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class ElementalTypeFilter(types: MutableSet<String> = mutableSetOf()) : ValueSetFilter(types) {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("elemental_type")
	}

	override val type = TYPE

	override fun matches(pokemon: Pokemon, value: String) = pokemon.types.any { it.showdownId == value }

	override fun label(value: String): Component = ElementalTypes.get(value)?.displayName ?: Component.literal(value)
}
