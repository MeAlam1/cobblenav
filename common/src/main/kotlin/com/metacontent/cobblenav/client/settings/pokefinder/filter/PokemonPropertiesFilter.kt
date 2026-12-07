package com.metacontent.cobblenav.client.settings.pokefinder.filter

import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.pokemon.Pokemon
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.utils.cobblenavResource
import com.metacontent.cobblenav.utils.extensions.matchesOnClient
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class PokemonPropertiesFilter(private var properties: PokemonProperties = PokemonProperties()) : EditableTextFilter() {
	companion object {
		val TYPE: ResourceLocation = cobblenavResource("properties")

		private val MULTI_WORD_KEYS = setOf("ability")
		private val STANDALONE_WORDS = setOf("shiny", "alpha", "male", "female", "genderless")
		private val NON_ID_CHARS = Regex("[^a-z0-9]")

		fun normalize(input: String, isSpecies: (String) -> Boolean = { PokemonSpecies.getByName(it) != null }): String {
			val tokens = mutableListOf<String>()
			val current = StringBuilder()
			var quoted = false
			for (char in input) {
				when {
					char == '"' -> quoted = !quoted

					!quoted && char.isWhitespace() -> {
						if (current.isNotEmpty()) tokens += current.toString()
						current.clear()
					}

					else -> current.append(char)
				}
			}
			if (current.isNotEmpty()) tokens += current.toString()

			val merged = mutableListOf<String>()
			for (token in tokens) {
				val previousKey = merged.lastOrNull()?.substringBefore('=', "")?.lowercase()
				val isContinuation = '=' !in token &&
					previousKey in MULTI_WORD_KEYS &&
					token.lowercase() !in STANDALONE_WORDS &&
					!isSpecies(token.lowercase())
				if (isContinuation) {
					merged[merged.lastIndex] = "${merged.last()} $token"
				} else {
					merged += token
				}
			}

			return merged.joinToString(" ") { token ->
				val key = token.substringBefore('=', "")
				if (key.isEmpty()) return@joinToString token
				val value = token.substringAfter('=')
				val cleaned = if (key.lowercase() in MULTI_WORD_KEYS) {
					value.lowercase().replace(NON_ID_CHARS, "")
				} else {
					value.filterNot(Char::isWhitespace)
				}
				"$key=$cleaned"
			}
		}
	}

	override val type = TYPE

	override val separator = ' '

	private var raw: String? = null

	@Transient
	private var invalid = false

	override fun isActive(): Boolean = asString().isNotBlank()

	override fun isValid(): Boolean = !invalid

	override fun test(pokemon: Pokemon): Boolean = !invalid && properties.matchesOnClient(pokemon)

	override fun update(value: String) {
		raw = value
		invalid = false
		properties = if (value.isBlank()) {
			PokemonProperties()
		} else {
			try {
				val normalized = normalize(value)
				PokemonProperties.parse(normalized).also { parsed ->
					val hasAbility = normalized.split(' ').any { it.substringBefore('=').lowercase() in MULTI_WORD_KEYS }
					invalid = hasAbility && parsed.ability == null
				}
			} catch (_: Exception) {
				invalid = true
				PokemonProperties()
			}
		}

		CobblenavClient.pokefinderSettings?.changed = true
	}

	override fun asString(): String = raw ?: properties.originalString

	override fun describe(): Component = Component.literal(asString())
}
