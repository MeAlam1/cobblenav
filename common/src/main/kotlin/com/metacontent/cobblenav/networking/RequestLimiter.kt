package com.metacontent.cobblenav.networking

import com.cobblemon.mod.common.platform.events.PlatformEvents
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object RequestLimiter {
	private class Entry(var lastRun: Int, val cooldown: Int) {
		var pending: ((ServerPlayer) -> Unit)? = null
	}

	private val entries = hashMapOf<Pair<UUID, String>, Entry>()

	fun init() {
		PlatformEvents.SERVER_TICK_POST.subscribe { tick(it.server) }
		PlatformEvents.SERVER_PLAYER_LOGOUT.subscribe { event -> entries.keys.removeIf { it.first == event.player.uuid } }
		PlatformEvents.SERVER_STOPPED.subscribe { entries.clear() }
	}

	fun submit(player: ServerPlayer, type: String, cooldownTicks: Int, action: (ServerPlayer) -> Unit) {
		val now = player.server.tickCount
		val entry = entries.getOrPut(player.uuid to type) { Entry(now - cooldownTicks, cooldownTicks) }
		if (now - entry.lastRun >= entry.cooldown) {
			entry.lastRun = now
			entry.pending = null
			action(player)
		} else {
			entry.pending = action
		}
	}

	private fun tick(server: MinecraftServer) {
		if (entries.isEmpty()) return
		val now = server.tickCount
		entries.forEach { (key, entry) ->
			val action = entry.pending ?: return@forEach
			if (now - entry.lastRun < entry.cooldown) return@forEach
			entry.pending = null
			entry.lastRun = now
			server.playerList.getPlayer(key.first)?.let(action)
		}
	}
}
