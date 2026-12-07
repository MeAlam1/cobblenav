package com.metacontent.cobblenav.networking.handler.client

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler
import com.metacontent.cobblenav.client.gui.pokefinder.NearbySpecies
import com.metacontent.cobblenav.networking.packet.client.NearbySpeciesPacket
import net.minecraft.client.Minecraft

object NearbySpeciesHandler : ClientNetworkPacketHandler<NearbySpeciesPacket> {
	override fun handle(packet: NearbySpeciesPacket, client: Minecraft) {
		NearbySpecies.spawnable = packet.species
	}
}
