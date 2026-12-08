package dev.lumenmc.locator.color

import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.util.datafix.DataFixTypes
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedDataType
import dev.lumenmc.locator.LumenLocator
import dev.lumenmc.locator.SavedDataTypeHelper
import java.util.*
import kotlin.jvm.optionals.getOrNull

class PlayerDataState : SavedData() {
    companion object {
        private val CODEC = CompoundTag.CODEC
            .fieldOf("players")
            .xmap({ playersNbt ->
                val ret = hashMapOf<UUID, PlayerData>()
                playersNbt.keySet().forEach { k ->
                    val playerNbt = playersNbt.getCompound(k).getOrNull()
                    val playerData = PlayerData(
                        customColor = playerNbt?.getInt("customColor")?.getOrNull(),
                    )
                    ret[UUID.fromString(k)] = playerData
                }
                PlayerDataState().also {
                    it.players = ret
                }
            }, { state ->
                CompoundTag().also { ret ->
                    state.players.forEach { (k, v) ->
                        val playerNbt = CompoundTag()
                        v.customColor?.let {
                            playerNbt.putInt("customColor", it)
                        }
                        ret.put(k.toString(), playerNbt)
                    }
                }
            })
            .codec()

        private val TYPE = SavedDataTypeHelper.construct(
            // Deliberately keeps the pre-rename namespace so the per-world custom marker colors (data/player-locator-plus/player_data.dat) survive the rename.
            Identifier.fromNamespaceAndPath(LumenLocator.LEGACY_MOD_ID, "player_data"),
            ::PlayerDataState,
            CODEC,
            // for some cursed reason Kotlin refuses to pass null to SavedDataType
            // directly, so we need a Java helper to allow this for us.
            null,
        )

        fun of(server: MinecraftServer): PlayerDataState {
            return server.overworld().dataStorage.computeIfAbsent(TYPE)
        }
    }

    private var players = hashMapOf<UUID, PlayerData>()

    fun getPlayer(uuid: UUID): PlayerData {
        return players.getOrPut(uuid) {
            setDirty()
            PlayerData()
        }
    }
}
