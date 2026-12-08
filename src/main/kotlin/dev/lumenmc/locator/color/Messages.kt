package dev.lumenmc.locator.color

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

/** Server messages carry an English fallback: a client without the mod has no translation for the keys. */
object Messages {
    val FALLBACKS = mapOf(
        "commands.lumenlocator.color.non-single-player" to "Only specify a single player",
        "commands.lumenlocator.color.other" to "%s's marker color was changed to %s",
        "commands.lumenlocator.color.self" to "Your marker color was changed to %s",
        "commands.lumenlocator.color.wrong-color-mode" to "You must change the color mode config parameter to Custom to set a custom marker color",
    )

    fun of(key: String, vararg args: Any): MutableComponent =
        Component.translatableWithFallback("commands.lumenlocator.color.$key", FALLBACKS["commands.lumenlocator.color.$key"], *args)
}
