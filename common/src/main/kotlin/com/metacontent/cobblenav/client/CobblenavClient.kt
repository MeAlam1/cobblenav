package com.metacontent.cobblenav.client

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.cobblemon.mod.common.platform.events.PlatformEvents
import com.metacontent.cobblenav.api.generalresources.CloudRepository
import com.metacontent.cobblenav.api.generalresources.ColorRepository
import com.metacontent.cobblenav.api.platform.BiomePlatformRenderDataRepository
import com.metacontent.cobblenav.api.platform.DimensionPlateRepository
import com.metacontent.cobblenav.client.gui.PokenavSignalManager
import com.metacontent.cobblenav.client.gui.PokenavSignalManager.POKEMON_APPEARED_SIGNAL
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderOverlay
import com.metacontent.cobblenav.client.gui.pokefinder.TrackArrowOverlay
import com.metacontent.cobblenav.client.settings.ClientSettingsDataManager
import com.metacontent.cobblenav.client.settings.PokefinderSettings
import com.metacontent.cobblenav.client.settings.PokenavSettings
import com.metacontent.cobblenav.config.ClientCobblenavConfig
import com.metacontent.cobblenav.config.Config
import com.metacontent.cobblenav.item.Pokefinder
import com.metacontent.cobblenav.storage.client.ClientContactPlayerData
import com.metacontent.cobblenav.storage.client.ClientSpawnDataCatalogue
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.server.packs.resources.ResourceManager

object CobblenavClient {
	lateinit var implementation: ClientImplementation
	lateinit var config: ClientCobblenavConfig
	private val settingsManager = ClientSettingsDataManager
	var pokenavSettings: PokenavSettings? = null
	var pokefinderSettings: PokefinderSettings? = null
	val pokefinderOverlay: PokefinderOverlay by lazy { PokefinderOverlay() }
	val trackArrowOverlay: TrackArrowOverlay by lazy { TrackArrowOverlay() }

	var spawnDataCatalogue = ClientSpawnDataCatalogue()
	var contactData = ClientContactPlayerData()

	fun init(implementation: ClientImplementation) {
		config = Config.load(ClientCobblenavConfig::class.java)
		this.implementation = implementation
		PlatformEvents.CLIENT_PLAYER_LOGIN.subscribe {
			pokenavSettings =
				settingsManager.load(PokenavSettings.NAME, PokenavSettings::class.java) as PokenavSettings
			pokefinderSettings =
				settingsManager.load(PokefinderSettings.NAME, PokefinderSettings::class.java) as PokefinderSettings
		}
		PlatformEvents.CLIENT_PLAYER_LOGOUT.subscribe {
			if (pokenavSettings?.changed == true) {
				settingsManager.save(pokenavSettings!!)
			}
			if (pokefinderSettings?.changed == true) {
				settingsManager.save(pokefinderSettings!!)
			}
		}

		PlatformEvents.CLIENT_ENTITY_LOAD.subscribe { (entity, _) ->
			if (entity !is PokemonEntity || pokefinderSettings?.test(entity) != true) return@subscribe
			PokenavSignalManager.add(POKEMON_APPEARED_SIGNAL.copy())
		}
	}

	fun renderOverlay(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
		PokenavSignalManager.tick(deltaTracker.realtimeDeltaTicks)

		val player = Minecraft.getInstance().player
		if (Minecraft.getInstance().screen != null) return
		player?.let {
			if (player.handSlots.any { it.item is Pokefinder }) {
				pokefinderOverlay.render(guiGraphics, deltaTracker)
			}
			trackArrowOverlay.render(guiGraphics, deltaTracker)
		}
	}

	fun reloadAssets(resourceManager: ResourceManager) {
		BiomePlatformRenderDataRepository.reload(resourceManager)
		DimensionPlateRepository.reload(resourceManager)
		CloudRepository.reload(resourceManager)
		ColorRepository.reload(resourceManager)
	}
}
