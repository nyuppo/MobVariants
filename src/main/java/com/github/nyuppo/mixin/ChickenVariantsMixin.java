package com.github.nyuppo.mixin;

import com.github.nyuppo.util.VariantData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Chicken.class)
public abstract class ChickenVariantsMixin extends MobEntityVariantsMixin {
    @Override
    public void moremobvariants$writeVariantData(ValueOutput output) {
        VariantData.write(EntityTypes.CHICKEN, (Chicken) (Object) this, output);
    }

    @Override
    public void moremobvariants$readVariantData(ValueInput input) {
        VariantData.read(EntityTypes.CHICKEN, (Chicken) (Object) this, input);

        // Update all players in the event that this is from modifying entity data with a command
        VariantData.broadcast((Chicken) (Object) this);
    }

    @Override
    public void moremobvariants$initVariant(ServerLevelAccessor level) {
        this.moremobvariants$variantId = VariantData.randomVariant(EntityTypes.CHICKEN, (Chicken) (Object) this, level);
    }

    @Inject(method = "getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/animal/chicken/Chicken;", at = @At("RETURN"))
    private void onCreateChild(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<Chicken> cir) {
        Chicken child = cir.getReturnValue();
        if (child != null) {
            VariantData.breed(EntityTypes.CHICKEN, level, (Chicken) (Object) this, partner, child);
        }
    }
}
