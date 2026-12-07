package com.metacontent.cobblenav.networking.handler.server

import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.metacontent.cobblenav.networking.RequestLimiter
import com.metacontent.cobblenav.networking.packet.client.FishingMapPacket
import com.metacontent.cobblenav.networking.packet.server.RequestFishingMapPacket
import com.metacontent.cobblenav.spawndata.SpawnDataHelper
import com.metacontent.cobblenav.utils.extensions.hasFishingnav
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

object RequestFishingMapHandler : ServerNetworkPacketHandler<RequestFishingMapPacket> {
	private const val COOLDOWN_TICKS = 10

	override fun handle(packet: RequestFishingMapPacket, server: MinecraftServer, player: ServerPlayer) {
		server.execute {
			if (!player.hasFishingnav()) return@execute
			RequestLimiter.submit(player, "fishing_map", COOLDOWN_TICKS) { target ->
				FishingMapPacket(SpawnDataHelper.checkFishingSpawns(target)).sendToPlayer(target)
			}
		}
	}
}
