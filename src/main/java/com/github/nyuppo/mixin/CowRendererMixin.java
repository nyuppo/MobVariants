package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.CowVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CowRenderer.class)
public class CowRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/CowRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(CowRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.COW);
        // Calves and warm or cold cows use other models, so the variant textures only fit adult temperate cows
        if (data != null && !state.isBaby && state.variant != null && state.variant.modelAndTexture().model() == CowVariant.ModelType.NORMAL) {
            cir.setReturnValue(data.texture("cow", ""));
        }
    }
}
