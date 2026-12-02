package com.metacontent.cobblenav.storage.client

import com.cobblemon.mod.common.api.storage.player.client.ClientInstancedPlayerData
import com.cobblemon.mod.common.net.messages.client.SetClientPlayerDataPacket
import com.metacontent.cobblenav.api.contact.PokenavContact
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.storage.CobblenavDataStoreTypes
import net.minecraft.network.RegistryFriendlyByteBuf

class ClientContactPlayerData(
	val contacts: List<PokenavContact> = listOf(),
	val sharing: Boolean = true,
) : ClientInstancedPlayerData {
	companion object {
		fun decode(buffer: RegistryFriendlyByteBuf): SetClientPlayerDataPacket = SetClientPlayerDataPacket(
			type = CobblenavDataStoreTypes.CONTACTS,
			playerData = ClientContactPlayerData(
				contacts = buffer.readList { PokenavContact.decode(it as RegistryFriendlyByteBuf) },
				sharing = buffer.readBoolean(),
			),
		)

		fun afterDecode(data: ClientInstancedPlayerData) {
			(data as? ClientContactPlayerData)?.let { CobblenavClient.contactData = it }
		}
	}

	override fun encode(buf: RegistryFriendlyByteBuf) {
		buf.writeCollection(contacts) { b, contact -> contact.encode(b as RegistryFriendlyByteBuf) }
		buf.writeBoolean(sharing)
	}
}
