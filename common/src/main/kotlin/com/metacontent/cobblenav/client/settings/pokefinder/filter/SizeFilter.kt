package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.utils.cobblenavResource
import com.metacontent.cobblenav.utils.I18nUtil.label
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

/**
 * Matches Pokémon by their size (scale modifier, `1` is the normal size).
 *
 * The value is a comma separated list of ranges, a Pokémon matches if its size is within any of them:
 * - `0.8-1.2`: between 0.8 and 1.2 (inclusive)
 * - `>1.2`, `>=1.2`, `<0.8`, `<=0.8`: bigger / smaller than the given size
 * - `1.5`: exactly 1.5
 */
class SizeFilter(private var value: String = "") : EditableTextFilter() {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("size")

		private const val EXACT_TOLERANCE = 0.005f
		private const val STRICT_OFFSET = 0.0001f

		fun parse(value: String): List<ClosedFloatingPointRange<Float>> = value
			.split(",")
			.map(String::trim)
			.filter(String::isNotEmpty)
			.mapNotNull(::parseRange)

		private fun parseRange(token: String): ClosedFloatingPointRange<Float>? {
			val compact = token.replace(" ", "")
			return when {
				compact.startsWith(">=") -> compact.drop(2).toFloatOrNull()?.let { it..Float.MAX_VALUE }

				compact.startsWith(">") -> compact.drop(1).toFloatOrNull()?.let { (it + STRICT_OFFSET)..Float.MAX_VALUE }

				compact.startsWith("<=") -> compact.drop(2).toFloatOrNull()?.let { 0f..it }

				compact.startsWith("<") -> compact.drop(1).toFloatOrNull()?.let { 0f..(it - STRICT_OFFSET) }

				compact.indexOf('-', startIndex = 1) > 0 -> {
					val split = compact.indexOf('-', startIndex = 1)
					val min = compact.substring(0, split).toFloatOrNull()
					val max = compact.substring(split + 1).toFloatOrNull()
					if (min != null && max != null) minOf(min, max)..maxOf(min, max) else null
				}

				else -> compact.toFloatOrNull()?.let { (it - EXACT_TOLERANCE)..(it + EXACT_TOLERANCE) }
			}
		}
	}

	override val type = TYPE

	@Transient
	private var parsedValue: String? = null

	@Transient
	private var ranges: List<ClosedFloatingPointRange<Float>> = emptyList()

	private fun ranges(): List<ClosedFloatingPointRange<Float>> {
		if (parsedValue != value) {
			ranges = parse(value)
			parsedValue = value
		}
		return ranges
	}

	override fun isActive(): Boolean = ranges().isNotEmpty()

	private fun matches(size: Float): Boolean = ranges().let { ranges -> ranges.isEmpty() || ranges.any { size in it } }

	override fun test(pokemon: Pokemon): Boolean = matches(pokemon.scaleModifier)

	override fun test(entity: PokemonEntity): Boolean = matches(entity.entityData.get(PokemonEntity.SCALE_MODIFIER))

	override fun update(value: String) {
		this.value = value
		CobblenavClient.pokefinderSettings?.changed = true
	}

	override fun asString(): String = value

	private fun tokens(): List<String> = value.split(",").map(String::trim).filter(String::isNotEmpty)

	fun hasToken(token: String): Boolean = token in tokens()

	fun toggleToken(token: String) {
		val tokens = tokens()
		update((if (token in tokens) tokens - token else tokens + token).joinToString(", "))
	}

	override fun describe(): Component = label("pokefinder.chip.size", value)

	override fun chips(): List<FilterChip> = tokens().map { token -> FilterChip(label("pokefinder.chip.size", token)) { toggleToken(token) } }
}
