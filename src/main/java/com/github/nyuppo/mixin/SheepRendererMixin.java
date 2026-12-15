package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SheepRenderer.class)
public class SheepRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/SheepRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(SheepRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.SHEEP);
        // Lambs use their own model, so the variant textures only fit adult sheep
        if (data != null && !state.isBaby) {
            cir.setReturnValue(data.texture("sheep", ""));
        }
    }
}
