package com.metacontent.cobblenav.api.contact

import com.cobblemon.mod.common.api.data.JsonDataRegistry
import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.cobblemon.mod.common.entity.npc.NPCEntity
import com.cobblemon.mod.common.util.adapters.IdentifierAdapter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.utils.cobblenavResource
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.PackType

/**
 * Datapack entry (data/<namespace>/npc_profiles/<name>.json) that makes an NPC class a PokéNav contact.
 *
 * @param id NPC class id.
 * @param name display name override; defaults to the NPC entity's name.
 * @param commonForAllEntities every entity of this class shares one contact (e.g. a unique character).
 * @param addAfterBattle add the contact automatically after any battle with this NPC.
 * @param dialogues dialogues started after the battle (one is picked at random); they can call
 *   `q.player.add_npc_contact(q.npc.class, q.npc.uuid, q.npc.name)` to exchange numbers.
 * @param lossDialogues used instead of [dialogues] when the player lost.
 */
data class NPCProfile(
	val id: ResourceLocation,
	val name: String? = null,
	val commonForAllEntities: Boolean = false,
	val addAfterBattle: Boolean = false,
	val dialogues: List<ResourceLocation>? = null,
	val lossDialogues: List<ResourceLocation>? = null,
) {
	fun contactId(npcUuid: String) = if (commonForAllEntities) id.toString() else npcUuid

	fun createContact(npc: NPCEntity) = PokenavContact(contactId(npc.stringUUID), ContactType.NPC, name ?: npc.name.string)
}

object NPCProfiles : JsonDataRegistry<NPCProfile> {
	override val gson: Gson = GsonBuilder()
		.disableHtmlEscaping()
		.registerTypeAdapter(ResourceLocation::class.java, IdentifierAdapter)
		.create()
	override val id = cobblenavResource("npc_profiles")
	override val observable = SimpleObservable<NPCProfiles>()
	override val resourcePath = "npc_profiles"
	override val type = PackType.SERVER_DATA
	override val typeToken: TypeToken<NPCProfile> = TypeToken.get(NPCProfile::class.java)

	private val profiles = hashMapOf<ResourceLocation, NPCProfile>()

	fun get(npcClassId: ResourceLocation) = profiles[npcClassId]

	override fun sync(player: ServerPlayer) {}

	override fun reload(data: Map<ResourceLocation, NPCProfile>) {
		profiles.clear()
		data.values.forEach { profiles[it.id] = it }
		observable.emit(this)
		CobbleNav.LOGGER.info("Loaded {} npc profiles", profiles.size)
	}
}
