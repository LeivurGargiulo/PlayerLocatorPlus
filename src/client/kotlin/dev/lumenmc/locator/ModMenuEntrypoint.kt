package dev.lumenmc.locator

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.AlertScreen
import net.minecraft.network.chat.Component
import dev.lumenmc.locator.config.ClothConfigScreen

object ModMenuEntrypoint : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> = ConfigScreenFactory { parent ->
        // Cloth Config is optional: ClothConfigScreen is only touched when it is installed
        if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
            ClothConfigScreen.create(parent)
        } else {
            AlertScreen(
                { Minecraft.getInstance().gui.setScreen(parent) },
                Component.translatable("text.autoconfig.lumenlocator.title"),
                Component.translatable("lumenlocator.config.needs_cloth"),
            )
        }
    }
}
