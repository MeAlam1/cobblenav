package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class GenderFilter(genders: MutableSet<String> = mutableSetOf()) : ValueSetFilter(genders) {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("gender")
	}

	override val type = TYPE

	override fun matches(pokemon: Pokemon, value: String) = pokemon.gender.name == value

	override fun label(value: String): Component = label("pokefinder.gender.${value.lowercase()}")
}
