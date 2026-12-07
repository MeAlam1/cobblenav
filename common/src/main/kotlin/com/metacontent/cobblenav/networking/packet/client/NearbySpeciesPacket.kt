package com.metacontent.cobblenav.networking.packet.client

import com.metacontent.cobblenav.networking.packet.CobblenavNetworkPacket
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation

class NearbySpeciesPacket(val species: Set<ResourceLocation>) : CobblenavNetworkPacket<NearbySpeciesPacket> {
	companion object {
		val ID = cobblenavResource("nearby_species")
		fun decode(buffer: RegistryFriendlyByteBuf) = NearbySpeciesPacket(buffer.readList { it.readResourceLocation() }.toSet())
	}

	override val id = ID

	override fun encode(buffer: RegistryFriendlyByteBuf) {
		buffer.writeCollection(species) { buf, id -> buf.writeResourceLocation(id) }
	}
}
