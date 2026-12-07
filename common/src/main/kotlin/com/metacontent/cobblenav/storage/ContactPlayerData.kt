package com.metacontent.cobblenav.storage

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor
import com.cobblemon.mod.common.api.dialogue.DialogueManager
import com.cobblemon.mod.common.api.dialogue.Dialogues
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent
import com.cobblemon.mod.common.api.storage.player.InstancedPlayerData
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor
import com.cobblemon.mod.common.entity.npc.NPCBattleActor
import com.cobblemon.mod.common.net.messages.client.SetClientPlayerDataPacket
import com.cobblemon.mod.common.util.getPlayer
import com.metacontent.cobblenav.api.contact.BattleResult
import com.metacontent.cobblenav.api.contact.ContactBattleRecord
import com.metacontent.cobblenav.api.contact.ContactType
import com.metacontent.cobblenav.api.contact.NPCProfiles
import com.metacontent.cobblenav.api.contact.PokenavContact
import com.metacontent.cobblenav.storage.client.ClientContactPlayerData
import com.metacontent.cobblenav.utils.extensions.getContactData
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import java.util.*

class ContactPlayerData(
	override val uuid: UUID,
	val contacts: LinkedHashMap<String, PokenavContact>,
	/** Whether other players may add this player as a contact after battling. */
	var sharing: Boolean,
) : InstancedPlayerData {
	companion object {
		val CODEC: Codec<ContactPlayerData> = RecordCodecBuilder.create { instance ->
			instance.group(
				Codec.STRING.fieldOf("uuid").forGetter { it.uuid.toString() },
				PokenavContact.CODEC.listOf().fieldOf("contacts").forGetter { it.contacts.values.toList() },
				Codec.BOOL.optionalFieldOf("sharing", true).forGetter { it.sharing },
			).apply(instance) { uuid, contacts, sharing ->
				ContactPlayerData(UUID.fromString(uuid), LinkedHashMap(contacts.associateBy { it.id }), sharing)
			}
		}

		fun executeAndSave(uuid: UUID, action: (ContactPlayerData) -> Boolean): Boolean {
			val data = Cobblemon.playerDataManager.getContactData(uuid)
			return action(data).also {
				if (it) {
					Cobblemon.playerDataManager.saveSingle(data, CobblenavDataStoreTypes.CONTACTS)
					data.sync()
				}
			}
		}

		fun executeAndSave(player: ServerPlayer, action: (ContactPlayerData) -> Boolean): Boolean = executeAndSave(player.uuid, action)

		fun onBattleVictory(event: BattleVictoryEvent) {
			if (event.wasWildCapture) return
			val actors = event.battle.actors.toList()
			actors.filterIsInstance<PlayerBattleActor>().forEach { owner ->
				val player = owner.entity ?: return@forEach
				executeAndSave(player) { data ->
					actors.filter { it !== owner }.map { data.recordBattle(player, owner, it, event.winners) }.any { it }
				}
			}
		}

		private fun BattleActor.toRecord(owner: BattleActor, winners: List<BattleActor>) = ContactBattleRecord(
			date = System.currentTimeMillis(),
			result = when {
				owner.getSide() === getSide() -> BattleResult.ALLY
				winners.contains(owner) -> BattleResult.WIN
				else -> BattleResult.LOSS
			},
			// only Pokémon that were actually seen in battle
			team = pokemonList.filter { it.facedOpponents.isNotEmpty() }
				.map { it.originalPokemon.createPokemonProperties(ContactBattleRecord.EXTRACTORS).asString() },
		)
	}

	private val player: ServerPlayer? by lazy { uuid.getPlayer() }

	/** NPC battles that happened before the contact exists, so a post-battle dialogue can still add them with history. */
	private val pendingBattles = hashMapOf<String, ContactBattleRecord>()

	private fun recordBattle(player: ServerPlayer, owner: PlayerBattleActor, actor: BattleActor, winners: List<BattleActor>): Boolean {
		val record = actor.toRecord(owner, winners)
		when (actor) {
			is PlayerBattleActor -> {
				val other = actor.entity ?: return false
				if (!Cobblemon.playerDataManager.getContactData(other).sharing) return false
				val contact = contacts[other.stringUUID] ?: PokenavContact(other.stringUUID, ContactType.PLAYER, other.name.string)
				contact.name = other.name.string
				contact.addBattle(record)
				addContact(contact)
				return true
			}

			is NPCBattleActor -> {
				val profile = NPCProfiles.get(actor.npc.npc.id) ?: return false
				val contact = contacts[profile.contactId(actor.npc.stringUUID)]
				if (contact != null) {
					contact.addBattle(record)
					return true
				}
				val newContact = profile.createContact(actor.npc)
				if (profile.addAfterBattle) {
					newContact.addBattle(record)
					addContact(newContact)
				} else {
					pendingBattles[newContact.id] = record
				}
				val dialogues = if (record.result == BattleResult.LOSS && !profile.lossDialogues.isNullOrEmpty()) profile.lossDialogues else profile.dialogues
				dialogues?.randomOrNull()?.let { Dialogues.dialogues[it] }?.let { DialogueManager.startDialogue(player, actor.npc, it) }
				return profile.addAfterBattle
			}

			else -> return false
		}
	}

	fun addContact(contact: PokenavContact): Boolean {
		if (contact.id == uuid.toString()) return false
		pendingBattles.remove(contact.id)?.let { contact.addBattle(it) }
		val added = contacts.putIfAbsent(contact.id, contact) == null
		if (added) player?.sendSystemMessage(Component.translatable("message.cobblenav.contact_added", contact.name))
		return added
	}

	fun removeContact(id: String): Boolean = contacts.remove(id) != null

	fun clearContacts(): Boolean = contacts.isNotEmpty().also { contacts.clear() }

	fun sync() {
		player?.let { SetClientPlayerDataPacket(CobblenavDataStoreTypes.CONTACTS, toClientData()).sendToPlayer(it) }
	}

	override fun toClientData() = ClientContactPlayerData(contacts.values.toList(), sharing)
}
