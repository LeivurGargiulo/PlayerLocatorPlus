package dev.lumenmc.locator.config

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.MinecraftServer
import dev.lumenmc.locator.BarUpdater
import dev.lumenmc.locator.LumenLocator
import dev.lumenmc.locator.network.ModConfigS2CPayload
import java.nio.file.Path

object ConfigManager {
    /** The player's (or server's) own settings: what the settings screen edits and saves. */
    lateinit var localConfig: ModConfig
        private set
    /**
     * The server's settings while connected. They are kept apart from the config the settings screen edits and saves: swapping them
     * into the holder made the screen show and then write the server's values over the player's own file, so changes never stuck.
     */
    var configOverride: ModConfig? = null

    private lateinit var path: Path

    private var server: MinecraftServer? = null

    fun init() {
        val dir = FabricLoader.getInstance().configDir
        LegacyConfigMigration.migrate(dir)
        path = dir.resolve("${LumenLocator.MOD_ID}.toml")
        localConfig = ConfigFile.load(path) ?: ModConfig()

        ServerLifecycleEvents.SERVER_STARTED.register(ServerLifecycleEvents.ServerStarted { server = it })
        ServerLifecycleEvents.SERVER_STOPPED.register(ServerLifecycleEvents.ServerStopped { server = null })

        ServerPlayConnectionEvents.JOIN.register(ServerPlayConnectionEvents.Join { handler, _, _ ->
            if (!localConfig.sendServerConfig) return@Join
            sendConfig(handler.player)
        })
    }

    private fun sendConfig(player: net.minecraft.server.level.ServerPlayer) {
        if (ServerPlayNetworking.canSend(player, ModConfigS2CPayload.ID)) {
            ServerPlayNetworking.send(player, ModConfigS2CPayload(localConfig))
        }
    }

    /** Re-reads the file. A file with errors keeps the settings in use and returns false. */
    fun reload(): Boolean {
        localConfig = ConfigFile.load(path) ?: return false
        apply()
        return true
    }

    /** Called by the settings screen. */
    fun save() {
        localConfig.validate()
        ConfigFile.save(path, localConfig)
        apply()
    }

    /** The settings screen runs on the render thread, so anything touching the world is handed to the server thread. */
    private fun apply() {
        val server = server ?: return
        server.execute {
            if (localConfig.sendServerConfig) server.playerList.players.forEach { sendConfig(it) }
            resendMarkers(server)
            LumenLocator.logger.info("server config reloaded")
        }
    }

    /** A changed max distance (or hiding rule) has to take effect now, not only for markers that change later. */
    private fun resendMarkers(server: MinecraftServer) {
        BarUpdater.fullResend(server)
    }

    /**
     * The distance limit that applies on the client: the stricter of the server's and the player's own (0 = no limit). The player's own
     * limit used to be ignored whenever the server sent its config, so a limit set in the settings screen had no effect on a server.
     */
    fun effectiveMaxDistance(): Int {
        val limits = listOfNotNull(getConfig().maxDistance, localConfig.maxDistance).filter { it > 0 }
        return limits.minOrNull() ?: 0
    }

    fun getConfig(): ModConfig {
        return configOverride?.takeIf { localConfig.acceptServerConfig } ?: localConfig
    }
}
