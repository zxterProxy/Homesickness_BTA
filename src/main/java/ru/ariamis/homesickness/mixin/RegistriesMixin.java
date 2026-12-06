package ru.ariamis.homesickness.mixin;

import net.minecraft.core.data.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

@Mixin(Registries.class)
abstract class RegistriesMixin {
    @Inject(method = "init", at = @At("RETURN"))
    private void homesickness$registerRecipes(CallbackInfo ci) {
        Homesickness.registerRecipes();
    }
}
