package com.github.nyuppo.mixin;

import com.github.nyuppo.client.render.MMVRenderData;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractZombieRenderer.class)
public class ZombieRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(ZombieRenderState state, CallbackInfoReturnable<Identifier> cir) {
        MMVRenderData data = MMVRenderData.getVariant(state, EntityTypes.ZOMBIE);
        // Baby zombies use their own model, so the variant textures only fit adult zombies
        if (data != null && !state.isBaby) {
            cir.setReturnValue(data.texture("zombie", ""));
        }
    }
}
