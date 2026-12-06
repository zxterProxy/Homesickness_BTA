package ru.ariamis.homesickness.mixin;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.BlockModelEmpty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

@Mixin(BlockModelDispatcher.class)
abstract class BlockModelsMixin {
    @Inject(method = "reload", at = @At("RETURN"))
    private void homesickness$register(CallbackInfo ci) {
        var dispatcher = (BlockModelDispatcher) (Object) this;
        dispatcher.addDispatch(new BlockModelEmpty<>(Homesickness.statue).setAllTextures("minecraft:block/stone"));
        dispatcher.addDispatch(new BlockModelEmpty<>(Homesickness.circle));
        dispatcher.addDispatch(new BlockModelEmpty<>(Homesickness.portalLight));
    }
}
