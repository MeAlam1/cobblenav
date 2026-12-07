package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class AlphaFilter : RadarFilter {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("alpha")
	}

	override val type = TYPE

	override fun test(pokemon: Pokemon): Boolean = pokemon.isAlpha || "alpha" in pokemon.aspects

	override fun describe(): Component = label("pokefinder.trait.alpha")
}
