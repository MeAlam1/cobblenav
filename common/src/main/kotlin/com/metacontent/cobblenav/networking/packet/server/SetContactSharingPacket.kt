package com.metacontent.cobblenav.networking.packet.server

import com.metacontent.cobblenav.networking.packet.CobblenavNetworkPacket
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.network.RegistryFriendlyByteBuf

class SetContactSharingPacket(val sharing: Boolean) : CobblenavNetworkPacket<SetContactSharingPacket> {
	companion object {
		val ID = cobblenavResource("set_contact_sharing")
		fun decode(buffer: RegistryFriendlyByteBuf) = SetContactSharingPacket(buffer.readBoolean())
	}

	override val id = ID

	override fun encode(buffer: RegistryFriendlyByteBuf) {
		buffer.writeBoolean(sharing)
	}
}
