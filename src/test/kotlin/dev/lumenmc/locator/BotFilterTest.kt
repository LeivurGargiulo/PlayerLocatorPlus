package dev.lumenmc.locator

import dev.lumenmc.locator.config.ModConfig
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class BotFilterTest {
    open class ServerPlayerLike
    class EntityPlayerMPFake : ServerPlayerLike()
    class SubFake : ServerPlayerLike()
    open class ConnectionLike
    open class FakeClientConnection : ConnectionLike()
    class FancyFake : FakeClientConnection()

    @Test
    fun carpetClassesAreBots() {
        assertTrue(BotFilter.isBotClass(EntityPlayerMPFake::class.java, ConnectionLike::class.java))
        assertTrue(BotFilter.isBotClass(ServerPlayerLike::class.java, FancyFake::class.java))
        assertTrue(BotFilter.isBotClass(ServerPlayerLike::class.java, FakeClientConnection::class.java))
    }

    @Test
    fun realPlayersAreNotBots() {
        assertFalse(BotFilter.isBotClass(ServerPlayerLike::class.java, ConnectionLike::class.java))
        assertFalse(BotFilter.isBotClass(SubFake::class.java, null))
        assertFalse(BotFilter.isBotClass(null, null))
    }

    @Test
    fun hidingBotsIsOnByDefault() {
        assertTrue(ModConfig().hideBots)
    }

    @Test
    fun theWaypointMixinAndBarUpdaterUseTheFilter() {
        assertTrue(File("src/main/java/dev/lumenmc/locator/mixin/ServerCommonPacketListenerImplMixin.java").readText().contains("isBotUuid"))
        assertTrue(File("src/main/kotlin/dev/lumenmc/locator/BarUpdater.kt").readText().contains("BotFilter.isBot"))
    }
}
