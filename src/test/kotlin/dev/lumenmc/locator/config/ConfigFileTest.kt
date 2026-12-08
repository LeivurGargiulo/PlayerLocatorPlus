package dev.lumenmc.locator.config

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ConfigFileTest {
    @Test
    fun createsLoadsAndKeepsSettings(@TempDir dir: Path) {
        val path = dir.resolve("lumenlocator.toml")
        val config = ConfigFile.load(path)!!
        assertTrue(Files.exists(path))
        config.maxDistance = 300
        config.constantColor = 0x00FF10
        config.colorMode = ModConfig.ColorMode.CUSTOM
        ConfigFile.save(path, config)
        val again = ConfigFile.load(path)!!
        assertEquals(300, again.maxDistance)
        assertEquals(0x00FF10, again.constantColor)
        assertEquals(ModConfig.ColorMode.CUSTOM, again.colorMode)
    }

    @Test
    fun readsAPartialFileAndFixesBadValues(@TempDir dir: Path) {
        val path = dir.resolve("lumenlocator.toml")
        Files.writeString(path, "maxDistance = -4\nsneakingHides = false\n")
        val config = ConfigFile.load(path)!!
        assertEquals(0, config.maxDistance)
        assertFalse(config.sneakingHides)
    }

    @Test
    fun leavesABrokenFileAlone(@TempDir dir: Path) {
        val path = dir.resolve("lumenlocator.toml")
        Files.writeString(path, "maxDistance = [[[")
        assertNull(ConfigFile.load(path))
        assertEquals("maxDistance = [[[", Files.readString(path))
    }
}
