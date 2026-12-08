package dev.lumenmc.locator.config

import dev.lumenmc.locator.LumenLocator
import java.nio.file.Files
import java.nio.file.Path

/** One-time copy of the pre-rename config (config/player-locator-plus.toml) to config/lumenlocator.toml. The old file is left untouched. */
object LegacyConfigMigration {
    /** Returns true if the old config was copied. */
    fun migrate(configDir: Path): Boolean {
        val old = configDir.resolve("${LumenLocator.LEGACY_MOD_ID}.toml")
        val new = configDir.resolve("${LumenLocator.MOD_ID}.toml")
        if (!Files.exists(old) || Files.exists(new)) return false
        Files.copy(old, new)
        LumenLocator.logger.info("migrated config {} -> {}", old.fileName, new.fileName)
        return true
    }
}
