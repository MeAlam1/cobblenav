package com.metacontent.cobblenav.client.settings.pokefinder.type

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.metacontent.cobblenav.client.settings.pokefinder.filter.LabelFilter
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.gui

object LabelFilterType : EditableTextFilterType<LabelFilter>() {
	override val filterClass = LabelFilter::class.java

	override val typeIcon = gui("pokefinder/label")

	override val displayedName = label("pokefinder.filter.label")

	override fun createFilter(): LabelFilter = LabelFilter()

	override fun suggestions(): List<String> = PokemonSpecies.species
		.flatMap { species -> species.labels + species.forms.flatMap { it.labels } }
		.map(String::lowercase)
		.distinct()
		.sorted()
}
