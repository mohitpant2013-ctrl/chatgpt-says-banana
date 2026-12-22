package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void lowspec$limit(ParticleEffect effect, double x, double y, double z,
                               double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        // 1) per-tick budget
        if (++LowSpec.particlesThisTick > LowSpec.PARTICLES_PER_TICK) {
            cir.setReturnValue(null);
            return;
        }
        // 2) distance cull
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.gameRenderer == null || mc.gameRenderer.getCamera() == null) return;
        Vec3d cam = mc.gameRenderer.getCamera().getPos();
        double dx = cam.x - x, dy = cam.y - y, dz = cam.z - z;
        double max = LowSpec.PARTICLE_DIST;
        if (dx * dx + dy * dy + dz * dz > max * max) {
            cir.setReturnValue(null);
        }
    }
}
