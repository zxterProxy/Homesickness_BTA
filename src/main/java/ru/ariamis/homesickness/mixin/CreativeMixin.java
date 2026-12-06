package ru.ariamis.homesickness.mixin;

import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.CreativeMenuContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

import java.util.List;

@Mixin(CreativeMenuContents.class)
abstract class CreativeMixin {
    @Inject(method = "populate", at = @At("RETURN"))
    private static void homesickness$populate(List<ItemStack> items, CallbackInfo ci) {
        items.add(Homesickness.statue.getDefaultStack());
        items.add(Homesickness.chalk.getDefaultStack());
    }
}
