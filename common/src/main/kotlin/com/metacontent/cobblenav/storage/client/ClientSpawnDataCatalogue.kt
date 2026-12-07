package com.metacontent.cobblenav.storage.client

import com.cobblemon.mod.common.api.storage.player.client.ClientInstancedPlayerData
import com.cobblemon.mod.common.net.messages.client.SetClientPlayerDataPacket
import com.cobblemon.mod.common.util.readString
import com.cobblemon.mod.common.util.writeString
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.client.gui.PokenavSignalManager
import com.metacontent.cobblenav.client.gui.PokenavSignalManager.SPAWN_CATALOGUED_SIGNAL
import com.metacontent.cobblenav.storage.AbstractSpawnDataCatalogue
import com.metacontent.cobblenav.storage.CobblenavDataStoreTypes
import net.minecraft.network.RegistryFriendlyByteBuf

class ClientSpawnDataCatalogue(
	spawnDetailIds: MutableSet<String> = mutableSetOf(),
	val removedIds: Set<String> = emptySet(),
) : AbstractSpawnDataCatalogue(spawnDetailIds),
	ClientInstancedPlayerData {
	companion object {
		fun decode(buffer: RegistryFriendlyByteBuf): SetClientPlayerDataPacket = SetClientPlayerDataPacket(
			type = CobblenavDataStoreTypes.SPAWN_DATA,
			playerData = ClientSpawnDataCatalogue(
				spawnDetailIds = buffer.readList { it.readString() }.toMutableSet(),
				removedIds = buffer.readList { it.readString() }.toSet(),
			),
		)

		fun afterDecode(data: ClientInstancedPlayerData) {
			(data as? ClientSpawnDataCatalogue)?.let {
				CobblenavClient.spawnDataCatalogue = it
			}
		}

		fun incrementalAfterDecode(data: ClientInstancedPlayerData) {
			(data as? ClientSpawnDataCatalogue)?.let {
				val catalogue = CobblenavClient.spawnDataCatalogue
				catalogue.spawnDetailIds.removeAll(data.removedIds)
				val added = data.spawnDetailIds.count { id -> catalogue.spawnDetailIds.add(id) }
				if (added > 0) {
					catalogue.newlyCataloguedAmount += added
					PokenavSignalManager.add(SPAWN_CATALOGUED_SIGNAL.copy())
				}
			}
		}
	}

	var newlyCataloguedAmount = 0
		internal set

	override fun encode(buf: RegistryFriendlyByteBuf) {
		buf.writeCollection(spawnDetailIds) { b, s -> b.writeString(s) }
		buf.writeCollection(removedIds) { b, s -> b.writeString(s) }
	}
}
