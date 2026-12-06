package ru.ariamis.homesickness.mixin;

import net.minecraft.core.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

@Mixin(Items.class)
abstract class ItemsMixin {
    @Inject(method = "setupItems", at = @At("RETURN"))
    private static void homesickness$registerItems(CallbackInfo ci) {
        Homesickness.registerItems();
    }
}
