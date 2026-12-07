package com.metacontent.cobblenav.networking.handler.server

import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.metacontent.cobblenav.networking.RequestLimiter
import com.metacontent.cobblenav.networking.packet.client.NearbySpeciesPacket
import com.metacontent.cobblenav.networking.packet.server.RequestNearbySpeciesPacket
import com.metacontent.cobblenav.spawndata.SpawnDataHelper
import com.metacontent.cobblenav.utils.extensions.hasPokefinder
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

object RequestNearbySpeciesHandler : ServerNetworkPacketHandler<RequestNearbySpeciesPacket> {
	private const val COOLDOWN_TICKS = 20

	override fun handle(packet: RequestNearbySpeciesPacket, server: MinecraftServer, player: ServerPlayer) {
		server.execute {
			if (!player.hasPokefinder()) return@execute
			RequestLimiter.submit(player, "nearby_species", COOLDOWN_TICKS) { target ->
				NearbySpeciesPacket(SpawnDataHelper.nearbySpecies(target)).sendToPlayer(target)
			}
		}
	}
}
