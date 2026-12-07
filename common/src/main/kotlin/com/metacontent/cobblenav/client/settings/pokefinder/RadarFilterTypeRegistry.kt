package com.metacontent.cobblenav.client.settings.pokefinder

import com.metacontent.cobblenav.client.settings.pokefinder.filter.*
import net.minecraft.resources.ResourceLocation

object RadarFilterTypeRegistry {
	private val types = mutableMapOf<ResourceLocation, Class<out RadarFilter>>()

	fun register(type: ResourceLocation, filterClass: Class<out RadarFilter>) {
		types[type] = filterClass
	}

	fun get(type: ResourceLocation): Class<out RadarFilter>? = types[type]

	init {
		register(TranslatedNameFilter.TYPE, TranslatedNameFilter::class.java)
		register(PokemonPropertiesFilter.TYPE, PokemonPropertiesFilter::class.java)
		register(LabelFilter.TYPE, LabelFilter::class.java)
		register(EvYieldFilter.TYPE, EvYieldFilter::class.java)
		register(UncaughtFilter.TYPE, UncaughtFilter::class.java)
		register(SizeFilter.TYPE, SizeFilter::class.java)
		register(SpeciesFilter.TYPE, SpeciesFilter::class.java)
		register(ShinyFilter.TYPE, ShinyFilter::class.java)
		register(AlphaFilter.TYPE, AlphaFilter::class.java)
		register(GenderFilter.TYPE, GenderFilter::class.java)
		register(ElementalTypeFilter.TYPE, ElementalTypeFilter::class.java)
		register(AbilityFilter.TYPE, AbilityFilter::class.java)
	}
}
