package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpiderRenderer.class)
public class SpiderRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(LivingEntityRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.SPIDER);
        if (data != null) {
            cir.setReturnValue(data.texture("spider", ""));
        }
    }
}
