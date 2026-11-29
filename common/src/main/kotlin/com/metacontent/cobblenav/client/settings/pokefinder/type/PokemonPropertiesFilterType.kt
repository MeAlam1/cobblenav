package com.metacontent.cobblenav.client.settings.pokefinder.type

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.types.ElementalTypes
import com.metacontent.cobblenav.client.settings.pokefinder.filter.PokemonPropertiesFilter
import com.metacontent.cobblenav.properties.BucketSpeciesFeatureProvider
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.gui

object PokemonPropertiesFilterType : EditableTextFilterType<PokemonPropertiesFilter>() {
	override val filterClass = PokemonPropertiesFilter::class.java

	override val typeIcon = gui("pokefinder/pokemon_properties")

	override val displayedName = label("pokefinder.filter.properties")

	override fun createFilter(): PokemonPropertiesFilter = PokemonPropertiesFilter()

	override fun suggestions(): List<String> {
		val buckets = runCatching { Cobblemon.bestSpawner.config.worldBuckets.keys }.getOrDefault(emptySet())
		return listOf("shiny", "shiny=false", "gender=male", "gender=female", "gender=genderless") +
			ElementalTypes.all().map { "type=${it.showdownId}" } +
			buckets.map { "${BucketSpeciesFeatureProvider.NAME}=$it" }
	}
}
