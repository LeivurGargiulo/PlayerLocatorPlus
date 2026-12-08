package dev.lumenmc.locator.config

import me.shedaniel.autoconfig.AutoConfig
import me.shedaniel.autoconfig.ConfigHolder
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.players.PlayerList
import net.minecraft.world.InteractionResult
import dev.lumenmc.locator.BarUpdater
import dev.lumenmc.locator.LumenLocator
import dev.lumenmc.locator.network.ModConfigS2CPayload

object ConfigManager {
    private lateinit var config: ModConfig
    /**
     * The server's settings while connected. They are kept apart from the config the settings screen edits and saves: swapping them
     * into the holder made the screen show and then write the server's values over the player's own file, so changes never stuck.
     */
    var configOverride: ModConfig? = null

    private lateinit var configHolder: ConfigHolder<ModConfig>

    private var playerManager: PlayerList? = null

    fun init() {
        LegacyConfigMigration.migrate(me.shedaniel.autoconfig.util.Utils.getConfigFolder())
        AutoConfig.register(ModConfig::class.java, ::KTomlConfigSerializer)
        configHolder = AutoConfig.getConfigHolder(ModConfig::class.java)
        config = configHolder.config
        configHolder.registerSaveListener { _, modConfig ->
            config = modConfig
            reload()
            InteractionResult.PASS
        }
        configHolder.registerLoadListener { _, modConfig ->
            config = modConfig
            reload()
            InteractionResult.PASS
        }

        ServerTickEvents.END_SERVER_TICK.register(ServerTickEvents.EndTick { server ->
            playerManager = server.playerList
        })

        ServerPlayConnectionEvents.JOIN.register(ServerPlayConnectionEvents.Join { handler, _, _ ->
            if (!config.sendServerConfig) return@Join
            ServerPlayNetworking.send(
                handler.player,
                ModConfigS2CPayload(config)
            )
        })
    }

    fun reload(fromDisk: Boolean = false) {
        if (fromDisk) {
            configHolder.load()
            config = configHolder.get()
        }

        if (!config.sendServerConfig) {
            LumenLocator.logger.info("server config reloaded")
            resendMarkers()
            return
        }
        for (player in playerManager?.players ?: emptyList()) {
            ServerPlayNetworking.send(player, ModConfigS2CPayload(config))
        }
        resendMarkers()

        LumenLocator.logger.info("server config reloaded and resent to clients")
    }

    /** A changed max distance (or hiding rule) has to take effect now, not only for markers that change later. */
    private fun resendMarkers() {
        val players = playerManager?.players ?: return
        for (player in players) {
            BarUpdater.fullResend(player)
        }
    }

    /**
     * The distance limit that applies on the client: the stricter of the server's and the player's own (0 = no limit). The player's own
     * limit used to be ignored whenever the server sent its config, so a limit set in the settings screen had no effect on a server.
     */
    fun effectiveMaxDistance(): Int {
        val limits = listOfNotNull(getConfig().maxDistance, config.maxDistance).filter { it > 0 }
        return limits.minOrNull() ?: 0
    }

    fun getConfig(): ModConfig {
        return configOverride?.takeIf { config.acceptServerConfig } ?: config
    }
}
