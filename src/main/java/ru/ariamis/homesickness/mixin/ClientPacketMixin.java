package ru.ariamis.homesickness.mixin;

import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.PortalProtocol;
import ru.ariamis.homesickness.client.HomesicknessClient;

@Mixin(PacketHandlerClient.class)
abstract class ClientPacketMixin {
    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void homesickness$receive(PacketCustomPayload packet, CallbackInfo ci) {
        if (PortalProtocol.CHANNEL.equals(packet.channel)) {
            HomesicknessClient.receive(packet);
            ci.cancel();
        }
    }
}
