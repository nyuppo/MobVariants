package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    // Copy the variant into the render state, since renderers no longer see the entity
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void moremobvariants$extractVariant(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity instanceof Mob mob && MMVRenderData.SUPPORTED.contains(entity.getType())) {
            state.setData(MMVRenderData.KEY, MMVRenderData.of(mob));
        } else {
            state.setData(MMVRenderData.KEY, null);
        }
    }
}
