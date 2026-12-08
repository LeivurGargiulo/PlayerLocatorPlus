package dev.lumenmc.locator

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory
import dev.lumenmc.locator.color.LumenLocatorCommand
import dev.lumenmc.locator.config.ConfigManager
import dev.lumenmc.locator.network.ModConfigS2CPayload
import dev.lumenmc.locator.network.PlayerLocationsS2CPayload

object LumenLocator : ModInitializer {
    const val MOD_ID = "lumenlocator"
    /** Mod id before the 2.5.0 rename (Player Locator Plus). Only used to migrate old config/data. */
    const val LEGACY_MOD_ID = "player-locator-plus"
    val logger = LoggerFactory.getLogger("lumenlocator")!!

    val HIDING_EQUIPMENT_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("lumenlocator", "hiding_equipment"))

    private var tickCounter = 0

    val config get() = ConfigManager.getConfig()

    override fun onInitialize() {
        ConfigManager.init()

        PayloadTypeRegistry.clientboundPlay().register(PlayerLocationsS2CPayload.ID, PlayerLocationsS2CPayload.CODEC)
        PayloadTypeRegistry.clientboundPlay().register(ModConfigS2CPayload.ID, ModConfigS2CPayload.CODEC)

        ServerPlayConnectionEvents.JOIN.register(ServerPlayConnectionEvents.Join { handler, _, _ ->
            BarUpdater.fullResend(handler.player)
        })

        ServerTickEvents.END_SERVER_TICK.register(ServerTickEvents.EndTick { server ->
            if (tickCounter < config.ticksBetweenUpdates) {
                tickCounter++
                return@EndTick
            }
            tickCounter = 0

            BarUpdater.update(server)
        })
        ServerLifecycleEvents.SERVER_STOPPED.register(ServerLifecycleEvents.ServerStopped {
            BarUpdater.reset()
        })

        LumenLocatorCommand.register()

        logger.info("hi!")
    }
}
