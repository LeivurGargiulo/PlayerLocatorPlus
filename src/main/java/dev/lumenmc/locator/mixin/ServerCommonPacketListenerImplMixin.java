package dev.lumenmc.locator.mixin;

import com.mojang.datafixers.util.Either;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.lumenmc.locator.BotFilter;
import dev.lumenmc.locator.config.ConfigManager;
import dev.lumenmc.locator.config.ModConfig;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin implements BotFilter.ConnectionHolder {
    @Shadow protected MinecraftServer server;
    @Shadow protected Connection connection;

    @Override
    public Connection lumenlocator$connection() {
        return this.connection;
    }

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At(value = "HEAD"), cancellable = true)
    private void beforeSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (!(packet instanceof ClientboundTrackedWaypointPacket waypointPacket)) return;
        ModConfig config = ConfigManager.INSTANCE.getConfig();
        if (!config.getAllowVanillaLocatorBar()) {
            ci.cancel();
            return;
        }
        if (!config.getHideBots()) return;
        // a bot receives nothing, and nobody is told about a bot (vanilla bar, clients without the mod)
        Either<java.util.UUID, String> id = waypointPacket.waypoint().id();
        if (BotFilter.INSTANCE.isBotConnection(this.connection)
            || (id.left().isPresent() && BotFilter.INSTANCE.isBotUuid(this.server, id.left().get()))) {
            ci.cancel();
        }
    }
}
