package com.metacontent.cobblenav

import com.metacontent.cobblenav.command.CatalogueCommand
import com.metacontent.cobblenav.command.ContactCommand
import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

object CobbleNavCommands {
	fun register(dispatcher: CommandDispatcher<CommandSourceStack>, registry: CommandBuildContext, selection: Commands.CommandSelection) {
		CatalogueCommand.register(dispatcher)
		ContactCommand.register(dispatcher)
	}
}
