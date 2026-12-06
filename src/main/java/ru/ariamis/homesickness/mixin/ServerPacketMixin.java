package ru.ariamis.homesickness.mixin;

import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.PortalProtocol;

@Mixin(PacketHandlerServer.class)
abstract class ServerPacketMixin {
    @Shadow private PlayerServer playerEntity;

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void homesickness$receive(PacketCustomPayload packet, CallbackInfo ci) {
        if (PortalProtocol.CHANNEL.equals(packet.channel)) {
            PortalProtocol.receive(playerEntity, packet);
            ci.cancel();
        }
    }
}
