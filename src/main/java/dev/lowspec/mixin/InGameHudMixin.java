package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderVignetteOverlay(Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void lowspec$noVignette(Entity e, CallbackInfo ci) {
        if (LowSpec.DISABLE_VIGNETTE) ci.cancel();
    }
}
