package com.metacontent.cobblenav.networking.packet.client

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.net.messages.client.data.DataRegistrySyncPacket
import com.cobblemon.mod.common.util.readIdentifier
import com.cobblemon.mod.common.util.readString
import com.cobblemon.mod.common.util.writeIdentifier
import com.cobblemon.mod.common.util.writeString
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.utils.cobblenavResource
import io.netty.buffer.Unpooled
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation

class LabelSyncPacket(speciesToLabels: Collection<Pair<ResourceLocation, HashSet<String>>>) : DataRegistrySyncPacket<Pair<ResourceLocation, HashSet<String>>, LabelSyncPacket>(speciesToLabels) {
	companion object {
		val ID = cobblenavResource("label_sync")
		fun decode(buffer: RegistryFriendlyByteBuf) = LabelSyncPacket(emptyList()).apply {
			val size = buffer.readInt()
			val newBuffer = RegistryFriendlyByteBuf(buffer.readBytes(size), buffer.registryAccess())
			this.buffer = newBuffer
		}
	}

	override val id = ID

	override fun decodeEntry(buffer: RegistryFriendlyByteBuf): Pair<ResourceLocation, HashSet<String>>? = try {
		buffer.readIdentifier() to buffer.readList { it.readString() }.toHashSet()
	} catch (e: Exception) {
		CobbleNav.LOGGER.error(e.message, e)
		null
	}

	override fun synchronizeDecoded(entries: Collection<Pair<ResourceLocation, HashSet<String>>>) {
		entries.forEach { (id, labels) ->
			PokemonSpecies.getByIdentifier(id)?.labels?.addAll(labels)
		}
	}

	override fun encodeEntry(buffer: RegistryFriendlyByteBuf, entry: Pair<ResourceLocation, HashSet<String>>) {
		val scratch = RegistryFriendlyByteBuf(Unpooled.buffer(), buffer.registryAccess())
		try {
			scratch.writeIdentifier(entry.first)
			scratch.writeCollection(entry.second) { byteBuf, s -> byteBuf.writeString(s) }
			buffer.writeBytes(scratch)
		} catch (e: Exception) {
			CobbleNav.LOGGER.error("Could not encode labels of ${entry.first}", e)
			buffer.writeIdentifier(entry.first)
			buffer.writeCollection(emptyList<String>()) { byteBuf, s -> byteBuf.writeString(s) }
		} finally {
			scratch.release()
		}
	}
}
