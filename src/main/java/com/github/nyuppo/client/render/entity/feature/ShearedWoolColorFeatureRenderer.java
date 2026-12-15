package com.github.nyuppo.client.render.entity.feature;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.client.render.MMVRenderData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.sheep.SheepModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;

@Environment(EnvType.CLIENT)
public class ShearedWoolColorFeatureRenderer extends RenderLayer<SheepRenderState, SheepModel> {
    public ShearedWoolColorFeatureRenderer(RenderLayerParent<SheepRenderState, SheepModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SheepRenderState state, float yRot, float xRot) {
        // Drawn whether or not the sheep is sheared, since it looks better that way.
        // Lambs use their own model, so the overlay only fits adult sheep.
        MMVRenderData data = MMVRenderData.get(state);
        if (data != null && data.colorWhenSheared() && !state.isBaby) {
            coloredCutoutModelCopyLayerRender(this.getParentModel(), MoreMobVariants.id("textures/entity/sheep/sheared_color_overlay/" + data.id().getPath() + ".png"), poseStack, submitNodeCollector, lightCoords, state, state.getWoolColor(), 1);
        }
    }
}
