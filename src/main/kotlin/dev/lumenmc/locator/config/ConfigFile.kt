package dev.lumenmc.locator.config

import com.akuleshov7.ktoml.Toml
import com.akuleshov7.ktoml.TomlInputConfig
import dev.lumenmc.locator.LumenLocator
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.nio.file.Files
import java.nio.file.Path

/** config/lumenlocator.toml, read and written without any config library, so a dedicated server needs none. */
object ConfigFile {
    private val toml = Toml(inputConfig = TomlInputConfig(ignoreUnknownNames = true))

    /** Reads the file, creating or completing it. Returns null, leaving the file as it is, if it cannot be parsed. */
    fun load(path: Path): ModConfig? {
        val config = try {
            if (Files.exists(path)) toml.decodeFromString<ModConfig>(Files.readString(path)) else ModConfig()
        } catch (e: Exception) {
            LumenLocator.logger.error("could not read {}, the file was left untouched", path.fileName, e)
            return null
        }
        config.validate()
        save(path, config)
        return config
    }

    fun save(path: Path, config: ModConfig) {
        try {
            path.parent?.let { Files.createDirectories(it) }
            Files.writeString(path, toml.encodeToString(config))
        } catch (e: Exception) {
            LumenLocator.logger.error("could not save {}", path.fileName, e)
        }
    }
}
