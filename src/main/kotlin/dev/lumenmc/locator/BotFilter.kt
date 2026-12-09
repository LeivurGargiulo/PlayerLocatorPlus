package dev.lumenmc.locator

import net.minecraft.network.Connection
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

/**
 * Tells fake players (Carpet bots, and the mods that copy Carpet) apart from real ones, with no compile-time
 * dependency: Carpet's player class is `EntityPlayerMPFake` and its connection class is `FakeClientConnection`.
 */
object BotFilter {
    private val PLAYER_CLASSES = setOf("EntityPlayerMPFake")
    private val CONNECTION_CLASSES = setOf("FakeClientConnection")

    /** True when [type] or one of its superclasses has a simple name in [names]. */
    fun hasClassNamed(type: Class<*>?, names: Set<String>): Boolean {
        var c = type
        while (c != null && c != Any::class.java) {
            if (c.simpleName in names) return true
            c = c.superclass
        }
        return false
    }

    fun isBotClass(playerClass: Class<*>?, connectionClass: Class<*>?) =
        hasClassNamed(playerClass, PLAYER_CLASSES) || hasClassNamed(connectionClass, CONNECTION_CLASSES)

    fun isBot(player: ServerPlayer) = isBotClass(player.javaClass, player.connection?.let(::connectionOf)?.javaClass)

    fun isBotConnection(connection: Connection?) = hasClassNamed(connection?.javaClass, CONNECTION_CLASSES)

    /** Whether [uuid] is a connected bot; false for anybody not online (so a real player reconnecting is never affected). */
    fun isBotUuid(server: MinecraftServer?, uuid: UUID): Boolean {
        val player = server?.playerList?.getPlayer(uuid) ?: return false
        return isBot(player)
    }

    private fun connectionOf(listener: net.minecraft.server.network.ServerGamePacketListenerImpl): Connection? =
        (listener as? ConnectionHolder)?.`lumenlocator$connection`()

    /** Implemented by the mixin on ServerCommonPacketListenerImpl. */
    interface ConnectionHolder {
        fun `lumenlocator$connection`(): Connection
    }
}
