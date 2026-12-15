package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.PigVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PigRenderer.class)
public class PigRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/PigRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(PigRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.PIG);
        // Baby pigs and cold pigs use other models, so the variant textures only fit adult temperate pigs
        if (data != null && !state.isBaby && state.variant != null && state.variant.modelAndTexture().model() == PigVariant.ModelType.NORMAL) {
            cir.setReturnValue(data.texture("pig", ""));
        }
    }
}
