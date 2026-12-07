package com.metacontent.cobblenav.command

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.permission.CobblemonPermissions
import com.cobblemon.mod.common.util.permission
import com.metacontent.cobblenav.storage.ContactPlayerData
import com.metacontent.cobblenav.utils.extensions.getContactData
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component

/** /pokenav contacts <players> list | remove <id> | clear */
object ContactCommand : PokenavCommand() {
	private const val PLAYER = "player"
	private const val ID = "id"

	override fun afterBase(): ArgumentBuilder<CommandSourceStack, *> = literal("contacts")
		.permission(CobblemonPermissions.POKEDEX)
		.then(
			argument(PLAYER, EntityArgument.players())
				.then(literal("list").executes(::list))
				.then(literal("remove").then(argument(ID, StringArgumentType.string()).executes(::remove)))
				.then(literal("clear").executes(::clear)),
		)

	private fun list(context: CommandContext<CommandSourceStack>): Int {
		EntityArgument.getPlayers(context, PLAYER).forEach { player ->
			val contacts = Cobblemon.playerDataManager.getContactData(player).contacts.values
			context.source.sendSystemMessage(player.displayName ?: player.name)
			contacts.forEach { context.source.sendSystemMessage(Component.literal(" - ${it.name} (${it.type}, ${it.id}): ${it.battles.groupingBy { b -> b.result }.eachCount()}")) }
		}
		return Command.SINGLE_SUCCESS
	}

	private fun remove(context: CommandContext<CommandSourceStack>): Int {
		val id = StringArgumentType.getString(context, ID)
		EntityArgument.getPlayers(context, PLAYER).forEach { player ->
			if (!ContactPlayerData.executeAndSave(player) { it.removeContact(id) }) {
				context.source.sendFailure(Component.translatable("message.cobblenav.contact_not_found"))
			}
		}
		return Command.SINGLE_SUCCESS
	}

	private fun clear(context: CommandContext<CommandSourceStack>): Int {
		EntityArgument.getPlayers(context, PLAYER).forEach { player -> ContactPlayerData.executeAndSave(player) { it.clearContacts() } }
		return Command.SINGLE_SUCCESS
	}
}
