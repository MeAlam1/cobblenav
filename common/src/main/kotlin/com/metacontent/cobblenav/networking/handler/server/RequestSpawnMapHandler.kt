package com.metacontent.cobblenav.networking.handler.server

import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.metacontent.cobblenav.networking.RequestLimiter
import com.metacontent.cobblenav.networking.packet.client.SpawnMapPacket
import com.metacontent.cobblenav.networking.packet.server.RequestSpawnMapPacket
import com.metacontent.cobblenav.spawndata.SpawnDataHelper
import com.metacontent.cobblenav.utils.extensions.hasPokenav
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

object RequestSpawnMapHandler : ServerNetworkPacketHandler<RequestSpawnMapPacket> {
	private const val COOLDOWN_TICKS = 10

	override fun handle(packet: RequestSpawnMapPacket, server: MinecraftServer, player: ServerPlayer) {
		server.execute {
			if (!player.hasPokenav()) return@execute
			RequestLimiter.submit(player, "spawn_map", COOLDOWN_TICKS) { target ->
				val (weightedBucket, spawnDataList) = packet.fixedAreaPoint?.let {
					SpawnDataHelper.checkFixedAreaSpawns(it, target, packet.bucket)
				} ?: SpawnDataHelper.checkPlayerSpawns(target, packet.bucket)
				SpawnMapPacket(weightedBucket, spawnDataList).sendToPlayer(target)
			}
		}
	}
}
