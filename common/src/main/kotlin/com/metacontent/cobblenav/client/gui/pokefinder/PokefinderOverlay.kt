package com.metacontent.cobblenav.client.gui.pokefinder

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.client.CobblenavClient
import com.metacontent.cobblenav.item.Pokefinder
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.fillWithOutline
import com.metacontent.cobblenav.utils.extensions.pushAndPop
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.util.FastColor
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class PokefinderOverlay {
	companion object {
		const val WIDTH = 150
		const val HEIGHT = 98
		const val HEADER_HEIGHT = 12
		const val RADAR_RADIUS = 40
		const val RADAR_CENTER_X = 4 + RADAR_RADIUS
		const val RADAR_CENTER_Y = HEADER_HEIGHT + 3 + RADAR_RADIUS
		const val INFO_X = RADAR_CENTER_X + RADAR_RADIUS + 7
		const val RADIUS = 128.0
		const val RADAR_RANGE = RADIUS / 2
		const val DOT_SIZE = 3
		const val TEXT_SCALE = 0.7f
		const val SMALL_TEXT_SCALE = 0.5f

		private val PANEL = FastColor.ARGB32.color(210, 24, 52, 72)
		private val HEADER = FastColor.ARGB32.color(235, 44, 92, 124)
		private val RADAR = FastColor.ARGB32.color(150, 0, 0, 0)
		private val RING = FastColor.ARGB32.color(55, 255, 255, 255)
		private val SHINY = FastColor.ARGB32.color(255, 255, 120, 200)
		private val CARDINALS = listOf("N" to Vec3(0.0, 0.0, -1.0), "E" to Vec3(1.0, 0.0, 0.0), "S" to Vec3(0.0, 0.0, 1.0), "W" to Vec3(-1.0, 0.0, 0.0))
	}

	private val minecraft = Minecraft.getInstance()
	private val scale = CobblenavClient.config.pokefinderOverlayScale
	private val offsetX = CobblenavClient.config.pokefinderOverlayOffsetX
	private val offsetY = CobblenavClient.config.pokefinderOverlayOffsetY
	private var cachedTick = Long.MIN_VALUE
	private var cachedEntities = emptyList<PokemonEntity>()
	private var nearest: PokemonEntity? = null

	fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
		val settings = CobblenavClient.pokefinderSettings ?: return
		val player = minecraft.player ?: return
		val level = minecraft.level ?: return
		val pos = player.position()

		if (level.gameTime != cachedTick) {
			cachedTick = level.gameTime
			cachedEntities = level.getEntitiesOfClass(PokemonEntity::class.java, AABB.ofSize(pos, RADIUS, RADIUS, RADIUS)) { settings.test(it) }
			nearest = cachedEntities.minByOrNull { it.distanceToSqr(player) }
		}

		val x = if (player.mainHandItem.item is Pokefinder) {
			(minecraft.window.guiScaledWidth / scale).toInt() - WIDTH - offsetX
		} else {
			offsetX
		}
		val y = (minecraft.window.guiScaledHeight / scale).toInt() - HEIGHT - offsetY
		val angle = Math.toRadians(180.0 - player.rotationVector.y)

		guiGraphics.pose().pushAndPop(scale = Vector3f(scale, scale, 1f)) {
			guiGraphics.fillWithOutline(x, y, x + WIDTH, y + HEIGHT, PANEL, PokefinderUi.OUTLINE)
			guiGraphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEADER_HEIGHT, HEADER)
			PokefinderUi.text(guiGraphics, label("pokefinder"), x + 4, y + 3, scale = TEXT_SCALE, shadow = true)
			val found = label("pokefinder.overlay.found", cachedEntities.count { !it.isRemoved })
			PokefinderUi.text(guiGraphics, found, x + WIDTH - 4 - minecraft.font.width(found) * TEXT_SCALE, y + 3, PokefinderUi.ACCENT, scale = TEXT_SCALE)

			renderRadar(guiGraphics, x + RADAR_CENTER_X, y + RADAR_CENTER_Y, pos, angle, settings.hasActiveFilters())
			renderInfo(guiGraphics, x + INFO_X, y + HEADER_HEIGHT + 4, pos)
		}
	}

	private fun rotate(vec: Vec3, angle: Double): Pair<Double, Double> =
		(vec.x * cos(angle) - vec.z * sin(angle)) to (vec.x * sin(angle) + vec.z * cos(angle))

	private fun renderRadar(guiGraphics: GuiGraphics, centerX: Int, centerY: Int, pos: Vec3, angle: Double, filtered: Boolean) {
		fillCircle(guiGraphics, centerX, centerY, RADAR_RADIUS, RADAR)
		ring(guiGraphics, centerX, centerY, RADAR_RADIUS, PokefinderUi.OUTLINE)
		ring(guiGraphics, centerX, centerY, RADAR_RADIUS * 2 / 3, RING)
		ring(guiGraphics, centerX, centerY, RADAR_RADIUS / 3, RING)
		guiGraphics.fill(centerX - RADAR_RADIUS + 2, centerY, centerX + RADAR_RADIUS - 1, centerY + 1, RING)
		guiGraphics.fill(centerX, centerY - RADAR_RADIUS + 2, centerX + 1, centerY + RADAR_RADIUS - 1, RING)

		CARDINALS.forEach { (letter, direction) ->
			val (dx, dy) = rotate(direction, angle)
			PokefinderUi.text(
				guiGraphics,
				Component.literal(letter),
				centerX + dx * (RADAR_RADIUS - 5),
				centerY + dy * (RADAR_RADIUS - 5) - 2,
				if (letter == "N") PokefinderUi.DANGER else PokefinderUi.MUTED,
				centered = true,
				scale = SMALL_TEXT_SCALE,
			)
		}

		val showNames = CobblenavClient.config.enableDisplayOfNamesOnRadar
		cachedEntities.forEach { entity ->
			if (entity.isRemoved) return@forEach
			val (rawX, rawY) = rotate(pos.vectorTo(entity.position()), angle)
			var dotX = rawX / RADAR_RANGE * RADAR_RADIUS
			var dotY = rawY / RADAR_RANGE * RADAR_RADIUS
			val distance = hypot(dotX, dotY)
			val outside = distance > RADAR_RADIUS - 2
			if (outside) {
				dotX *= (RADAR_RADIUS - 2) / distance
				dotY *= (RADAR_RADIUS - 2) / distance
			}
			val color = when {
				entity.pokemon.shiny -> SHINY
				filtered -> PokefinderUi.ACCENT
				else -> PokefinderUi.TEXT
			}
			val left = centerX + dotX.roundToInt() - DOT_SIZE / 2
			val top = centerY + dotY.roundToInt() - DOT_SIZE / 2
			guiGraphics.fill(left, top, left + DOT_SIZE, top + DOT_SIZE, if (outside) (color and 0x00FFFFFF) or (0x80 shl 24) else color)
			if (entity == nearest) guiGraphics.renderOutline(left - 1, top - 1, DOT_SIZE + 2, DOT_SIZE + 2, PokefinderUi.TEXT)
			if (showNames && !outside) {
				PokefinderUi.text(guiGraphics, entity.pokemon.getDisplayName(), left + DOT_SIZE / 2f, top + DOT_SIZE + 1, PokefinderUi.TEXT, centered = true, scale = SMALL_TEXT_SCALE)
			}
		}

		guiGraphics.fill(centerX, centerY - 2, centerX + 1, centerY - 1, PokefinderUi.TEXT)
		guiGraphics.fill(centerX - 1, centerY - 1, centerX + 2, centerY, PokefinderUi.TEXT)
		guiGraphics.fill(centerX - 2, centerY, centerX + 3, centerY + 1, PokefinderUi.TEXT)
	}

	private fun renderInfo(guiGraphics: GuiGraphics, x: Int, y: Int, pos: Vec3) {
		val width = WIDTH - INFO_X - 4
		var top = y
		listOf("X" to pos.x, "Y" to pos.y, "Z" to pos.z).forEach { (axis, value) ->
			PokefinderUi.text(guiGraphics, Component.literal(axis), x, top, PokefinderUi.MUTED, scale = TEXT_SCALE)
			PokefinderUi.text(guiGraphics, Component.literal(value.toInt().toString()), x + 8, top, PokefinderUi.TEXT, width - 8, scale = TEXT_SCALE)
			top += 8
		}

		top += 3
		guiGraphics.fill(x, top, x + width, top + 1, PokefinderUi.OUTLINE)
		top += 4
		PokefinderUi.text(guiGraphics, label("pokefinder.overlay.nearest"), x, top, PokefinderUi.MUTED, scale = SMALL_TEXT_SCALE)
		top += 6
		val target = nearest?.takeUnless { it.isRemoved }
		if (target == null) {
			PokefinderUi.text(guiGraphics, label("pokefinder.overlay.none"), x, top, PokefinderUi.TEXT, width, scale = TEXT_SCALE)
		} else {
			PokefinderUi.text(guiGraphics, target.pokemon.getDisplayName(), x, top, if (target.pokemon.shiny) SHINY else PokefinderUi.TEXT, width, scale = TEXT_SCALE)
			top += 8
			val distance = pos.distanceTo(target.position()).roundToInt()
			PokefinderUi.text(guiGraphics, label("pokefinder.overlay.distance", distance), x, top, PokefinderUi.ACCENT, width, scale = TEXT_SCALE)
		}

		PokefinderUi.text(guiGraphics, Component.literal("v${CobbleNav.version}"), x, y + HEIGHT - HEADER_HEIGHT - 12, PokefinderUi.MUTED, width, scale = SMALL_TEXT_SCALE)
	}

	private fun fillCircle(guiGraphics: GuiGraphics, centerX: Int, centerY: Int, radius: Int, color: Int) {
		for (dy in -radius until radius) {
			val half = sqrt((radius * radius - (dy + 0.5) * (dy + 0.5)).coerceAtLeast(0.0)).roundToInt()
			guiGraphics.fill(centerX - half, centerY + dy, centerX + half, centerY + dy + 1, color)
		}
	}

	private fun ring(guiGraphics: GuiGraphics, centerX: Int, centerY: Int, radius: Int, color: Int) {
		val steps = radius * 6
		var lastX = Int.MIN_VALUE
		var lastY = Int.MIN_VALUE
		for (step in 0 until steps) {
			val angle = 2 * Math.PI * step / steps
			val px = centerX + (cos(angle) * (radius - 0.5)).roundToInt()
			val py = centerY + (sin(angle) * (radius - 0.5)).roundToInt()
			if (px == lastX && py == lastY) continue
			guiGraphics.fill(px, py, px + 1, py + 1, color)
			lastX = px
			lastY = py
		}
	}
}
