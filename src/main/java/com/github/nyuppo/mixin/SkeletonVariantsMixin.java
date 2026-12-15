package com.github.nyuppo.mixin;

import com.github.nyuppo.util.VariantData;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Skeleton.class)
public abstract class SkeletonVariantsMixin extends MobEntityVariantsMixin {
    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.SKELETON, (Skeleton) (Object) this, output);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.SKELETON, (Skeleton) (Object) this, input);

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Skeleton) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.SKELETON, (Skeleton) (Object) this, level);
    }
}
