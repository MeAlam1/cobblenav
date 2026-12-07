package com.metacontent.cobblenav.storage

import com.cobblemon.mod.common.api.storage.player.PlayerInstancedDataStoreType
import com.cobblemon.mod.common.api.storage.player.PlayerInstancedDataStoreTypes.register
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.storage.client.ClientContactPlayerData
import com.metacontent.cobblenav.storage.client.ClientSpawnDataCatalogue
import com.metacontent.cobblenav.utils.cobblenavResource

object CobblenavDataStoreTypes {
	val SPAWN_DATA = register(
		PlayerInstancedDataStoreType(
			id = cobblenavResource("spawn_data_catalogue"),
			decoder = ClientSpawnDataCatalogue::decode,
			afterDecodeAction = ClientSpawnDataCatalogue::afterDecode,
			incrementalAfterDecodeAction = ClientSpawnDataCatalogue::incrementalAfterDecode,
		),
	)

	val CONTACTS = register(
		PlayerInstancedDataStoreType(
			id = cobblenavResource("contacts"),
			decoder = ClientContactPlayerData::decode,
			afterDecodeAction = ClientContactPlayerData::afterDecode,
		),
	)

	fun info() {
		CobbleNav.LOGGER.info("Registering cobblenav data store types!")
	}
}
