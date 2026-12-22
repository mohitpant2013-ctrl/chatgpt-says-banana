package dev.lowspec.mixin;

import dev.lowspec.LowSpec;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private <E extends Entity> void lowspec$cullFar(E entity, Frustum frustum, double x, double y, double z,
                                                    CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity) return;
        double max = LowSpec.ENTITY_DIST;
        if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity) {
            max = Math.min(max, LowSpec.SMALL_ENTITY_DIST);
        } else if (entity instanceof ArmorStandEntity || entity instanceof ItemFrameEntity) {
            max = Math.min(max, LowSpec.DECOR_ENTITY_DIST);
        }
        double dx = entity.getX() - x, dy = entity.getY() - y, dz = entity.getZ() - z;
        if (dx * dx + dy * dy + dz * dz > max * max) {
            cir.setReturnValue(false);
        }
    }

    // Entity shadows are an extra draw per entity.
    @Inject(method = "renderShadow(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/entity/Entity;FFLnet/minecraft/world/WorldView;F)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void lowspec$noShadow(MatrixStack m, VertexConsumerProvider v, Entity e, float a, float t,
                                         WorldView w, float r, CallbackInfo ci) {
        if (LowSpec.DISABLE_ENTITY_SHADOWS) ci.cancel();
    }
}
