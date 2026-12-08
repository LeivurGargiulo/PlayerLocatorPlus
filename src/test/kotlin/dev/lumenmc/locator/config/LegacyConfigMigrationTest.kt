package dev.lumenmc.locator.config

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class LegacyConfigMigrationTest {
    @Test
    fun copiesOldConfigOnceAndKeepsIt(@TempDir dir: Path) {
        val old = dir.resolve("player-locator-plus.toml")
        Files.writeString(old, "maxDistance = 5")
        assertTrue(LegacyConfigMigration.migrate(dir))
        assertEquals("maxDistance = 5", Files.readString(dir.resolve("lumenlocator.toml")))
        assertTrue(Files.exists(old))
        Files.writeString(dir.resolve("lumenlocator.toml"), "maxDistance = 9")
        assertFalse(LegacyConfigMigration.migrate(dir))
        assertEquals("maxDistance = 9", Files.readString(dir.resolve("lumenlocator.toml")))
    }

    @Test
    fun noopWithoutOldConfig(@TempDir dir: Path) {
        assertFalse(LegacyConfigMigration.migrate(dir))
        assertFalse(Files.exists(dir.resolve("lumenlocator.toml")))
    }
}
