package com.metacontent.cobblenav.storage

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.storage.player.InstancedPlayerData
import com.cobblemon.mod.common.net.messages.client.SetClientPlayerDataPacket
import com.cobblemon.mod.common.util.getPlayer
import com.metacontent.cobblenav.storage.client.ClientSpawnDataCatalogue
import com.metacontent.cobblenav.utils.extensions.getSpawnDataCatalogue
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.PrimitiveCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.server.level.ServerPlayer
import java.util.*

class SpawnDataCatalogue(override val uuid: UUID, spawnDetailIds: MutableSet<String>) :
	AbstractSpawnDataCatalogue(spawnDetailIds),
	InstancedPlayerData {
	companion object {
		val CODEC: Codec<SpawnDataCatalogue> = RecordCodecBuilder.create<SpawnDataCatalogue> { instance ->
			instance.group(
				PrimitiveCodec.STRING.fieldOf("uuid").forGetter { it.uuid.toString() },
				Codec.STRING.listOf().fieldOf("spawnDetailIds").forGetter { it.spawnDetailIds.toList() },
			).apply(instance) { uuid, ids ->
				SpawnDataCatalogue(UUID.fromString(uuid), ids.toMutableSet())
			}
		}

		fun executeAndSave(uuid: UUID, action: (SpawnDataCatalogue) -> Boolean): Boolean {
			val data = Cobblemon.playerDataManager.getSpawnDataCatalogue(uuid)
			return action(data).also {
				if (it) {
					Cobblemon.playerDataManager.saveSingle(data, CobblenavDataStoreTypes.SPAWN_DATA)
				}
			}
		}

		fun executeAndSave(player: ServerPlayer, action: (SpawnDataCatalogue) -> Boolean): Boolean = executeAndSave(player.uuid, action)
	}

	private val player: ServerPlayer?
		get() = uuid.getPlayer()

	fun catalogue(id: String): Boolean = spawnDetailIds.add(id).also {
		if (it) sendDelta(added = setOf(id))
	}

	fun catalogue(ids: Iterable<String>): Boolean {
		val added = ids.filterTo(mutableSetOf()) { spawnDetailIds.add(it) }
		if (added.isNotEmpty()) sendDelta(added = added)
		return added.isNotEmpty()
	}

	fun remove(id: String): Boolean = spawnDetailIds.remove(id).also {
		if (it) sendDelta(removed = setOf(id))
	}

	fun remove(ids: Iterable<String>): Boolean {
		val removed = ids.filterTo(mutableSetOf()) { spawnDetailIds.remove(it) }
		if (removed.isNotEmpty()) sendDelta(removed = removed)
		return removed.isNotEmpty()
	}

	fun clear(): Boolean {
		if (spawnDetailIds.isEmpty()) return false
		val removed = spawnDetailIds.toSet()
		spawnDetailIds.clear()
		sendDelta(removed = removed)
		return true
	}

	private fun sendDelta(added: Set<String> = emptySet(), removed: Set<String> = emptySet()) {
		player?.let {
			SetClientPlayerDataPacket(
				type = CobblenavDataStoreTypes.SPAWN_DATA,
				playerData = ClientSpawnDataCatalogue(added.toMutableSet(), removed),
				isIncremental = true,
			).sendToPlayer(it)
		}
	}

	override fun toClientData() = ClientSpawnDataCatalogue(spawnDetailIds.toMutableSet())
}
