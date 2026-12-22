package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.util.Util;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
    @Inject(method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;FDDD)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void lowspec$noClouds(MatrixStack m, float t, double x, double y, double z, CallbackInfo ci) {
        if (LowSpec.DISABLE_CLOUDS) ci.cancel();
    }

    @Inject(method = "renderWeather(Lnet/minecraft/client/render/LightmapTextureManager;FDDD)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void lowspec$noWeather(LightmapTextureManager l, float t, double x, double y, double z, CallbackInfo ci) {
        if (LowSpec.DISABLE_WEATHER) ci.cancel();
    }

    // Chunk rebuild throttle: give the per-frame chunk work a smaller time slice,
    // so loading/updating chunks causes fewer long frames (stutter). Chunks appear a bit slower.
    @ModifyVariable(method = "updateChunks(J)V", at = @At("HEAD"), argsOnly = true, require = 0)
    private long lowspec$chunkBudget(long limitTime) {
        long now = Util.getMeasuringTimeNano();
        long budget = limitTime - now;
        if (budget <= 0) return limitTime;
        return now + (long) (budget * LowSpec.CHUNK_UPDATE_TIME_SCALE);
    }
}
