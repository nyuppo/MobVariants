package com.github.nyuppo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PigModel.class)
public class PigFlowerMixin {
    // Adds the flower that flowery pig textures draw on. Only the plain pig layer gets it, not the saddle or cold pig.
    @ModifyArg(
            method = "createBodyLayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/builders/LayerDefinition;create(Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;")
    )
    private static MeshDefinition onGetTexturedModelData(MeshDefinition mesh, @Local(argsOnly = true) CubeDeformation g) {
        if (g == CubeDeformation.NONE) {
            mesh.getRoot().addOrReplaceChild("head",
                    CubeListBuilder.create()
                            .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, g)
                            .texOffs(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F, g)
                            .texOffs(28, 3).addBox(-1.0F, -5.0F, -7.0F, 4.0F, 1.0F, 4.0F, g)
                            .texOffs(44, 2).addBox(0.0F, -11.0F, -5.0F, 4, 6, 0, g),
                    PartPose.offset(0.0F, 12.0F, -6.0F));
        }
        return mesh;
    }
}
