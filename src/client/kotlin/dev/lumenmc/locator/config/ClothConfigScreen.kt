package dev.lumenmc.locator.config

import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigCategory
import net.minecraft.client.gui.screens.Screen
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component
import kotlin.reflect.KMutableProperty1

/** The settings screen. The only class that needs Cloth Config: never load it without checking the mod is present. */
object ClothConfigScreen {
    private const val PREFIX = "text.autoconfig.lumenlocator"

    fun create(parent: Screen?): Screen {
        val config = ConfigManager.localConfig
        val defaults = ModConfig()
        val builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("$PREFIX.title"))
            .setSavingRunnable { ConfigManager.save() }
        val entries = builder.entryBuilder()

        fun category(name: String): ConfigCategory = builder.getOrCreateCategory(Component.translatable("$PREFIX.category.$name"))
        fun label(name: String) = Component.translatable("$PREFIX.option.$name")
        fun tooltip(name: String): java.util.Optional<Array<Component>> {
            val key = "$PREFIX.option.$name.@Tooltip"
            return if (Language.getInstance().has(key)) java.util.Optional.of(arrayOf(Component.translatable(key))) else java.util.Optional.empty()
        }

        fun ConfigCategory.toggle(name: String, p: KMutableProperty1<ModConfig, Boolean>) = addEntry(
            entries.startBooleanToggle(label(name), p.get(config)).setDefaultValue(p.get(defaults))
                .setTooltipSupplier { _ -> tooltip(name) }.setSaveConsumer { p.set(config, it) }.build()
        )
        fun ConfigCategory.int(name: String, p: KMutableProperty1<ModConfig, Int>) = addEntry(
            entries.startIntField(label(name), p.get(config)).setDefaultValue(p.get(defaults))
                .setTooltipSupplier { _ -> tooltip(name) }.setSaveConsumer { p.set(config, it) }.build()
        )
        fun ConfigCategory.float(name: String, p: KMutableProperty1<ModConfig, Float>) = addEntry(
            entries.startFloatField(label(name), p.get(config)).setDefaultValue(p.get(defaults))
                .setTooltipSupplier { _ -> tooltip(name) }.setSaveConsumer { p.set(config, it) }.build()
        )
        fun ConfigCategory.color(name: String, p: KMutableProperty1<ModConfig, Int>) = addEntry(
            entries.startColorField(label(name), p.get(config)).setDefaultValue(p.get(defaults))
                .setTooltipSupplier { _ -> tooltip(name) }.setSaveConsumer { p.set(config, it) }.build()
        )

        category("default").apply {
            toggle("enabled", ModConfig::enabled)
            toggle("sendServerConfig", ModConfig::sendServerConfig)
            toggle("sendDistance", ModConfig::sendDistance)
            int("maxDistance", ModConfig::maxDistance)
            float("directionPrecision", ModConfig::directionPrecision)
            int("ticksBetweenUpdates", ModConfig::ticksBetweenUpdates)
            toggle("sneakingHides", ModConfig::sneakingHides)
            toggle("pumpkinHides", ModConfig::pumpkinHides)
            toggle("mobHeadsHide", ModConfig::mobHeadsHide)
            toggle("invisibilityHides", ModConfig::invisibilityHides)
            toggle("hideBots", ModConfig::hideBots)
            toggle("showWanderingTraders", ModConfig::showWanderingTraders)
        }
        category("style").apply {
            toggle("visible", ModConfig::visible)
            toggle("visibleEmpty", ModConfig::visibleEmpty)
            toggle("alwaysVisibleInSpectator", ModConfig::alwaysVisibleInSpectator)
            toggle("acceptServerConfig", ModConfig::acceptServerConfig)
            toggle("fadeMarkers", ModConfig::fadeMarkers)
            int("fadeStart", ModConfig::fadeStart)
            int("fadeEnd", ModConfig::fadeEnd)
            float("fadeEndOpacity", ModConfig::fadeEndOpacity)
            toggle("shrinkMarkers", ModConfig::shrinkMarkers)
            int("shrinkStart", ModConfig::shrinkStart)
            int("shrinkEnd", ModConfig::shrinkEnd)
            toggle("showHeight", ModConfig::showHeight)
            toggle("alwaysShowHeads", ModConfig::alwaysShowHeads)
            toggle("showHeadsOnTab", ModConfig::showHeadsOnTab)
            toggle("showNamesOnTab", ModConfig::showNamesOnTab)
        }
        category("color").apply {
            addEntry(
                entries.startEnumSelector(label("colorMode"), ModConfig.ColorMode::class.java, config.colorMode)
                    .setDefaultValue(defaults.colorMode)
                    .setEnumNameProvider { Component.translatable((it as ModConfig.ColorMode).getKey()) }
                    .setSaveConsumer { config.colorMode = it }.build()
            )
            color("constantColor", ModConfig::constantColor)
            color("wanderingTraderColor", ModConfig::wanderingTraderColor)
        }
        category("vanilla").apply {
            toggle("showVanillaWaypoints", ModConfig::showVanillaWaypoints)
            toggle("allowVanillaLocatorBar", ModConfig::allowVanillaLocatorBar)
        }

        return builder.build()
    }
}
