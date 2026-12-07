package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.api.pokemon.stats.Stats
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.utils.cobblenavResource
import com.metacontent.cobblenav.utils.I18nUtil.label
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class EvYieldFilter(private var evYield: Set<Stats> = emptySet()) : RadarFilter {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("ev")
	}

	override val type = TYPE

	override fun isActive(): Boolean = evYield.isNotEmpty()

	override fun test(pokemon: Pokemon): Boolean = pokemon.form.evYield
		.filter { it.value > 0 }.keys
		.containsAll(evYield)

	fun update(stats: Set<Stats>) {
		evYield = stats
		CobblenavClient.pokefinderSettings?.changed = true
	}

	fun get() = evYield

	override fun describe(): Component = label("pokefinder.chip.ev_yield", evYield.joinToString { label("pokefidner.ev_yield.${it.showdownId}").string })
}
