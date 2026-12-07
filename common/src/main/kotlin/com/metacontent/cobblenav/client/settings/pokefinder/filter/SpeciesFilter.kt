package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class SpeciesFilter(species: MutableSet<String> = mutableSetOf()) : ValueSetFilter(species) {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("species")
	}

	override val type = TYPE

	override fun matches(pokemon: Pokemon, value: String) = pokemon.species.resourceIdentifier.toString() == value

	override fun label(value: String): Component =
		ResourceLocation.tryParse(value)?.let(PokemonSpecies::getByIdentifier)?.translatedName ?: Component.literal(value)
}
