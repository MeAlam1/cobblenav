package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.CobblenavClient
import net.minecraft.network.chat.Component

abstract class ValueSetFilter(private val values: MutableSet<String> = mutableSetOf()) : RadarFilter {
	abstract fun matches(pokemon: Pokemon, value: String): Boolean

	abstract fun label(value: String): Component

	fun values(): Set<String> = values

	operator fun contains(value: String) = value in values

	fun toggle(value: String) {
		if (!values.remove(value)) values.add(value)
		CobblenavClient.pokefinderSettings?.changed = true
	}

	override fun isActive(): Boolean = values.isNotEmpty()

	override fun test(pokemon: Pokemon): Boolean = values.any { matches(pokemon, it) }

	override fun describe(): Component = Component.literal(values.joinToString { label(it).string })

	override fun chips(): List<FilterChip> = values.map { value -> FilterChip(label(value)) { toggle(value) } }
}
