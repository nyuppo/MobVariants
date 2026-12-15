package com.github.nyuppo.client.render.entity.feature;

import com.github.nyuppo.MoreMobVariants;
import com.github.nyuppo.client.render.MMVRenderData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.sheep.SheepModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.Locale;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class SheepHornsFeatureRenderer extends RenderLayer<SheepRenderState, SheepModel> {
    private static final Map<String, RenderType> HORNS = Map.of(
            "brown", horns("brown"),
            "gray", horns("gray"),
            "black", horns("black"),
            "beige", horns("beige")
    );
    // A sheep model whose head holds only the horns, so the horns follow the head when it moves or eats grass
    private final SheepModel horns = new SheepModel(createHornsLayer().bakeRoot());

    public SheepHornsFeatureRenderer(RenderLayerParent<SheepRenderState, SheepModel> renderer) {
        super(renderer);
    }

    private static RenderType horns(String colour) {
        return RenderTypes.entityCutout(MoreMobVariants.id("textures/entity/sheep/horns/horns_" + colour + ".png"));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SheepRenderState state, float yRot, float xRot) {
        // Lambs use their own model, so horns only fit adult sheep
        MMVRenderData data = MMVRenderData.get(state);
        if (data == null || data.hornColour().isEmpty() || state.isBaby || state.isInvisible) {
            return;
        }

        RenderType renderType = HORNS.get(data.hornColour().toLowerCase(Locale.ROOT));
        if (renderType != null) {
            submitNodeCollector.submitModel(this.horns, state, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

    private static LayerDefinition createHornsLayer() {
        MeshDefinition mesh = QuadrupedModel.createBodyMesh(12, false, true, CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        // Keep the part names QuadrupedModel needs, but without any cubes
        for (String part : new String[]{"body", "right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg"}) {
            root.addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        }
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, -8.0F));
        head.addOrReplaceChild("horns",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(3.0f, -3.5f, -3.0f, 4.0f, 7.0f, 6.0f)
                        .texOffs(0, 13).addBox(3.0f, 0.5f, -6.0f, 4.0f, 3.0f, 3.0f)
                        .texOffs(0, 19).addBox(-7.0f, -3.5f, -3.0f, 4.0f, 7.0f, 6.0f)
                        .texOffs(14, 13).addBox(-7.0f, 0.5f, -6.0f, 4.0f, 3.0f, 3.0f),
                PartPose.offset(0.0f, -1.5f, -2.1f));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
