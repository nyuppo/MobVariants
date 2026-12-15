package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EyesLayer.class)
public class CustomEyesFeatureMixin {
    @ModifyExpressionValue(
            method = "submit",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/EyesLayer;renderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType mixinEyesFeatureTexture(RenderType original, @Local(argsOnly = true) EntityRenderState state) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.SPIDER);
        if (data != null && data.customEyes()) {
            return RenderTypes.eyes(data.texture("spider/eyes", ""));
        }
        return original;
    }
}
