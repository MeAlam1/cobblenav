package com.metacontent.cobblenav.utils.extensions

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.pokemon.RenderablePokemon
import com.cobblemon.mod.common.pokemon.feature.CobblemonSeason
import com.cobblemon.mod.common.pokemon.feature.SeasonFeatureHandler
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel

fun PokemonProperties.matchesOnClient(pokemon: Pokemon): Boolean {
	val customPropsBackup = this.customProperties
	val standardMatches = try {
		this.customProperties = mutableListOf()
		this.matches(pokemon)
	} finally {
		this.customProperties = customPropsBackup
	}

	return standardMatches && customPropsBackup.all { customProp ->
		if (customProp.matches(pokemon)) return@all true

		val impliedAspects = PokemonProperties().apply {
			customProperties = mutableListOf(customProp)
			updateAspects()
		}.aspects

		val aspectFallbackMatches = impliedAspects.isNotEmpty() && impliedAspects.all { it in pokemon.aspects }

		aspectFallbackMatches
	}
}

object RenderablePokemonCache {
	private val cache = hashMapOf<Pair<String, CobblemonSeason?>, RenderablePokemon>()

	fun clear() = cache.clear()

	internal fun getOrCreate(properties: PokemonProperties, season: CobblemonSeason?): RenderablePokemon =
		cache.getOrPut(properties.asString() to season) {
			val pokemon = Pokemon()
			properties.apply(pokemon)
			season?.let { SeasonFeatureHandler.updateSeason(pokemon, it) }
			pokemon.asRenderablePokemon()
		}
}

fun PokemonProperties.createAndGetAsRenderable(level: ServerLevel? = null, pos: BlockPos? = null): RenderablePokemon {
	val season = if (level != null && pos != null) Cobblemon.seasonResolver(level, pos) else null
	return RenderablePokemonCache.getOrCreate(this, season)
}
