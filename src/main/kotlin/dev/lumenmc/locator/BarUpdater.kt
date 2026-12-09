package dev.lumenmc.locator

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffects
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f
import dev.lumenmc.locator.LumenLocator.config
import dev.lumenmc.locator.color.PlayerDataState
import dev.lumenmc.locator.config.ModConfig
import dev.lumenmc.locator.network.PlayerLocationsS2CPayload
import dev.lumenmc.locator.network.RelativePlayerLocation
import dev.lumenmc.locator.util.ColorUtils
import java.util.*
import kotlin.math.round
import kotlin.random.Random

object BarUpdater {
    private fun calculateColor(player: ServerPlayer): Int {
        return when (config.colorMode) {
            ModConfig.ColorMode.UUID -> ColorUtils.uuidToColor(player.uuid)
            ModConfig.ColorMode.TEAM_COLOR -> player.teamColor
            ModConfig.ColorMode.CONSTANT -> config.constantColor
            ModConfig.ColorMode.CUSTOM -> PlayerDataState.of(player.level().server).getPlayer(player.uuid).customColor
                ?: ColorUtils.uuidToColor(player.uuid)
        }
    }

    /** Markers that can be seen (hidden players are not in it). */
    private var previousPositions = mapOf<UUID, Snapshot>()
    /** Every player, hidden or not: a hidden player still looks at the bar. */
    private var previousViewers = mapOf<UUID, Snapshot>()

    fun reset() {
        previousPositions = mapOf()
        previousViewers = mapOf()
    }

    fun fullResend(server: MinecraftServer) {
        server.playerList.players.forEach {
            fullResend(it)
        }
    }

    fun fullResend(player: ServerPlayer) {
        if (!ServerPlayNetworking.canSend(player, PlayerLocationsS2CPayload.ID)) return

        // the same filtered list as the periodic update, so joining never reveals somebody who is hiding
        val locations = if (config.enabled) {
            MarkerDiff.between(
                player.uuid, viewerSnapshot(player), null, getPositions(player.level().server), emptyMap(),
                config.maxDistance, ::calculateRelativeLocation,
            ).updates
        } else {
            emptyList()
        }

        ServerPlayNetworking.send(
            player,
            PlayerLocationsS2CPayload(
                locationUpdates = locations,
                removeUuids = emptyList(),
                fullReset = true
            )
        )
    }

    fun update(server: MinecraftServer) {
        if (!config.enabled) return

        val currentPositions = getPositions(server)
        val viewers = server.playerList.players.associate { it.uuid to viewerSnapshot(it) }

        // Send the update packets:
        for (player in server.playerList.players) {
            if (config.hideBots && BotFilter.isBot(player)) continue
            if (!ServerPlayNetworking.canSend(player, PlayerLocationsS2CPayload.ID)) continue

            val diff = MarkerDiff.between(
                player.uuid, viewers.getValue(player.uuid), previousViewers[player.uuid], currentPositions, previousPositions,
                config.maxDistance, ::calculateRelativeLocation,
            )
            if (diff.isEmpty) continue

            ServerPlayNetworking.send(player, PlayerLocationsS2CPayload(
                locationUpdates = diff.updates,
                removeUuids = diff.removes.toList(),
                fullReset = diff.fullReset,
            ))
        }

        previousPositions = currentPositions
        previousViewers = viewers
    }

    private fun viewerSnapshot(player: ServerPlayer) = Snapshot(player.position(), player.level(), 0)

    private fun getTraders(level: ServerLevel): List<WanderingTrader> {
        return level.getEntities(EntityTypeTest.forClass(WanderingTrader::class.java)) { it.isAlive }
    }

    private fun getPositions(server: MinecraftServer): Map<UUID, Snapshot> {
        val traders = if (config.showWanderingTraders) {
            server.allLevels.flatMap { getTraders(it) }.associate { it.uuid to Snapshot(it.position(), it.level(), config.wanderingTraderColor) }
        } else {
            emptyMap()
        }

        return traders + server.playerList.players
            .filterNot {
                (config.sneakingHides && it.isShiftKeyDown) ||
                (config.pumpkinHides && !LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(it)) ||
                (config.mobHeadsHide && it.getItemBySlot(EquipmentSlot.HEAD).`is`(LumenLocator.HIDING_EQUIPMENT_TAG)) ||
                (config.invisibilityHides && it.hasEffect(MobEffects.INVISIBILITY)) ||
                it.isSpectator ||
                (config.hideBots && BotFilter.isBot(it))
            }
            .associate { it.uuid to Snapshot(it.position(), it.level(), calculateColor(it)) }
    }

    private fun calculateRelativeLocation(uuid: UUID, selfPos: Snapshot, otherPos: Snapshot): RelativePlayerLocation {
        val direction = selfPos.pos.vectorTo(otherPos.pos).normalize().toVector3f()
        direction.x = round(direction.x * config.directionPrecision) / config.directionPrecision
        direction.y = round(direction.y * config.directionPrecision) / config.directionPrecision
        direction.z = round(direction.z * config.directionPrecision) / config.directionPrecision

        return RelativePlayerLocation(
            playerUuid = uuid,
            direction = direction,
            distance = if (config.sendDistance) {
                val distance = selfPos.pos.distanceTo(otherPos.pos).toFloat()
                if (distance < 200) distance
                else round(distance / 50) * 50
            } else {
                0f
            },
            color = otherPos.color,
        )
    }

    fun sendFakePlayers(player: ServerPlayer) {
        if (!ServerPlayNetworking.canSend(player, PlayerLocationsS2CPayload.ID)) return

        val positions = (0..5)
            .map {
                RelativePlayerLocation(
                    playerUuid = UUID.randomUUID(),
                    direction = Vector3f(Random.nextFloat(), Random.nextFloat() * 0.75f, Random.nextFloat()),
                    distance = if (config.sendDistance) Random.nextFloat() * 750f else 0f,
                    color = ColorUtils.uuidToColor(UUID.randomUUID()),
                )
            }

        ServerPlayNetworking.send(
            player,
            PlayerLocationsS2CPayload(
                locationUpdates = positions,
                removeUuids = emptyList(),
                fullReset = false,
            )
        )
    }
}
