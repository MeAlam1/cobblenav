package com.metacontent.cobblenav

import com.bedrockk.molang.runtime.MoParams
import com.bedrockk.molang.runtime.value.DoubleValue
import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.molang.function.PlayerMoLangFunctions
import com.cobblemon.mod.common.util.asResource
import com.metacontent.cobblenav.api.contact.ContactType
import com.metacontent.cobblenav.api.contact.NPCProfiles
import com.metacontent.cobblenav.api.contact.PokenavContact
import com.metacontent.cobblenav.item.Pokenav
import com.metacontent.cobblenav.storage.ContactPlayerData
import com.metacontent.cobblenav.utils.extensions.getContactData
import net.minecraft.server.level.ServerPlayer

/**
 * Player MoLang functions for dialogues:
 * - `q.player.has_pokenav()`
 * - `q.player.has_npc_contact(q.npc.class, q.npc.uuid)`
 * - `q.player.add_npc_contact(q.npc.class, q.npc.uuid, q.npc.name)` (NPC class needs an npc_profiles entry)
 */
object CobblenavMoLang {
	fun init() {
		PlayerMoLangFunctions.custom.add { player ->
			val map = hashMapOf<String, (MoParams) -> Any>()
			map["has_pokenav"] = { DoubleValue(player.inventory.contains { it.item is Pokenav }) }
			if (player is ServerPlayer) {
				map["has_npc_contact"] = has@{ params ->
					val profile = NPCProfiles.get(params.getString(0).asResource()) ?: return@has DoubleValue.ZERO
					DoubleValue(Cobblemon.playerDataManager.getContactData(player).contacts.containsKey(profile.contactId(params.getString(1))))
				}
				map["add_npc_contact"] = add@{ params ->
					val profile = NPCProfiles.get(params.getString(0).asResource()) ?: return@add DoubleValue.ZERO
					val contact = PokenavContact(profile.contactId(params.getString(1)), ContactType.NPC, profile.name ?: params.getString(2))
					DoubleValue(ContactPlayerData.executeAndSave(player) { it.addContact(contact) })
				}
			}
			map
		}
	}
}
