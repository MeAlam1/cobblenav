package com.metacontent.cobblenav.spawndata

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.events.CobblemonEvents
import com.cobblemon.mod.common.api.spawning.CobblemonSpawnPools
import com.cobblemon.mod.common.api.spawning.SpawnCause
import com.cobblemon.mod.common.api.spawning.SpawningZone
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail
import com.cobblemon.mod.common.api.spawning.fishing.FishingSpawnCause
import com.cobblemon.mod.common.api.spawning.influence.BucketNormalizingInfluence
import com.cobblemon.mod.common.api.spawning.influence.PlayerLevelRangeInfluence
import com.cobblemon.mod.common.api.spawning.influence.PlayerLevelRangeInfluence.Companion.TYPICAL_VARIATION
import com.cobblemon.mod.common.api.spawning.influence.SpawningInfluence
import com.cobblemon.mod.common.api.spawning.position.FishingSpawnablePosition
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition
import com.cobblemon.mod.common.api.spawning.position.calculators.SpawnablePositionCalculator
import com.cobblemon.mod.common.api.spawning.spawner.SpawningZoneInput
import com.cobblemon.mod.common.api.tags.CobblemonItemTags
import com.cobblemon.mod.common.block.entity.PokeSnackBlockEntity
import com.cobblemon.mod.common.entity.fishing.PokeRodFishingBobberEntity
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.util.spawner
import com.cobblemon.mod.common.util.toBlockPos
import com.metacontent.cobblenav.CobbleNav
import com.metacontent.cobblenav.api.platform.BiomePlatforms
import com.metacontent.cobblenav.event.CobblenavEvents
import com.metacontent.cobblenav.properties.SpawnDetailIdPropertyType
import com.metacontent.cobblenav.spawndata.collector.ConditionCollectors
import com.metacontent.cobblenav.spawndata.resultdata.PokemonHerdSpawnResultData
import com.metacontent.cobblenav.spawndata.resultdata.PokemonSpawnResultData
import com.metacontent.cobblenav.spawndata.resultdata.SpawnResultData
import com.metacontent.cobblenav.storage.SpawnDataCatalogue
import com.metacontent.cobblenav.utils.WeightedBucket
import com.metacontent.cobblenav.utils.extensions.RenderablePokemonCache
import com.metacontent.cobblenav.utils.extensions.spawnCatalogue
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import kotlin.math.ceil

object SpawnDataHelper {
	const val BASE_FISHING_POKEMON_CHANCE = 0.85f
	private const val FIXED_AREA_POINT_TOLERANCE = 2.0

	val spawnDetailIds = mutableSetOf<String>()
	val spawnDetailIdBySpecies = mutableMapOf<String, MutableList<String>>()

	fun calculateWeightedBuckets(bucketWeights: Map<String, Float>, influences: List<SpawningInfluence>): List<WeightedBucket> {
		val workingWeights = bucketWeights.toMutableMap()
		influences.forEach { it.affectBucketWeights(workingWeights) }
		val sum = workingWeights.values.sum()
		return workingWeights.map { (key, value) -> WeightedBucket(key, value / sum) }
	}

	fun checkPlayerSpawns(player: ServerPlayer, bucketName: String): Pair<WeightedBucket, List<CheckedSpawnData>> {
		val config = Cobblemon.config

		if (!config.enableSpawning) return WeightedBucket(bucketName, 0f) to emptyList()

		val bucketWeights = Cobblemon.bestSpawner.config.worldBuckets
		val bucket = bucketWeights.keys.firstOrNull { it == bucketName } ?: run {
			CobbleNav.LOGGER.error("For some reason bucket is null")
			return WeightedBucket(bucketName, 0f) to emptyList()
		}

		val spawner = player.spawner
		val (zone, spawnablePositions) = playerSpawnArea(player)
		val spawnProbabilities = spawner.selector.getProbabilities(spawner, bucket, spawnablePositions)

		val spawnDataList = spawnProbabilities.mapNotNull { (detail, spawnChance) ->
			val fittingPositions = spawnablePositions.asSequence().filter { detail.isSatisfiedBy(it) }
			collect(detail, fittingPositions, player)?.let { CheckedSpawnData(it, spawnChance) }
		}

		val weightedBucket = calculateWeightedBuckets(
			bucketWeights,
			spawner.influences + zone.unconditionalInfluences,
		).first { it.name == bucketName }

		return weightedBucket to spawnDataList
	}

	private fun playerSpawnArea(player: ServerPlayer): Pair<SpawningZone, List<SpawnablePosition>> {
		val config = Cobblemon.config
		val spawner = player.spawner
		val zone = Cobblemon.spawningZoneGenerator.generate(
			spawner = spawner,
			input = SpawningZoneInput(
				SpawnCause(spawner, player),
				player.serverLevel(),
				ceil(player.x - config.spawningZoneDiameter / 2f).toInt(),
				ceil(player.y - config.spawningZoneHeight / 2f).toInt(),
				ceil(player.z - config.spawningZoneDiameter / 2f).toInt(),
				config.spawningZoneDiameter,
				config.spawningZoneHeight,
				config.spawningZoneDiameter,
			),
		)
		val spawnablePositions = CobbleNav.resolver.resolve(
			spawner = spawner,
			spawnablePositionCalculators = SpawnablePositionCalculator.prioritizedAreaCalculators,
			zone = zone,
		)
		return zone to spawnablePositions
	}

	fun nearbySpecies(player: ServerPlayer): Set<ResourceLocation> {
		if (!Cobblemon.config.enableSpawning) return emptySet()
		val spawner = player.spawner
		val (_, spawnablePositions) = playerSpawnArea(player)
		return Cobblemon.bestSpawner.config.worldBuckets.keys.flatMapTo(mutableSetOf()) { bucket ->
			spawner.selector.getProbabilities(spawner, bucket, spawnablePositions).keys.flatMap { detail ->
				when (val result = SpawnResultData.fromDetail(detail, player)) {
					is PokemonSpawnResultData -> listOf(result.pokemon.species.resourceIdentifier)
					is PokemonHerdSpawnResultData -> if (result.isUnknown() && CobbleNav.config.hideUnknownPokemon) {
						emptyList()
					} else {
						result.allPokemon.keys.map { it.species.resourceIdentifier }
					}
					else -> emptyList()
				}
			}
		}
	}

	fun checkFishingSpawns(player: ServerPlayer): Map<String, List<CheckedSpawnData>> {
		val bobber = player.fishing
		val rods = if (bobber is PokeRodFishingBobberEntity && bobber.rodStack != null) {
			listOf(bobber.rodStack!!)
		} else {
			(player.inventory.items + player.offhandItem).filter { it.`is`(CobblemonItemTags.POKE_RODS) }
		}

		val pokemonChance = (bobber as? PokeRodFishingBobberEntity)
			?.rodStack
			?.let { bobber.getPokemonSpawnChance(it) / 100f } ?: BASE_FISHING_POKEMON_CHANCE

		val spawner = Cobblemon.bestSpawner.fishingSpawner
		val lureLevel = (bobber as? PokeRodFishingBobberEntity)?.lureLevel ?: 0
		val luckOfTheSea = (bobber as? PokeRodFishingBobberEntity)?.luckOfTheSeaLevel ?: 0
		val causes = rods.map { rod ->
			FishingSpawnCause(spawner, player, rod, lureLevel)
		}
		val pos = player.fishing?.position()?.toBlockPos() ?: player.position().toBlockPos()
		val bucketInfluence = BucketNormalizingInfluence(tier = lureLevel + luckOfTheSea)
		val spawnablePositions = causes.map { cause ->
			FishingSpawnablePosition(
				cause = cause,
				world = player.serverLevel(),
				pos = pos,
				influences = mutableListOf(
					PlayerLevelRangeInfluence(player, TYPICAL_VARIATION),
					bucketInfluence,
				),
			)
		}

		val bucketWeights = Cobblemon.bestSpawner.config.fishingBuckets
		val influences = if (spawnablePositions.size == 1) {
			spawnablePositions.first().influences + spawner.influences
		} else {
			spawner.influences
		}
		val weightedBuckets = calculateWeightedBuckets(bucketWeights, influences).associate { (name, chance) ->
			name to chance
		}

		return bucketWeights.keys.associate { bucket ->
			bucket to spawner.selector.getProbabilities(spawner, bucket, spawnablePositions)
				.mapNotNull { (detail, chance) ->
					collect(detail, emptySequence(), player)?.let {
						CheckedSpawnData(it, chance * pokemonChance * (weightedBuckets[bucket] ?: 1f))
					}
				}
		}
	}

	fun checkFixedAreaSpawns(areaPoint: BlockPos, player: ServerPlayer, bucketName: String): Pair<WeightedBucket, List<CheckedSpawnData>> {
		val level = player.serverLevel()
		if (!player.canInteractWithBlock(areaPoint, FIXED_AREA_POINT_TOLERANCE) || !level.isLoaded(areaPoint)) {
			return WeightedBucket(bucketName, 0f) to emptyList()
		}
		val spawner = level.getBlockEntity(areaPoint)?.let {
			(it as? PokeSnackBlockEntity)?.spawner
		} ?: return WeightedBucket(bucketName, 0f) to emptyList()

		val bucketWeights = Cobblemon.bestSpawner.config.pokeSnackBuckets
		val bucket = bucketWeights.keys.firstOrNull { it == bucketName } ?: run {
			CobbleNav.LOGGER.error("For some reason bucket is null")
			return WeightedBucket(bucketName, 0f) to emptyList()
		}

		val cause = SpawnCause(spawner, player)
		val zone = Cobblemon.spawningZoneGenerator.generate(
			spawner = spawner,
			input = spawner.getZoneInput(cause),
		)
		val spawnablePositions = CobbleNav.resolver.resolve(
			spawner = spawner,
			spawnablePositionCalculators = SpawnablePositionCalculator.prioritizedAreaCalculators,
			zone = zone,
		)

		val spawnProbabilities = spawner.selector.getProbabilities(spawner, bucket, spawnablePositions)

		val spawnDataList = spawnProbabilities.mapNotNull { (detail, spawnChance) ->
			val fittingPositions = spawnablePositions.asSequence().filter { detail.isSatisfiedBy(it) }
			collect(detail, fittingPositions, player)?.let { CheckedSpawnData(it, spawnChance) }
		}

		val weightedBucket = calculateWeightedBuckets(
			bucketWeights,
			spawner.influences + zone.unconditionalInfluences,
		).first { it.name == bucketName }

		return weightedBucket to spawnDataList
	}

	fun collect(detail: SpawnDetail, fittingPositions: Sequence<SpawnablePosition>, player: ServerPlayer): SpawnData? {
		val result = SpawnResultData.fromDetail(detail, player) ?: return null

		val conditions = mutableListOf<ConditionData>()
		val blockConditions = mutableSetOf<ResourceLocation>()
		val anticonditions = mutableListOf<ConditionData>()
		val blockAnticonditions = mutableSetOf<ResourceLocation>()
		val canShowConditions =
			!CobbleNav.config.hideConditionsOfUnknownSpawns || player.spawnCatalogue().contains(detail)
		if (canShowConditions) {
			detail.conditions.forEach { condition ->
				conditions += ConditionCollectors.collectConditions(detail, condition, player)
				blockConditions += ConditionCollectors.collectBlockConditions(condition)
			}
			detail.anticonditions.forEach { condition ->
				anticonditions += ConditionCollectors.collectConditions(detail, condition, player)
				blockAnticonditions += ConditionCollectors.collectBlockConditions(condition)
			}
		} else {
			val condition = ConditionData("unknown", 0xffffff, emptyList())
			conditions += condition
			anticonditions += condition
		}
		val platformId = BiomePlatforms.firstFitting(fittingPositions)

		return SpawnData(
			id = if (!result.isUnknown() || !CobbleNav.config.hideUnknownPokemon) detail.id else "???",
			result = result,
			positionType = detail.spawnablePositionType.name,
			bucket = detail.bucket,
			weight = detail.weight,
			platformId = platformId,
			conditions = conditions,
			anticonditions = anticonditions,
			blockConditions = BlockConditions(blockConditions),
			blockAnticonditions = BlockConditions(blockAnticonditions),
		)
	}

	fun reloadSpawnDetails() {
		RenderablePokemonCache.clear()
		spawnDetailIds.clear()
		spawnDetailIdBySpecies.clear()
		CobblemonSpawnPools.WORLD_SPAWN_POOL.forEach { detail ->
			spawnDetailIds.add(detail.id)
			if (detail !is PokemonSpawnDetail) return@forEach
			detail.pokemon.species?.let {
				spawnDetailIdBySpecies.getOrPut(it) { mutableListOf() }.add(detail.id)
			}
		}
	}

	private var eventsSubscribed = false

	fun onInit() {
		if (eventsSubscribed) return
		eventsSubscribed = true

		CobblemonSpawnPools.WORLD_SPAWN_POOL.observable.subscribe {
			reloadSpawnDetails()
		}

		CobblenavEvents.POKEMON_ENCOUNTERED.subscribe { (pokemon, player) ->
			player?.catalogueDetailId(pokemon)
		}

		CobblemonEvents.POKEMON_ENTITY_SPAWN.subscribe { event ->
			event.spawnablePosition.cause.entity?.let {
				if (it is ServerPlayer) it.catalogueDetailId(event.entity.pokemon)
			}
		}

		CobblemonEvents.BOBBER_SPAWN_POKEMON_POST.subscribe { (bobber, action, stack, pokemonEntity) ->
			action.spawnablePosition.cause.entity?.let {
				if (it is ServerPlayer) it.catalogueDetailId(pokemonEntity.pokemon)
			}
		}
	}

	fun ServerPlayer.catalogueDetailId(pokemon: Pokemon) {
		SpawnDetailIdPropertyType.extract(pokemon)?.let { id ->
			SpawnDataCatalogue.executeAndSave(this) { data ->
				data.catalogue(id)
			}
		}
	}
}
