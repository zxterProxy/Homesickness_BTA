package ru.ariamis.homesickness.mixin;

import net.minecraft.client.render.TileEntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.ariamis.homesickness.RitualTile;
import ru.ariamis.homesickness.StatueTile;
import ru.ariamis.homesickness.client.PortalRenderer;

@Mixin(TileEntityRenderDispatcher.class)
abstract class TileRenderersMixin {
    @Inject(method = "reload", at = @At("RETURN"))
    private void homesickness$register(CallbackInfo ci) {
        var dispatcher = (TileEntityRenderDispatcher) (Object) this;
        dispatcher.assignRenderer(StatueTile.class, new PortalRenderer());
        dispatcher.assignRenderer(RitualTile.class, new PortalRenderer());
    }
}
