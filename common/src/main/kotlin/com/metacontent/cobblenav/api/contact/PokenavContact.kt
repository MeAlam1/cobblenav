package com.metacontent.cobblenav.api.contact

import com.cobblemon.mod.common.api.pokemon.PokemonProperties
import com.cobblemon.mod.common.api.pokemon.PokemonPropertyExtractor
import com.cobblemon.mod.common.util.readString
import com.cobblemon.mod.common.util.writeString
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.util.StringRepresentable

/**
 * A PokéNav contact: a trainer (player or NPC) the owner has battled with.
 * [id] is the player's UUID, or for NPCs either the NPC profile id (shared) or the NPC entity UUID.
 */
data class PokenavContact(
	val id: String,
	val type: ContactType,
	var name: String,
	val date: Long = System.currentTimeMillis(),
	val battles: MutableList<ContactBattleRecord> = mutableListOf(),
) {
	companion object {
		const val MAX_BATTLE_RECORDS = 10

		val CODEC: Codec<PokenavContact> = RecordCodecBuilder.create { instance ->
			instance.group(
				Codec.STRING.fieldOf("id").forGetter { it.id },
				ContactType.CODEC.fieldOf("type").forGetter { it.type },
				Codec.STRING.fieldOf("name").forGetter { it.name },
				Codec.LONG.fieldOf("date").forGetter { it.date },
				ContactBattleRecord.CODEC.listOf().optionalFieldOf("battles", listOf()).forGetter { it.battles },
			).apply(instance) { id, type, name, date, battles ->
				PokenavContact(id, type, name, date, battles.toMutableList())
			}
		}

		fun decode(buffer: RegistryFriendlyByteBuf) = PokenavContact(
			id = buffer.readString(),
			type = buffer.readEnum(ContactType::class.java),
			name = buffer.readString(),
			date = buffer.readLong(),
			battles = buffer.readList { ContactBattleRecord.decode(it as RegistryFriendlyByteBuf) },
		)
	}

	fun addBattle(record: ContactBattleRecord) {
		battles.add(record)
		while (battles.size > MAX_BATTLE_RECORDS) battles.removeFirst()
	}

	fun count(result: BattleResult) = battles.count { it.result == result }

	fun encode(buffer: RegistryFriendlyByteBuf) {
		buffer.writeString(id)
		buffer.writeEnum(type)
		buffer.writeString(name)
		buffer.writeLong(date)
		buffer.writeCollection(battles) { b, record -> record.encode(b as RegistryFriendlyByteBuf) }
	}
}

enum class ContactType : StringRepresentable {
	PLAYER,
	NPC,
	;

	override fun getSerializedName() = name

	companion object {
		val CODEC: Codec<ContactType> = StringRepresentable.fromEnum(ContactType::values)
	}
}

/** Outcome of a battle from the contact owner's point of view. */
enum class BattleResult : StringRepresentable {
	WIN,
	LOSS,
	ALLY,
	;

	override fun getSerializedName() = name

	companion object {
		val CODEC: Codec<BattleResult> = StringRepresentable.fromEnum(BattleResult::values)
	}
}

/** [team] holds the contact's Pokémon as PokemonProperties strings (only the ones that actually fought). */
data class ContactBattleRecord(
	val date: Long,
	val result: BattleResult,
	val team: List<String>,
) {
	companion object {
		val EXTRACTORS = mutableListOf(
			PokemonPropertyExtractor.SPECIES,
			PokemonPropertyExtractor.FORM,
			PokemonPropertyExtractor.SHINY,
			PokemonPropertyExtractor.ASPECTS,
			PokemonPropertyExtractor.LEVEL,
			PokemonPropertyExtractor.GENDER,
		)

		val CODEC: Codec<ContactBattleRecord> = RecordCodecBuilder.create { instance ->
			instance.group(
				Codec.LONG.fieldOf("date").forGetter { it.date },
				BattleResult.CODEC.fieldOf("result").forGetter { it.result },
				Codec.STRING.listOf().fieldOf("team").forGetter { it.team },
			).apply(instance, ::ContactBattleRecord)
		}

		fun decode(buffer: RegistryFriendlyByteBuf) = ContactBattleRecord(
			date = buffer.readLong(),
			result = buffer.readEnum(BattleResult::class.java),
			team = buffer.readList { it.readString() },
		)
	}

	val renderableTeam by lazy { team.map { PokemonProperties.parse(it).asRenderablePokemon() } }

	fun encode(buffer: RegistryFriendlyByteBuf) {
		buffer.writeLong(date)
		buffer.writeEnum(result)
		buffer.writeCollection(team) { b, s -> b.writeString(s) }
	}
}
