package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteAtlasTexture.class)
public class SpriteAtlasTextureMixin {
    // Water, lava, fire, portals etc. animate by re-uploading textures. Do it less often.
    @Inject(method = "tickAnimatedSprites", at = @At("HEAD"), cancellable = true, require = 0)
    private void lowspec$throttle(CallbackInfo ci) {
        int n = LowSpec.ANIMATED_TEXTURE_EVERY;
        if (n > 1 && (LowSpec.textureTick++ % n) != 0) ci.cancel();
    }
}
