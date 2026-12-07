package com.metacontent.cobblenav.client.settings

import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.util.adapters.IntRangeAdapter
import com.cobblemon.mod.common.util.adapters.PokemonPropertiesAdapter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.client.settings.pokefinder.RadarFilterAdapter
import com.metacontent.cobblenav.client.settings.pokefinder.filter.RadarFilter
import java.io.File
import java.io.FileReader
import java.io.FileWriter

object ClientSettingsDataManager {
	const val DIRECTORY = "cobblenav/settings/"
	val GSON: Gson = GsonBuilder()
		.disableHtmlEscaping()
		.setPrettyPrinting()
		.registerTypeAdapter(IntRange::class.java, IntRangeAdapter)
		.registerTypeAdapter(PokemonProperties::class.java, PokemonPropertiesAdapter(false))
		.registerTypeAdapter(RadarFilter::class.java, RadarFilterAdapter)
		.create()

	private fun String.toPath() = "$DIRECTORY$this.json"

	fun <T : Settings<T>> save(settings: T) {
		val file = File(settings.name.toPath())
		try {
			FileWriter(file).use { GSON.toJson(settings, it) }
		} catch (e: Exception) {
			CobbleNav.LOGGER.error(e.message, e)
		}
	}

	fun <T : Settings<T>> load(name: String, clazz: Class<T>): Settings<T> {
		val file = File(name.toPath())
		try {
			file.parentFile.mkdirs()
			if (!file.exists()) {
				file.createNewFile()
			}
			return FileReader(file).use { GSON.fromJson(it, clazz) } ?: clazz.getConstructor().newInstance()
		} catch (e: Exception) {
			CobbleNav.LOGGER.error(e.message, e)
			return clazz.getConstructor().newInstance()
		}
	}
}
