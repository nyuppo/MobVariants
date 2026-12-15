package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CatRenderer.class)
public class CatRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/CatRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(CatRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.CAT);
        if (data == null) {
            return;
        }

        Identifier id = data.id();
        if (id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
            // Vanilla cat textures are named cat_<variant> and have kitten versions
            cir.setReturnValue(Identifier.withDefaultNamespace("textures/entity/cat/cat_" + id.getPath() + (state.isBaby ? "_baby" : "") + ".png"));
        } else if (!state.isBaby) {
            // Kittens use their own model, so added variants only fit adult cats
            cir.setReturnValue(data.texture("cat", ""));
        }
    }
}
