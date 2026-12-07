package com.metacontent.cobblenav.networking.handler.server

import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.metacontent.cobblenav.networking.packet.server.SetContactSharingPacket
import com.metacontent.cobblenav.storage.ContactPlayerData
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

object SetContactSharingHandler : ServerNetworkPacketHandler<SetContactSharingPacket> {
	override fun handle(packet: SetContactSharingPacket, server: MinecraftServer, player: ServerPlayer) {
		server.execute {
			ContactPlayerData.executeAndSave(player) { data ->
				(data.sharing != packet.sharing).also { data.sharing = packet.sharing }
			}
		}
	}
}
