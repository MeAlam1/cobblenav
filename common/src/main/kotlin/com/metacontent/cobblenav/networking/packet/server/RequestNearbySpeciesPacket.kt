package com.metacontent.cobblenav.networking.packet.server

import com.metacontent.cobblenav.networking.packet.CobblenavNetworkPacket
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.RegistryFriendlyByteBuf

class RequestNearbySpeciesPacket : CobblenavNetworkPacket<RequestNearbySpeciesPacket> {
	companion object {
		val ID = cobblenavResource("request_nearby_species")
		fun decode(buffer: RegistryFriendlyByteBuf) = RequestNearbySpeciesPacket()
	}

	override val id = ID

	override fun encode(buffer: RegistryFriendlyByteBuf) {}
}
