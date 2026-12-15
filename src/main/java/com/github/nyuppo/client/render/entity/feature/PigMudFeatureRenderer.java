package com.github.nyuppo.client.render.entity.feature;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.client.render.MMVRenderData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PigRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.pig.PigVariant;

@Environment(EnvType.CLIENT)
public class PigMudFeatureRenderer extends RenderLayer<PigRenderState, PigModel> {
    private static final RenderType MUD_SKIN = RenderTypes.entityTranslucent(Identifier.fromNamespaceAndPath(MoreMobVariants.MOD_ID, "textures/entity/pig/mud/mud_overlay.png"));

    public PigMudFeatureRenderer(RenderLayerParent<PigRenderState, PigModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, PigRenderState state, float yRot, float xRot) {
        MMVRenderData data = MMVRenderData.get(state);
        // The mud overlay is drawn for the adult temperate pig model
        if (data != null && data.muddy() && !state.isBaby && !state.isInvisible && state.variant != null && state.variant.modelAndTexture().model() == PigVariant.ModelType.NORMAL) {
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, MUD_SKIN, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
