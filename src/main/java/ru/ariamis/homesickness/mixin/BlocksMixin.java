package ru.ariamis.homesickness.mixin;

import net.minecraft.core.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

@Mixin(Blocks.class)
abstract class BlocksMixin {
    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/block/Blocks;resetCaches()V"))
    private static void homesickness$registerBlocks(CallbackInfo ci) {
        Homesickness.registerBlocks();
    }
}
