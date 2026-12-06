package ru.ariamis.homesickness.mixin;

import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.item.model.ItemModelStandard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.Homesickness;

@Mixin(ItemModelDispatcher.class)
abstract class ItemModelsMixin {
    @Inject(method = "reload", at = @At("RETURN"))
    private void homesickness$register(CallbackInfo ci) {
        var dispatcher = (ItemModelDispatcher) (Object) this;
        dispatcher.addDispatch(new ItemModelStandard(Homesickness.statue.asItem(), false).setIcon("homesickness:item/statue"));
        dispatcher.addDispatch(new ItemModelStandard(Homesickness.chalk, false).setIcon("homesickness:item/magical_chalk"));
    }
}
