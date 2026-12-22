package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import dev.lowspec.gui.LowSpecVideoScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.options.VideoOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true, require = 0)
    private void lowspec$unfocused(CallbackInfoReturnable<Integer> cir) {
        MinecraftClient mc = (MinecraftClient) (Object) this;
        if (!mc.isWindowFocused()) {
            cir.setReturnValue(Math.min(cir.getReturnValue(), LowSpec.UNFOCUSED_FPS));
        }
    }

    // Swap the vanilla Video Settings screen for the LowSpec one.
    @ModifyVariable(method = "openScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen lowspec$videoScreen(Screen screen) {
        if (screen instanceof VideoOptionsScreen) {
            if (LowSpecVideoScreen.bypass) {
                LowSpecVideoScreen.bypass = false;
                return screen;
            }
            Screen parent = ((GameOptionsScreenAccessor) screen).lowspec$getParent();
            return new LowSpecVideoScreen(parent);
        }
        return screen;
    }
}
